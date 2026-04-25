package com.vansh.assignment.exception;

import com.vansh.assignment.Dtos.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalException {




    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> genericException(Exception ex) {
        log.error("Unexpected error: ", ex);
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(null, ex.getMessage(), false));
    }


    @ExceptionHandler(AuthorNotFound.class)
    public ResponseEntity<ApiResponse<Object>> authorNotFound(AuthorNotFound ex){

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(null , ex.getMessage() , false));
    }

    @ExceptionHandler(UserNotFound.class)
    public ResponseEntity<ApiResponse<Object>> userNotFound(UserNotFound ex){

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(null , ex.getMessage() , false));
    }

    @ExceptionHandler( BotException.class)
    public ResponseEntity<ApiResponse<Object>> botException(BotException ex){

        return ResponseEntity.status(ex.getStatus()).body(new ApiResponse<>(null , ex.getMessage() , false));
    }

    @ExceptionHandler(CommentNotFound.class)
    public ResponseEntity<ApiResponse<Object>> commentNotFound(CommentNotFound ex){

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(null , ex.getMessage() , false));
    }

    @ExceptionHandler( PostNotFound.class)
    public ResponseEntity<ApiResponse<Object>> postNoFound(PostNotFound ex){

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(null , ex.getMessage() , false));
    }


    @ExceptionHandler(LikeException.class)
    public ResponseEntity<ApiResponse<Object>> likeException(LikeException ex){

        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse<>(null , ex.getMessage() , false));
    }


    @ExceptionHandler( CommentLimitException.class)
    public ResponseEntity<ApiResponse<Object>> commentLimitException(CommentLimitException ex){

        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(new ApiResponse<>(null , ex.getMessage() , false));
    }


}
