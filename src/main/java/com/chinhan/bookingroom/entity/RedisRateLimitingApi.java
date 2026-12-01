package com.chinhan.bookingroom.entity;

import jakarta.persistence.Id;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RedisHash("rate_limiting")
public class RedisRateLimitingApi {
    @Id
    String id;

    long count;
    @TimeToLive
    long start_time;
}
