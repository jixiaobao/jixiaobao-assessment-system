package com.ruoyi.saas.service.impl;

import com.ruoyi.saas.constant.SaaSConstants;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.saas.config.MailProperties;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.saas.domain.EmailRequest;
import com.ruoyi.saas.service.IEmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * 邮箱服务实现类
 * 基于Node.js版本的EmailService重写为Java版本
 * 
 * @author ruoyi
 */
@Service
public class EmailServiceImpl implements IEmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Autowired
    private RedisCache redisCache;
    
    @Autowired
    private MailProperties mailProperties;
    
    @Value("${saas.email.code.expiration:5}")
    private int codeExpiration; // 验证码有效期（分钟）
    
    @Value("${saas.email.code.length:6}")
    private int codeLength; // 验证码长度
    
    @Value("${saas.email.max.retries:3}")
    private int maxRetries; // 最大尝试次数
    
    @Value("${saas.email.from.name:Trae CN}")
    private String fromName; // 发件人名称
    
    /**
     * 发送邮箱验证码
     * 
     * @param emailRequest 邮箱请求
     * @return 发送结果
     */
    @Override
    public AjaxResult sendVerificationCode(EmailRequest emailRequest) {
        try {
            String email = emailRequest.getEmail();
            
            // 验证邮箱格式
            if (!validateEmail(email)) {
                throw new ServiceException("无效的邮箱地址");
            }
            
            // 生成验证码
            String code = generateVerificationCode();
            
            // 存储验证码到Redis，以便后续验证
            storeVerificationCode(email, code);
            
            // 发送验证码邮件
            try {
                sendEmail(email, code);
            } catch (UnsupportedEncodingException e) {
                logger.error("设置发件人名称编码失败", e);
                throw new ServiceException("发送邮件失败：编码错误");
            }
            
            logger.info("验证码邮件发送成功，邮箱: {}, 验证码: {}", email, code);
            
            return AjaxResult.success("验证码已发送，请查收邮件")
                .put("countdown", 0) // 为了方便测试，暂不限制发送频率
                .put("expireMinutes", codeExpiration);
        } catch (Exception e) {
            logger.error("发送验证码邮件失败", e);
            return AjaxResult.error("发送验证码失败: " + e.getMessage());
        }
    }
    
    /**
     * 发送指定验证码的邮件
     * 用于与SaaSVerificationCodeService集成
     * 
     * @param email 邮箱地址
     * @param code 验证码
     * @throws Exception 发送异常
     */
    public void sendVerificationEmail(String email, String code) throws Exception {
        // 验证邮箱格式
        if (!validateEmail(email)) {
            throw new ServiceException("无效的邮箱地址");
        }
        
        // 发送验证码邮件
        try {
            sendEmail(email, code);
        } catch (UnsupportedEncodingException e) {
            logger.error("设置发件人名称编码失败", e);
            throw new ServiceException("发送邮件失败：编码错误");
        }
        
        logger.info("指定验证码邮件发送成功，邮箱: {}, 验证码: {}", email, code);
    }
    
    /**
     * 验证邮箱验证码
     * 
     * @param email 邮箱地址
     * @param code 验证码
     * @return 验证结果
     */
    @Override
    public AjaxResult verifyCode(String email, String code) {
        try {
            // 验证邮箱格式
            if (!validateEmail(email)) {
                throw new ServiceException("无效的邮箱地址");
            }
            
            // 从Redis获取验证码信息
            String cacheKey = SaaSConstants.EMAIL_CODE_KEY + email;
            String storedCode = redisCache.getCacheObject(cacheKey);
            
            if (StringUtils.isNull(storedCode)) {
                throw new ServiceException("未找到验证码记录，请重新获取");
            }
            
            // 检查验证码是否过期（Redis已设置过期时间，这里可以再检查一次）
            if (!StringUtils.equalsIgnoreCase(storedCode, code)) {
                // 增加失败计数
                String errorCountKey = SaaSConstants.EMAIL_ATTEMPTS_KEY + email;
                Integer errorCount = redisCache.getCacheObject(errorCountKey);
                if (errorCount == null) {
                    errorCount = 0;
                }
                errorCount++;
                redisCache.setCacheObject(errorCountKey, errorCount, codeExpiration, TimeUnit.MINUTES);
                
                if (errorCount >= maxRetries) {
                    // 达到最大尝试次数，清除验证码
                    redisCache.deleteObject(cacheKey);
                    redisCache.deleteObject(errorCountKey);
                    throw new ServiceException("验证码尝试次数过多，请重新获取");
                }
                
                int remainingAttempts = maxRetries - errorCount;
                throw new ServiceException("验证码错误，剩余尝试次数：" + remainingAttempts);
            }
            
            // 验证成功，清理记录
            redisCache.deleteObject(cacheKey);
            redisCache.deleteObject(SaaSConstants.EMAIL_ATTEMPTS_KEY + email);
            
            logger.info("邮箱验证码验证成功，邮箱: {}", email);
            return AjaxResult.success("验证成功");
        } catch (ServiceException e) {
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("验证邮箱验证码失败", e);
            return AjaxResult.error("验证失败: " + e.getMessage());
        }
    }
    
    /**
     * 生成验证码
     * 
     * @return 验证码
     */
    private String generateVerificationCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < codeLength; i++) {
            code.append((int) (Math.random() * 10));
        }
        return code.toString();
    }
    
    /**
     * 存储验证码到Redis（保留方法以备后续扩展使用）
     * 
     * @param email 邮箱
     * @param code 验证码
     */
    private void storeVerificationCode(String email, String code) {
        String key = SaaSConstants.EMAIL_CODE_KEY + email;
        redisCache.setCacheObject(key, code, codeExpiration, TimeUnit.MINUTES);
        logger.info("验证码已存储到Redis，邮箱: {}, 有效期: {}分钟", email, codeExpiration);
    }
    
    /**
     * 发送邮件
     * 
     * @param email 目标邮箱
     * @param code 验证码
     * @throws MessagingException 邮件发送异常
     */
    private void sendEmail(String email, String code) throws MessagingException, UnsupportedEncodingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        // 设置发件人
        String fromAddress = mailProperties.getFrom();
        helper.setFrom(fromAddress, fromName);
        
        // 设置收件人
        helper.setTo(email);
        
        // 设置邮件主题
        helper.setSubject("[Trae CN] 您的账户安全验证码");
        
        // 设置邮件内容
        String textContent = generatePlainTextContent(code);
        String htmlContent = generateHtmlContent(code);
        
        helper.setText(textContent);
        helper.setText(htmlContent, true); // true表示HTML内容
        
        // 发送邮件
        mailSender.send(message);
    }
    
    /**
     * 生成纯文本邮件内容
     * 
     * @param code 验证码
     * @return 纯文本内容
     */
    private String generatePlainTextContent(String code) {
        return "尊敬的用户：\n\n" +
               "您的验证码是：" + code + "\n\n" +
               "此验证码有效期为" + codeExpiration + "分钟，仅用于本次身份验证。\n\n" +
               "为了您的账户安全，请不要向他人透露此验证码。\n\n" +
               "如果您没有进行此操作，请忽略此邮件。\n\n" +
               "此致，\n" +
               "Trae CN 团队";
    }
    
    /**
     * 生成HTML邮件内容
     * 
     * @param code 验证码
     * @return HTML内容
     */
    private String generateHtmlContent(String code) {
        return "<!DOCTYPE html>\n" +
               "<html lang=\"zh-CN\">\n" +
               "<head>\n" +
               "    <meta charset=\"UTF-8\">\n" +
               "    <style>\n" +
               "        body { font-family: 'Helvetica Neue', Arial, sans-serif; line-height: 1.6; color: #333; }\n" +
               "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }\n" +
               "        .header { text-align: center; padding: 20px 0; }\n" +
               "        .logo { font-size: 24px; font-weight: bold; color: #2c3e50; }\n" +
               "        .content { background: #f8f9fa; padding: 30px; border-radius: 8px; margin: 20px 0; }\n" +
               "        .code { font-size: 36px; font-weight: bold; color: #3498db; letter-spacing: 3px; margin: 20px 0; text-align: center; }\n" +
               "        .footer { text-align: center; font-size: 14px; color: #7f8c8d; margin-top: 30px; }\n" +
               "        .note { background: #e74c3c; color: white; padding: 10px; border-radius: 5px; margin: 20px 0; }\n" +
               "    </style>\n" +
               "</head>\n" +
               "<body>\n" +
               "    <div class=\"container\">\n" +
               "        <div class=\"header\">\n" +
               "            <div class=\"logo\">Trae CN</div>\n" +
               "        </div>\n" +
               "        <div class=\"content\">\n" +
               "            <h2>尊敬的用户：</h2>\n" +
               "            <p>您正在进行身份验证操作，您的验证码如下：</p>\n" +
               "            <div class=\"code\">" + code + "</div>\n" +
               "            <div class=\"note\">\n" +
               "                此验证码有效期为 <strong>" + codeExpiration + "分钟</strong>\n" +
               "            </div>\n" +
               "            <p><strong>安全提示：</strong></p>\n" +
               "            <ul>\n" +
               "                <li>请勿向他人透露此验证码</li>\n" +
               "                <li>此验证码仅用于本次操作</li>\n" +
               "                <li>如果您没有进行此操作，请忽略此邮件</li>\n" +
               "            </ul>\n" +
               "        </div>\n" +
               "        <div class=\"footer\">\n" +
               "            <p>© " + java.time.LocalDate.now().getYear() + " Trae CN. 保留所有权利。</p>\n" +
               "            <p>这是一封自动生成的邮件，请勿回复。</p>\n" +
               "        </div>\n" +
               "    </div>\n" +
               "</body>\n" +
               "</html>";
    }
    
    /**
     * 验证邮箱格式
     * 
     * @param email 邮箱地址
     * @return 是否有效
     */
    private boolean validateEmail(String email) {
        if (StringUtils.isEmpty(email)) {
            return false;
        }
        String emailRegex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        return Pattern.matches(emailRegex, email);
    }
    
    /**
     * 获取验证码Redis键
     * 
     * @param email 邮箱
     * @return Redis键
     */
    // 这些方法已内联，不再需要
    // private String getVerificationCodeKey(String email) {
    //     return CacheConstants.CAPTCHA_CODE_KEY + "email:" + email;
    // }
    
    // /**
    //  * 获取验证码错误计数Redis键
    //  * 
    //  * @param email 邮箱
    //  * @return Redis键
    //  */
    // private String getVerificationErrorCountKey(String email) {
    //     return CacheConstants.CAPTCHA_CODE_KEY + "email:error:" + email;
    // }
}