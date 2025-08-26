package com.example.spsever.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 通知数据传输对象
 */
@Data
public class NotificationDTO {
    private Integer notificationId;
    private Integer userId;
    private String title;
    private String content;
    private Integer type;
    private Integer relatedId;
    private String relatedType;
    private Integer isRead;
    private LocalDateTime createTime;
    
    // 关联信息
    private String username;
    private String senderName;
    private String typeName;
}
