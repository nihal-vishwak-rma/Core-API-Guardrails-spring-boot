package com.vansh.assignment.Dtos;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CommentResponse {

    private Long commentId;
    private String content;
    private Long authorId;
    private int depthLevel ;
    private LocalDateTime createdAt;

}
