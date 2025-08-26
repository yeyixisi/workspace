package com.example.spsever.domain;


import lombok.Data;


import java.util.Map;

@Data
public class Message  {
    private String toUsername;
    private String message;
    private String fromUsername;
}
