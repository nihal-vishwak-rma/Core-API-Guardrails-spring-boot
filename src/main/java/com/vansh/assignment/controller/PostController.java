package com.vansh.assignment.controller;


import com.vansh.assignment.Dtos.*;
import com.vansh.assignment.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("posts")
public class PostController {

    private final PostService postService;

    @PostMapping("/post")
    public ResponseEntity<ApiResponse<PostResponse>> createNewPost(@Valid @RequestBody PostRequest postRequest){

        PostResponse postResponse = postService.createNewPost(postRequest);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(postResponse , "post create successfully" , true));
    }



    @PostMapping("/{postId}/comments")
    public ResponseEntity<?> addCommentOnPost(@PathVariable Long postId , @Valid @RequestBody PostCommentRequest commentRequest){

        CommentResponse commentResponse = postService.commentOnPost(postId , commentRequest);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(commentResponse , "comment added successfully" , true));
    }



    @PostMapping("/{postId}/like")
    public ResponseEntity<?> addLikeOnPost(@PathVariable Long postId , @Valid @RequestBody PostLikeRequest likeRequest){

        LikeResponse likeResponse = postService.addLikeOnPost(postId , likeRequest);

        return ResponseEntity.ok().body(new ApiResponse<>(likeResponse , "like added successfully" , true));
    }



}
