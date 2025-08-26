package com.example.spsever.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 作业提交数据传输对象
 */
@Data
public class WorkSubmissionDTO {
    private Integer submissionId;
    private Integer workId;
    private String content;
    private List<String> attachments;
    private Integer score;
    private String feedback;
    
    // 用于查询
    private String studentUsername;
    private String workTitle;
    private String courseName;
    private LocalDateTime deadline;
    private LocalDateTime submitTime;
}
