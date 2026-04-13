package com.zxf.lm.core.config;

import com.zxf.lm.core.domain.RedisLockExecResult;
import com.zxf.lm.core.exception.BusinessException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.context.annotation.Configuration;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * @author: tangtj
 * @create: 2024-07-24 18:02
 **/
@Slf4j
@Configuration
public class RedissonLocker {

    @Resource
    private RedissonClient redissonClient;

    /**
     * 非看门狗的阻塞方式获取锁，锁到期自动释放
     *
     * @param lockName 锁名称
     * @param supplier 待执行方法
     * @param <T>      待执行方法返回值类型
     * @return 执行结果
     */
    public <T> RedisLockExecResult<T> execute(String lockName, Long leaseTime, TimeUnit timeUnit, Supplier<T> supplier) {
        return executeMethod(lockName, leaseTime, timeUnit, supplier);
    }

    /**
     * 看门狗的阻塞方式获取锁
     * 锁默认释放时间30s，每次延续至30s
     *
     * @param lockName 锁名称
     * @param supplier 待执行方法
     * @param <T>      待执行方法返回值类型
     * @return 执行结果
     */
    public <T> RedisLockExecResult<T> execute(String lockName, Supplier<T> supplier) {
        return executeMethod(lockName, null, null, supplier);
    }

    /**
     * 等待的尝试获取锁
     *
     * @param lockName  锁名称
     * @param waitTime  获取锁等待时间
     * @param leaseTime 获取锁后默认释放时间
     * @param timeUnit  时间单位
     * @param supplier  待执行方法
     * @param <T>       待执行方法返回值类型
     * @return 执行结果
     */
    public <T> RedisLockExecResult<T> executeTry(String lockName, Long waitTime, Long leaseTime, TimeUnit timeUnit, Supplier<T> supplier) {
        return executeMethodTry(lockName, waitTime, leaseTime, timeUnit, supplier);
    }

    /**
     * 看门狗的尝试获取锁
     * 锁默认释放时间30s，每次延续至30s
     *
     * @param lockName 锁名称
     * @param supplier 待执行方法
     * @param <T>      待执行方法返回值类型
     * @return 执行结果
     */
    public <T> RedisLockExecResult<T> executeTry(String lockName, Supplier<T> supplier) {
        return executeMethodTry(lockName, null, null, null, supplier);
    }

    /**
     * 等待的看门狗的尝试获取锁
     * 锁默认释放时间30s，每次延续至30s
     *
     * @param lockName 锁名称
     * @param supplier 待执行方法
     * @param waitTime 获取锁等待时间
     * @param timeUnit 时间单位
     * @param <T>      待执行方法返回值类型
     * @return 执行结果
     */
    public <T> RedisLockExecResult<T> executeTry(String lockName, Long waitTime, TimeUnit timeUnit, Supplier<T> supplier) {
        return executeMethodTry(lockName, waitTime, null, timeUnit, supplier);
    }


    private <T> RedisLockExecResult<T> executeMethod(String lockName, Long leaseTime, TimeUnit timeUnit, Supplier<T> supplier) {
        RLock lock = redissonClient.getLock(lockName);
        String methodClass = supplier.getClass().getName();
        try {
            if (leaseTime == null) {
                lock.lock();
            } else {
                lock.lock(leaseTime, timeUnit);
            }
            return RedisLockExecResult.success(supplier.get());
        } catch (Exception e) {
            log.error("{}[{}] get lock[{}] error.", methodClass, Thread.currentThread().getName(), lockName, e);
            throw new RuntimeException(e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("{}[{}] release lock[{}] success.", methodClass, Thread.currentThread().getName(), lockName);
            }
        }
    }

    private <T> RedisLockExecResult<T> executeMethodTry(String lockName, Long waitTime, Long leaseTime, TimeUnit timeUnit, Supplier<T> supplier) {
        RLock lock = redissonClient.getLock(lockName);
        String methodClass = supplier.getClass().getName();
        try {
            boolean tryLock = false;
            if (waitTime == null && leaseTime == null) {
                tryLock = lock.tryLock();
            } else if (leaseTime == null) {
                tryLock = lock.tryLock(waitTime, timeUnit);
            } else if (waitTime != null) {
                tryLock = lock.tryLock(waitTime, leaseTime, timeUnit);
            }
            if (tryLock) {
                log.info("{}[{}] get lock[{}] success.", methodClass, Thread.currentThread().getName(), lockName);
                return RedisLockExecResult.success(supplier.get());
            } else {
                log.info("{}[{}] get lock[{}] fail.", methodClass, Thread.currentThread().getName(), lockName);
                return RedisLockExecResult.failureAcquireLock();
            }
        } catch (BusinessException bizException) {
            log.info("executeMethodTry bizException", bizException);
            throw bizException;
        } catch (Exception e) {
            log.error("{}[{}] get lock[{}] error.", methodClass, Thread.currentThread().getName(), lockName, e);
            throw new RuntimeException(e);
        } finally {
            // 获取锁的线程才能解锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("{}[{}] release lock[{}] success.", methodClass, Thread.currentThread().getName(), lockName);
            }
        }
    }
}
