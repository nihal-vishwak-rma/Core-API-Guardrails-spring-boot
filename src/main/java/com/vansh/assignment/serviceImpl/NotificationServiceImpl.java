package com.vansh.assignment.serviceImpl;

import com.vansh.assignment.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationServiceImpl  implements NotificationService {

    private final RedisTemplate<String , Object> redisTemplate;


    @Override
    public void handleBotNotification(Long userId , String botName , Long postId) {

        String cooldownKey = "user:" + userId + ":notify_cooldown";
        String pendingKey = "user:" + userId + ":pending_notifs";

        Boolean isFirst = redisTemplate.opsForValue()
                .setIfAbsent(cooldownKey, "1", 15, TimeUnit.MINUTES);

        if (Boolean.TRUE.equals(isFirst)) {
            log.info("Push Notification Sent to User: {} for post {}", userId, postId);
        } else {
            redisTemplate.opsForList().rightPush(
                    pendingKey,
                    botName + " replied to your post " + postId
            );
            log.info("Notification queued for user {}", userId);
        }


    }



}
