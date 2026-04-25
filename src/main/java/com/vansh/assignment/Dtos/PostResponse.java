package com.vansh.assignment.Dtos;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PostResponse {

    private Long postId;
    private String content;
    private Long authorId;
    private LocalDateTime createdAt;
}
