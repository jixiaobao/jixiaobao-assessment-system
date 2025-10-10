package com.ruoyi.saas.controller;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.domain.SaasTrainingRecord;
import com.ruoyi.saas.service.ISaasTrainingRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 培训记录多租户测试控制器
 * 用于手动验证多租户隔离功能
 */
@RestController
@RequestMapping("/saas/test/training")
public class TrainingRecordTestController {
    
    @Autowired
    private ISaasTrainingRecordService trainingRecordService;
    
    @GetMapping("/verify-isolation")
    public AjaxResult verifyIsolation() {
        // 获取当前租户信息
        String tenantId = TenantContextHolder.getTenantId();
        boolean isSystemTenant = tenantId != null && tenantId.equals("system");
        
        // 获取当前租户的培训记录
        List<SaasTrainingRecord> records = trainingRecordService.selectSaasTrainingRecordList(new SaasTrainingRecord());
        
        Map<String, Object> result = new HashMap<>();
        result.put("currentTenantId", tenantId);
        result.put("isSystemTenant", isSystemTenant);
        result.put("recordCount", records.size());
        result.put("records", records);
        
        return AjaxResult.success("多租户隔离验证", result);
    }
    
    @PostMapping("/create-test-data")
    public AjaxResult createTestData() {
        // 创建测试数据，验证数据是否正确归属到当前租户
        SaasTrainingRecord record = new SaasTrainingRecord();
        record.setName("测试用户" + new Random().nextInt(1000));
        record.setTrainingTime(new Date());
        record.setTrainingContent("多租户测试内容");
        
        int result = trainingRecordService.insertSaasTrainingRecord(record);
        return AjaxResult.success("测试数据创建结果: " + result);
    }
}