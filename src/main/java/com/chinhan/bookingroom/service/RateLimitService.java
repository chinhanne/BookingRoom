package com.chinhan.bookingroom.service;

import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.distributed.BucketProxy;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class RateLimitService {
    BucketConfiguration loginBucket;
    BucketConfiguration ipBucket;
    BucketConfiguration userBucket;
    BucketConfiguration loginOauthBucket;
    ProxyManager<String> proxyManager;

    @Autowired
    public RateLimitService(
            @Qualifier("loginBucketConfig") BucketConfiguration loginBucket,
            @Qualifier("ipBucketConfig") BucketConfiguration ipBucket,
            @Qualifier("userBucketConfig") BucketConfiguration userBucket,
            @Qualifier("OauthBucketConfig") BucketConfiguration loginOauthBucket,
            ProxyManager<String> proxyManager
    ) {
        this.loginBucket = loginBucket;
        this.ipBucket = ipBucket;
        this.userBucket = userBucket;
        this.loginOauthBucket = loginOauthBucket;
        this.proxyManager = proxyManager;
    }

    public boolean allowLogin(String ip) throws InterruptedException {
        BucketProxy bucket = proxyManager.getProxy(
                "login:" + ip,
                () -> loginBucket
        );

        return bucket.tryConsume(1);
    }

    public boolean allowLoginOauth(String ip) throws InterruptedException {
        BucketProxy bucket = proxyManager.getProxy(
                "loginOauth:" + ip,
                () -> loginOauthBucket
        );

        return bucket.tryConsume(1);
    }

    public boolean allowByIp(String ip) throws InterruptedException {
        BucketProxy bucket = proxyManager.getProxy(
                "ip:" + ip,
                () -> ipBucket
        );

        return bucket.tryConsume(1);
    }

    public boolean allowByUserId(String userId) throws InterruptedException {
        BucketProxy bucket = proxyManager.getProxy(
                "userId:" + userId,
                () -> userBucket
        );

        return bucket.tryConsume(1);
    }

}
