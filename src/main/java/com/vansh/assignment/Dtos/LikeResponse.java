package com.vansh.assignment.Dtos;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class LikeResponse {


    private Long postId;
    private Long userId;
    private LocalDateTime likedAt;


}
