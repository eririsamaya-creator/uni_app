package com.waimai.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 缓存服务类
 */
@Service
public class CacheService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${waimai.redis.key.prefix.dish}")
    private String dishKeyPrefix;

    @Value("${waimai.redis.key.prefix.setmeal}")
    private String setmealKeyPrefix;

    @Value("${waimai.redis.key.prefix.category}")
    private String categoryKeyPrefix;

    @Value("${waimai.redis.key.expire.dish}")
    private Long dishExpire;

    @Value("${waimai.redis.key.expire.setmeal}")
    private Long setmealExpire;

    @Value("${waimai.redis.key.expire.category}")
    private Long categoryExpire;

    /**
     * 缓存菜品数据
     * @param key 缓存键
     * @param value 缓存值
     */
    public void cacheDish(String key, Object value) {
        redisTemplate.opsForValue().set(dishKeyPrefix + key, value, dishExpire, TimeUnit.SECONDS);
    }

    /**
     * 获取菜品缓存数据
     * @param key 缓存键
     * @return 缓存值
     */
    public Object getDishCache(String key) {
        return redisTemplate.opsForValue().get(dishKeyPrefix + key);
    }

    /**
     * 删除菜品缓存
     * @param key 缓存键
     */
    public void deleteDishCache(String key) {
        redisTemplate.delete(dishKeyPrefix + key);
    }

    /**
     * 清除菜品缓存
     * @param key 缓存键
     */
    public void clearDishCache(String key) {
        redisTemplate.delete(dishKeyPrefix + key);
    }

    /**
     * 清除所有菜品缓存
     */
    public void clearDishCache() {
        redisTemplate.delete(redisTemplate.keys(dishKeyPrefix + "*"));
    }

    /**
     * 缓存套餐数据
     * @param key 缓存键
     * @param value 缓存值
     */
    public void cacheSetmeal(String key, Object value) {
        redisTemplate.opsForValue().set(setmealKeyPrefix + key, value, setmealExpire, TimeUnit.SECONDS);
    }

    /**
     * 获取套餐缓存数据
     * @param key 缓存键
     * @return 缓存值
     */
    public Object getSetmealCache(String key) {
        return redisTemplate.opsForValue().get(setmealKeyPrefix + key);
    }

    /**
     * 删除套餐缓存
     * @param key 缓存键
     */
    public void deleteSetmealCache(String key) {
        redisTemplate.delete(setmealKeyPrefix + key);
    }

    /**
     * 清除套餐缓存
     * @param key 缓存键
     */
    public void clearSetmealCache(String key) {
        redisTemplate.delete(setmealKeyPrefix + key);
    }

    /**
     * 清除所有套餐缓存
     */
    public void clearSetmealCache() {
        redisTemplate.delete(redisTemplate.keys(setmealKeyPrefix + "*"));
    }

    /**
     * 缓存分类数据
     * @param key 缓存键
     * @param value 缓存值
     */
    public void cacheCategory(String key, Object value) {
        redisTemplate.opsForValue().set(categoryKeyPrefix + key, value, categoryExpire, TimeUnit.SECONDS);
    }

    /**
     * 获取分类缓存数据
     * @param key 缓存键
     * @return 缓存值
     */
    public Object getCategoryCache(String key) {
        return redisTemplate.opsForValue().get(categoryKeyPrefix + key);
    }

    /**
     * 删除分类缓存
     * @param key 缓存键
     */
    public void deleteCategoryCache(String key) {
        redisTemplate.delete(categoryKeyPrefix + key);
    }

    /**
     * 清除分类缓存
     * @param key 缓存键
     */
    public void clearCategoryCache(String key) {
        redisTemplate.delete(categoryKeyPrefix + key);
    }

    /**
     * 清除所有分类缓存
     */
    public void clearCategoryCache() {
        redisTemplate.delete(redisTemplate.keys(categoryKeyPrefix + "*"));
    }

    /**
     * 清除所有缓存
     */
    public void clearAllCache() {
        clearDishCache();
        clearSetmealCache();
        clearCategoryCache();
    }
}
