package com.ruoyi.saas.service.impl;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.MessageUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.saas.utils.RedisUtils;
import com.ruoyi.saas.service.EmailVerificationService;
import com.ruoyi.saas.service.domain.VerificationAttempt;

/**
 * 邮箱验证服务实现
 * 实现高安全性的邮箱验证码发送和验证功能
 * 
 * @author ruoyi
 */
@Service
public class EmailVerificationServiceImpl implements EmailVerificationService {
    
    private static Logger log = LoggerFactory.getLogger(EmailVerificationServiceImpl.class);
    
    // 验证码缓存，使用ConcurrentHashMap确保线程安全
    private final Map<String, VerificationAttempt> attemptCache = new ConcurrentHashMap<>();
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private RedisUtils redisUtils;
    
    // 常量定义
    private static final int CODE_EXPIRATION_MINUTES = 15; // 验证码有效期15分钟
    private static final int MIN_SEND_INTERVAL_MINUTES = 1; // 最小发送间隔1分钟
    private static final int MAX_ATTEMPTS = 5; // 最大尝试次数5次
    
    @Override
    public void sendVerificationCode(String email) {
        log.info("开始发送验证码到邮箱: {}", email);
        
        // 1. 检查发送频率限制
        checkSendRateLimit(email);
        
        // 2. 生成高安全性验证码
        String code = generateSecureCode();
        
        // 3. 存储验证码（带过期时间和尝试次数限制）
        storeVerificationCode(email, code);
        
        // 4. 发送邮件（模拟实现）
        sendEmail(email, "您的验证码", "您的验证码是: " + code + "，有效期为" + CODE_EXPIRATION_MINUTES + "分钟");
        
        // 5. 记录发送日志
        log.info("验证码发送成功到邮箱: {}", email);
    }
    
    @Override
    public boolean verifyCode(String email, String code) {
        log.info("开始验证邮箱: {} 的验证码", email);
        
        VerificationAttempt attempt = attemptCache.get(email);
        if (attempt == null) {
            log.warn("未找到邮箱: {} 的验证码记录", email);
            return false;
        }
        
        // 检查尝试次数
        if (attempt.getAttemptCount() >= MAX_ATTEMPTS) {
            log.warn("邮箱: {} 验证尝试次数超限", email);
            throw new SecurityException("验证尝试次数超限，请重新获取验证码");
        }
        
        // 增加尝试次数
        attempt.incrementAttemptCount();
        
        // 验证验证码是否正确且未过期
        boolean isValid = code.equals(attempt.getCode()) && !attempt.isExpired();
        
        if (isValid) {
            log.info("邮箱: {} 验证码验证成功，清除记录", email);
            attemptCache.remove(email); // 验证成功立即清除
        } else {
            if (attempt.isExpired()) {
                log.warn("邮箱: {} 验证码已过期", email);
            } else {
                log.warn("邮箱: {} 验证码错误，剩余尝试次数: {}", email, MAX_ATTEMPTS - attempt.getAttemptCount());
            }
        }
        
        return isValid;
    }
    
    @Override
    public void sendVerificationCode(String email, String uuid, String captcha) {
        log.info("开始发送验证码到邮箱: {}，带图形验证码校验", email);
        
        // 验证图形验证码
        if (!validateCaptcha(uuid, captcha)) {
            log.warn("图形验证码验证失败");
            throw new ServiceException(MessageUtils.message("user.jcaptcha.expire"));
        }
        
        // 检查发送频率限制
        checkSendRateLimit(email);
        
        // 生成高安全性验证码
        String code = generateSecureCode();
        
        // 存储验证码（带过期时间和尝试次数限制）
        storeVerificationCode(email, code);
        
        // 发送邮件
        sendEmail(email, "您的验证码", "您的验证码是: " + code + "，有效期为" + CODE_EXPIRATION_MINUTES + "分钟");
        
        // 记录发送日志
        log.info("验证码发送成功到邮箱: {}", email);
    }
    
    @Override
    public void sendRegistrationPendingEmail(String email, String companyName) {
        // 模拟发送注册待审核邮件
        log.info("发送注册待审核邮件到: {}, 公司名称: {}", email, companyName);
        sendEmail(email, "注册申请待审核", "尊敬的用户，您的公司\"" + companyName + "\"的注册申请已提交，请等待管理员审核。");
    }
    
    /**
     * 检查发送频率限制
     * @param email 邮箱地址
     */
    private void checkSendRateLimit(String email) {
        VerificationAttempt attempt = attemptCache.get(email);
        if (attempt != null && !attempt.canResend(MIN_SEND_INTERVAL_MINUTES)) {
            long waitTime = MIN_SEND_INTERVAL_MINUTES * 60 - 
                (System.currentTimeMillis() - attempt.getLastSendTime().toEpochSecond(java.time.ZoneOffset.UTC) * 1000) / 1000;
            log.warn("邮箱: {} 发送频率过高，请等待 {} 秒后重试", email, waitTime);
            throw new SecurityException("发送频率过高，请等待" + waitTime + "秒后重试");
        }
    }
    
    /**
     * 生成高安全性验证码
     * @return 6位数字验证码
     */
    private String generateSecureCode() {
        // 使用加密安全的随机数生成器
        SecureRandom random = new SecureRandom();
        int code = 100000 + random.nextInt(900000); // 6位数字
        return String.valueOf(code);
    }
    
    /**
     * 存储验证码信息
     * @param email 邮箱地址
     * @param code 验证码
     */
    private void storeVerificationCode(String email, String code) {
        VerificationAttempt attempt = attemptCache.get(email);
        if (attempt != null) {
            // 更新现有记录
            attemptCache.put(email, new VerificationAttempt(code, CODE_EXPIRATION_MINUTES));
        } else {
            // 创建新记录
            attemptCache.put(email, new VerificationAttempt(code, CODE_EXPIRATION_MINUTES));
        }
    }
    
    /**
     * 发送邮件（实际实现）
     * 使用Spring的JavaMailSender发送邮件
     * @param email 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     */
    private void sendEmail(String email, String subject, String content) {
        try {
            log.info("开始发送邮件到: {}, 主题: {}", email, subject);
            
            // 创建MimeMessage
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            // 设置邮件属性
            helper.setTo(email);
            helper.setSubject(subject);
            helper.setText(content, false); // false表示纯文本内容
            
            // 设置发送者（在实际项目中，应该从配置中读取）
            helper.setFrom("saas-support@example.com", "SaaS平台支持");
            
            // 发送邮件
            mailSender.send(message);
            
            log.info("邮件发送成功到: {}", email);
        } catch (Exception e) {
            log.error("发送邮件失败: 收件人={}, 主题={}", email, subject, e);
            throw new RuntimeException("邮件发送失败: " + e.getMessage(), e);
        }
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