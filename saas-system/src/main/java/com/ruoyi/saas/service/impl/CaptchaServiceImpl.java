package com.ruoyi.saas.service.impl;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.ruoyi.saas.service.CaptchaService;

/**
 * 验证码服务实现
 * 
 * @author ruoyi
 */
@Service
public class CaptchaServiceImpl implements CaptchaService {
    
    private static final Logger log = LoggerFactory.getLogger(CaptchaServiceImpl.class);
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    // 常量定义
    private static final int CAPTCHA_WIDTH = 120;
    private static final int CAPTCHA_HEIGHT = 40;
    private static final int CAPTCHA_LENGTH = 4;
    private static final int CAPTCHA_EXPIRE_MINUTES = 5;
    private static final String CAPTCHA_KEY_PREFIX = "captcha:";
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
    
    // 使用接口中定义的CaptchaResult类
    
    @Override
    public boolean validateCaptcha(String captchaCode, String captchaKey) {
        log.info("验证图形验证码，key: {}, code: {}", captchaKey, captchaCode);
        
        // 参数验证
        if (captchaCode == null || captchaKey == null) {
            log.warn("验证码参数为空");
            return false;
        }
        
        try {
            // 从Redis获取验证码
            String redisKey = CAPTCHA_KEY_PREFIX + captchaKey;
            String storedCode = redisTemplate.opsForValue().get(redisKey);
            
            if (storedCode == null) {
                log.warn("验证码不存在或已过期，key: {}", captchaKey);
                return false;
            }
            
            // 验证验证码（忽略大小写）
            boolean isValid = storedCode.equalsIgnoreCase(captchaCode.trim());
            
            // 验证成功后立即删除验证码，防止重复使用
            if (isValid) {
                redisTemplate.delete(redisKey);
                log.info("验证码验证成功，已删除，key: {}", captchaKey);
            } else {
                log.warn("验证码错误，key: {}, 输入: {}, 存储: {}", 
                        captchaKey, captchaCode, storedCode);
            }
            
            return isValid;
        } catch (Exception e) {
            log.error("验证码验证异常", e);
            return false;
        }
    }
    
    @Override
    public CaptchaResult generateCaptcha() {
        try {
            // 生成随机验证码文本
            String captchaText = generateRandomText();
            
            // 生成UUID作为验证码key
            String captchaKey = UUID.randomUUID().toString().replace("-", "");
            
            // 生成验证码图片
            BufferedImage image = generateCaptchaImage(captchaText);
            
            // 转换为Base64
            String captchaBase64 = imageToBase64(image);
            
            // 存储到Redis
            storeCaptcha(captchaKey, captchaText);
            
            log.info("生成图形验证码成功，key: {}", captchaKey);
            return new CaptchaResult(captchaKey, captchaBase64);
        } catch (Exception e) {
            log.error("生成验证码异常", e);
            throw new RuntimeException("验证码生成失败", e);
        }
    }
    
    /**
     * 生成随机验证码文本
     */
    private String generateRandomText() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder(CAPTCHA_LENGTH);
        for (int i = 0; i < CAPTCHA_LENGTH; i++) {
            sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
    
    /**
     * 生成验证码图片
     */
    private BufferedImage generateCaptchaImage(String captchaText) {
        BufferedImage image = new BufferedImage(CAPTCHA_WIDTH, CAPTCHA_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = (Graphics2D) image.getGraphics();
        
        // 设置背景色
        g2d.setColor(new Color(240, 240, 240));
        g2d.fillRect(0, 0, CAPTCHA_WIDTH, CAPTCHA_HEIGHT);
        
        // 绘制干扰线
        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            g2d.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            int x1 = random.nextInt(CAPTCHA_WIDTH);
            int y1 = random.nextInt(CAPTCHA_HEIGHT);
            int x2 = random.nextInt(CAPTCHA_WIDTH);
            int y2 = random.nextInt(CAPTCHA_HEIGHT);
            g2d.drawLine(x1, y1, x2, y2);
        }
        
        // 绘制噪点
        for (int i = 0; i < 50; i++) {
            g2d.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            int x = random.nextInt(CAPTCHA_WIDTH);
            int y = random.nextInt(CAPTCHA_HEIGHT);
            g2d.fillOval(x, y, 1, 1);
        }
        
        // 绘制验证码文本
        g2d.setColor(new Color(50, 50, 50));
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        for (int i = 0; i < captchaText.length(); i++) {
            // 随机旋转角度
            double angle = (random.nextDouble() - 0.5) * 0.4;
            // 应用旋转变换
            g2d.translate(i * 25 + 15, CAPTCHA_HEIGHT / 2);
            g2d.rotate(angle);
            // 绘制文本（注意坐标系已变化）
            g2d.drawString(String.valueOf(captchaText.charAt(i)), -10, 5);
            // 重置变换（先旋转回原点，再平移回初始位置）
            g2d.rotate(-angle);
            g2d.translate(-(i * 25 + 15), -CAPTCHA_HEIGHT / 2);
        }
        
        g2d.dispose();
        return image;
    }
    
    /**
     * 将图片转换为Base64
     */
    private String imageToBase64(BufferedImage image) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            byte[] imageData = baos.toByteArray();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageData);
        } catch (Exception e) {
            throw new RuntimeException("图片转换失败", e);
        }
    }
    
    /**
     * 存储验证码到Redis
     */
    private void storeCaptcha(String captchaKey, String captchaText) {
        String redisKey = CAPTCHA_KEY_PREFIX + captchaKey;
        redisTemplate.opsForValue().set(redisKey, captchaText, CAPTCHA_EXPIRE_MINUTES, TimeUnit.MINUTES);
        log.debug("验证码存储到Redis，key: {}, text: {}, 过期时间: {}分钟", 
                captchaKey, captchaText, CAPTCHA_EXPIRE_MINUTES);
    }
}