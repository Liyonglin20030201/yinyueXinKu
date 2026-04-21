package com.xinkumusic.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class RedisUtils {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private boolean redisAvailable = true;

    public boolean isAvailable() {
        return redisAvailable;
    }

    public boolean expire(String key, long time) {
        if (!redisAvailable) return false;
        try {
            if (time > 0) {
                redisTemplate.expire(key, time, TimeUnit.SECONDS);
            }
            return true;
        } catch (Exception e) {
            log.error("Redis expire error: {}", e.getMessage());
            redisAvailable = false;
            return false;
        }
    }

    public long getExpire(String key) {
        if (!redisAvailable) return 0;
        try {
            return redisTemplate.getExpire(key, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Redis getExpire error: {}", e.getMessage());
            redisAvailable = false;
            return 0;
        }
    }

    public boolean hasKey(String key) {
        if (!redisAvailable) return false;
        try {
            return redisTemplate.hasKey(key);
        } catch (Exception e) {
            log.error("Redis hasKey error: {}", e.getMessage());
            redisAvailable = false;
            return false;
        }
    }

    public void del(String... key) {
        if (!redisAvailable) return;
        try {
            if (key != null && key.length > 0) {
                if (key.length == 1) {
                    redisTemplate.delete(key[0]);
                } else {
                    redisTemplate.delete((Collection<String>) CollectionUtils.arrayToList(key));
                }
            }
        } catch (Exception e) {
            log.error("Redis del error: {}", e.getMessage());
            redisAvailable = false;
        }
    }

    public Object get(String key) {
        if (!redisAvailable) return null;
        try {
            return key == null ? null : redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("Redis get error: {}", e.getMessage());
            redisAvailable = false;
            return null;
        }
    }

    public boolean set(String key, Object value) {
        if (!redisAvailable) return false;
        try {
            redisTemplate.opsForValue().set(key, value);
            return true;
        } catch (Exception e) {
            log.error("Redis set error: {}", e.getMessage());
            redisAvailable = false;
            return false;
        }
    }

    public boolean set(String key, Object value, long time) {
        if (!redisAvailable) return false;
        try {
            if (time > 0) {
                redisTemplate.opsForValue().set(key, value, time, TimeUnit.SECONDS);
            } else {
                set(key, value);
            }
            return true;
        } catch (Exception e) {
            log.error("Redis set with time error: {}", e.getMessage());
            redisAvailable = false;
            return false;
        }
    }

    public long incr(String key, long delta) {
        if (!redisAvailable) return -1;
        try {
            if (delta < 0) {
                throw new RuntimeException("递增因子必须大于0");
            }
            return redisTemplate.opsForValue().increment(key, delta);
        } catch (Exception e) {
            log.error("Redis incr error: {}", e.getMessage());
            redisAvailable = false;
            return -1;
        }
    }

    public long decr(String key, long delta) {
        if (!redisAvailable) return -1;
        try {
            if (delta < 0) {
                throw new RuntimeException("递减因子必须大于0");
            }
            return redisTemplate.opsForValue().increment(key, -delta);
        } catch (Exception e) {
            log.error("Redis decr error: {}", e.getMessage());
            redisAvailable = false;
            return -1;
        }
    }

    public Object hget(String key, String item) {
        if (!redisAvailable) return null;
        try {
            return redisTemplate.opsForHash().get(key, item);
        } catch (Exception e) {
            log.error("Redis hget error: {}", e.getMessage());
            redisAvailable = false;
            return null;
        }
    }

    public boolean hset(String key, String item, Object value) {
        if (!redisAvailable) return false;
        try {
            redisTemplate.opsForHash().put(key, item, value);
            return true;
        } catch (Exception e) {
            log.error("Redis hset error: {}", e.getMessage());
            redisAvailable = false;
            return false;
        }
    }

    public boolean hset(String key, String item, Object value, long time) {
        if (!redisAvailable) return false;
        try {
            if (time > 0) {
                expire(key, time);
            }
            redisTemplate.opsForHash().put(key, item, value);
            return true;
        } catch (Exception e) {
            log.error("Redis hset with time error: {}", e.getMessage());
            redisAvailable = false;
            return false;
        }
    }

    public void hdel(String key, Object... item) {
        if (!redisAvailable) return;
        try {
            redisTemplate.opsForHash().delete(key, item);
        } catch (Exception e) {
            log.error("Redis hdel error: {}", e.getMessage());
            redisAvailable = false;
        }
    }

    public boolean hHasKey(String key, String item) {
        if (!redisAvailable) return false;
        try {
            return redisTemplate.opsForHash().hasKey(key, item);
        } catch (Exception e) {
            log.error("Redis hHasKey error: {}", e.getMessage());
            redisAvailable = false;
            return false;
        }
    }

    public double hincr(String key, String item, double by) {
        if (!redisAvailable) return -1;
        try {
            return redisTemplate.opsForHash().increment(key, item, by);
        } catch (Exception e) {
            log.error("Redis hincr error: {}", e.getMessage());
            redisAvailable = false;
            return -1;
        }
    }

    public double hdecr(String key, String item, double by) {
        if (!redisAvailable) return -1;
        try {
            return redisTemplate.opsForHash().increment(key, item, -by);
        } catch (Exception e) {
            log.error("Redis hdecr error: {}", e.getMessage());
            redisAvailable = false;
            return -1;
        }
    }
}
