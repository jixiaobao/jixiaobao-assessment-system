package com.ruoyi.saas.service;

/**
 * 验证码服务接口
 * 提供图形验证码生成和验证功能
 * 
 * @author ruoyi
 */
public interface CaptchaService {
    
    /**
     * 验证图形验证码
     * @param captchaCode 用户输入的验证码
     * @param captchaKey 验证码对应的key
     * @return 是否验证成功
     */
    boolean validateCaptcha(String captchaCode, String captchaKey);
    
    /**
     * 生成图形验证码
     * @return 验证码信息，包含key和图片数据
     */
    CaptchaResult generateCaptcha();
    
    /**
     * 验证码结果类
     */
    class CaptchaResult {
        private String captchaKey;
        private String captchaBase64;
        
        public CaptchaResult(String captchaKey, String captchaBase64) {
            this.captchaKey = captchaKey;
            this.captchaBase64 = captchaBase64;
        }
        
        public String getCaptchaKey() {
            return captchaKey;
        }
        
        public String getCaptchaBase64() {
            return captchaBase64;
        }
    }
}