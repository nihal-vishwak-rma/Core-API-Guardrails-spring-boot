package com.vansh.assignment.service;

public interface RedisService {

    public void validateBotComment(Long postId, Long botId, Long humanId);
}
