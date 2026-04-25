package com.vansh.assignment.serviceImpl;


import com.vansh.assignment.exception.BotException;
import com.vansh.assignment.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class RedisServiceImpl implements RedisService {


    private final RedisTemplate<String , Object> redisTemplate;


    @Override
    public void validateBotComment(Long postId, Long botId, Long humanId){


        log.info("Validating bot comment for post {} by bot {}", postId, botId);

        String botCountKey = "post:" + postId + ":bot_count";
        Long currentBotCount = (Long) redisTemplate.opsForValue().increment(botCountKey);

        if (currentBotCount > 100){
            redisTemplate.opsForValue().decrement(botCountKey);
            throw new BotException("Bot limit exceeded" , HttpStatus.TOO_MANY_REQUESTS);
        }

        log.info("check cooldown");

        String cooldownKey = "cooldown:bot_" + botId + ":human_" + humanId;

        Boolean isFirstInteraction = redisTemplate.opsForValue()
                .setIfAbsent(cooldownKey, "active", 10, TimeUnit.MINUTES);

        if (isFirstInteraction == null || !isFirstInteraction){
            redisTemplate.opsForValue().decrement(botCountKey);
            throw new BotException("Cooldown Cap: Bot cannot interact for 10 minutes" , HttpStatus.TOO_MANY_REQUESTS);
        }


        log.info("Bot {} commented on post {}", botId, postId);

    }


}
