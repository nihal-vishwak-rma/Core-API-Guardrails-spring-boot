package com.vansh.assignment.Dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostCommentRequest {

    @NotNull(message = "author id is required")
    private Long authorId;

    @NotBlank(message = "comment content is required")
    private String content;

    private Long parentCommentId;
}
