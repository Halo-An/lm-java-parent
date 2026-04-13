package com.zxf.lm.core.cache;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.ZSetOperations;

/**
 * 缓存接口,默认操作是进行企业隔离的:
 * <pre>
 *     <code>  @Autowired
 *     private IRedisCacheService cacheService;
 *     //...method
 *     //这个数据是企业隔离的，即存在当前企业用户的空间内.
 *     //只能存取当前企业下的数据
 *     IRedisCacheService.saveObject("hello","world");
 *
 *     //如果希望全局操作数据，即忽略企业概念，所有的企业都能获取到数据
 *     //调用方法之前先调用global()方法即可
 *     IRedisCacheService.global().saveObject("hello","globalWorld");
 *     </code>
 * </pre>
 * <p>
 *
 * @author xjr
 */
public interface IRedisCacheService extends ICacheService {

    /**
     * 设置当次线程中下一次调用缓存方法时候，操作缓存为全局模式，即不进行企业隔离。
     */
    IRedisCacheService global();

    /**
     * 获取map字符串键值
     *
     * @param key 缓存键值
     * @return map形式的缓存
     */
    Map<String, String> getMap(String key);

    /**
     * 获取map对象键值
     *
     * @param key 缓存键值
     * @return map形式的缓存
     */
    Map<Object, Object> getMapObject(String key);

    /**
     * 保存map形式缓存
     *
     * @param key 缓存键值
     * @param map 缓存map
     */
    void saveMap(String key, Map<String, String> map);

    /**
     * 存储map类型缓存
     *
     * @param key 缓存键值
     * @param map 缓存map
     */
    void saveMapObject(String key, Map<?, ?> map);

    /**
     * 保存list
     *
     * @param key  缓存键值
     * @param list 缓存List值
     */
    void saveList(String key, List<? extends Serializable> list);

    /**
     * 添加list
     *
     * @param key  缓存键值
     * @param list 存放的list数据
     */
    void saveStringList(String key, List<String> list);

    /**
     * 获取list
     *
     * @param key 缓存键值
     * @return list 获取存放的list数据（String类型）
     */
    List<String> getStringList(String key);

    /**
     * 获取list缓存值
     *
     * @param key 缓存键值
     * @return list 获取存放的list数据（Object类型）
     */
    List<? extends Serializable> getObjectList(String key);

    /**
     * 获取hash key对应的值对象
     *
     * @param key     缓存键值
     * @param hashKey 缓存hash key
     * @return hash key对应的值对象
     */
    Object getHashValue(String key, String hashKey);

    /**
     * 添加一个对应关系(hash数据)
     *
     * @param key     缓存键值
     * @param hashKey 缓存hash键值
     * @param value   缓存value值
     */
    void saveHashValue(String key, String hashKey, Serializable value);

    /**
     * 添加一个对应关系(hash数据)
     *
     * @param key     缓存键值
     * @param hashKey 缓存hash键值
     * @param value   缓存value值
     * @param timeout 超时时间
     * @param unit    时间类型
     */
    void saveHashValueWithExpireTime(String key, String hashKey, Serializable value, long timeout, TimeUnit unit);

    /**
     * 获得所有的hashKey  (性能影响,谨慎使用)
     *
     * @param key 缓存键值
     * @return 所有的hashKey
     */
    Set<Object> getHashKeys(String key);

    /**
     * 获得hash下所有的value (性能影响,谨慎使用)
     *
     * @param key 缓存键值
     * @return hash下所有值集合
     */
    List<Object> getHashValues(String key);

    /**
     * 从map中增加hash对
     *
     * @param key 缓存键值
     * @param map map值
     */
    void saveHashByMap(String key, Map<String, ? extends Serializable> map);

    /**
     * 如果hashKey不存在再增加hash对
     *
     * @param key     缓存键值
     * @param hashKey 缓存hash键值
     * @param val     缓存hash值
     */
    void saveHashIfAbsent(String key, String hashKey, Serializable val);

    /**
     * 是否存在hashKey
     *
     * @param key     缓存键值
     * @param hashKey 缓存hash键值
     * @return 是否存在
     */
    Boolean existHashKey(String key, String hashKey);

    /**
     * 获得所有的hash键值对  (性能影响,谨慎使用)
     *
     * @param key 缓存键值
     * @return 所有的hash键值对
     */
    Map<Object, Object> getHashEntries(String key);

    /**
     * 删除某个键值对
     *
     * @param key     缓存键值
     * @param hashKey 缓存hash键值
     */
    void deleteHash(String key, String hashKey);

    /**
     * 删除多个键值对
     *
     * @param key      缓存键值
     * @param hashKeys 待删除缓存hash键值
     */
    void batchDeleteHash(String key, String... hashKeys);

    /**
     * 批量删除key对应缓存值
     *
     * @param keys 键值集合
     */
    void delete(Collection<String> keys);

    /**
     * 加入值到Set
     *
     * @param key    缓存键值
     * @param values 存放set数据
     * @return 操作结果
     */
    Long saveSet(String key, Serializable... values);

    /**
     * 查询set中是否含有value值
     *
     * @param key   缓存键值
     * @param value value值
     * @return 判断结果返回值
     */
    boolean isSetMember(String key, Serializable value);

    /**
     * 删除Set,不会出现重复的情况
     *
     * @param key    缓存键值
     * @param values value值
     * @return 判断结果返回值
     */
    Long removeFromSet(String key, Object... values);

    /**
     * 根据缓存key获取set集合
     *
     * @param key 缓存键值
     * @return set集合
     */
    Set<Serializable> getSet(String key);

    /**
     * 设置过期时间
     *
     * @param key     缓存键值
     * @param timeout 过期时间
     * @param unit    过期时间单位
     * @return 缓存对象
     */
    Object setExpire(String key, long timeout, TimeUnit unit);

