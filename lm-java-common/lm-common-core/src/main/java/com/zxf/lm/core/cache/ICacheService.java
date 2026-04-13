package com.zxf.lm.core.cache;

import java.io.Serializable;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 缓存基础服务,不同中间件实现的缓存接口
 *
 * @author xjr
 */
public interface ICacheService {

    /**
     * 获取缓存对象
     *
     * @param key 缓存键值
     * @return 缓存对象
     */
    Object get(String key);

    /**
     * 获取缓存值，并自动转型
     *
     * @param key          缓存键值
     * @param requiredType 缓存对象类型
     * @return 缓存对象
     */
    <T> T get(String key, Class<T> requiredType);

    String getString(String key);

    /**
     * 保存缓存
     *
     * @param key    缓存键值
     * @param object 缓存对象
     * @return 保存结果
     */
    boolean save(String key, Serializable object);


    /**
     * 淇濆瓨瀵硅薄骞惰缃け鏁堟椂闂达紝甯哥敤鏂瑰紡濡備笅:
     * {@code saveWithExpireTime(key, serializableObject, 1000, TimeUnit.MILLISECONDS);}
     * {@code saveWithExpireTime(key, serializableObject, 5, TimeUnit.SECONDS);}
     *
     * @param key     缂撳瓨閿€?
     * @param object  缂撳瓨瀵硅薄
     * @param timeout 瓒呮椂鏃堕棿
     * @param unit    鏃堕棿绫诲瀷
     * @return 淇濆瓨缁撴灉
     */
    boolean saveWithExpireTime(String key, Serializable object, long timeout, TimeUnit unit);

    boolean saveStringWithExpireTime(String key, String var, long timeout, TimeUnit unit);

    /**
     * 保存hashmap List缓存
     * @param key    缓存键值
     * @param hashKey hashmap的key
     * @param value 缓存对象
     * @param timeout 超时时间
     * @param unit   时间类型
     * @return 保存结果
     */
    <V> boolean saveHashListWithExpireTime(String key, String hashKey, List<V> value, long timeout, TimeUnit unit);

    /**
     * 获取hashmap List缓存
     *
     * @param key     缓存键值
     * @param hashKey    hashmap的key
     * @param requiredType 缓存对象类型
     * @return 缓存对象
     */
    <T> List<T> getHashList(String key, String hashKey, Class<T> requiredType);

    /**
     * 设置setNX
     *
     * @param key     缓存键值
     * @param object  缓存对象
     * @param timeout 超时时间
     * @param unit    时间类型
     * @return 保存结果
     */
    boolean setNx(String key, Serializable object, long timeout, TimeUnit unit);


    /**
     * 删除缓存项
     *
     * @param key 缓存键
     * @return 如果缓存项成功删除则返回true，否则返回false
     */
    boolean delete(String key);

    /**
     * 缓存项自增
     *
     * @param key   缓存键
     * @param delta 自增数
     * @return 自增后的值
     */
    Long increment(String key, long delta);

    /**
     * 设置缓存项的失效时间
     *
     * @param key     缓存键
     * @param timeout 时间 秒
     * @return true
     */
    boolean expire(String key, long timeout);

    /**
     * 设置缓存项的失效时间
     *
     * @param key     缓存键
     * @param timeout 时间
     * @param unit    时间格式
     * @return true
     */
    boolean expire(String key, long timeout, TimeUnit unit);


    /**
     * 获取缓存项的失效时间
     *
     * @param key 缓存键
     * @return 时间秒
     */
    Long getExpire(String key);

}
