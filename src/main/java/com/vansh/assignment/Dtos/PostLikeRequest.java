package com.vansh.assignment.Dtos;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostLikeRequest {

    @NotNull(message = "author id is required")
    private Long authorId;

}