    /**
     * 从队列的左边插入数据到队列中
     *
     * @param key    队列名称
     * @param object 插入的值
     */
    void lpushObjectToList(String key, Serializable object);

    /**
     * 从队列的左边批量插入数据到队列中
     *
     * @param key     队列名称
     * @param objects 插入的值
     */
    void lpushObjectsToList(String key, List<Serializable> objects);

    /**
     * 往队列的左边批量插入数据到队列中
     *
     * @param key     队列相对应的键
     * @param objects 数据
     */
    <T extends Serializable> void lpush(String key, List<T> objects);

    /**
     * 往队列的左边插入数据
     *
     * @param key    队列相对应的键
     * @param object 数据
     */
    <T extends Serializable> void lpush(String key, T object);

    /**
     * 往队列的右边插入数据
     *
     * @param key    队列相对应的键
     * @param object 数据
     */
    <T extends Serializable> void rpush(String key, T object);

    /**
     * 往队列的右边插入批量数据
     *
     * @param key     队列相对应的键
     * @param objects 数据
     */
    <T extends Serializable> void rpush(String key, List<T> objects);

    /**
     * 从队列的右边插入数据到队列中
     *
     * @param key    队列名称
     * @param object 插入的值
     */
    void rpushObjectToList(String key, Serializable object);

    /**
     * 从队列的左边批量插入数据到队列中
     *
     * @param key     队列名称
     * @param objects 插入的值
     */
    void rpushObjectsToList(String key, List<Serializable> objects);

    /**
     * 对list进行修剪，使其只包含指定范围的元素。start和stop表示范围。start从零开始
     * 超出范围的下标不会产生错误：如果start>end，会得到空列表，如果end超过队尾，则Redis会将其当做列表的最后一个元素。
     *
     * @param key   队列的名称
     * @param start 开始的位置
     * @param end   结束的位置
     */
    void trimToList(String key, int start, int end);

    /**
     * 得到指定范围的元素
     *
     * @param key   队列的名称
     * @param start 开始的位置
     * @param end   结束的位置
     */
    List<Serializable> rangeTolist(String key, int start, int end);

    /**
     * 得到list的长度
     *
     * @param key 队列的关键字
     * @return list的长度
     */
    long sizeToList(String key);

    /**
     * 清空某个list
     *
     * @param key list的名称
     */
    void clearToList(String key);

    /**
     * 直接rpop一个元素,或者指定将请求挂起的秒数,在给定秒数中进行等待后再进行rpop。
     *
     * @param key     指定List的键
     * @param <T>     返回类型
     * @param timeout block挂起时间,单位为秒(S)
     * @return rpop一个元素
     */
    <T extends Serializable> T brpop(String key, int timeout);

    /**
     * 返回并移除从左开始的最后一个元素
     *
     * @param key 指定List的键
     * @return 从左开始的最后一个元素
     */
    <T extends Serializable> T rpop(String key);

    /**
     * 添加单条数据到Zset
     *
     * @param key   Zset的键值
     * @param value value值
     * @param score 分值
     * @return 保存结果
     */
    Boolean saveZset(String key, Serializable value, double score);

    /**
     * 添加多条数据到Zset
     *
     * @param key    Zset的键值
     * @param tuples value值集合
     * @return 操作结果
     */
    Long batchSaveZset(String key, Set<ZSetOperations.TypedTuple<Serializable>> tuples);

    /**
     * 删除指定key中Zset数据
     *
     * @param key    Zset的键值
     * @param values value值集合
     * @return 操作结果
     */
    Long deleteZset(String key, Object... values);

    /**
     * 根据分数范围,统计集合元素数量
     *
     * @param key Zset的键值
     * @param min 最小分值
     * @param max 最大分值
     * @return 元素数量
     */
    Long countZsetByScoreRange(String key, double min, double max);

    /**
     * 查询集合元素总数量
     *
     * @param key Zset的键值
     * @return 集合元素总数量
     */
    Long countZset(String key);

    /**
     * 获取所有元素
     *
     * @param key Zset的键值
     * @return 所有元素
     */
    Set<ZSetOperations.TypedTuple<Serializable>> getZSet(String key);

    /**
     * 获取range范围元素
     *
     * @param key   Zset的键值
     * @param start 起始值
     * @param end   结束值
     * @return 范围元素
     */
    Set<ZSetOperations.TypedTuple<Serializable>> getZSetByRange(String key, long start, long end);

    /**
     * 根据分数范围,统计集合元素
     *
     * @param key Zset的键值
     * @param min 分值最小值
     * @param max 分值最大值
     * @return 集合元素
     */
    Set<ZSetOperations.TypedTuple<Serializable>> getZsetByScore(String key, double min, double max);

    /**
     * 获取范围在start到end之间,并且分数在min和max之间的tuple数据
     *
     * @param key   Zset的键值
     * @param min   分值最小值
     * @param max   分值最大值
     * @param start 起始值
     * @param end   结束值
     * @return tuple数据
     */
    Set<ZSetOperations.TypedTuple<Serializable>> getZsetReverseRangeByScoreWithScores(String key, double min, double max, long start, long end);


    /**
     * 根据scan参数,查询相关元素游标
     * 解析方法如:
     * {@code Cursor<ZSetOperations.TypedTuple<Object>> scan = opsForZSet.scan("Zset-key", ScanOptions.NONE);}
     * {@code while (scan.hasNext()) { } }
     * 璇存槑
     * 璇存槑
     * 璇存槑
     *
     * @param key     Zset的键值
     * @param options 扫描类型
     * @return 相关元素游标
     */
    Cursor<ZSetOperations.TypedTuple<Serializable>> scanZSet(String key, ScanOptions options);


}
