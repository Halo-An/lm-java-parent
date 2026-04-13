package com.zxf.lm.core.ratelimit.service;

import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 限流服务 - 基于Redis实现
 * @author dl
 * @since 2025-8-27 10:38:30
 */
@Slf4j
@Service
public class RateLimitService {

    @Resource
    private RedisTemplate redisTemplate;

    @Value("${spring.application.name}")
    private String applicationName;

    /**
     * Redis key前缀 - 动态获取应用名称
     */
    private String getKeyPrefix() {
        return applicationName + ":rate_limit:";
    }

    /**
     * 原子化检查个人+全局限流（Redisson分布式锁方案）
     *
     * @param personalKey 个人限流key
     * @param globalKey 全局限流key
     * @param enablePersonal 是否启用个人限流
     * @param enableGlobal 是否启用全局限流
     * @return {是否允许通过, 触发类型, 剩余个人次数, 剩余全局次数}
     */
    public DualRateLimitResult checkDualRateLimit(String personalKey, String globalKey,
            boolean enablePersonal, int personalRate, int personalWindow,
            boolean enableGlobal, int globalRate, int globalWindow) {
        // 如果都没启用，直接通过
        if (!enablePersonal && !enableGlobal) {
            return new DualRateLimitResult(true, null, personalRate, globalRate);
        }

        // 生成分布式锁的key
        String lockKey = getKeyPrefix() + "rate_limit_lock:" + personalKey + ":" + globalKey;

        try {
            // 使用SET NX PX实现简单的分布式锁
            boolean lockAcquired = acquireLock(lockKey);

            if (!lockAcquired) {
                // 获取锁失败，返回并发冲突
                return new DualRateLimitResult(false, "CONCURRENT_CONFLICT", 0, 0);
            }

            try {
                // 在锁内执行限流检查和计数
                return performRateLimitCheck(personalKey, globalKey,
                    enablePersonal, personalRate, personalWindow,
                    enableGlobal, globalRate, globalWindow);
            } finally {
                // 释放锁
                releaseLock(lockKey);
            }
        } catch (Exception e) {
            log.error("閸欏矂鍣搁梽鎰ウ濡偓閺屻儱绱撶敮闈╃礉personalKey: {}, globalKey: {}", personalKey, globalKey, e);
            // 异常情况下允许访问
            return new DualRateLimitResult(true, null, personalRate, globalRate);
        }
    }

    /**
     * 获取分布式锁
     */
    private boolean acquireLock(String lockKey) {
        try {
            // 使用SET NX PX实现分布式锁，锁持有时间1秒
            Boolean result = redisTemplate.opsForValue().setIfAbsent(lockKey, "LOCKED", 1, java.util.concurrent.TimeUnit.SECONDS);
            return result != null && result;
        } catch (Exception e) {
            log.error("閼惧嘲褰囬崚鍡楃瀵繘鏀ｆ径杈Е閿涘ey: {}", lockKey, e);
            return false;
        }
    }

    /**
     * 释放分布式锁
     */
    private void releaseLock(String lockKey) {
        try {
            redisTemplate.delete(lockKey);
        } catch (Exception e) {
            log.error("闁插﹥鏂侀崚鍡楃瀵繘鏀ｆ径杈Е閿涘ey: {}", lockKey, e);
        }
    }

