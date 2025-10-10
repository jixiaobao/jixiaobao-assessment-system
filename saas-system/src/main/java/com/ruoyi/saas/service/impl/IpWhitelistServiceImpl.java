package com.ruoyi.saas.service.impl;

import com.ruoyi.saas.service.IIpWhitelistService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * IP白名单服务实现
 * 管理租户级别的IP白名单
 */
@Service
public class IpWhitelistServiceImpl implements IIpWhitelistService {

    private static final Logger log = LoggerFactory.getLogger(IpWhitelistServiceImpl.class);

    // 内存存储IP白名单配置（在没有Redis的情况下使用）
    private final ConcurrentHashMap<String, Boolean> whitelistEnabledMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Set<String>> ipWhitelistMap = new ConcurrentHashMap<>();

    // 默认启用的租户（用于演示）
    private static final Set<String> DEFAULT_ENABLED_TENANTS;
    // 默认白名单IP（用于演示）
    private static final Set<String> DEFAULT_WHITELIST_IPS;
    
    static {
        // 初始化默认启用租户
        DEFAULT_ENABLED_TENANTS = new HashSet<>();
        DEFAULT_ENABLED_TENANTS.add("tenant_1");
        DEFAULT_ENABLED_TENANTS.add("tenant_2");
        
        // 初始化默认白名单IP
        DEFAULT_WHITELIST_IPS = new HashSet<>();
        DEFAULT_WHITELIST_IPS.add("127.0.0.1");
        DEFAULT_WHITELIST_IPS.add("192.168.1.0/24");
    }
    
    public IpWhitelistServiceImpl() {
        // 确保在构造函数中不会使用Set.of()方法，避免不可修改集合的问题
    }

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public boolean isEnabledForTenant(String tenantId) {
        String key = generateEnabledKey(tenantId);
        
        if (redisTemplate != null) {
            try {
                Boolean enabled = (Boolean) redisTemplate.opsForValue().get(key);
                if (enabled != null) {
                    return enabled;
                }
            } catch (Exception e) {
                log.warn("从Redis获取IP白名单启用状态失败，使用内存存储", e);
            }
        }
        
        // 内存存储或默认配置
        Boolean enabled = whitelistEnabledMap.get(tenantId);
        if (enabled == null) {
            // 默认配置
            enabled = DEFAULT_ENABLED_TENANTS.contains(tenantId);
            whitelistEnabledMap.put(tenantId, enabled);
        }
        return enabled;
    }

    @Override
    public boolean isIpAllowed(String tenantId, String clientIp) {
        Set<String> whitelistIps = getWhitelistIps(tenantId);
        
        for (String ipPattern : whitelistIps) {
            if (matchesIpPattern(clientIp, ipPattern)) {
                return true;
            }
        }
        
        return false;
    }

    @Override
    public void addIpToWhitelist(String tenantId, String ipAddress) {
        Set<String> whitelistIps = getWhitelistIps(tenantId);
        whitelistIps.add(ipAddress);
        
        String key = generateWhitelistKey(tenantId);
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(key, whitelistIps);
            } catch (Exception e) {
                log.warn("向Redis存储IP白名单失败，使用内存存储", e);
            }
        }
        
        ipWhitelistMap.put(tenantId, whitelistIps);
        log.info("为租户 {} 添加IP白名单: {}", tenantId, ipAddress);
    }

    @Override
    public void removeIpFromWhitelist(String tenantId, String ipAddress) {
        Set<String> whitelistIps = getWhitelistIps(tenantId);
        whitelistIps.remove(ipAddress);
        
        String key = generateWhitelistKey(tenantId);
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(key, whitelistIps);
            } catch (Exception e) {
                log.warn("向Redis更新IP白名单失败，使用内存存储", e);
            }
        }
        
        ipWhitelistMap.put(tenantId, whitelistIps);
        log.info("从租户 {} 移除IP白名单: {}", tenantId, ipAddress);
    }

    @Override
    public void setWhitelistEnabled(String tenantId, boolean enabled) {
        String key = generateEnabledKey(tenantId);
        
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(key, enabled);
            } catch (Exception e) {
                log.warn("向Redis存储IP白名单启用状态失败，使用内存存储", e);
            }
        }
        
        whitelistEnabledMap.put(tenantId, enabled);
        log.info("设置租户 {} IP白名单状态: {}", tenantId, enabled ? "启用" : "禁用");
    }

    /**
     * 获取租户的IP白名单
     */
    private Set<String> getWhitelistIps(String tenantId) {
        String key = generateWhitelistKey(tenantId);
        
        if (redisTemplate != null) {
            try {
                Object result = redisTemplate.opsForValue().get(key);
                if (result instanceof Set) {
                    // 安全地转换类型
                    @SuppressWarnings("unchecked")
                    Set<String> ips = (Set<String>) result;
                    return ips;
                }
            } catch (Exception e) {
                log.warn("从Redis获取IP白名单失败，使用内存存储", e);
            }
        }
        
        // 内存存储或默认配置
        return ipWhitelistMap.computeIfAbsent(tenantId, k -> {
            Set<String> defaultIps = new HashSet<>(DEFAULT_WHITELIST_IPS);
            log.info("为租户 {} 使用默认IP白名单", tenantId);
            return defaultIps;
        });
    }

    /**
     * 检查IP地址是否匹配IP模式（支持CIDR格式）
     */
    private boolean matchesIpPattern(String clientIp, String ipPattern) {
        // 如果是精确匹配
        if (!ipPattern.contains("/")) {
            return clientIp.equals(ipPattern);
        }
        
        // 处理CIDR格式（简化实现）
        try {
            String[] parts = ipPattern.split("/");
            String ip = parts[0];
            int prefixLength = Integer.parseInt(parts[1]);
            
            // 简化的CIDR匹配，仅支持常用的情况
            String[] ipParts = ip.split("\\.");
            String[] clientIpParts = clientIp.split("\\.");
            
            // 匹配前缀部分
            for (int i = 0; i < 4; i++) {
                int bits = 8;
                if (prefixLength <= i * 8) {
                    break;
                }
                if (prefixLength < (i + 1) * 8) {
                    bits = prefixLength % 8;
                }
                
                int ipValue = Integer.parseInt(ipParts[i]);
                int clientIpValue = Integer.parseInt(clientIpParts[i]);
                
                int mask = (0xFFFFFFFF << (8 - bits)) & 0xFF;
                if ((ipValue & mask) != (clientIpValue & mask)) {
                    return false;
                }
            }
            
            return true;
        } catch (Exception e) {
            log.error("IP模式匹配失败: {}", ipPattern, e);
            return false;
        }
    }

    /**
     * 生成IP白名单启用状态的键
     */
    private String generateEnabledKey(String tenantId) {
        return "ip_whitelist:enabled:" + tenantId;
    }

    /**
     * 生成IP白名单的键
     */
    private String generateWhitelistKey(String tenantId) {
        return "ip_whitelist:ips:" + tenantId;
    }
}