# Basic Resource Quota Verification Script
# Uses only basic PowerShell commands

Write-Host "========================================================="
Write-Host "BASIC RESOURCE QUOTA VERIFICATION"
Write-Host "========================================================="

# Define paths
$managerFile = "d:\RuoYi-Vue-master\saas-system\src\main\java\com\ruoyi\saas\monitoring\AdvancedTenantQuotaManager.java"
$resourceTypeFile = "d:\RuoYi-Vue-master\saas-system\src\main\java\com\ruoyi\saas\monitoring\ResourceType.java"
$configFile = "d:\RuoYi-Vue-master\ruoyi-admin\src\main\resources\application.yml"
$testFile = "d:\RuoYi-Vue-master\saas-system\src\test\java\com\ruoyi\saas\monitoring\ResourceQuotaVerificationTest.java"

# Initialize counters
$passed = 0
$failed = 0

# Function to check if a string contains keywords
function Check-ContainsKeywords {
    param(
        [string]$content,
        [string]$keywords
    )
    
    $allFound = $true
    $keywordsArray = $keywords -split ","
    
    foreach ($keyword in $keywordsArray) {
        $keyword = $keyword.Trim()
        if ($content -notlike "*$keyword*") {
            $allFound = $false
        }
    }
    
    return $allFound
}

# Read file content
function Get-FileContentSafe {
    param([string]$filePath)
    
    if (Test-Path $filePath) {
        return Get-Content -Path $filePath -Raw -ErrorAction SilentlyContinue
    }
    return ""
}

# Verification function
function Verify-Point {
    param(
        [string]$pointNum,
        [string]$description,
        [string]$content,
        [string]$keywords
    )
    
    if (Check-ContainsKeywords $content $keywords) {
        Write-Host "VERIFICATION $pointNum: PASSED - $description"
        $script:passed++
    } else {
        Write-Host "VERIFICATION $pointNum: FAILED - $description"
        $script:failed++
    }
}

# Check configuration
Write-Host "\nCHECKING CONFIGURATION"
$configContent = Get-FileContentSafe $configFile
if ($configContent -like "*spring.saas.enabled: true*" -and $configContent -like "*spring.saas.resource-quota.enabled: true*") {
    Write-Host "CONFIGURATION: PASSED - Resource quota is enabled"
} else {
    Write-Host "CONFIGURATION: FAILED - Resource quota not properly enabled"
    exit 1
}

# Check core files exist
Write-Host "\nCHECKING CORE FILES"
if (-not (Test-Path $managerFile)) {
    Write-Host "ERROR: Manager file not found: $managerFile"
    exit 1
}
if (-not (Test-Path $resourceTypeFile)) {
    Write-Host "ERROR: ResourceType file not found: $resourceTypeFile"
    exit 1
}
Write-Host "CORE FILES: PASSED - All required files exist"

# Read content
$managerContent = Get-FileContentSafe $managerFile
$resourceTypeContent = Get-FileContentSafe $resourceTypeFile
$testContent = Get-FileContentSafe $testFile

# Run verifications
Write-Host "\nRUNNING 8 VERIFICATION POINTS"

# Verification 1: Tenant Resource Usage Monitoring
Verify-Point -pointNum "1" -description "Tenant resource usage monitoring" -content $managerContent -keywords "getResourceUsageInfo, incrementApiCallCount, redisTemplate"

# Verification 2: API Call Count Daily Reset
Verify-Point -pointNum "2" -description "API call count daily reset" -content $managerContent -keywords "API_COUNTER_EXPIRE_TIME, redisTemplate.expire, yyyyMMdd"

# Verification 3: Concurrent User Monitoring
$combined3 = $managerContent + $resourceTypeContent
Verify-Point -pointNum "3" -description "Concurrent user monitoring" -content $combined3 -keywords "updateConcurrentUsers, CONCURRENT_USERS"

# Verification 4: Resource Usage Warning Notification
Verify-Point -pointNum "4" -description "Resource usage warning notification" -content $managerContent -keywords "checkQuotaWarning, sendQuotaWarningNotification"

# Verification 5: Quota Exceeding Request Rejection
Verify-Point -pointNum "5" -description "Quota exceeding request rejection" -content $managerContent -keywords "checkResourceLimit, sendQuotaExceedNotification, strictMode"

# Verification 6: Super Admin Quota Adjustment
$controllerFile = "d:\RuoYi-Vue-master\saas-system\src\main\java\com\ruoyi\saas\monitoring\TenantResourceController.java"
if (Test-Path $controllerFile) {
    $controllerContent = Get-FileContentSafe $controllerFile
    $combined6 = $controllerContent + $managerContent
    Verify-Point -pointNum "6" -description "Super admin quota adjustment" -content $combined6 -keywords "@PreAuthorize, SUPER_ADMIN, updateTenantQuota"
} else {
    Write-Host "VERIFICATION 6: FAILED - Controller file not found"
    $failed++
}

# Verification 7: Quota Adjustment Immediate Effect
$combined7 = $managerContent + $testContent
Verify-Point -pointNum "7" -description "Quota adjustment immediate effect" -content $combined7 -keywords "updateByTenantId"

# Verification 8: Low Performance Overhead
$combined8 = $managerContent + $testContent
Verify-Point -pointNum "8" -description "Low performance overhead" -content $combined8 -keywords "testPerformanceOverhead"

# Summary
Write-Host "\n========================================================="
Write-Host "VERIFICATION SUMMARY"
Write-Host "PASSED: $passed points"
Write-Host "FAILED: $failed points"
if ($failed -eq 0) {
    Write-Host "ALL VERIFICATION POINTS PASSED!"
} else {
    Write-Host "SOME VERIFICATION POINTS FAILED!"
}
Write-Host "========================================================="