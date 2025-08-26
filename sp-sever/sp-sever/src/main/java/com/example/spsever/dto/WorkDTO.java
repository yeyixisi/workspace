package com.example.spsever.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 作业数据传输对象
 */
@Data
public class WorkDTO {
    private Integer workId;
    private Integer courseId;
    private String title;
    private String description;
    private LocalDateTime deadline;
    private Integer maxScore;
    private List<String> attachments;
    
    // 用于创建作业
    private String courseName;
    private String teacherName;
}
