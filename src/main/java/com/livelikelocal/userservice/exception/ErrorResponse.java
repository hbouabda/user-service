package com.livelikelocal.userservice.exception;

import lombok.Data;

@Data
public class ErrorResponse {
    private boolean success;
    private String message;
    
    public ErrorResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
}