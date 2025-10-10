package com.ruoyi.saas.utils;

import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.exception.file.FileNameLengthLimitExceededException;
import com.ruoyi.common.exception.file.FileSizeLimitExceededException;
import com.ruoyi.common.exception.file.InvalidExtensionException;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.saas.context.TenantContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * 多租户文件上传工具类
 * 扩展现有文件上传功能，增加租户隔离机制
 * 
 * @author ruoyi
 */
public class TenantFileUploadUtils {

    private static final Logger log = LoggerFactory.getLogger(TenantFileUploadUtils.class);

    /**
     * 租户ID在文件路径中的前缀
     */
    private static final String TENANT_PATH_PREFIX = "tenant_";

    /**
     * 以默认配置进行文件上传，自动包含租户ID
     *
     * @param file 上传的文件
     * @return 文件名称
     * @throws IOException
     */
    public static String upload(MultipartFile file) throws IOException {
        try {
            String tenantId = TenantContextHolder.getTenantIdOrDefault();
            String tenantBaseDir = buildTenantPath(Constants.RESOURCE_PREFIX, tenantId);
            return FileUploadUtils.upload(tenantBaseDir, file);
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new IOException("文件上传失败", e);
        }
    }

    /**
     * 根据文件路径上传，自动包含租户ID
     *
     * @param baseDir 相对应用的基目录
     * @param file 上传的文件
     * @return 文件名称
     * @throws IOException
     */
    public static String upload(String baseDir, MultipartFile file) throws IOException {
        try {
            String tenantId = TenantContextHolder.getTenantIdOrDefault();
            String tenantBaseDir = buildTenantPath(baseDir, tenantId);
            return FileUploadUtils.upload(tenantBaseDir, file);
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new IOException("文件上传失败", e);
        }
    }

    /**
     * 文件上传，自动包含租户ID
     *
     * @param baseDir 相对应用的基目录
     * @param file 上传的文件
     * @param allowedExtension 上传文件类型
     * @return 返回上传成功的文件名
     * @throws FileSizeLimitExceededException 如果超出最大大小
     * @throws FileNameLengthLimitExceededException 文件名太长
     * @throws IOException 比如读写文件出错时
     * @throws InvalidExtensionException 文件校验异常
     */
    public static String upload(String baseDir, MultipartFile file, String[] allowedExtension)
            throws FileSizeLimitExceededException, IOException, FileNameLengthLimitExceededException,
            InvalidExtensionException {
        String tenantId = TenantContextHolder.getTenantIdOrDefault();
        String tenantBaseDir = buildTenantPath(baseDir, tenantId);
        return FileUploadUtils.upload(tenantBaseDir, file, allowedExtension);
    }

    /**
     * 文件上传，自动包含租户ID
     *
     * @param baseDir 相对应用的基目录
     * @param file 上传的文件
     * @param useCustomNaming 系统自定义文件名
     * @param allowedExtension 上传文件类型
     * @return 返回上传成功的文件名
     * @throws FileSizeLimitExceededException 如果超出最大大小
     * @throws FileNameLengthLimitExceededException 文件名太长
     * @throws IOException 比如读写文件出错时
     * @throws InvalidExtensionException 文件校验异常
     */
    public static String upload(String baseDir, MultipartFile file, String[] allowedExtension, boolean useCustomNaming)
            throws FileSizeLimitExceededException, IOException, FileNameLengthLimitExceededException,
            InvalidExtensionException {
        String tenantId = TenantContextHolder.getTenantIdOrDefault();
        String tenantBaseDir = buildTenantPath(baseDir, tenantId);
        
        // 直接调用父类的upload方法，避免自己实现所有逻辑
        return FileUploadUtils.upload(tenantBaseDir, file, allowedExtension, useCustomNaming);
    }

    /**
     * 获取带租户ID的基础目录
     * 
     * @param tenantId 租户ID
     * @return 带租户ID的基础目录
     */
    public static String getTenantBaseDir(String tenantId) {
        return buildTenantPath(Constants.RESOURCE_PREFIX, tenantId);
    }

    /**
     * 构建包含租户ID的文件路径
     * 
     * @param baseDir 基础目录
     * @param tenantId 租户ID
     * @return 包含租户ID的路径
     */
    public static String buildTenantPath(String baseDir, String tenantId) {
        if (StringUtils.isEmpty(tenantId)) {
            tenantId = TenantContextHolder.DEFAULT_TENANT_ID;
            log.debug("使用默认租户ID: {}", tenantId);
        }
        // 在基础目录后添加租户ID子目录
        return baseDir + File.separator + TENANT_PATH_PREFIX + tenantId;
    }

    /**
     * 验证当前用户是否有权限访问指定的租户文件
     * 
     * @param filePath 文件路径
     * @return 是否有权限访问
     */
    public static boolean hasPermissionToAccess(String filePath) {
        String currentTenantId = TenantContextHolder.getTenantIdOrDefault();
        // 检查文件路径是否包含当前租户的标识
        return filePath.contains(TENANT_PATH_PREFIX + currentTenantId);
    }
    
    /**
     * 验证文件访问权限
     * 
     * @param filePath 文件路径
     * @param currentTenantId 当前租户ID
     * @return 是否有权限访问
     */
    public static boolean validateFileAccess(String filePath, String currentTenantId) {
        // 从文件路径中提取租户ID
        String fileTenantId = extractTenantIdFromPath(filePath);
        
        // 如果文件路径中没有租户ID，拒绝访问
        if (fileTenantId == null) {
            log.warn("文件路径中未找到租户标识: {}", filePath);
            return false;
        }

        // 验证当前租户是否有权限访问该文件
        boolean hasAccess = fileTenantId.equals(currentTenantId);
        if (!hasAccess) {
            log.warn("租户[{}]尝试访问其他租户[{}]的文件: {}", currentTenantId, fileTenantId, filePath);
        }

        return hasAccess;
    }

    /**
     * 从文件路径中提取租户ID
     * 
     * @param filePath 文件路径
     * @return 租户ID，如果无法提取则返回null
     */
    public static String extractTenantIdFromPath(String filePath) {
        if (filePath == null) {
            return null;
        }

        // 查找租户目录前缀
        int tenantPrefixIndex = filePath.indexOf(TENANT_PATH_PREFIX);
        if (tenantPrefixIndex == -1) {
            return null;
        }

        // 提取租户ID（从前缀后到下一个分隔符或字符串末尾）
        int startIndex = tenantPrefixIndex + TENANT_PATH_PREFIX.length();
        int endIndex = filePath.indexOf(File.separator, startIndex);
        
        if (endIndex == -1) {
            // 如果没有分隔符，取到字符串末尾
            endIndex = filePath.length();
        }

        return filePath.substring(startIndex, endIndex);
    }
    
    /**
     * 获取租户根目录
     * 
     * @param baseDir 基础目录
     * @param tenantId 租户ID
     * @return 租户根目录路径
     */
    public static String getTenantRootDir(String baseDir, String tenantId) {
        return buildTenantPath(baseDir, tenantId);
    }
}