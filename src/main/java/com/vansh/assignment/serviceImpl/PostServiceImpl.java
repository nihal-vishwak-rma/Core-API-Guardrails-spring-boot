package com.vansh.assignment.serviceImpl;


import com.vansh.assignment.Dtos.*;
import com.vansh.assignment.entity.*;
import com.vansh.assignment.exception.*;
import com.vansh.assignment.repository.*;
import com.vansh.assignment.service.NotificationService;
import com.vansh.assignment.service.PostService;
import com.vansh.assignment.service.RedisService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final UserRepo userRepo;
    private final PostRepo postRepo;
    private final NotificationService notificationService;
    private final LikeRepo likeRepo;
    private final CommentRepo commentRepo;
    private final AuthorRepo authorRepo;
    private final RedisService redisService;
    private final RedisTemplate<String, Object> redisTemplate;


    @Override
    @Transactional
    public PostResponse createNewPost(PostRequest postRequest) {

        Author user = authorRepo.findById(postRequest.getAuthorId())
                .orElseThrow(() -> new AuthorNotFound("Author not found"));

        Post post = new Post();
        post.setAuthor(user);
        post.setContent(postRequest.getContent());

        Post savedPost = postRepo.save(post);

        redisTemplate.opsForValue().set("post:" + savedPost.getId() + ":virality_score", "0");
        redisTemplate.opsForValue().set("post:" + savedPost.getId() + ":bot_count", "0");

        return PostResponse.builder()
                .postId(savedPost.getId())
                .content(savedPost.getContent())
                .authorId(savedPost.getAuthor().getId())
                .createdAt(savedPost.getCreatedAt())
                .build();


    }




    @Transactional
    @Override
    public CommentResponse commentOnPost(Long postId, PostCommentRequest commentRequest) {

        Post post = postRepo.findById(postId)
                .orElseThrow(() -> new PostNotFound("Post not found with ID: " + postId));

        Author author = authorRepo.findById(commentRequest.getAuthorId())
                .orElseThrow(() -> new AuthorNotFound("Author not found with ID: " + commentRequest.getAuthorId()));


        int depthLevel = 1;

        Comment parentComment = null;

        if (commentRequest.getParentCommentId() != null){

            parentComment = commentRepo.findById(commentRequest.getParentCommentId())
                    .orElseThrow(() -> new CommentNotFound("Comment not found with ID: " + commentRequest.getParentCommentId()));

            if (parentComment.getDepthLevel() >= 20) {
                throw new CommentLimitException("Depth limit exceeded");
            }

            depthLevel = parentComment.getDepthLevel() + 1;

        }

        if (author instanceof Bot bot ){

            Long humanId = post.getAuthor().getId();

            redisService.validateBotComment(
                    postId,
                    bot.getId(),
                    humanId);

            redisTemplate.opsForValue().increment("post:" + postId +  ":virality_score", 1);

            notificationService.handleBotNotification(
                    humanId, bot.getName(), postId);
        }

        Comment newComment = new Comment();
        newComment.setContent(commentRequest.getContent());
        newComment.setDepthLevel(depthLevel);
        newComment.setPost(post);
        newComment.setAuthor(author);
        newComment.setParentComment(parentComment);

        Comment savedComment = commentRepo.save(newComment);

        if (author instanceof User){
            // human count +50
            redisTemplate.opsForValue().increment("post:" + postId + ":virality_score" , 50);
        }

        return CommentResponse.builder()
                .commentId(savedComment.getId())
                .authorId(author.getId())
                .content(savedComment.getContent())
                .depthLevel(savedComment.getDepthLevel())
                .createdAt(savedComment.getCreatedAt())
                .build();
    }



    @Transactional
    @Override
    public LikeResponse addLikeOnPost(Long postId , PostLikeRequest likeRequest){

        Post post = postRepo.findById(postId)
                .orElseThrow(() -> new PostNotFound("Post not found with ID: " + postId));

        User user = userRepo.findById(likeRequest.getAuthorId())
                .orElseThrow(() -> new UserNotFound("Author not found with ID: " + likeRequest.getAuthorId()));

        boolean alreadyLike = likeRepo.existsByUserAndPost(user, post);

        if (alreadyLike){
            log.error("Duplicate like detected for user {} on post {}", user.getId(), postId);
            throw new LikeException("User already liked this post");
        }

        Like like = new Like();
        like.setUser(user);
        like.setPost(post);

        likeRepo.save(like);

        redisTemplate.opsForValue()
                .increment("post:" + postId + ":virality_score", 20);


        return LikeResponse.builder()
                .postId(postId)
                .userId(user.getId())
                .likedAt(like.getCreatedAt())
                .build();

    }


}
