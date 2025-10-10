package com.ruoyi.saas.service;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.saas.domain.dto.SaaSLoginDTO;

/**
 * SaaS登录服务接口
 * 定义租户用户登录相关的业务方法
 * 
 * @author ruoyi
 */
public interface ISaaSLoginService {

    /**
     * 账号密码登录
     * 
     * @param loginDTO 登录信息
     * @return 登录结果
     */
    AjaxResult loginByAccount(SaaSLoginDTO loginDTO);

    /**
     * 手机号验证码登录
     * 
     * @param loginDTO 登录信息
     * @return 登录结果
     */
    AjaxResult loginByPhoneCode(SaaSLoginDTO loginDTO);

    /**
     * 邮箱验证码登录
     * 
     * @param loginDTO 登录信息
     * @return 登录结果
     */
    AjaxResult loginByEmailCode(SaaSLoginDTO loginDTO);

    /**
     * 退出登录
     */
    void logout();

    /**
     * 获取当前登录用户信息
     * 
     * @return 登录用户信息
     */
    LoginUser getLoginUser();
}