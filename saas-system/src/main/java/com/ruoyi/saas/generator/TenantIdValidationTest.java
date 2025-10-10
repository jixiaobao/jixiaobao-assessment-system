package com.ruoyi.saas.generator;

// Using generator classes from the same package

/**
 * Tenant ID Generator Validation Test
 * This class tests the functionality of tenant ID generators
 */
public class TenantIdValidationTest {
    public static void main(String[] args) {
        System.out.println("Tenant ID Generator Validation Test\n");
        
        // Test SimpleTenantIdGenerator
        testSimpleGenerator();
        
        // Test SecureTenantIdGenerator
        testSecureGenerator();
    }
    
    private static void testSimpleGenerator() {
        System.out.println("===== SimpleTenantIdGenerator Test =====");
        SimpleTenantIdGenerator generator = new SimpleTenantIdGenerator();
        String companyName = "Test Technology Co., Ltd.";
        String chineseCompanyName = "测试科技有限公司";
        
        System.out.println("Company Name: " + companyName);
        String id1 = generator.generateTenantId(companyName);
        String id2 = generator.generateTenantId(companyName);
        String id3 = generator.generateTenantId(companyName);
        
        System.out.println("Generated ID1: " + id1);
        System.out.println("Generated ID2: " + id2);
        System.out.println("Generated ID3: " + id3);
        
        // Validate format
        boolean formatValid = id1.contains("-") && id1.length() > 5;
        System.out.println("Format Validation: " + (formatValid ? "PASSED" : "FAILED"));
        
        // Validate same base prefix for same company name
        String prefix1 = id1.split("-")[0];
        String prefix2 = id2.split("-")[0];
        String prefix3 = id3.split("-")[0];
        boolean samePrefix = prefix1.equals(prefix2) && prefix1.equals(prefix3);
        System.out.println("Same Base Prefix Validation: " + (samePrefix ? "PASSED" : "FAILED"));
        
        // Validate uniqueness
        boolean unique = !id1.equals(id2) && !id1.equals(id3) && !id2.equals(id3);
        System.out.println("Uniqueness Validation: " + (unique ? "PASSED" : "FAILED"));
        
        // Test Chinese company name
        System.out.println("\nChinese Company Name: " + chineseCompanyName);
        String chineseId = generator.generateTenantId(chineseCompanyName);
        System.out.println("Generated Chinese ID: " + chineseId);
        System.out.println("Chinese ID Format Validation: " + (chineseId.contains("-") && chineseId.length() > 5 ? "PASSED" : "FAILED"));
    }
    
    private static void testSecureGenerator() {
        System.out.println("\n===== SecureTenantIdGenerator Test =====");
        SecureTenantIdGenerator generator = new SecureTenantIdGenerator();
        String companyName = "Test Technology Co., Ltd.";
        
        System.out.println("Company Name: " + companyName);
        String id1 = generator.generateTenantId(companyName);
        String id2 = generator.generateTenantId(companyName);
        String id3 = generator.generateTenantId(companyName);
        
        System.out.println("Generated ID1: " + id1);
        System.out.println("Generated ID2: " + id2);
        System.out.println("Generated ID3: " + id3);
        
        // Validate format
        boolean formatValid = id1.length() == 12 && id1.matches("^[a-f0-9]+$");
        System.out.println("Format Validation: " + (formatValid ? "PASSED" : "FAILED"));
        
        // Validate same MD5 prefix for same company name
        String prefix1 = id1.substring(0, 8);
        String prefix2 = id2.substring(0, 8);
        String prefix3 = id3.substring(0, 8);
        boolean samePrefix = prefix1.equals(prefix2) && prefix1.equals(prefix3);
        System.out.println("Same MD5 Prefix Validation: " + (samePrefix ? "PASSED" : "FAILED"));
        
        // Validate uniqueness
        boolean unique = !id1.equals(id2) && !id1.equals(id3) && !id2.equals(id3);
        System.out.println("Uniqueness Validation: " + (unique ? "PASSED" : "FAILED"));
    }
}