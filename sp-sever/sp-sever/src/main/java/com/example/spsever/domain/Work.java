package com.example.spsever.domain;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 作业实体类
 */
@Data
public class Work {
    private Integer workId;
    private Integer courseId;
    private Integer teacherId;
    private String title;
    private String description;
    private LocalDateTime deadline;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer status; // 0-未发布 1-已发布 2-已结束
    private Integer maxScore; // 最大分数
    private String attachments; // 附件列表，JSON格式存储
    
    // 课程信息
    private String courseName;
    private String teacherName;
    
    // 格式化时间方法
    public String getFormattedDeadline() {
        if (this.deadline == null) return null;
        return deadline.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    public String getFormattedCreateTime() {
        if (this.createTime == null) return null;
        return createTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    public String getFormattedUpdateTime() {
        if (this.updateTime == null) return null;
        return updateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
