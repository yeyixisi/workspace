package com.example.spsever.domain;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 成绩实体类
 */
@Data
public class Grade {
    private Integer gradeId;
    private Integer studentId;
    private Integer courseId;
    private Integer workId;
    private Integer score;
    private Integer maxScore;
    private String feedback;
    private LocalDateTime gradeTime;
    private Integer graderId; // 批改者ID
    
    // 关联信息
    private String studentName;
    private String studentUsername;
    private String courseName;
    private String workTitle;
    private String graderName;
    
    // 格式化时间方法
    public String getFormattedGradeTime() {
        if (this.gradeTime == null) return null;
        return gradeTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    // 计算得分率
    public Double getScoreRate() {
        if (maxScore == null || maxScore == 0) return 0.0;
        return (double) score / maxScore * 100;
    }
    
    // 获取等级
    public String getGrade() {
        Double rate = getScoreRate();
        if (rate >= 90) return "A";
        else if (rate >= 80) return "B";
        else if (rate >= 70) return "C";
        else if (rate >= 60) return "D";
        else return "F";
    }
}
