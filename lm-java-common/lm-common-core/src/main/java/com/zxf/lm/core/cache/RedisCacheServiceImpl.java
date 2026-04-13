package com.zxf.lm.core.cache;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zxf.lm.core.cache.support.CacheGlobalContext;
import com.zxf.lm.core.cache.support.EnterpriseKeyGenerator;
import com.zxf.lm.core.cache.support.RedisKeyGenerator;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.data.redis.serializer.RedisSerializer;

/**
 * Redis缓存实现类
 *
 * @author xjr
 */
@Slf4j
public class RedisCacheServiceImpl implements IRedisCacheService {
    /**
     * 租户缓存key生成器
     */
    private static final RedisKeyGenerator ENTERPRISE_KEY_GENERATOR = new EnterpriseKeyGenerator();

    private final RedisTemplate<String, Serializable> redisTemplate;

    private final StringRedisTemplate stringRedisTemplate;

    public RedisCacheServiceImpl(RedisTemplate<String, Serializable> redisTemplate, StringRedisTemplate stringRedisTemplate) {
        this.redisTemplate = redisTemplate;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean save(final String key, final Serializable object) {
        redisTemplate.opsForValue().set(generateSingleKey(key), object);
        return Boolean.TRUE;
    }

    @Override
    public boolean saveWithExpireTime(String key, Serializable object, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(generateSingleKey(key), object, timeout, unit);
        return Boolean.TRUE;
    }

    @Override
    public boolean saveStringWithExpireTime(String key, String var, long timeout, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(generateSingleKey(key), var, timeout, unit);
        return Boolean.TRUE;
    }

    @Override
    public <V> boolean saveHashListWithExpireTime(String key, String hashKey, List<V> list, long timeout, TimeUnit unit) {
        List<String> strings = new ArrayList<>();
        for (Object object : list) {
            strings.add(JSON.toJSONString(object));
        }
        redisTemplate.opsForHash().put(generateSingleKey(key), hashKey, strings);
        redisTemplate.expire(generateSingleKey(key), timeout, unit);
        return Boolean.TRUE;
    }

    @Override
    public <V> List<V> getHashList(String key, String hashKey, Class<V> requiredType) {
        Object object = redisTemplate.opsForHash().get(generateSingleKey(key), hashKey);
        if (object instanceof List) {
            List<String> strings = (List<String>) object;
            if (CollUtil.isNotEmpty(strings)) {
                List<V> result = new ArrayList<>();
                for (String string : strings) {
                    result.add(JSON.parseObject(string, requiredType));
                }
                return result;
            }
        }
        return Collections.emptyList();
    }


    @Override
    public boolean setNx(String key, Serializable object, long timeout, TimeUnit unit) {
        return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, object, timeout, TimeUnit.SECONDS));
    }

    @Override
    public void delete(Collection<String> keys) {
        redisTemplate.delete(generateMultiKey(keys));
    }

    @Override
    public boolean delete(String key) {
        return Boolean.TRUE.equals(redisTemplate.delete(generateSingleKey(key)));
    }

    @Override
    public Object getHashValue(String key, String hashKey) {
        return redisTemplate.opsForHash().get(generateSingleKey(key), hashKey);
    }

    @Override
    public void saveHashValue(String key, String hashKey, Serializable value) {
        redisTemplate.opsForHash().put(generateSingleKey(key), hashKey, value);
    }

    @Override
    public void saveHashValueWithExpireTime(String key, String hashKey, Serializable value, long timeout, TimeUnit unit) {
        String k = generateSingleKey(key);
        redisTemplate.opsForHash().put(k, hashKey, value);
        redisTemplate.expire(k, timeout, unit);
    }

    @Override
    public Set<Object> getHashKeys(String key) {
        return redisTemplate.opsForHash().keys(generateSingleKey(key));
    }


    @Override
    public List<Object> getHashValues(String key) {
        return redisTemplate.opsForHash().values(generateSingleKey(key));
    }

    @Override
    public void saveHashByMap(String key, Map<String, ? extends Serializable> map) {


        redisTemplate.opsForHash().putAll(generateSingleKey(key), map);

    }

    @Override
    public void saveHashIfAbsent(String key, String hashKey, Serializable val) {

        redisTemplate.opsForHash().putIfAbsent(generateSingleKey(key), hashKey, val);

    }

    @Override
    public Boolean existHashKey(String key, String hashKey) {
        return redisTemplate.opsForHash().hasKey(generateSingleKey(key), hashKey);
    }


    @Override
    public Map<Object, Object> getHashEntries(String key) {

        return redisTemplate.opsForHash().entries(generateSingleKey(key));
    }

    @Override
    public void deleteHash(String key, String hashKey) {
        redisTemplate.opsForHash().delete(generateSingleKey(key), hashKey);

    }

    @Override
    public void batchDeleteHash(String key, String... hashKeys) {
        redisTemplate.opsForHash().delete(generateSingleKey(key), (Object[]) hashKeys);
    }

    @Override
    public Map<String, String> getMap(final String key) {

        return redisTemplate.execute((RedisCallback<Map<String, String>>) connection -> {

            @SuppressWarnings("unchecked") RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();

            Map<byte[], byte[]> map = connection.hGetAll(Objects.requireNonNull(keySerializer.serialize(generateSingleKey(key))));

            Map<String, String> result = new HashMap<String, String>(map.size());

            for (Map.Entry<byte[], byte[]> entry : map.entrySet()) {

                result.put((String) redisTemplate.getHashKeySerializer().deserialize(entry.getKey()),
                        (String) redisTemplate.getHashValueSerializer().deserialize(entry.getValue()));
            }

            return result;
        });
    }

    @Override
    public Map<Object, Object> getMapObject(String key) {
        return redisTemplate.opsForHash().entries(generateSingleKey(key));
    }

    @Override
    public void saveMap(final String key, Map<String, String> map) {
        redisTemplate.opsForHash().putAll(generateSingleKey(key), map);
    }

    @Override
    public void saveMapObject(String key, Map<?, ?> map) {
        redisTemplate.opsForHash().putAll(generateSingleKey(key), map);
    }

    @Override
    public void saveStringList(String key, List<String> list) {
        stringRedisTemplate.opsForList().rightPushAll(generateSingleKey(key), list);
    }

    @Override
    public List<String> getStringList(String key) {
        return stringRedisTemplate.opsForList().range(generateSingleKey(key), 0, -1);
    }

    @Override
    public List<? extends Serializable> getObjectList(String key) {
        return redisTemplate.opsForList().range(generateSingleKey(key), 0, -1);
    }

    @Override
    public void saveList(String key, List<? extends Serializable> list) {
        List<String> strings = new ArrayList<>();
        for (Object object : list) {
            strings.add(JSONObject.toJSONString(object));
        }
        redisTemplate.opsForList().rightPushAll(generateSingleKey(key), strings.toArray(new Serializable[0]));
    }

    @Override
    public Long saveSet(String key, Serializable... values) {
        return redisTemplate.opsForSet().add(generateSingleKey(key), values);
    }

    @Override
    public boolean isSetMember(String key, Serializable value) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(generateSingleKey(key), value));
    }


    @Override
    public Long removeFromSet(String key, Object... values) {

        return redisTemplate.opsForSet().remove(generateSingleKey(key), values);
    }

    @Override
    public Set<Serializable> getSet(String key) {

        return redisTemplate.opsForSet().members(generateSingleKey(key));
    }


    @Override
    public Object setExpire(String key, long timeout, TimeUnit unit) {
        return redisTemplate.expire(generateSingleKey(key), timeout, unit);
    }

    @Override
    public Long increment(String key, long delta) {
        return redisTemplate.opsForValue().increment(generateSingleKey(key), delta);
    }

    @Override
    public boolean expire(String key, long timeout) {
        return Boolean.TRUE.equals(redisTemplate.expire(generateSingleKey(key), timeout, TimeUnit.SECONDS));
    }

    @Override
    public boolean expire(String key, long timeout, TimeUnit unit) {
        return Boolean.TRUE.equals(redisTemplate.expire(generateSingleKey(key), timeout, unit));
    }

    @Override
    public Long getExpire(String key) {
        return redisTemplate.getExpire(generateSingleKey(key));
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T get(String key, Class<T> requiredType) {
        Object obj = redisTemplate.opsForValue().get(generateSingleKey(key));
        if (null != obj) {
            try {
                return (T) redisTemplate.opsForValue().get(generateSingleKey(key));
            } catch (ClassCastException e) {
                log.warn("瀵缚娴嗗鍌氱埗,鏉╂柨娲杗ull,key:{},requiredType:{},obj:{}", key, requiredType, obj, e);
            }
        }
        return null;
    }

    @Override
    public Object get(final String key) {
        return redisTemplate.opsForValue().get(generateSingleKey(key));
    }

    @Override
    public String getString(String key) {
        return stringRedisTemplate.opsForValue().get(generateSingleKey(key));
    }

    @Override
    public IRedisCacheService global() {
        CacheGlobalContext.useGlobalKeyGenerator();
        return this;
    }

    private RedisKeyGenerator acquireKeyGenerator() {
        RedisKeyGenerator redisKeyGenerator = CacheGlobalContext.takOut();
        return null != redisKeyGenerator ? redisKeyGenerator : ENTERPRISE_KEY_GENERATOR;
    }

    private String generateSingleKey(String originKey) {
        return acquireKeyGenerator().generateSingleKey(originKey);
    }

    private Collection<String> generateMultiKey(Collection<String> originCollection) {
        return acquireKeyGenerator().generateMultiKey(originCollection);
    }

    @Override
    public void lpushObjectToList(String key, Serializable object) {
        redisTemplate.opsForList().leftPush(generateSingleKey(key), object);
    }

    @Override
    public <T extends Serializable> void lpush(String key, List<T> objects) {
        redisTemplate.opsForList().leftPushAll(generateSingleKey(key), (Serializable) objects);
    }

    @Override
    public <T extends Serializable> void lpush(String key, T object) {
        redisTemplate.opsForList().leftPush(generateSingleKey(key), object);
    }

    @Override
    public void rpushObjectToList(String key, Serializable object) {
        redisTemplate.opsForList().rightPush(generateSingleKey(key), object);
    }

    @Override
    public void trimToList(String key, int start, int end) {
        redisTemplate.opsForList().trim(generateSingleKey(key), start, end);
    }

    @Override
    public List<Serializable> rangeTolist(String key, int start, int end) {
        return redisTemplate.opsForList().range(generateSingleKey(key), start, end);
    }

    @Override
    public void lpushObjectsToList(String key, List<Serializable> objects) {
        redisTemplate.opsForList().leftPushAll(generateSingleKey(key), objects);
    }

    @Override
    public void rpushObjectsToList(String key, List<Serializable> objects) {
        redisTemplate.opsForList().rightPushAll(generateSingleKey(key), objects);
    }

    @Override
    public long sizeToList(String key) {
        return redisTemplate.opsForList().size(generateSingleKey(key));
    }

    @Override
    public void clearToList(String key) {
        this.trimToList(key, 1, 0);
    }


    @Override
    public <T extends Serializable> void rpush(String key, T object) {
        redisTemplate.opsForList().rightPush(generateSingleKey(key), object);
    }

    @Override
    public <T extends Serializable> void rpush(String key, List<T> objects) {
        redisTemplate.opsForList().rightPushAll(generateSingleKey(key), (Serializable) objects);
    }

    @Override
    public <T extends Serializable> T brpop(String key, int timeout) {
        return (T) redisTemplate.opsForList().rightPop(generateSingleKey(key), timeout, TimeUnit.SECONDS);
    }

    @Override
    public <T extends Serializable> T rpop(String key) {
        return (T) redisTemplate.opsForList().rightPop(generateSingleKey(key));
    }

    @Override
    public Boolean saveZset(String key, Serializable value, double score) {
        return Boolean.TRUE.equals(redisTemplate.opsForZSet().add(generateSingleKey(key), value, score));
    }

    @Override
    public Long batchSaveZset(String key, Set<ZSetOperations.TypedTuple<Serializable>> tuples) {
        long result = 0;
        for (ZSetOperations.TypedTuple<Serializable> tuple : tuples) {
            double score = tuple.getScore();
            Serializable value = tuple.getValue();
            boolean flag = Boolean.TRUE.equals(redisTemplate.opsForZSet().add(generateSingleKey(key), value, score));
            if (flag) {
                result++;
            }
        }
        return result;
    }

    @Override
    public Long deleteZset(String key, Object... values) {
        return redisTemplate.opsForZSet().remove(generateSingleKey(key), values);
    }

    @Override
    public Long countZsetByScoreRange(String key, double min, double max) {
        return redisTemplate.opsForZSet().count(generateSingleKey(key), min, max);
    }

    @Override
    public Long countZset(String key) {
        return redisTemplate.opsForZSet().size(generateSingleKey(key));
    }

    @Override
    public Set<ZSetOperations.TypedTuple<Serializable>> getZSet(String key) {
        int start = 0;
        int end = -1;
        return redisTemplate.opsForZSet().rangeWithScores(generateSingleKey(key), start, end);
    }

    @Override
    public Set<ZSetOperations.TypedTuple<Serializable>> getZSetByRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().rangeWithScores(generateSingleKey(key), start, end);
    }

    @Override
    public Set<ZSetOperations.TypedTuple<Serializable>> getZsetByScore(String key, double min, double max) {
        return redisTemplate.opsForZSet().rangeByScoreWithScores(generateSingleKey(key), min, max);
    }


    @Override
    public Set<ZSetOperations.TypedTuple<Serializable>> getZsetReverseRangeByScoreWithScores(String key, double min, double max, long start, long end) {
        return redisTemplate.opsForZSet().reverseRangeByScoreWithScores(generateSingleKey(key), min, max, start, end);
    }

    @Override
    public Cursor<ZSetOperations.TypedTuple<Serializable>> scanZSet(String key, ScanOptions options) {
        return redisTemplate.opsForZSet().scan(generateSingleKey(key), options);
    }


}
