package com.ruoyi.saas.service.impl;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.MessageUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.saas.utils.RedisUtils;
import com.ruoyi.saas.service.SmsVerificationService;
import com.ruoyi.saas.service.domain.VerificationAttempt;

/**
 * 短信验证服务实现
 * 
 * @author ruoyi
 */
@Service
public class SmsVerificationServiceImpl implements SmsVerificationService {
    private static Logger log = LoggerFactory.getLogger(SmsVerificationServiceImpl.class);
    
    // 使用ConcurrentHashMap保证线程安全
    private final ConcurrentHashMap<String, VerificationAttempt> attemptCache = new ConcurrentHashMap<>();
    
    @Autowired
    private RedisUtils redisUtils;
    
    // 验证码有效期：15分钟
    private static final int CODE_EXPIRY_MINUTES = 15;
    // 最大尝试次数
    private static final int MAX_ATTEMPTS = 5;
    // 发送频率限制：60秒
    private static final int RATE_LIMIT_SECONDS = 60;

    /**
     * 发送验证码
     */
    @Override
    public void sendVerificationCode(String phone) {
        // 检查发送频率限制
        checkSendRateLimit(phone);
        
        // 生成安全的验证码
        String code = generateSecureCode();
        
        // 存储验证码
        storeVerificationCode(phone, code);
        
        // 发送短信（实际项目中这里应该集成真实的短信发送服务）
        sendSms(phone, code);
        
        log.info("向手机号 {} 发送验证码成功", phone);
    }

    /**
     * 验证验证码
     */
    @Override
    public boolean verifyCode(String phone, String code) {
        // 检查验证码是否存在
        VerificationAttempt attempt = attemptCache.get(phone);
        if (attempt == null) {
            log.warn("手机号 {} 的验证码不存在或已过期", phone);
            return false;
        }
        
        // 检查尝试次数是否超限
        if (attempt.getAttemptCount() >= MAX_ATTEMPTS) {
            log.warn("手机号 {} 的验证码验证尝试次数超限", phone);
            throw new SecurityException("验证尝试次数超限，请稍后再试");
        }
        
        // 检查验证码是否过期
        if (attempt.isExpired()) {
            log.warn("手机号 {} 的验证码已过期", phone);
            attemptCache.remove(phone);
            return false;
        }
        
        // 验证验证码是否正确
        boolean isValid = attempt.getCode().equals(code);
        
        if (isValid) {
            // 验证成功立即清除
            attemptCache.remove(phone);
            log.info("手机号 {} 的验证码验证成功", phone);
        } else {
            // 验证失败增加尝试次数
            attempt.incrementAttemptCount();
            log.warn("手机号 {} 的验证码验证失败，剩余尝试次数：{}", 
                    phone, MAX_ATTEMPTS - attempt.getAttemptCount());
        }
        
        return isValid;
    }

    /**
     * 发送注册待审核短信
     */
    @Override
    public void sendVerificationCode(String phone, String uuid, String captcha) {
        // 验证图形验证码
        if (!validateCaptcha(uuid, captcha)) {
            log.warn("图形验证码验证失败");
            throw new ServiceException(MessageUtils.message("user.jcaptcha.expire"));
        }
        
        // 检查发送频率限制
        checkSendRateLimit(phone);
        
        // 生成安全的验证码
        String code = generateSecureCode();
        
        // 存储验证码
        storeVerificationCode(phone, code);
        
        // 发送短信（实际项目中这里应该集成真实的短信发送服务）
        sendSms(phone, code);
        
        log.info("向手机号 {} 发送验证码成功", phone);
    }
    
    @Override
    public void sendRegistrationPendingSms(String phone, String companyName) {
        // 实际项目中这里应该集成真实的短信发送服务
        log.info("向手机号 {} 发送注册待审核短信，公司名称：{}", phone, companyName);
    }
    
    /**
     * 检查发送频率限制
     */
    private void checkSendRateLimit(String phone) {
        VerificationAttempt attempt = attemptCache.get(phone);
        if (attempt != null && !attempt.hasRateLimitExpired()) {
            long waitSeconds = RATE_LIMIT_SECONDS - 
                    Duration.between(attempt.getLastSendTime(), LocalDateTime.now()).getSeconds();
            log.warn("手机号 {} 发送频率过高，还需等待 {} 秒", phone, waitSeconds);
            throw new SecurityException("发送频率过高，请稍后再试");
        }
    }
    
    /**
     * 生成安全的验证码
     */
    private String generateSecureCode() {
        // 使用加密安全的随机数生成器
        SecureRandom random = new SecureRandom();
        int code = 100000 + random.nextInt(900000); // 6位数字
        return String.valueOf(code);
    }
    
    /**
     * 存储验证码
     */
    private void storeVerificationCode(String phone, String code) {
        VerificationAttempt attempt = new VerificationAttempt(code, CODE_EXPIRY_MINUTES);
        attemptCache.put(phone, attempt);
    }
    
    /**
     * 发送短信（模拟）
     */
    private void sendSms(String phone, String code) {
        // 实际项目中这里应该调用真实的短信发送API
        // 例如阿里云短信服务、腾讯云短信服务等
        log.info("[模拟] 向手机号 {} 发送验证码: {}", phone, code);
    }
    
    /**
     * 验证图形验证码
     */
    private boolean validateCaptcha(String uuid, String captcha) {
        if (StringUtils.isEmpty(captcha)) {
            throw new ServiceException(MessageUtils.message("user.jcaptcha.empty"));
        }
        if (StringUtils.isEmpty(uuid)) {
            throw new ServiceException(MessageUtils.message("user.jcaptcha.error"));
        }
        
        // 从Redis获取图形验证码
        String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + uuid;
        Object redisCaptchaObj = redisUtils.getCacheObject(verifyKey);
        String redisCaptcha = redisCaptchaObj != null ? String.valueOf(redisCaptchaObj) : null;
        
        if (redisCaptcha == null) {
            return false;
        }
        
        // 删除验证码
        redisUtils.deleteObject(verifyKey);
        
        // 比较验证码
        return redisCaptcha.equalsIgnoreCase(captcha);
    }
}