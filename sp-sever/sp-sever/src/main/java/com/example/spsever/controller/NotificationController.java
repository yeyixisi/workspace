package com.example.spsever.controller;

import com.example.spsever.dto.NotificationDTO;
import com.example.spsever.service.NotificationService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 通知控制器
 */
@Slf4j
@RestController
@RequestMapping("/notification")
public class NotificationController {
    
    @Resource
    private NotificationService notificationService;
    
    /**
     * 获取用户通知列表
     */
    @PostMapping("/list")
    public Map<String, Object> getUserNotifications() throws Exception {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return notificationService.getUserNotifications(username);
    }
    
    /**
     * 获取未读通知
     */
    @PostMapping("/unread")
    public Map<String, Object> getUnreadNotifications() throws Exception {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return notificationService.getUnreadNotifications(username);
    }
    
    /**
     * 标记通知为已读
     */
    @PostMapping("/read")
    public Map<String, Object> markAsRead(@RequestBody Map<String, Object> data) throws Exception {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer notificationId = (Integer) data.get("notificationId");
        
        return notificationService.markAsRead(notificationId, username);
    }
    
    /**
     * 标记所有通知为已读
     */
    @PostMapping("/readAll")
    public Map<String, Object> markAllAsRead() throws Exception {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return notificationService.markAllAsRead(username);
    }
    
    /**
     * 删除通知
     */
    @PostMapping("/delete")
    public Map<String, Object> deleteNotification(@RequestBody Map<String, Object> data) throws Exception {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer notificationId = (Integer) data.get("notificationId");
        
        return notificationService.deleteNotification(notificationId, username);
    }
    
    /**
     * 发送系统通知（管理员）
     */
    @PreAuthorize("hasRole('Admin')")
    @PostMapping("/system/send")
    public Map<String, Object> sendSystemNotification(@RequestBody Map<String, Object> data) throws Exception {
        String title = (String) data.get("title");
        String content = (String) data.get("content");
        
        return notificationService.sendSystemNotification(title, content);
    }
    
    /**
     * 发送课程通知（教师）
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping("/course/send")
    public Map<String, Object> sendCourseNotification(@RequestBody Map<String, Object> data) throws Exception {
        Integer courseId = (Integer) data.get("courseId");
        String title = (String) data.get("title");
        String content = (String) data.get("content");
        
        return notificationService.sendCourseNotification(courseId, title, content);
    }
    
    /**
     * 获取通知统计
     */
    @PostMapping("/statistics")
    public Map<String, Object> getNotificationStatistics() throws Exception {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return notificationService.getNotificationStatistics(username);
    }
    
    /**
     * 清理过期通知（管理员）
     */
    @PreAuthorize("hasRole('Admin')")
    @PostMapping("/clean")
    public Map<String, Object> cleanExpiredNotifications(@RequestBody Map<String, Object> data) throws Exception {
        Integer days = data.get("days") != null ? (Integer) data.get("days") : 30;
        return notificationService.cleanExpiredNotifications(days);
    }
}
