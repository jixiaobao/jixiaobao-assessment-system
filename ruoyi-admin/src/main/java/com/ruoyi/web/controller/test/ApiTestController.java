package com.ruoyi.web.controller.test;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * API测试控制器
 */
@RestController
@RequestMapping("/api-test")
public class ApiTestController
{
    /**
     * 测试接口
     */
    @GetMapping("/hello")
    public AjaxResult hello()
    {
        return AjaxResult.success("Hello, this is a test API!");
    }
}