package com.vansh.assignment.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Slf4j
@RequiredArgsConstructor
@Component
public class NotificationSweeper {


    private final RedisTemplate<String , Object> redisTemplate;


    @Scheduled(fixedRate = 300000)
    public void sweepNotifications(){

        log.info("Starting CRON Sweeper task...");

        Set<String> pendingKeys = redisTemplate.keys("user:*:pending_notifs");

        if (pendingKeys == null || pendingKeys.isEmpty()){
            log.info("No pending notifications found");
            return;
        }

        for (String pendingKey : pendingKeys){


            List<Object> notifications = redisTemplate.opsForList().range(pendingKey, 0, -1);

            if (notifications == null || notifications.isEmpty()) continue;

            int count = notifications.size();

            String firstName =  (String ) notifications.get(0);

            if (count == 1){
                log.info("Summarized Push Notification: {}", firstName);
            }else{
                log.info("Summarized Push Notification: {} and {} others interacted with your posts.",
                        firstName, count - 1);
            }

            redisTemplate.delete(pendingKey);
            log.info("Cleared notifications for key: {}", pendingKey);

        }

    }

}
