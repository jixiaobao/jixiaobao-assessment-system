package com.ruoyi.saas.service.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.saas.constant.SaaSConstants;
import com.ruoyi.saas.service.ISaasEmailService;

/**
 * SaaS邮件服务实现类
 */
@Service
public class SaasEmailServiceImpl implements ISaasEmailService
{
    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Autowired
    private RedisCache redisCache;

    @Value("${spring.mail.username:saas@example.com}")
    private String from;

    @Value("${saas.email.code.length:6}")
    private int codeLength;

    @Value("${saas.email.code.expire:300}")
    private int expireTime;

    @Value("${saas.email.code.rate-limit:60}")
    private int rateLimit;

    @Value("${saas.email.code.max-attempts:5}")
    private int maxAttempts;

    /**
     * 发送验证码邮件
     */
    @Override
    public Map<String, Object> sendVerificationEmail(String email)
    {
        Map<String, Object> result = new HashMap<>();
        
        if (StringUtils.isEmpty(email)) {
            result.put("success", false);
            result.put("message", "邮箱地址不能为空");
            return result;
        }

        try {
            // 检查发送频率限制
            String rateLimitKey = SaaSConstants.EMAIL_RATE_LIMIT_KEY + email;
            if (redisCache.hasKey(rateLimitKey)) {
                result.put("success", false);
                result.put("message", "发送频率过高，请稍后再试");
                return result;
            }

            // 生成验证码
            String code = generateCode(codeLength);
            
            // 构建邮件消息
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(email);
            message.setSubject("SaaS平台验证码");
            message.setText("您的验证码是：" + code + "，有效期为" + (expireTime / 60) + "分钟，请及时使用。");
            
            // 发送邮件
            mailSender.send(message);
            
            // 保存验证码到Redis，设置过期时间
            String codeKey = SaaSConstants.EMAIL_CODE_KEY + email;
            redisCache.setCacheObject(codeKey, code, expireTime, TimeUnit.SECONDS);
            
            // 设置发送频率限制
            redisCache.setCacheObject(rateLimitKey, "1", rateLimit, TimeUnit.SECONDS);
            
            // 初始化验证尝试次数
            String attemptsKey = SaaSConstants.EMAIL_ATTEMPTS_KEY + email;
            redisCache.setCacheObject(attemptsKey, 0, expireTime, TimeUnit.SECONDS);
            
            result.put("success", true);
            result.put("message", "验证码发送成功");
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "邮件发送失败，请稍后重试");
            return result;
        }
    }

    /**
     * 验证验证码
     */
    @Override
    public Map<String, Object> verifyCode(String email, String code)
    {
        Map<String, Object> result = new HashMap<>();
        
        if (StringUtils.isEmpty(email) || StringUtils.isEmpty(code)) {
            result.put("success", false);
            result.put("message", "邮箱或验证码不能为空");
            return result;
        }

        try {
            // 检查验证尝试次数
            String attemptsKey = SaaSConstants.EMAIL_ATTEMPTS_KEY + email;
            Integer attempts = redisCache.getCacheObject(attemptsKey);
            if (attempts != null && attempts >= maxAttempts) {
                result.put("success", false);
                result.put("message", "验证失败次数过多，请重新获取验证码");
                return result;
            }

            // 从Redis获取验证码
            String codeKey = SaaSConstants.EMAIL_CODE_KEY + email;
            String storedCode = redisCache.getCacheObject(codeKey);
            
            if (storedCode == null) {
                result.put("success", false);
                result.put("message", "验证码已过期或不存在");
                return result;
            }
            
            if (!code.equals(storedCode)) {
                // 增加验证失败次数
                if (attempts == null) {
                    attempts = 0;
                }
                redisCache.setCacheObject(attemptsKey, attempts + 1, expireTime, TimeUnit.SECONDS);
                result.put("success", false);
                result.put("message", "验证码错误");
                return result;
            }
            
            // 验证成功，删除验证码
            redisCache.deleteObject(codeKey);
            redisCache.deleteObject(attemptsKey);
            
            result.put("success", true);
            result.put("message", "验证成功");
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "验证失败，请稍后重试");
            return result;
        }
    }

    /**
     * 生成随机验证码
     */
    private String generateCode(int length)
    {
        Random random = new Random();
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < length; i++) {
            builder.append(random.nextInt(10));
        }
        return builder.toString();
    }
}