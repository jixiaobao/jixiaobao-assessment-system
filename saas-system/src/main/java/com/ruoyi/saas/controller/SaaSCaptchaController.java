package com.ruoyi.saas.controller;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.saas.service.SaaSVerificationCodeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
// MediaType导入已删除，不再使用
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
// HttpHeaders导入已删除，不再使用
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;

/**
 * SaaS验证码控制器
 * 处理图形验证码的生成和返回
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/saas/captcha")
@Api(tags = "SaaS验证码接口")
public class SaaSCaptchaController {

    @Autowired
    private SaaSVerificationCodeService verificationCodeService;

    /**
     * 生成图形验证码
     * 
     * @param response HTTP响应
     */
    @Anonymous
    @GetMapping("/image")
    @ApiOperation("生成图形验证码")
    public void getCaptchaImage(HttpServletResponse response) throws IOException {
        // 生成验证码
        Map<String, Object> captchaResult = verificationCodeService.generateCaptcha();
        String uuid = (String) captchaResult.get("uuid");
        BufferedImage image = (BufferedImage) captchaResult.get("image");

        // 设置响应头
        response.setHeader("Content-Type", "image/jpeg");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);
        
        // 将uuid放在响应头中返回
        response.setHeader("Captcha-Uuid", uuid);

        // 输出图片
        ImageIO.write(image, "jpg", response.getOutputStream());
    }

    /**
     * 获取图形验证码（返回JSON格式，包含uuid和base64编码的图片）
     * 
     * @return 验证码信息
     */
    @Anonymous
    @GetMapping("/json")
    @ApiOperation("获取图形验证码（JSON格式）")
    public AjaxResult getCaptchaJson() {
        // 生成验证码
        Map<String, Object> captchaResult = verificationCodeService.generateCaptcha();
        String uuid = (String) captchaResult.get("uuid");
        
        // 将BufferedImage转换为Base64编码的字符串
        BufferedImage image = (BufferedImage) captchaResult.get("image");
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "jpg", outputStream);
            byte[] imageBytes = outputStream.toByteArray();
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            return AjaxResult.success()
                    .put("uuid", uuid)
                    .put("img", "data:image/jpeg;base64," + base64Image);
        } catch (IOException e) {
            return AjaxResult.error("验证码生成失败");
        } finally {
            try {
                outputStream.close();
            } catch (IOException e) {
                // 忽略关闭异常
            }
        }
    }
}