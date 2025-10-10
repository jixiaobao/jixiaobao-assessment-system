package com.ruoyi.saas.deployment;

/**
 * 检查结果类
 * 封装单个验证检查的执行结果
 * 
 * @author ruoyi
 */
public class CheckResult {
    
    private boolean passed;
    private String message;
    private String checkName;
    private long executionTimeMs;
    
    private CheckResult(boolean passed, String message) {
        this.passed = passed;
        this.message = message;
    }
    
    /**
     * 创建通过的检查结果
     * @param message 结果消息
     * @return 检查结果对象
     */
    public static CheckResult passed(String message) {
        return new CheckResult(true, message);
    }
    
    /**
     * 创建失败的检查结果
     * @param message 结果消息
     * @return 检查结果对象
     */
    public static CheckResult failed(String message) {
        return new CheckResult(false, message);
    }
    
    public boolean isPassed() {
        return passed;
    }
    
    public String getMessage() {
        return message;
    }
    
    public String getCheckName() {
        return checkName;
    }
    
    public void setCheckName(String checkName) {
        this.checkName = checkName;
    }
    
    public long getExecutionTimeMs() {
        return executionTimeMs;
    }
    
    public void setExecutionTimeMs(long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }
    
    @Override
    public String toString() {
        return "CheckResult{" +
                "passed=" + passed +
                ", message='" + message + '\'' +
                ", checkName='" + checkName + '\'' +
                ", executionTimeMs=" + executionTimeMs +
                '}' +
                (passed ? " ✅" : " ❌");
    }
}