package com.example.spsever.dto;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class JobDTO {
    String title;
    String description;
    LocalDateTime deadline;
    Integer courseId;
    String url;
}
