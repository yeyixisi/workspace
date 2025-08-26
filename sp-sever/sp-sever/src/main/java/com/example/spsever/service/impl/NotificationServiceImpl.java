package com.example.spsever.service.impl;

import com.example.spsever.domain.Notification;
import com.example.spsever.dto.NotificationDTO;
import com.example.spsever.mapper.*;
import com.example.spsever.service.NotificationService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class NotificationServiceImpl implements NotificationService {

    @Resource
    private NotificationMapper notificationMapper;
    
    @Resource
    private UserMapper userMapper;
    
    @Resource
    private CourseMapper courseMapper;
    
    @Resource
    private WorkMapper workMapper;
    
    @Resource
    private StudentCourseMapper studentCourseMapper;

    @Override
    @Transactional
    public Map<String, Object> createNotification(NotificationDTO notificationDTO) throws Exception {
        try {
            Notification notification = new Notification();
            notification.setUserId(notificationDTO.getUserId());
            notification.setTitle(notificationDTO.getTitle());
            notification.setContent(notificationDTO.getContent());
            notification.setType(notificationDTO.getType());
            notification.setRelatedId(notificationDTO.getRelatedId());
            notification.setRelatedType(notificationDTO.getRelatedType());
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());
            
            int result = notificationMapper.insertNotification(notification);
            if (result > 0) {
                return Map.of(
                    "code", 200,
                    "msg", "通知创建成功",
                    "data", notification
                );
            } else {
                return Map.of("code", 500, "msg", "通知创建失败");
            }
            
        } catch (Exception e) {
            log.error("创建通知失败", e);
            throw new Exception("创建通知失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getUserNotifications(String username) throws Exception {
        try {
            var user = userMapper.getUserByUsername(username);
            if (user == null) {
                return Map.of("code", 404, "msg", "用户不存在");
            }
            
            List<Notification> notifications = notificationMapper.getNotificationsByUser(user.getUser_id());
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", notifications
            );
            
        } catch (Exception e) {
            log.error("获取用户通知失败", e);
            throw new Exception("获取用户通知失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getUnreadNotifications(String username) throws Exception {
        try {
            var user = userMapper.getUserByUsername(username);
            if (user == null) {
                return Map.of("code", 404, "msg", "用户不存在");
            }
            
            List<Notification> notifications = notificationMapper.getUnreadNotifications(user.getUser_id());
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", notifications
            );
            
        } catch (Exception e) {
            log.error("获取未读通知失败", e);
            throw new Exception("获取未读通知失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> markAsRead(Integer notificationId, String username) throws Exception {
        try {
            var user = userMapper.getUserByUsername(username);
            Notification notification = notificationMapper.getNotificationById(notificationId);
            
            if (notification == null) {
                return Map.of("code", 404, "msg", "通知不存在");
            }
            
            if (!notification.getUserId().equals(user.getUser_id())) {
                return Map.of("code", 403, "msg", "您没有权限操作此通知");
            }
            
            int result = notificationMapper.markAsRead(notificationId);
            if (result > 0) {
                return Map.of("code", 200, "msg", "标记成功");
            } else {
                return Map.of("code", 500, "msg", "标记失败");
            }
            
        } catch (Exception e) {
            log.error("标记通知失败", e);
            throw new Exception("标记通知失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> markAllAsRead(String username) throws Exception {
        try {
            var user = userMapper.getUserByUsername(username);
            if (user == null) {
                return Map.of("code", 404, "msg", "用户不存在");
            }
            
            int result = notificationMapper.markAllAsRead(user.getUser_id());
            
            return Map.of(
                "code", 200,
                "msg", "全部标记成功",
                "data", Map.of("updatedCount", result)
            );
            
        } catch (Exception e) {
            log.error("全部标记失败", e);
            throw new Exception("全部标记失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> deleteNotification(Integer notificationId, String username) throws Exception {
        try {
            var user = userMapper.getUserByUsername(username);
            Notification notification = notificationMapper.getNotificationById(notificationId);
            
            if (notification == null) {
                return Map.of("code", 404, "msg", "通知不存在");
            }
            
            if (!notification.getUserId().equals(user.getUser_id())) {
                return Map.of("code", 403, "msg", "您没有权限删除此通知");
            }
            
            int result = notificationMapper.deleteNotification(notificationId);
            if (result > 0) {
                return Map.of("code", 200, "msg", "删除成功");
            } else {
                return Map.of("code", 500, "msg", "删除失败");
            }
            
        } catch (Exception e) {
            log.error("删除通知失败", e);
            throw new Exception("删除通知失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> sendSystemNotification(String title, String content) throws Exception {
        try {
            // 获取所有用户
            List<Integer> userIds = userMapper.getAllUserIds();
            
            List<Notification> notifications = new ArrayList<>();
            for (Integer userId : userIds) {
                Notification notification = new Notification();
                notification.setUserId(userId);
                notification.setTitle(title);
                notification.setContent(content);
                notification.setType(1); // 系统通知
                notification.setIsRead(0);
                notification.setCreateTime(LocalDateTime.now());
                notifications.add(notification);
            }
            
            int result = notificationMapper.batchInsertNotifications(notifications);
            
            return Map.of(
                "code", 200,
                "msg", "系统通知发送成功",
                "data", Map.of("sentCount", result)
            );
            
        } catch (Exception e) {
            log.error("发送系统通知失败", e);
            throw new Exception("发送系统通知失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> sendCourseNotification(Integer courseId, String title, String content) throws Exception {
        try {
            // 获取选择此课程的所有学生
            List<Integer> studentIds = studentCourseMapper.getStudentIdsByCourse(courseId);
            
            List<Notification> notifications = new ArrayList<>();
            for (Integer studentId : studentIds) {
                Notification notification = new Notification();
                notification.setUserId(studentId);
                notification.setTitle(title);
                notification.setContent(content);
                notification.setType(2); // 课程通知
                notification.setRelatedId(courseId);
                notification.setRelatedType("course");
                notification.setIsRead(0);
                notification.setCreateTime(LocalDateTime.now());
                notifications.add(notification);
            }
            
            if (!notifications.isEmpty()) {
                int result = notificationMapper.batchInsertNotifications(notifications);
                return Map.of(
                    "code", 200,
                    "msg", "课程通知发送成功",
                    "data", Map.of("sentCount", result)
                );
            } else {
                return Map.of("code", 200, "msg", "没有学生选择此课程");
            }
            
        } catch (Exception e) {
            log.error("发送课程通知失败", e);
            throw new Exception("发送课程通知失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> sendWorkNotification(Integer workId, String title, String content) throws Exception {
        try {
            // 获取作业信息
            var work = workMapper.getWorkById(workId);
            if (work == null) {
                return Map.of("code", 404, "msg", "作业不存在");
            }
            
            // 获取选择此课程的所有学生
            List<Integer> studentIds = studentCourseMapper.getStudentIdsByCourse(work.getCourseId());
            
            List<Notification> notifications = new ArrayList<>();
            for (Integer studentId : studentIds) {
                Notification notification = new Notification();
                notification.setUserId(studentId);
                notification.setTitle(title);
                notification.setContent(content);
                notification.setType(3); // 作业通知
                notification.setRelatedId(workId);
                notification.setRelatedType("work");
                notification.setIsRead(0);
                notification.setCreateTime(LocalDateTime.now());
                notifications.add(notification);
            }
            
            if (!notifications.isEmpty()) {
                int result = notificationMapper.batchInsertNotifications(notifications);
                return Map.of(
                    "code", 200,
                    "msg", "作业通知发送成功",
                    "data", Map.of("sentCount", result)
                );
            } else {
                return Map.of("code", 200, "msg", "没有学生选择此课程");
            }
            
        } catch (Exception e) {
            log.error("发送作业通知失败", e);
            throw new Exception("发送作业通知失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> sendGradeNotification(Integer gradeId, String studentName) throws Exception {
        try {
            var student = userMapper.getUserByUsername(studentName);
            if (student == null) {
                return Map.of("code", 404, "msg", "学生不存在");
            }
            
            Notification notification = new Notification();
            notification.setUserId(student.getUser_id());
            notification.setTitle("成绩通知");
            notification.setContent("您的作业已被批改，请查看最新成绩");
            notification.setType(4); // 成绩通知
            notification.setRelatedId(gradeId);
            notification.setRelatedType("grade");
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());
            
            int result = notificationMapper.insertNotification(notification);
            if (result > 0) {
                return Map.of("code", 200, "msg", "成绩通知发送成功");
            } else {
                return Map.of("code", 500, "msg", "成绩通知发送失败");
            }
            
        } catch (Exception e) {
            log.error("发送成绩通知失败", e);
            throw new Exception("发送成绩通知失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getNotificationStatistics(String username) throws Exception {
        try {
            var user = userMapper.getUserByUsername(username);
            if (user == null) {
                return Map.of("code", 404, "msg", "用户不存在");
            }
            
            int unreadCount = notificationMapper.countUnreadNotifications(user.getUser_id());
            List<Notification> allNotifications = notificationMapper.getNotificationsByUser(user.getUser_id());
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalCount", allNotifications.size());
            statistics.put("unreadCount", unreadCount);
            statistics.put("readCount", allNotifications.size() - unreadCount);
            
            // 按类型统计
            Map<Integer, Long> typeCount = new HashMap<>();
            for (Notification n : allNotifications) {
                typeCount.merge(n.getType(), 1L, Long::sum);
            }
            statistics.put("typeStatistics", typeCount);
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", statistics
            );
            
        } catch (Exception e) {
            log.error("获取通知统计失败", e);
            throw new Exception("获取通知统计失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> cleanExpiredNotifications(Integer days) throws Exception {
        try {
            int result = notificationMapper.deleteExpiredNotifications(days);
            
            return Map.of(
                "code", 200,
                "msg", "清理完成",
                "data", Map.of("deletedCount", result)
            );
            
        } catch (Exception e) {
            log.error("清理过期通知失败", e);
            throw new Exception("清理过期通知失败：" + e.getMessage());
        }
    }
}
