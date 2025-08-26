package com.example.spsever.domain;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 通知实体类
 */
@Data
public class Notification {
    private Integer notificationId;
    private Integer userId;
    private String title;
    private String content;
    private Integer type; // 1-系统通知 2-课程通知 3-作业通知 4-成绩通知
    private Integer relatedId; // 关联ID（课程ID、作业ID等）
    private String relatedType; // 关联类型（course、work、grade等）
    private Integer isRead; // 0-未读 1-已读
    private LocalDateTime createTime;
    private LocalDateTime readTime;
    
    // 关联信息
    private String username;
    private String senderName;
    
    // 格式化时间方法
    public String getFormattedCreateTime() {
        if (this.createTime == null) return null;
        return createTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    public String getFormattedReadTime() {
        if (this.readTime == null) return null;
        return readTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    // 获取通知类型名称
    public String getTypeName() {
        switch (this.type) {
            case 1: return "系统通知";
            case 2: return "课程通知";
            case 3: return "作业通知";
            case 4: return "成绩通知";
            default: return "未知类型";
        }
    }
}
