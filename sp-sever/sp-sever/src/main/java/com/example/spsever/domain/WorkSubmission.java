package com.example.spsever.domain;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 作业提交实体类
 */
@Data
public class WorkSubmission {
    private Integer submissionId;
    private Integer workId;
    private Integer studentId;
    private String content;
    private String attachments; // 附件列表，JSON格式存储
    private LocalDateTime submitTime;
    private LocalDateTime updateTime;
    private Integer score; // 得分
    private String feedback; // 教师反馈
    private LocalDateTime gradeTime; // 批改时间
    private Integer status; // 0-未提交 1-已提交 2-已批改 3-已延期
    
    // 关联信息
    private String workTitle;
    private String studentName;
    private String studentUsername;
    private String courseName;
    private LocalDateTime deadline;
    
    // 格式化时间方法
    public String getFormattedSubmitTime() {
        if (this.submitTime == null) return null;
        return submitTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    public String getFormattedUpdateTime() {
        if (this.updateTime == null) return null;
        return updateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    public String getFormattedGradeTime() {
        if (this.gradeTime == null) return null;
        return gradeTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    public String getFormattedDeadline() {
        if (this.deadline == null) return null;
        return deadline.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    // 判断是否逾期
    public boolean isOverdue() {
        if (deadline == null || submitTime == null) return false;
        return submitTime.isAfter(deadline);
    }
}
