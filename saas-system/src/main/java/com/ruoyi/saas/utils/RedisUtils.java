package com.ruoyi.saas.utils;

import org.springframework.stereotype.Component;

/**
 * Redis工具类简化实现
 * 提供Redis基本操作的空实现
 * 后续可以集成真实的Redis客户端
 */
@Component
public class RedisUtils {

    /**
     * 设置缓存
     * @param key 键
     * @param value 值
     * @param expireTime 过期时间（秒）
     */
    public void set(String key, Object value, long expireTime) {
        // 空实现，后续集成真实Redis客户端
        System.out.println("Redis set: " + key + ", expire: " + expireTime + "s");
    }

    /**
     * 设置缓存
     * @param key 键
     * @param value 值
     */
    public void set(String key, Object value) {
        // 空实现，后续集成真实Redis客户端
        System.out.println("Redis set: " + key);
    }

    /**
     * 获取缓存
     * @param key 键
     * @return 值
     */
    public Object get(String key) {
        // 空实现，后续集成真实Redis客户端
        System.out.println("Redis get: " + key);
        return null;
    }

    /**
     * 设置过期时间
     * @param key 键
     * @param expireTime 过期时间（秒）
     */
    public void expire(String key, long expireTime) {
        // 空实现，后续集成真实Redis客户端
        System.out.println("Redis expire: " + key + ", " + expireTime + "s");
    }

    /**
     * 删除缓存
     * @param key 键
     */
    public void delete(String key) {
        // 空实现，后续集成真实Redis客户端
        System.out.println("Redis delete: " + key);
    }

    /**
     * 检查键是否存在
     * @param key 键
     * @return 是否存在
     */
    public boolean hasKey(String key) {
        // 空实现，后续集成真实Redis客户端
        System.out.println("Redis hasKey: " + key);
        return false;
    }

    /**
     * 获取缓存对象 - 兼容若依框架方法名
     * @param key 键
     * @return 值
     */
    public Object getCacheObject(String key) {
        return get(key);
    }

    /**
     * 删除缓存对象 - 兼容若依框架方法名
     * @param key 键
     */
    public void deleteObject(String key) {
        delete(key);
    }
}