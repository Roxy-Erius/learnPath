package com.example.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 分布式锁工具
 * 基于redis实现，支持自动获取，释放和超时机制
 */
@Slf4j
@Component
public class DistributedLockUtil {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 执行带锁的操作
     * @param lockKey 锁的键
     * @param expireTime 过期时间
     * @param timeUnit  时间单位
     * @param action    执行的操作
     * @return 操作执行的结果
     * @param <T> 返回值类型
     */
    public <T> T executeWithLock(String lockKey, long expireTime, TimeUnit timeUnit, Supplier<T> action) {
        String lockValue = UUID.randomUUID().toString();

        try{
            //获取锁
            boolean isAcquire = acquireLock(lockKey,lockValue,expireTime,timeUnit);
            if(!isAcquire){
                throw new RuntimeException("获取分布式锁失败");
            }

            log.info("获取分布式锁成功：{}",lockValue);

            //执行业务逻辑
            return action.get();
        } finally {
            //释放锁
            releaseLock(lockKey,lockValue);
        }
    }

    /**
     * 获取分布式锁
     * @param lockKey 锁的键
     * @param lockValue 锁的值(用于安全释放)
     * @param expireTime 过期时间
     * @param timeUnit  时间单位
     * @return 是否成功获取锁
     */
    private boolean acquireLock(String lockKey,String lockValue, long expireTime, TimeUnit timeUnit) {
        try{
            //利用Redis setnx特性，不存在时存储并返回1，存在时返回0
            Boolean result = stringRedisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, expireTime, timeUnit);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.info("获取分布式锁异常：{}",lockKey,e);
            return false;
        }
    }

    /**
     * 原子性释放分布式锁（使用Lua脚本）
     * @param lockKey 锁的键
     * @param lockValue 锁的值
     */
    private void releaseLock(String lockKey, String lockValue) {
        try{
            DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
            redisScript.setScriptText(LuaScriptConstants.RELEASE_LOCK_SCRIPT);
            redisScript.setResultType(Long.class);

            Long result = stringRedisTemplate.execute(redisScript, Arrays.asList(lockKey), lockValue);

            if(result != null && result == 1){
                log.debug("释放分布式锁成功：{}",lockKey);
            }else{
                log.warn("释放分布式锁失败：{},可能已过期",lockKey);
            }
        } catch (Exception e) {
            log.debug("释放分布式锁异常{}",lockKey,e);
        }
    }
}
