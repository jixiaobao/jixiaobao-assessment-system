package com.ruoyi.saas.service.impl;

import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.saas.domain.dto.SaaSRegisterDTO;
import com.ruoyi.saas.domain.SaaSUser;
import com.ruoyi.saas.service.ISaaSRegisterService;
import com.ruoyi.saas.service.SaaSUserService;
import com.ruoyi.saas.service.SaaSVerificationCodeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SaaS注册服务实现类
 * 实现租户用户注册相关的业务逻辑
 * 
 * @author ruoyi
 */
@Service
public class SaaSRegisterServiceImpl implements ISaaSRegisterService {

    @Autowired
    private SaaSUserService saasUserService;

    @Autowired
    private SaaSVerificationCodeService verificationCodeService;

    @Autowired
    private RedisCache redisCache;

    /**
     * 发送短信验证码
     * 
     * @param phone 手机号
     * @param uuid 图形验证码唯一标识
     * @param captcha 图形验证码
     */
    @Override
    public void sendSmsVerificationCode(String phone, String uuid, String captcha) {
        verificationCodeService.sendSmsCode(phone, uuid, captcha);
    }

    /**
     * 发送邮箱验证码
     * 
     * @param email 邮箱地址
     * @param uuid 图形验证码唯一标识
     * @param captcha 图形验证码
     */
    @Override
    public void sendEmailVerificationCode(String email, String uuid, String captcha) {
        verificationCodeService.sendEmailCode(email, uuid, captcha);
    }

    /**
     * 用户注册
     * 
     * @param registerDTO 注册信息
     * @return 是否注册成功
     */
    @Override
    @Transactional
    public boolean register(SaaSRegisterDTO registerDTO) {
        // 验证用户名是否已存在
        if (checkUsernameExists(registerDTO.getUsername())) {
            throw new ServiceException("用户名已存在");
        }

        // 根据注册类型验证验证码
        if ("phone".equals(registerDTO.getRegisterType())) {
            // 验证手机号是否已注册
            if (checkPhoneExists(registerDTO.getPhone())) {
                throw new ServiceException("手机号已被注册");
            }
            // 验证短信验证码
            if (!verifySmsCode(registerDTO.getPhone(), registerDTO.getCode())) {
                throw new ServiceException("短信验证码错误或已过期");
            }
        } else if ("email".equals(registerDTO.getRegisterType())) {
            // 验证邮箱是否已注册
            if (checkEmailExists(registerDTO.getEmail())) {
                throw new ServiceException("邮箱已被注册");
            }
            // 验证邮箱验证码
            if (!verifyEmailCode(registerDTO.getEmail(), registerDTO.getCode())) {
                throw new ServiceException("邮箱验证码错误或已过期");
            }
        }

        // 创建用户对象
        SaaSUser user = new SaaSUser();
        user.setUserName(registerDTO.getUsername());
        user.setNickName(registerDTO.getUsername());
        user.setPassword(SecurityUtils.encryptPassword(registerDTO.getPassword()));
        
        // 设置联系方式
        if ("phone".equals(registerDTO.getRegisterType())) {
            user.setPhonenumber(registerDTO.getPhone());
        } else if ("email".equals(registerDTO.getRegisterType())) {
            user.setEmail(registerDTO.getEmail());
        }

        // 设置默认值
        user.setStatus("0"); // 启用状态
        user.setDelFlag("0"); // 未删除
        // 确保tenantId为Long类型
        if (registerDTO.getTenantId() != null) {
            Object tenantIdObj = registerDTO.getTenantId();
            if (tenantIdObj instanceof Long) {
                user.setTenantId((Long) tenantIdObj);
            } else if (tenantIdObj instanceof String) {
                try {
                    user.setTenantId(Long.parseLong((String) tenantIdObj));
                } catch (NumberFormatException e) {
                    user.setTenantId(0L); // 转换失败使用默认值
                }
            } else if (tenantIdObj instanceof Number) {
                user.setTenantId(((Number) tenantIdObj).longValue());
            } else {
                user.setTenantId(0L); // 其他类型使用默认值
            }
        } else {
            // 如果未提供租户ID，使用默认值
            user.setTenantId(0L);
        }
        // 确保userId为Long类型
        if (user.getUserId() != null && !(user.getUserId() instanceof Long)) {
            user.setUserId(Long.valueOf(user.getUserId().toString()));
        }
        
        // 保存用户
        boolean success = saasUserService.insertUser(user);
        
        // TODO: 可以在这里为新注册用户分配默认角色和权限
        
        return success;
    }

    /**
     * 验证短信验证码
     * 
     * @param phone 手机号
     * @param code 验证码
     * @return 是否验证通过
     */
    @Override
    public boolean verifySmsCode(String phone, String code) {
        return verificationCodeService.verifySmsCode(phone, code);
    }

    /**
     * 验证邮箱验证码
     * 
     * @param email 邮箱地址
     * @param code 验证码
     * @return 是否验证通过
     */
    @Override
    public boolean verifyEmailCode(String email, String code) {
        return verificationCodeService.verifyEmailCode(email, code);
    }

    /**
     * 检查用户名是否已存在
     * 
     * @param username 用户名
     * @return 是否存在
     */
    @Override
    public boolean checkUsernameExists(String username) {
        return saasUserService.checkUserNameUnique(username);
    }

    /**
     * 检查手机号是否已被注册
     * 
     * @param phone 手机号
     * @return 是否存在
     */
    @Override
    public boolean checkPhoneExists(String phone) {
        return saasUserService.checkPhoneUnique(phone);
    }

    /**
     * 检查邮箱是否已被注册
     * 
     * @param email 邮箱地址
     * @return 是否存在
     */
    @Override
    public boolean checkEmailExists(String email) {
        return saasUserService.checkEmailUnique(email);
    }
}