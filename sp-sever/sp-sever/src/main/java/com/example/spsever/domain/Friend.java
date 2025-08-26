package com.example.spsever.domain;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class Friend {
    private Integer requester_id;
    private Integer acceptor_id;
    private LocalDateTime established_at;
    private Boolean bi_directional;
}
