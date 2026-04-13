package com.zxf.lm.core.domain;

import lombok.Data;

/**
 * @author: tangtj
 * @create: 2024-07-24 18:01
 **/
@Data
public class RedisLockExecResult<T> {
    /**
     * 是否成功获取到锁
     */
    private boolean acquireLock;

    /**
     * 获取锁的情况下的执行结果
     */
    private T result;

    public RedisLockExecResult(boolean acquireLock, T result) {
        this.acquireLock = acquireLock;
        this.result = result;
    }


    public static <T> RedisLockExecResult<T> success(T result) {
        return new RedisLockExecResult<>(true, result);
    }

    public static <T> RedisLockExecResult<T> failureAcquireLock() {
        return new RedisLockExecResult<>(false, null);
    }
}
