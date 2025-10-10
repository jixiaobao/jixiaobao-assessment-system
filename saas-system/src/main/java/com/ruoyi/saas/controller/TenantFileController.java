package com.ruoyi.saas.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.service.ITenantFileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 租户文件控制器
 * 提供租户级别的文件上传、下载和管理功能
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/saas/file")
public class TenantFileController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(TenantFileController.class);

    @Autowired
    private ITenantFileService tenantFileService;

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    /**
     * 上传文件（单个）
     */
    @PostMapping("/upload")
    @PreAuthorize("hasAnyAuthority('saas:file:upload')")
    public AjaxResult uploadFile(@RequestParam("file") MultipartFile file) throws Exception {
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            String tenantId = TenantContextHolder.getTenantIdOrDefault();
            log.info("用户[{}]租户[{}]上传文件: {}", loginUser.getUsername(), tenantId, file.getOriginalFilename());

            // 使用租户文件服务上传
            String filePath = tenantFileService.uploadFile(file);
            
            // 构建文件访问URL
            String fileUrl = getServerUrl() + filePath;
            
            AjaxResult ajax = AjaxResult.success();
            ajax.put("url", fileUrl);
            ajax.put("fileName", filePath);
            ajax.put("newFileName", FileUtils.getName(filePath));
            ajax.put("originalFilename", file.getOriginalFilename());
            
            log.info("用户[{}]租户[{}]文件上传成功: {}", loginUser.getUsername(), tenantId, filePath);
            return ajax;
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 上传文件（多个）
     */
    @PostMapping("/uploads")
    @PreAuthorize("hasAnyAuthority('saas:file:upload')")
    public AjaxResult uploadFiles(@RequestParam("files") List<MultipartFile> files) throws Exception {
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            String tenantId = TenantContextHolder.getTenantIdOrDefault();
            log.info("用户[{}]租户[{}]批量上传文件，数量: {}", loginUser.getUsername(), tenantId, files.size());

            List<String> urls = new ArrayList<>();
            List<String> fileNames = new ArrayList<>();
            List<String> newFileNames = new ArrayList<>();
            List<String> originalFilenames = new ArrayList<>();
            
            // 使用租户文件服务批量上传
            List<String> filePaths = tenantFileService.uploadFiles(files);
            
            // 构建返回数据
            for (int i = 0; i < filePaths.size(); i++) {
                String filePath = filePaths.get(i);
                MultipartFile file = files.get(i);
                
                urls.add(getServerUrl() + filePath);
                fileNames.add(filePath);
                newFileNames.add(FileUtils.getName(filePath));
                originalFilenames.add(file.getOriginalFilename());
            }
            
            AjaxResult ajax = AjaxResult.success();
            ajax.put("urls", StringUtils.join(urls, ","));
            ajax.put("fileNames", StringUtils.join(fileNames, ","));
            ajax.put("newFileNames", StringUtils.join(newFileNames, ","));
            ajax.put("originalFilenames", StringUtils.join(originalFilenames, ","));
            
            log.info("用户[{}]租户[{}]批量文件上传成功，成功数量: {}", loginUser.getUsername(), tenantId, filePaths.size());
            return ajax;
        } catch (Exception e) {
            log.error("批量文件上传失败: {}", e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/delete")
    @PreAuthorize("hasAnyAuthority('saas:file:delete')")
    public AjaxResult deleteFile(@RequestParam("filePath") String filePath) {
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            String tenantId = TenantContextHolder.getTenantIdOrDefault();
            log.info("用户[{}]租户[{}]请求删除文件: {}", loginUser.getUsername(), tenantId, filePath);

            // 权限验证已在service层完成
            if (tenantFileService.deleteFile(filePath)) {
                log.info("用户[{}]租户[{}]文件删除成功: {}", loginUser.getUsername(), tenantId, filePath);
                return AjaxResult.success("文件删除成功");
            } else {
                log.warn("用户[{}]租户[{}]文件删除失败: {}", loginUser.getUsername(), tenantId, filePath);
                return AjaxResult.error("文件删除失败");
            }
        } catch (Exception e) {
            log.error("文件删除异常: {}", e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 查看租户文件列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAnyAuthority('saas:file:list')")
    public AjaxResult getFileList() {
        try {
            String tenantId = TenantContextHolder.getTenantIdOrDefault();
            List<File> fileList = tenantFileService.getTenantFiles(tenantId);
            
            List<String> fileInfoList = new ArrayList<>();
            for (File file : fileList) {
                fileInfoList.add(file.getPath());
            }
            
            return AjaxResult.success(fileInfoList);
        } catch (Exception e) {
            log.error("获取文件列表异常: {}", e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 获取租户存储使用量
     */
    @GetMapping("/usage")
    @PreAuthorize("hasAnyAuthority('saas:file:view')")
    public AjaxResult getStorageUsage() {
        try {
            String tenantId = TenantContextHolder.getTenantIdOrDefault();
            long usage = tenantFileService.getTenantStorageUsage(tenantId);
            
            AjaxResult ajax = AjaxResult.success();
            ajax.put("usage", usage);
            ajax.put("usageMB", String.format("%.2f", usage / 1024.0 / 1024.0));
            
            return ajax;
        } catch (Exception e) {
            log.error("获取存储使用量异常: {}", e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 下载文件（带权限验证）
     */
    @GetMapping("/download")
    public void downloadFile(HttpServletRequest request, HttpServletResponse response, @RequestParam("filePath") String filePath) throws Exception {
        try {
            String tenantId = TenantContextHolder.getTenantIdOrDefault();
            
            // 验证文件访问权限
            if (!tenantFileService.validateFileAccess(filePath, tenantId)) {
                log.warn("租户[{}]无权访问文件: {}", tenantId, filePath);
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("Access denied: You don't have permission to access this file.");
                return;
            }
            
            // 处理文件下载
            String realFileName = filePath.substring(filePath.lastIndexOf("/") + 1);
            String filePathToDownload = filePath;
            
            if (filePathToDownload.startsWith(contextPath)) {
                filePathToDownload = filePathToDownload.substring(contextPath.length());
            }
            
            FileUtils.setAttachmentResponseHeader(response, realFileName);
            FileUtils.writeBytes(filePathToDownload, response.getOutputStream());
            
            log.info("租户[{}]文件下载成功: {}", tenantId, filePath);
        } catch (Exception e) {
            log.error("文件下载异常: {}", e.getMessage(), e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Error downloading file: " + e.getMessage());
        }
    }

    /**
     * 获取服务器URL
     */
    private String getServerUrl() {
        // 在实际环境中，应该从配置或请求中获取
        return "http://localhost:8080" + contextPath;
    }
}