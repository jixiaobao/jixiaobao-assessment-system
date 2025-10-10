package com.ruoyi.saas.service.impl;

import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.service.ITenantFileService;
import com.ruoyi.saas.utils.TenantFileUploadUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 租户文件服务实现类
 * 提供租户级别的文件存储和访问控制
 * 
 * @author ruoyi
 */
@Service
public class TenantFileServiceImpl implements ITenantFileService {

    private static final Logger log = LoggerFactory.getLogger(TenantFileServiceImpl.class);

    /**
     * 租户ID在文件路径中的前缀
     */
    private static final String TENANT_PATH_PREFIX = "tenant_";

    @Override
    public String uploadFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("上传文件不能为空");
        }

        String currentTenantId = TenantContextHolder.getTenantIdOrDefault();
        log.info("租户[{}]上传文件: {}", currentTenantId, file.getOriginalFilename());

        try {
            // 使用租户文件上传工具类进行上传
            return TenantFileUploadUtils.upload(file);
        } catch (IOException e) {
            log.error("租户[{}]文件上传失败: {}", currentTenantId, e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public List<String> uploadFiles(List<MultipartFile> files) throws IOException {
        if (files == null || files.isEmpty()) {
            throw new IOException("上传文件列表不能为空");
        }

        String currentTenantId = TenantContextHolder.getTenantIdOrDefault();
        log.info("租户[{}]批量上传文件，数量: {}", currentTenantId, files.size());

        List<String> filePaths = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                String filePath = uploadFile(file);
                filePaths.add(filePath);
            }
        }
        return filePaths;
    }

    @Override
    public boolean deleteFile(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return false;
        }

        // 验证访问权限
        String currentTenantId = TenantContextHolder.getTenantIdOrDefault();
        if (!validateFileAccess(filePath, currentTenantId)) {
            log.warn("租户[{}]无权删除文件: {}", currentTenantId, filePath);
            return false;
        }

        try {
            // 获取物理文件路径
            String physicalPath = getPhysicalFilePath(filePath);
            File file = new File(physicalPath);
            if (file.exists() && file.delete()) {
                log.info("租户[{}]成功删除文件: {}", currentTenantId, filePath);
                return true;
            }
            log.warn("租户[{}]删除文件失败，文件不存在: {}", currentTenantId, filePath);
            return false;
        } catch (Exception e) {
            log.error("租户[{}]删除文件异常: {}", currentTenantId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int deleteFiles(List<String> filePaths) {
        AtomicInteger successCount = new AtomicInteger(0);
        if (filePaths != null) {
            filePaths.forEach(path -> {
                if (deleteFile(path)) {
                    successCount.incrementAndGet();
                }
            });
        }
        return successCount.get();
    }

    @Override
    public List<File> getTenantFiles(String tenantId) {
        if (StringUtils.isEmpty(tenantId)) {
            tenantId = TenantContextHolder.getTenantIdOrDefault();
        }

        // 验证访问权限（只能访问自己的文件）
        String currentTenantId = TenantContextHolder.getTenantIdOrDefault();
        if (!currentTenantId.equals(tenantId)) {
            log.warn("租户[{}]无权访问租户[{}]的文件列表", currentTenantId, tenantId);
            return new ArrayList<>();
        }

        String tenantDirPath = getTenantFilePath(tenantId);
        File tenantDir = new File(tenantDirPath);
        
        List<File> fileList = new ArrayList<>();
        if (tenantDir.exists() && tenantDir.isDirectory()) {
            try (Stream<Path> pathStream = Files.walk(Paths.get(tenantDirPath))) {
                fileList = pathStream
                    .filter(Files::isRegularFile)
                    .map(Path::toFile)
                    .collect(Collectors.toList());
            } catch (IOException e) {
                log.error("获取租户[{}]文件列表异常: {}", tenantId, e.getMessage(), e);
            }
        }
        
        log.info("租户[{}]文件列表获取成功，数量: {}", tenantId, fileList.size());
        return fileList;
    }

    @Override
    public boolean validateFileAccess(String filePath, String tenantId) {
        if (StringUtils.isEmpty(filePath) || StringUtils.isEmpty(tenantId)) {
            return false;
        }

        // 检查文件路径是否包含当前租户的标识
        boolean hasAccess = filePath.contains(TENANT_PATH_PREFIX + tenantId);
        if (!hasAccess) {
            log.debug("文件[{}]不属于租户[{}]", filePath, tenantId);
        }
        return hasAccess;
    }

    @Override
    public String getTenantFilePath(String tenantId) {
        if (StringUtils.isEmpty(tenantId)) {
            tenantId = TenantContextHolder.getTenantIdOrDefault();
        }
        return TenantFileUploadUtils.getTenantBaseDir(tenantId);
    }

    @Override
    public boolean clearTenantFiles(String tenantId) {
        if (StringUtils.isEmpty(tenantId)) {
            return false;
        }

        // 验证访问权限（只能清空自己的文件）
        String currentTenantId = TenantContextHolder.getTenantIdOrDefault();
        if (!currentTenantId.equals(tenantId)) {
            log.warn("租户[{}]无权清空租户[{}]的文件", currentTenantId, tenantId);
            return false;
        }

        try {
            String tenantDirPath = getTenantFilePath(tenantId);
            File tenantDir = new File(tenantDirPath);
            
            if (tenantDir.exists() && tenantDir.isDirectory()) {
                deleteDirectory(tenantDir);
                log.info("租户[{}]文件目录已清空: {}", tenantId, tenantDirPath);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("清空租户[{}]文件异常: {}", tenantId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public long getTenantStorageUsage(String tenantId) {
        if (StringUtils.isEmpty(tenantId)) {
            return 0;
        }

        // 验证访问权限（只能查看自己的存储使用量）
        String currentTenantId = TenantContextHolder.getTenantIdOrDefault();
        if (!currentTenantId.equals(tenantId)) {
            log.warn("租户[{}]无权查看租户[{}]的存储使用量", currentTenantId, tenantId);
            return 0;
        }

        String tenantDirPath = getTenantFilePath(tenantId);
        File tenantDir = new File(tenantDirPath);
        
        if (tenantDir.exists() && tenantDir.isDirectory()) {
            try (Stream<Path> pathStream = Files.walk(Paths.get(tenantDirPath))) {
                return pathStream
                    .filter(Files::isRegularFile)
                    .mapToLong(path -> {
                        try {
                            return Files.size(path);
                        } catch (IOException e) {
                            return 0;
                        }
                    })
                    .sum();
            } catch (IOException e) {
                log.error("计算租户[{}]存储使用量异常: {}", tenantId, e.getMessage(), e);
            }
        }
        return 0;
    }

    /**
     * 获取物理文件路径
     */
    private String getPhysicalFilePath(String virtualPath) {
        String profile = RuoYiConfig.getProfile();
        // 移除资源前缀（如 /profile/）
        if (virtualPath.startsWith("/")) {
            virtualPath = virtualPath.substring(1);
        }
        if (virtualPath.startsWith("profile/")) {
            virtualPath = virtualPath.substring(8);
        }
        return profile + File.separator + virtualPath;
    }

    /**
     * 递归删除目录
     */
    private void deleteDirectory(File directory) {
        if (directory != null && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteDirectory(file);
                    } else {
                        file.delete();
                    }
                }
            }
            directory.delete();
        }
    }
}