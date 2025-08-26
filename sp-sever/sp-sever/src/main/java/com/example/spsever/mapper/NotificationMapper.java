package com.example.spsever.mapper;

import com.example.spsever.domain.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 通知Mapper接口
 */
@Mapper
public interface NotificationMapper {
    
    /**
     * 创建通知
     */
    int insertNotification(Notification notification);
    
    /**
     * 根据ID获取通知
     */
    Notification getNotificationById(@Param("notificationId") Integer notificationId);
    
    /**
     * 根据用户ID获取通知列表
     */
    List<Notification> getNotificationsByUser(@Param("userId") Integer userId);
    
    /**
     * 获取未读通知
     */
    List<Notification> getUnreadNotifications(@Param("userId") Integer userId);
    
    /**
     * 标记通知为已读
     */
    int markAsRead(@Param("notificationId") Integer notificationId);
    
    /**
     * 批量标记为已读
     */
    int markAllAsRead(@Param("userId") Integer userId);
    
    /**
     * 删除通知
     */
    int deleteNotification(@Param("notificationId") Integer notificationId);
    
    /**
     * 根据类型获取通知
     */
    List<Notification> getNotificationsByType(@Param("userId") Integer userId,
                                             @Param("type") Integer type);
    
    /**
     * 统计未读通知数量
     */
    int countUnreadNotifications(@Param("userId") Integer userId);
    
    /**
     * 批量创建通知（给多个用户）
     */
    int batchInsertNotifications(@Param("notifications") List<Notification> notifications);
    
    /**
     * 清理过期通知
     */
    int deleteExpiredNotifications(@Param("days") Integer days);
}
