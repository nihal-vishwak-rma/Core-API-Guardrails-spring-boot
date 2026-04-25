package com.vansh.assignment.exception;

public class CommentLimitException extends RuntimeException {
  public CommentLimitException(String message) {
    super(message);
  }
}
