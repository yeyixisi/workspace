package com.example.spsever.service;

import com.example.spsever.dto.NotificationDTO;

import java.util.List;
import java.util.Map;

/**
 * 通知服务接口
 */
public interface NotificationService {
    
    /**
     * 创建通知
     */
    Map<String, Object> createNotification(NotificationDTO notificationDTO) throws Exception;
    
    /**
     * 获取用户通知列表
     */
    Map<String, Object> getUserNotifications(String username) throws Exception;
    
    /**
     * 获取未读通知
     */
    Map<String, Object> getUnreadNotifications(String username) throws Exception;
    
    /**
     * 标记通知为已读
     */
    Map<String, Object> markAsRead(Integer notificationId, String username) throws Exception;
    
    /**
     * 标记所有通知为已读
     */
    Map<String, Object> markAllAsRead(String username) throws Exception;
    
    /**
     * 删除通知
     */
    Map<String, Object> deleteNotification(Integer notificationId, String username) throws Exception;
    
    /**
     * 发送系统通知给所有用户
     */
    Map<String, Object> sendSystemNotification(String title, String content) throws Exception;
    
    /**
     * 发送课程通知给选课学生
     */
    Map<String, Object> sendCourseNotification(Integer courseId, String title, String content) throws Exception;
    
    /**
     * 发送作业通知
     */
    Map<String, Object> sendWorkNotification(Integer workId, String title, String content) throws Exception;
    
    /**
     * 发送成绩通知
     */
    Map<String, Object> sendGradeNotification(Integer gradeId, String studentName) throws Exception;
    
    /**
     * 获取通知统计
     */
    Map<String, Object> getNotificationStatistics(String username) throws Exception;
    
    /**
     * 清理过期通知
     */
    Map<String, Object> cleanExpiredNotifications(Integer days) throws Exception;
}
