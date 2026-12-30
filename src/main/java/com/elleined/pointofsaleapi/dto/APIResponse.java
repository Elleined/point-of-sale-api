package com.elleined.pointofsaleapi.dto;


import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Data
public class APIResponse {
    private final HttpStatus status;
    private final String message;
    private final LocalDateTime timeStamp;

    public APIResponse(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
        this.timeStamp = LocalDateTime.now(ZoneId.systemDefault());
    }
}