package com.ruoyi.saas.controller;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;

import com.ruoyi.saas.domain.dto.SaaSLoginDTO;
import com.ruoyi.saas.service.ISaaSLoginService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SaaS登录控制器
 * 处理租户用户的登录请求
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/saas")
@Api(tags = "SaaS登录接口")
public class SaaSLoginController {

    @Autowired
    private ISaaSLoginService loginService;

    /**
     * 租户用户登录
     * 支持账号密码登录和手机号验证码登录
     * 
     * @param loginDTO 登录信息
     * @return 登录结果
     */
    @Anonymous
    @PostMapping("/login")
    @ApiOperation("租户用户登录")
    public AjaxResult login(@RequestBody SaaSLoginDTO loginDTO) {
        try {
            // 根据登录类型处理登录
            if ("account".equals(loginDTO.getLoginType())) {
                // 账号密码登录
                return loginService.loginByAccount(loginDTO);
            } else if ("phone".equals(loginDTO.getLoginType())) {
                // 手机号验证码登录
                return loginService.loginByPhoneCode(loginDTO);
            } else {
                return AjaxResult.error("不支持的登录类型");
            }
        } catch (Exception e) {
            return AjaxResult.error("登录失败：" + e.getMessage());
        }
    }

    /**
     * 退出登录
     * 
     * @return 退出结果
     */
    @PostMapping("/logout")
    @ApiOperation("退出登录")
    public AjaxResult logout() {
        loginService.logout();
        return AjaxResult.success("退出成功");
    }

    /**
     * 获取用户信息
     * 
     * @return 用户信息
     */
    @PostMapping("/getInfo")
    @ApiOperation("获取用户信息")
    public AjaxResult getInfo() {
        return AjaxResult.success(loginService.getLoginUser());
    }
}