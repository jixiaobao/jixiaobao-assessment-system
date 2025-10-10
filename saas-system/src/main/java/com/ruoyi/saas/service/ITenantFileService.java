package com.ruoyi.saas.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 租户文件服务接口
 * 提供租户级别的文件存储和访问控制
 * 
 * @author ruoyi
 */
public interface ITenantFileService {

    /**
     * 上传文件，自动按租户隔离
     * 
     * @param file 上传的文件
     * @return 文件访问路径
     * @throws IOException 上传失败时抛出
     */
    String uploadFile(MultipartFile file) throws IOException;

    /**
     * 上传多个文件，自动按租户隔离
     * 
     * @param files 上传的文件列表
     * @return 文件访问路径列表
     * @throws IOException 上传失败时抛出
     */
    List<String> uploadFiles(List<MultipartFile> files) throws IOException;

    /**
     * 删除租户文件
     * 
     * @param filePath 文件路径
     * @return 是否删除成功
     */
    boolean deleteFile(String filePath);

    /**
     * 批量删除租户文件
     * 
     * @param filePaths 文件路径列表
     * @return 删除成功的文件数量
     */
    int deleteFiles(List<String> filePaths);

    /**
     * 获取租户文件列表
     * 
     * @param tenantId 租户ID
     * @return 文件列表
     */
    List<File> getTenantFiles(String tenantId);

    /**
     * 验证租户是否有权限访问指定文件
     * 
     * @param filePath 文件路径
     * @param tenantId 租户ID
     * @return 是否有权限访问
     */
    boolean validateFileAccess(String filePath, String tenantId);

    /**
     * 获取租户文件存储路径
     * 
     * @param tenantId 租户ID
     * @return 租户文件存储路径
     */
    String getTenantFilePath(String tenantId);

    /**
     * 清空租户的所有文件
     * 
     * @param tenantId 租户ID
     * @return 是否清空成功
     */
    boolean clearTenantFiles(String tenantId);

    /**
     * 获取租户文件存储使用量
     * 
     * @param tenantId 租户ID
     * @return 文件存储使用量（字节）
     */
    long getTenantStorageUsage(String tenantId);
}