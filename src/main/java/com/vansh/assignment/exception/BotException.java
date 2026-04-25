package com.vansh.assignment.exception;

import org.springframework.http.HttpStatus;

public class BotException extends RuntimeException {

    private final HttpStatus status;

    public BotException(String message , HttpStatus status) {
        this.status = status;
        super(message);
    }

    public HttpStatus getStatus() {
        return status;
    }
}
