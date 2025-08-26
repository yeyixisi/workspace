package com.example.spsever.service.impl;

import com.example.spsever.domain.Work;
import com.example.spsever.dto.WorkDTO;
import com.example.spsever.mapper.*;
import com.example.spsever.service.MinIOService;
import com.example.spsever.service.NotificationService;
import com.example.spsever.service.WorkService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class WorkServiceImpl implements WorkService {

    @Resource
    private WorkMapper workMapper;
    
    @Resource
    private UserMapper userMapper;
    
    @Resource
    private CourseMapper courseMapper;
    
    @Resource
    private MinIOService minIOService;
    
    @Resource
    private NotificationService notificationService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public Map<String, Object> createWork(String teacherName, WorkDTO workDTO, List<MultipartFile> files) throws Exception {
        try {
            // 验证教师权限
            var teacher = userMapper.getUserByUsername(teacherName);
            if (teacher == null) {
                return Map.of("code", 404, "msg", "教师不存在");
            }
            
            // 验证课程
            var course = courseMapper.getCourseById(workDTO.getCourseId());
            if (course == null) {
                return Map.of("code", 404, "msg", "课程不存在");
            }
            
            // 检查教师是否是该课程的老师
            if (!course.getTeacherId().equals(teacher.getUser_id())) {
                return Map.of("code", 403, "msg", "您没有权限为此课程创建作业");
            }
            
            // 创建作业对象
            Work work = new Work();
            work.setCourseId(workDTO.getCourseId());
            work.setTeacherId(teacher.getUser_id());
            work.setTitle(workDTO.getTitle());
            work.setDescription(workDTO.getDescription());
            work.setDeadline(workDTO.getDeadline());
            work.setMaxScore(workDTO.getMaxScore() != null ? workDTO.getMaxScore() : 100);
            work.setCreateTime(LocalDateTime.now());
            work.setUpdateTime(LocalDateTime.now());
            work.setStatus(0); // 0-未发布
            
            // 处理附件
            List<String> attachmentUrls = new ArrayList<>();
            if (files != null && !files.isEmpty()) {
                for (MultipartFile file : files) {
                    if (!file.isEmpty()) {
                        String url = minIOService.uploadFile("work-attachments", file);
                        attachmentUrls.add(url);
                    }
                }
            }
            work.setAttachments(objectMapper.writeValueAsString(attachmentUrls));
            
            // 插入数据库
            int result = workMapper.insertWork(work);
            if (result > 0) {
                log.info("教师 {} 创建作业成功：{}", teacherName, work.getTitle());
                return Map.of(
                    "code", 200,
                    "msg", "作业创建成功",
                    "data", work
                );
            } else {
                return Map.of("code", 500, "msg", "作业创建失败");
            }
            
        } catch (Exception e) {
            log.error("创建作业失败", e);
            throw new Exception("创建作业失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> updateWork(Integer workId, WorkDTO workDTO, List<MultipartFile> files) throws Exception {
        try {
            Work existingWork = workMapper.getWorkById(workId);
            if (existingWork == null) {
                return Map.of("code", 404, "msg", "作业不存在");
            }
            
            // 更新基本信息
            existingWork.setTitle(workDTO.getTitle());
            existingWork.setDescription(workDTO.getDescription());
            existingWork.setDeadline(workDTO.getDeadline());
            existingWork.setMaxScore(workDTO.getMaxScore());
            existingWork.setUpdateTime(LocalDateTime.now());
            
            // 处理新附件
            if (files != null && !files.isEmpty()) {
                List<String> attachmentUrls = new ArrayList<>();
                for (MultipartFile file : files) {
                    if (!file.isEmpty()) {
                        String url = minIOService.uploadFile("work-attachments", file);
                        attachmentUrls.add(url);
                    }
                }
                existingWork.setAttachments(objectMapper.writeValueAsString(attachmentUrls));
            }
            
            int result = workMapper.updateWork(existingWork);
            if (result > 0) {
                return Map.of(
                    "code", 200,
                    "msg", "作业更新成功",
                    "data", existingWork
                );
            } else {
                return Map.of("code", 500, "msg", "作业更新失败");
            }
            
        } catch (Exception e) {
            log.error("更新作业失败", e);
            throw new Exception("更新作业失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> deleteWork(Integer workId, String teacherName) throws Exception {
        try {
            var teacher = userMapper.getUserByUsername(teacherName);
            if (teacher == null) {
                return Map.of("code", 404, "msg", "教师不存在");
            }
            
            Work work = workMapper.getWorkById(workId);
            if (work == null) {
                return Map.of("code", 404, "msg", "作业不存在");
            }
            
            // 检查权限
            if (!work.getTeacherId().equals(teacher.getUser_id())) {
                return Map.of("code", 403, "msg", "您没有权限删除此作业");
            }
            
            int result = workMapper.deleteWork(workId);
            if (result > 0) {
                log.info("教师 {} 删除作业：{}", teacherName, work.getTitle());
                return Map.of("code", 200, "msg", "作业删除成功");
            } else {
                return Map.of("code", 500, "msg", "作业删除失败");
            }
            
        } catch (Exception e) {
            log.error("删除作业失败", e);
            throw new Exception("删除作业失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getWorkDetail(Integer workId) throws Exception {
        try {
            Work work = workMapper.getWorkById(workId);
            if (work == null) {
                return Map.of("code", 404, "msg", "作业不存在");
            }
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", work
            );
            
        } catch (Exception e) {
            log.error("获取作业详情失败", e);
            throw new Exception("获取作业详情失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getTeacherWorks(String teacherName) throws Exception {
        try {
            var teacher = userMapper.getUserByUsername(teacherName);
            if (teacher == null) {
                return Map.of("code", 404, "msg", "教师不存在");
            }
            
            List<Work> works = workMapper.getWorksByTeacher(teacher.getUser_id());
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", works
            );
            
        } catch (Exception e) {
            log.error("获取教师作业失败", e);
            throw new Exception("获取教师作业失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getCourseWorks(Integer courseId) throws Exception {
        try {
            List<Work> works = workMapper.getWorksByCourseId(courseId);
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", works
            );
            
        } catch (Exception e) {
            log.error("获取课程作业失败", e);
            throw new Exception("获取课程作业失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getStudentWorks(String studentName) throws Exception {
        try {
            var student = userMapper.getUserByUsername(studentName);
            if (student == null) {
                return Map.of("code", 404, "msg", "学生不存在");
            }
            
            // 获取学生选的课程
            List<Integer> courseIds = courseMapper.getStudentCourseIds(student.getUser_id());
            
            List<Work> allWorks = new ArrayList<>();
            for (Integer courseId : courseIds) {
                List<Work> courseWorks = workMapper.getWorksByCourseId(courseId);
                // 只显示已发布的作业
                courseWorks.removeIf(work -> work.getStatus() == 0);
                allWorks.addAll(courseWorks);
            }
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", allWorks
            );
            
        } catch (Exception e) {
            log.error("获取学生作业失败", e);
            throw new Exception("获取学生作业失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> publishWork(Integer workId, String teacherName) throws Exception {
        try {
            var teacher = userMapper.getUserByUsername(teacherName);
            Work work = workMapper.getWorkById(workId);
            
            if (work == null) {
                return Map.of("code", 404, "msg", "作业不存在");
            }
            
            if (!work.getTeacherId().equals(teacher.getUser_id())) {
                return Map.of("code", 403, "msg", "您没有权限发布此作业");
            }
            
            work.setStatus(1); // 1-已发布
            work.setUpdateTime(LocalDateTime.now());
            
            int result = workMapper.updateWork(work);
            if (result > 0) {
                // 发送通知给选课学生
                try {
                    notificationService.sendWorkNotification(workId, "新作业发布", 
                        "课程《" + work.getCourseName() + "》发布了新作业：" + work.getTitle());
                } catch (Exception e) {
                    log.warn("发送作业通知失败", e);
                }
                
                return Map.of("code", 200, "msg", "作业发布成功");
            } else {
                return Map.of("code", 500, "msg", "作业发布失败");
            }
            
        } catch (Exception e) {
            log.error("发布作业失败", e);
            throw new Exception("发布作业失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> endWork(Integer workId, String teacherName) throws Exception {
        try {
            var teacher = userMapper.getUserByUsername(teacherName);
            Work work = workMapper.getWorkById(workId);
            
            if (work == null) {
                return Map.of("code", 404, "msg", "作业不存在");
            }
            
            if (!work.getTeacherId().equals(teacher.getUser_id())) {
                return Map.of("code", 403, "msg", "您没有权限结束此作业");
            }
            
            work.setStatus(2); // 2-已结束
            work.setUpdateTime(LocalDateTime.now());
            
            int result = workMapper.updateWork(work);
            if (result > 0) {
                return Map.of("code", 200, "msg", "作业已结束");
            } else {
                return Map.of("code", 500, "msg", "操作失败");
            }
            
        } catch (Exception e) {
            log.error("结束作业失败", e);
            throw new Exception("结束作业失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getUpcomingWorks(Integer hours) throws Exception {
        try {
            LocalDateTime deadline = LocalDateTime.now().plusHours(hours);
            List<Work> works = workMapper.getWorksByDeadline(deadline);
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", works
            );
            
        } catch (Exception e) {
            log.error("获取即将到期作业失败", e);
            throw new Exception("获取即将到期作业失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getWorkStatistics(String teacherName) throws Exception {
        try {
            var teacher = userMapper.getUserByUsername(teacherName);
            if (teacher == null) {
                return Map.of("code", 404, "msg", "教师不存在");
            }
            
            int totalWorks = workMapper.countWorksByTeacher(teacher.getUser_id());
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalWorks", totalWorks);
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", statistics
            );
            
        } catch (Exception e) {
            log.error("获取作业统计失败", e);
            throw new Exception("获取作业统计失败：" + e.getMessage());
        }
    }
}
