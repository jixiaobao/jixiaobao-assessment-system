package com.ruoyi.saas.service;

import com.ruoyi.saas.domain.SaaSUser;

/**
 * SaaS用户服务接口
 */
public interface SaaSUserService {

    /**
     * 检查用户名是否唯一
     * 
     * @param username 用户名
     * @return 结果
     */
    boolean checkUserNameUnique(String username);

    /**
     * 检查手机号是否唯一
     * 
     * @param phone 手机号
     * @return 结果
     */
    boolean checkPhoneUnique(String phone);

    /**
     * 检查邮箱是否唯一
     * 
     * @param email 邮箱
     * @return 结果
     */
    boolean checkEmailUnique(String email);

    /**
     * 新增用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    boolean insertUser(SaaSUser user);

    /**
     * 通过用户名查询用户
     * 
     * @param userName 用户名
     * @return 用户对象信息
     */
    SaaSUser selectUserByUserName(String userName);

    /**
     * 通过用户ID查询用户
     * 
     * @param userId 用户ID
     * @return 用户对象信息
     */
    SaaSUser selectUserById(Long userId);

    /**
     * 通过手机号查询用户
     * 
     * @param phonenumber 手机号
     * @return 用户对象信息
     */
    SaaSUser selectUserByPhonenumber(String phonenumber);

    /**
     * 通过邮箱查询用户
     * 
     * @param email 邮箱
     * @return 用户对象信息
     */
    SaaSUser selectUserByEmail(String email);

    /**
     * 修改用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    boolean updateUser(SaaSUser user);

    /**
     * 修改用户密码
     * 
     * @param userId 用户ID
     * @param password 新密码
     * @return 结果
     */
    boolean resetUserPwd(Long userId, String password);

    /**
     * 删除用户信息
     * 
     * @param userId 用户ID
     * @return 结果
     */
    boolean deleteUserById(Long userId);
}