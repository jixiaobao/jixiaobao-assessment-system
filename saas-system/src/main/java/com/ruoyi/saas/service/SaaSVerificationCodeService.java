package com.ruoyi.saas.service;


import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.saas.utils.IdUtils;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * SaaS验证码服务
 * 处理图形验证码、短信验证码和邮箱验证码的生成和验证
 * 
 * @author ruoyi
 */
@Service
public class SaaSVerificationCodeService {


    @Autowired
    private RedisCache redisCache;

    /**
     * 验证码有效期（分钟）
     */
    private static final long CAPTCHA_EXPIRATION = 5;

    /**
     * 短信/邮箱验证码有效期（分钟）
     */
    private static final long CODE_EXPIRATION = 10;

    /**
     * 生成图形验证码
     * 
     * @return 验证码信息
     */
    public Map<String, Object> generateCaptcha() {
        // 生成UUID
        String uuid = IdUtils.fastUUID();
        String verifyKey = "captcha_codes:" + uuid;

        // 生成验证码文本（简单实现，生成6位随机字符）
        String capStr = generateRandomCode(6);
        
        // 这里简单返回null，实际应用中应该生成图片
        BufferedImage image = null;

        // 保存到Redis
        redisCache.setCacheObject(verifyKey, capStr, Math.toIntExact(CAPTCHA_EXPIRATION), TimeUnit.MINUTES);

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("uuid", uuid);
        result.put("image", image);
        return result;
    }
    
    /**
     * 生成随机验证码
     */
    private String generateRandomCode(int length) {
        // 生成指定长度的随机数字字母组合
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return sb.toString();
    }

    /**
     * 验证图形验证码
     * 
     * @param uuid    验证码唯一标识
     * @param captcha 验证码
     * @return 是否验证通过
     */
    public boolean validateCaptcha(String uuid, String captcha) {
        if (StringUtils.isEmpty(uuid) || StringUtils.isEmpty(captcha)) {
            return false;
        }
        
        String verifyKey = "captcha_codes:" + uuid;
        String capStr = redisCache.getCacheObject(verifyKey);
        
        if (capStr == null) {
            return false;
        }
        
        // 验证成功后删除
        redisCache.deleteObject(verifyKey);
        
        return capStr.equalsIgnoreCase(captcha);
    }

    /**
     * 发送短信验证码
     * 
     * @param phone 手机号
     * @param uuid  图形验证码唯一标识
     * @param captcha 图形验证码
     */
    public void sendSmsCode(String phone, String uuid, String captcha) {
        // 先验证图形验证码
        if (!validateCaptcha(uuid, captcha)) {
            throw new ServiceException("图形验证码错误或已过期");
        }
        
        // 生成短信验证码
        String code = generateCode();
        
        // 保存到Redis
        String key = "sms_codes:" + phone;
        redisCache.setCacheObject(key, code, Math.toIntExact(CODE_EXPIRATION), TimeUnit.MINUTES);
        
        // TODO: 调用短信发送接口
        System.out.println("发送短信验证码到 " + phone + ": " + code);
    }

    /**
     * 发送邮箱验证码
     * 
     * @param email 邮箱地址
     * @param uuid  图形验证码唯一标识
     * @param captcha 图形验证码
     */
    public void sendEmailCode(String email, String uuid, String captcha) {
        // 先验证图形验证码
        if (!validateCaptcha(uuid, captcha)) {
            throw new ServiceException("图形验证码错误或已过期");
        }
        
        // 生成邮箱验证码
        String code = generateCode();
        
        // 保存到Redis
        String key = "email_codes:" + email;
        redisCache.setCacheObject(key, code, Math.toIntExact(CODE_EXPIRATION), TimeUnit.MINUTES);
        
        // TODO: 调用邮箱发送接口
        System.out.println("发送邮箱验证码到 " + email + ": " + code);
    }

    /**
     * 验证短信验证码
     * 
     * @param phone 手机号
     * @param code  验证码
     * @return 是否验证通过
     */
    public boolean verifySmsCode(String phone, String code) {
        return verifyCode("sms_codes:" + phone, code);
    }

    /**
     * 验证邮箱验证码
     * 
     * @param email 邮箱地址
     * @param code  验证码
     * @return 是否验证通过
     */
    public boolean verifyEmailCode(String email, String code) {
        return verifyCode("email_codes:" + email, code);
    }

    /**
     * 验证验证码
     * 
     * @param key  缓存键
     * @param code 验证码
     * @return 是否验证通过
     */
    private boolean verifyCode(String key, String code) {
        if (StringUtils.isEmpty(code)) {
            return false;
        }
        
        String storedCode = redisCache.getCacheObject(key);
        
        if (storedCode == null) {
            return false;
        }
        
        // 验证成功后删除
        redisCache.deleteObject(key);
        
        return storedCode.equals(code);
    }

    /**
     * 生成6位数字验证码
     * 
     * @return 验证码
     */
    private String generateCode() {
        return String.valueOf((int) ((Math.random() * 9 + 1) * 100000));
    }
}