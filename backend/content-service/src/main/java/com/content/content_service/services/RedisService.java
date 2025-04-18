package com.content.content_service.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisService {
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final int REDIS_SPAM_GAP = 60;

    public boolean recordAccountReadNovel(String accountId, String novelId) {
        String key = "novel:read:" + accountId + ":" + novelId;

        // Check if the account has already read the novel

        if (redisTemplate.hasKey(key)) {
            return false; // Already read
        }

        // Record the read event with a TTL of REDIS_SPAM_GAP seconds
        redisTemplate.opsForValue().set(key, true, REDIS_SPAM_GAP);
        return true;
    }

}
