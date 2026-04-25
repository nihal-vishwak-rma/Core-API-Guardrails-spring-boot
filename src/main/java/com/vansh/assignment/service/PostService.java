package com.vansh.assignment.service;

import com.vansh.assignment.Dtos.*;

public interface PostService {

    public PostResponse createNewPost(PostRequest postRequest);

    public CommentResponse commentOnPost(Long postId, PostCommentRequest commentRequest);

    public LikeResponse addLikeOnPost(Long postId , PostLikeRequest likeRequest);



}
