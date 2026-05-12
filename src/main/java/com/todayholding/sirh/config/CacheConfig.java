package com.todayholding.sirh.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;
import java.util.Map;

/**
 * Configuration du cache avec Redis.
 * Permet de mettre en cache les données fréquemment accédées pour améliorer les performances.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Value("${spring.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.redis.port:6379}")
    private int redisPort;

    @Value("${spring.redis.password:}")
    private String redisPassword;

    @Value("${spring.redis.timeout:5000}")
    private long redisTimeout;

    /**
     * Configuration de la connexion Redis.
     */
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration configuration = new RedisStandaloneConfiguration();
        configuration.setHostName(redisHost);
        configuration.setPort(redisPort);
        if (!redisPassword.isEmpty()) {
            configuration.setPassword(redisPassword);
        }

        LettuceConnectionFactory factory = new LettuceConnectionFactory(configuration);
        factory.setShareNativeConnection(false);
        factory.setTimeout(redisTimeout); // ✔
        return factory;
    }

    /**
     * Configuration du gestionnaire de cache Redis.
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30)) // Durée de vie par défaut: 30 minutes
                .disableCachingNullValues()
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(
                                new GenericJackson2JsonRedisSerializer()
                        )
                );

        // Configuration spécifique pour certains caches
        RedisCacheConfiguration employeesConfig = config.entryTtl(Duration.ofMinutes(10));
        RedisCacheConfiguration departmentsConfig = config.entryTtl(Duration.ofMinutes(15));
        RedisCacheConfiguration settingsConfig = config.entryTtl(Duration.ofHours(1));

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(config)
                .withInitialCacheConfigurations(Map.of(
                        "employees", employeesConfig,
                        "departments", departmentsConfig,
                        "settings", settingsConfig,
                        "users", config.entryTtl(Duration.ofMinutes(5)),
                        "roles", config.entryTtl(Duration.ofMinutes(20))
                ))
                .build();
    }
}