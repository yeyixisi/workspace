package com.example.spsever.domain;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 学生选课关系实体类
 */
@Data
public class StudentCourse {
    private Integer id;
    private Integer studentId;
    private Integer courseId;
    private LocalDateTime enrollTime; // 选课时间
    private Integer status; // 0-已选课 1-已退课 2-已完成
    private Double finalScore; // 最终成绩
    private String grade; // 等级
    
    // 关联信息
    private String studentName;
    private String studentUsername;
    private String courseName;
    private String courseDescription;
    private String teacherName;
    private LocalDateTime courseStartTime;
    private LocalDateTime courseEndTime;
    
    // 格式化时间方法
    public String getFormattedEnrollTime() {
        if (this.enrollTime == null) return null;
        return enrollTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    // 获取状态名称
    public String getStatusName() {
        switch (this.status) {
            case 0: return "已选课";
            case 1: return "已退课";
            case 2: return "已完成";
            default: return "未知状态";
        }
    }
}
