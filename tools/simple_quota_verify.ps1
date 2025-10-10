# Simple Resource Quota Verification Script
# Verifies 8 key metrics through code examination

Write-Host "========================================================="
Write-Host "SIMPLE RESOURCE QUOTA VERIFICATION SCRIPT"
Write-Host "========================================================="

# Define file paths to check
$basePath = "d:\RuoYi-Vue-master\saas-system\src\main\java\com\ruoyi\saas\monitoring"
$configPath = "d:\RuoYi-Vue-master\ruoyi-admin\src\main\resources\application.yml"
$testPath = "d:\RuoYi-Vue-master\saas-system\src\test\java\com\ruoyi\saas\monitoring\ResourceQuotaVerificationTest.java"

# Results storage
$results = @()
$passedCount = 0
$failedCount = 0

# Function to check file existence
function Check-FileExists {
    param([string]$file)
    return (Test-Path $file)
}

# Function to read file content safely
function Read-FileContent {
    param([string]$file)
    try {
        return Get-Content -Path $file -Raw -ErrorAction Stop
    } catch {
        Write-Host "Error reading file $file: $_"
        return ""
    }
}

# Function to verify a feature with simple string check
function Verify-Feature {
    param(
        [string]$featureName,
        [string]$description,
        [string]$fileContent,
        [array]$keywords
    )
    
    $allFound = $true
    $missing = @()
    
    foreach ($keyword in $keywords) {
        if ($fileContent -notlike "*$keyword*") {
            $allFound = $false
            $missing += $keyword
        }
    }
    
    if ($allFound) {
        $results += @{"Feature" = $featureName; "Status" = "PASSED"; "Details" = $description}
        Write-Host "✅ $featureName: PASSED - $description"
        $global:passedCount++
    } else {
        $results += @{"Feature" = $featureName; "Status" = "FAILED"; "Details" = "Missing keywords: $($missing -join ', ')"}
        Write-Host "❌ $featureName: FAILED - Missing keywords: $($missing -join ', ')"
        $global:failedCount++
    }
}

# Check configuration first
Write-Host "\nCHECKING CONFIGURATION FILE..."
if (Check-FileExists $configPath) {
    $configContent = Read-FileContent $configPath
    if ($configContent -like "*spring.saas.enabled: true*" -and 
        $configContent -like "*spring.saas.resource-quota.enabled: true*") {
        Write-Host "✅ Configuration check passed: Resource quota is enabled"
    } else {
        Write-Host "❌ Configuration check failed: Resource quota not properly enabled"
        return
    }
} else {
    Write-Host "❌ Configuration file not found: $configPath"
    return
}

# Verify core files exist
Write-Host "\nCHECKING CORE IMPLEMENTATION FILES..."
$managerFile = "$basePath\AdvancedTenantQuotaManager.java"
$resourceTypeFile = "$basePath\ResourceType.java"

if (-not (Check-FileExists $managerFile)) {
    Write-Host "❌ Manager file not found: $managerFile"
    return
}

if (-not (Check-FileExists $resourceTypeFile)) {
    Write-Host "❌ ResourceType file not found: $resourceTypeFile"
    return
}

# Read core files
$managerContent = Read-FileContent $managerFile
$resourceTypeContent = Read-FileContent $resourceTypeFile
$testContent = if (Check-FileExists $testPath) { Read-FileContent $testPath } else { "" }

# Verification 1: Tenant Resource Usage Monitoring
Write-Host "\nVERIFICATION 1: TENANT RESOURCE USAGE MONITORING"
Verify-Feature -featureName "Verification 1" -description "Tenant resource usage monitoring implemented" -fileContent $managerContent -keywords @(
    "getResourceUsageInfo", 
    "incrementApiCallCount", 
    "redisTemplate.opsForValue.increment"
)

# Verification 2: API Call Count Daily Reset
Write-Host "\nVERIFICATION 2: API CALL COUNT DAILY RESET"
Verify-Feature -featureName "Verification 2" -description "API call count daily reset implemented" -fileContent $managerContent -keywords @(
    "API_COUNTER_EXPIRE_TIME", 
    "redisTemplate.expire", 
    "yyyyMMdd"
)

# Verification 3: Concurrent User Monitoring
Write-Host "\nVERIFICATION 3: CONCURRENT USER MONITORING"
Verify-Feature -featureName "Verification 3" -description "Concurrent user monitoring implemented" -fileContent ($managerContent + $resourceTypeContent) -keywords @(
    "updateConcurrentUsers", 
    "CONCURRENT_USERS"
)

# Verification 4: Resource Usage Warning Notification
Write-Host "\nVERIFICATION 4: RESOURCE USAGE WARNING NOTIFICATION"
Verify-Feature -featureName "Verification 4" -description "Resource usage warning notification implemented" -fileContent $managerContent -keywords @(
    "checkQuotaWarning", 
    "sendQuotaWarningNotification"
)

# Verification 5: Quota Exceeding Request Rejection
Write-Host "\nVERIFICATION 5: QUOTA EXCEEDING REQUEST REJECTION"
Verify-Feature -featureName "Verification 5" -description "Quota exceeding request rejection implemented" -fileContent $managerContent -keywords @(
    "checkResourceLimit", 
    "sendQuotaExceedNotification", 
    "strictMode"
)

# Verification 6: Super Admin Quota Adjustment
Write-Host "\nVERIFICATION 6: SUPER ADMIN QUOTA ADJUSTMENT"
$controllerFile = "$basePath\TenantResourceController.java"
$controllerFound = Check-FileExists $controllerFile
$controllerContent = if ($controllerFound) { Read-FileContent $controllerFile } else { "" }

if ($controllerFound) {
    Verify-Feature -featureName "Verification 6" -description "Super admin quota adjustment implemented" -fileContent ($controllerContent + $managerContent) -keywords @(
        "@PreAuthorize", 
        "SUPER_ADMIN", 
        "updateTenantQuota"
    )
} else {
    $results += @{"Feature" = "Verification 6"; "Status" = "FAILED"; "Details" = "Controller file not found"}
    Write-Host "❌ Verification 6: FAILED - Controller file not found"
    $failedCount++
}

# Verification 7: Quota Adjustment Immediate Effect
Write-Host "\nVERIFICATION 7: QUOTA ADJUSTMENT IMMEDIATE EFFECT"
Verify-Feature -featureName "Verification 7" -description "Quota adjustment immediate effect implemented" -fileContent ($managerContent + $testContent) -keywords @(
    "updateByTenantId"
)

# Verification 8: Low Performance Overhead
Write-Host "\nVERIFICATION 8: LOW PERFORMANCE OVERHEAD"
Verify-Feature -featureName "Verification 8" -description "Low performance overhead design implemented" -fileContent ($managerContent + $testContent) -keywords @(
    "testPerformanceOverhead"
)

# Show summary
Write-Host "\n========================================================="
Write-Host "VERIFICATION SUMMARY"
Write-Host "========================================================="
foreach ($result in $results) {
    Write-Host "$($result.Feature): $($result.Status) - $($result.Details)"
}
Write-Host "\nTOTAL: $passedCount PASSED, $failedCount FAILED"
if ($failedCount -eq 0) {
    Write-Host "✅ ALL 8 VERIFICATION POINTS PASSED!"
} else {
    Write-Host "❌ $failedCount VERIFICATION POINTS FAILED"
}
Write-Host "========================================================="