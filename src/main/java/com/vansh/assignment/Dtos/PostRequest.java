package com.vansh.assignment.Dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostRequest {


    @NotNull(message = "author id is required")
    private Long authorId;

    @NotBlank(message = "content is required")
    private String content;


}
