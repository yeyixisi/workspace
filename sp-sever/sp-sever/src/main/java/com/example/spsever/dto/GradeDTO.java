package com.example.spsever.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 成绩数据传输对象
 */
@Data
public class GradeDTO {
    private Integer gradeId;
    private Integer studentId;
    private Integer courseId;
    private Integer workId;
    private Integer score;
    private Integer maxScore;
    private String feedback;
    private LocalDateTime gradeTime;
    
    // 关联信息
    private String studentName;
    private String studentUsername;
    private String courseName;
    private String workTitle;
    private String graderName;
    private Double scoreRate;
    private String grade;
}
