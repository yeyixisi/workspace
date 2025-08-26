package com.example.spsever.utils;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserSession {
    private String userId;
    private String simpleSessionId;
    private LocalDateTime createTime;
}
