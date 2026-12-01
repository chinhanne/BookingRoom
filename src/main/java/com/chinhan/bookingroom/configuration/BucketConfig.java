package com.chinhan.bookingroom.configuration;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.Refill;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager;
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.codec.ByteArrayCodec;
import io.lettuce.core.codec.RedisCodec;
import io.lettuce.core.codec.StringCodec;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class BucketConfig {

    @Bean
    public RedisClient redisClient(){
        return RedisClient.create("redis://localhost:6379");
    }

    @Bean
    public ProxyManager<String> proxyManager(RedisClient redisClient) {

        StatefulRedisConnection<String, byte[]> connection =
                redisClient.connect(RedisCodec.of(
                        StringCodec.UTF8,
                        ByteArrayCodec.INSTANCE
                ));

        return LettuceBasedProxyManager
                .builderFor(connection)
                .build();
    }

    @Bean
    public BucketConfiguration loginBucketConfig() {
        return BucketConfiguration.builder()
                .addLimit(Bandwidth.classic(
                        5,
                        Refill.intervally(5, Duration.ofMinutes(1))
                ))
                .build();
    }

    @Bean
    public BucketConfiguration OauthBucketConfig() {
        return BucketConfiguration.builder()
                .addLimit(Bandwidth.classic(
                        15,
                        Refill.intervally(15, Duration.ofMinutes(1))
                ))
                .build();
    }

    @Bean
    public BucketConfiguration ipBucketConfig() {
        return BucketConfiguration.builder()
                .addLimit(Bandwidth.classic(
                        30,
                        Refill.intervally(30, Duration.ofMinutes(1))
                ))
                .build();
    }

    @Bean
    public BucketConfiguration userBucketConfig() {
        return BucketConfiguration.builder()
                .addLimit(Bandwidth.classic(
                        100,
                        Refill.intervally(100, Duration.ofMinutes(1))
                ))
                .build();
    }
}