    /**
     * 在锁内执行限流检查和计数
     */
    /**
     * 在锁内执行限流检查和计数
     */
    private DualRateLimitResult performRateLimitCheck(String personalKey, String globalKey,
                                                      boolean enablePersonal, int personalRate, int personalWindow,
                                                      boolean enableGlobal, int globalRate, int globalWindow) {
        // 检查个人限流
        RateLimitCheckResult personalResult = checkPersonalRateLimit(personalKey, enablePersonal,
                personalRate, personalWindow);

        // 检查全局限流
        RateLimitCheckResult globalResult = checkGlobalRateLimit(globalKey, enableGlobal,
                globalRate, globalWindow);

        // 如果都通过，同时增加计数
        if (personalResult.isPass() && globalResult.isPass()) {
            long currentTime = System.currentTimeMillis();

            // 增加个人计数
            if (enablePersonal) {
                incrementRateLimit(
                        getKeyPrefix() + "personal:" + personalKey,
                        currentTime,
                        personalWindow
                );
            }

            // 增加全局计数
            if (enableGlobal) {
                incrementRateLimit(
                        getKeyPrefix() + "global:" + globalKey,
                        currentTime,
                        globalWindow
                );
            }

            // 计算剩余次数
            long personalRemaining = enablePersonal ? Math.max(0, personalRate - personalResult.getCount() - 1) : personalRate;
            long globalRemaining = enableGlobal ? Math.max(0, globalRate - globalResult.getCount() - 1) : globalRate;

            return new DualRateLimitResult(true, null, personalRemaining, globalRemaining);
        } else {
            // 返回触发类型
            String triggerType = null;
            if (!personalResult.isPass()) {
                triggerType = "PERSONAL";
            } else if (!globalResult.isPass()) {
                triggerType = "GLOBAL";
            }
            return new DualRateLimitResult(false, triggerType, 0, 0);
        }
    }

    /**
     * 检查个人限流
     */
    private RateLimitCheckResult checkPersonalRateLimit(String personalKey, boolean enablePersonal,
                                                        int personalRate, int personalWindow) {
        if (!enablePersonal) {
            return new RateLimitCheckResult(true, 0);
        }

        boolean pass = checkRateLimitInLock(
                getKeyPrefix() + "personal:" + personalKey,
                personalWindow,
                personalRate
        );
        long count = getCurrentCount(
                getKeyPrefix() + "personal:" + personalKey,
                personalWindow
        );

        return new RateLimitCheckResult(pass, count);
    }

    /**
     * 检查全局限流
     */
    private RateLimitCheckResult checkGlobalRateLimit(String globalKey, boolean enableGlobal,
                                                      int globalRate, int globalWindow) {
        if (!enableGlobal) {
            return new RateLimitCheckResult(true, 0);
        }

        boolean pass = checkRateLimitInLock(
                getKeyPrefix() + "global:" + globalKey,
                globalWindow,
                globalRate
        );
        long count = getCurrentCount(
                getKeyPrefix() + "global:" + globalKey,
                globalWindow
        );

        return new RateLimitCheckResult(pass, count);
    }

    /**
     * 在锁内检查限流
     */
    private boolean checkRateLimitInLock(String redisKey, int window, int limit) {
        long currentTime = System.currentTimeMillis();
        long windowStart = currentTime - window * 1000L;

        // 清除过期记录
        redisTemplate.opsForZSet().removeRangeByScore(redisKey, 0, windowStart);

        // 获取当前计数
        Long currentCount = redisTemplate.opsForZSet().count(redisKey, windowStart, currentTime);

        return currentCount == null || currentCount < limit;
    }

    /**
     * 获取当前计数
     */
    private long getCurrentCount(String redisKey, int window) {
        long currentTime = System.currentTimeMillis();
        long windowStart = currentTime - window * 1000L;

        Long count = redisTemplate.opsForZSet().count(redisKey, windowStart, currentTime);
        return count != null ? count : 0;
    }

    /**
     * 增加限流计数
     */
    private void incrementRateLimit(String redisKey, long currentTime, int window) {
        redisTemplate.opsForZSet().add(redisKey, String.valueOf(currentTime), currentTime);
        redisTemplate.expire(redisKey, window, java.util.concurrent.TimeUnit.SECONDS);
    }

    /**
     * 双重限流结果
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DualRateLimitResult {
        /**
         * 是否允许通过
         */
        private boolean allowed;

        /**
         * 触发类型（PERSONAL/GLOBAL），allowed为true时为null
         */
        private String triggerType;

        /**
         * 个人限流剩余次数
         */
        private long personalRemaining;

        /**
         * 全局限流剩余次数
         */
        private long globalRemaining;
    }


    /**
     * 限流检查结果
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    private static final class RateLimitCheckResult {
        /**
         * 是否通过检查
         */
        private boolean pass;

        /**
         * 当前计数
         */
        private long count;
    }
}
