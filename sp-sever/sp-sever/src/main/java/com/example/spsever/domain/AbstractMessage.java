package com.example.spsever.domain;

import lombok.Data;

@Data
public class AbstractMessage {
    private String appCode;
    private String topic;
    private Message messageData;
}
