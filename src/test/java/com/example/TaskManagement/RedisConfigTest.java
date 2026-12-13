package com.example.TaskManagement;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class RedisConfigTest {

    @Test
    void redisConfigConstructorTest() {
        RedisConfig config = new RedisConfig();

        assertNotNull(config);
    }

    @Test
    void cacheManagerCreationTest() {

        RedisConnectionFactory connectionFactory =
                mock(RedisConnectionFactory.class);

        RedisConfig config = new RedisConfig();

        RedisCacheManager cacheManager =
                config.cacheManager(connectionFactory);

        assertNotNull(cacheManager);
        assertNotNull(cacheManager.getCache("tasks"));
    }
}
