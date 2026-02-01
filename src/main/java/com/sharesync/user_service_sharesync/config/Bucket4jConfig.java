package com.sharesync.user_service_sharesync.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class Bucket4jConfig {

    private final Map<String, Bucket> otpGenerationBucket= new ConcurrentHashMap<>();
    private final Map<String, Bucket> wrongotpBuckets= new ConcurrentHashMap<>();
    private final Map<String, Bucket> wrongPasswordBuckets= new ConcurrentHashMap<>();

    @Bean
    public Map<String,Bucket> otpGenerationBuckets()
    {
        return otpGenerationBucket;
    }
    @Bean
    public Map<String,Bucket> wrongOtpBuckets()
    {
        return wrongotpBuckets;
    }
    @Bean
    public Map<String,Bucket> wrongPasswordBuckets()
    {
        return wrongPasswordBuckets;
    }

    public Bucket resolveOtpgenerationBucket(String identifier)
    {
        return otpGenerationBucket.computeIfAbsent(identifier,this::newOtpGenerationBucket);
    }

    private Bucket newOtpGenerationBucket(String identifier)
    {
        Bandwidth limit = Bandwidth.classic(3, Refill.intervally(3, Duration.ofMinutes(5)));
        return Bucket.builder().addLimit(limit).build();
    }

    public Bucket resolveWrongOtpBucket(String identifier)
    {
        return wrongotpBuckets.computeIfAbsent(identifier,this::newWrongOtpBucket);
    }

    private Bucket newWrongOtpBucket(String s)
    {
        Bandwidth limit = Bandwidth.classic(5, Refill.intervally(5, Duration.ofMinutes(5)));
        return Bucket.builder().addLimit(limit).build();
    }

    public Bucket resolveWrongPasswordBucket(String identifier)
    {
        return wrongPasswordBuckets.computeIfAbsent(identifier,this::newWrongPasswordBucket);
    }

    private Bucket newWrongPasswordBucket(String s) {
        Bandwidth limit = Bandwidth.classic(3, Refill.intervally(3, Duration.ofDays(1)));
        return Bucket.builder().addLimit(limit).build();
    }
}
