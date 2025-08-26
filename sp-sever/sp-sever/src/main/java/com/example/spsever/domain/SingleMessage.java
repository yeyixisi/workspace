package com.example.spsever.domain;

import lombok.Data;

import java.util.List;

@Data
public class SingleMessage extends AbstractMessage {
    private List<String> userIds;
}
