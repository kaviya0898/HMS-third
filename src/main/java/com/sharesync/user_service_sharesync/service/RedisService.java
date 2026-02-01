package com.sharesync.user_service_sharesync.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RedisService {

    private static final Logger logger = LoggerFactory.getLogger(RedisService.class);

    private final StringRedisTemplate stringRedisTemplate;

    public RedisService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void storeOtp(String userMailId, String otp) {
        logger.info("Received user mailId and otp in redis layer is:{},{}", userMailId, otp);
        stringRedisTemplate.opsForValue().set(userMailId, otp, Duration.ofSeconds(60));
        logger.info("Otp is stored in redis for 5 minutes");
    }

    public void storeMailId(String uuid, String userMailId) {
        stringRedisTemplate.opsForValue().set(uuid,userMailId);
    }

    public String findMailId(String uuid)
    {
        return stringRedisTemplate.opsForValue().get(uuid);
    }

    public void deleteOtp(String mailId) {
        stringRedisTemplate.delete(mailId);
    }

    public String findOtp(String mailId) {
        return stringRedisTemplate.opsForValue().get(mailId);
    }
}
