package com.example.spsever.service.impl;

import com.example.spsever.domain.Work;
import com.example.spsever.domain.WorkSubmission;
import com.example.spsever.dto.WorkSubmissionDTO;
import com.example.spsever.mapper.*;
import com.example.spsever.service.MinIOService;
import com.example.spsever.service.NotificationService;
import com.example.spsever.service.WorkSubmissionService;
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
public class WorkSubmissionServiceImpl implements WorkSubmissionService {

    @Resource
    private WorkSubmissionMapper workSubmissionMapper;
    
    @Resource
    private WorkMapper workMapper;
    
    @Resource
    private UserMapper userMapper;
    
    @Resource
    private MinIOService minIOService;
    
    @Resource
    private NotificationService notificationService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public Map<String, Object> submitWork(Integer workId, String studentName, String content, List<MultipartFile> files) throws Exception {
        try {
            // 验证学生
            var student = userMapper.getUserByUsername(studentName);
            if (student == null) {
                return Map.of("code", 404, "msg", "学生不存在");
            }
            
            // 验证作业
            Work work = workMapper.getWorkById(workId);
            if (work == null) {
                return Map.of("code", 404, "msg", "作业不存在");
            }
            
            // 检查作业状态
            if (work.getStatus() != 1) {
                return Map.of("code", 400, "msg", "作业未发布或已结束");
            }
            
            // 检查是否已提交
            WorkSubmission existingSubmission = workSubmissionMapper.getSubmissionByWorkAndStudent(workId, student.getUser_id());
            if (existingSubmission != null) {
                return Map.of("code", 400, "msg", "您已经提交过此作业，请使用更新功能");
            }
            
            // 检查截止时间
            if (work.getDeadline() != null && LocalDateTime.now().isAfter(work.getDeadline())) {
                return Map.of("code", 400, "msg", "作业已过截止时间");
            }
            
            // 处理附件
            List<String> attachmentUrls = new ArrayList<>();
            if (files != null && !files.isEmpty()) {
                for (MultipartFile file : files) {
                    if (!file.isEmpty()) {
                        String url = minIOService.uploadFile("submission-attachments", file);
                        attachmentUrls.add(url);
                    }
                }
            }
            
            // 创建提交记录
            WorkSubmission submission = new WorkSubmission();
            submission.setWorkId(workId);
            submission.setStudentId(student.getUser_id());
            submission.setContent(content);
            submission.setAttachments(objectMapper.writeValueAsString(attachmentUrls));
            submission.setSubmitTime(LocalDateTime.now());
            submission.setUpdateTime(LocalDateTime.now());
            submission.setStatus(1); // 1-已提交
            
            int result = workSubmissionMapper.insertSubmission(submission);
            if (result > 0) {
                log.info("学生 {} 提交作业：{}", studentName, work.getTitle());
                
                // 发送通知给教师
                try {
                    notificationService.sendWorkNotification(workId, "学生提交作业", 
                        "学生 " + studentName + " 提交了作业：" + work.getTitle());
                } catch (Exception e) {
                    log.warn("发送提交通知失败", e);
                }
                
                return Map.of(
                    "code", 200,
                    "msg", "作业提交成功",
                    "data", submission
                );
            } else {
                return Map.of("code", 500, "msg", "作业提交失败");
            }
            
        } catch (Exception e) {
            log.error("提交作业失败", e);
            throw new Exception("提交作业失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> updateSubmission(Integer submissionId, String studentName, String content, List<MultipartFile> files) throws Exception {
        try {
            var student = userMapper.getUserByUsername(studentName);
            WorkSubmission submission = workSubmissionMapper.getSubmissionById(submissionId);
            
            if (submission == null) {
                return Map.of("code", 404, "msg", "提交记录不存在");
            }
            
            if (!submission.getStudentId().equals(student.getUser_id())) {
                return Map.of("code", 403, "msg", "您没有权限修改此提交");
            }
            
            // 检查作业状态
            Work work = workMapper.getWorkById(submission.getWorkId());
            if (work.getStatus() != 1) {
                return Map.of("code", 400, "msg", "作业未发布或已结束，无法修改");
            }
            
            // 检查截止时间
            if (work.getDeadline() != null && LocalDateTime.now().isAfter(work.getDeadline())) {
                return Map.of("code", 400, "msg", "作业已过截止时间，无法修改");
            }
            
            // 更新内容
            submission.setContent(content);
            submission.setUpdateTime(LocalDateTime.now());
            
            // 处理新附件
            if (files != null && !files.isEmpty()) {
                List<String> attachmentUrls = new ArrayList<>();
                for (MultipartFile file : files) {
                    if (!file.isEmpty()) {
                        String url = minIOService.uploadFile("submission-attachments", file);
                        attachmentUrls.add(url);
                    }
                }
                submission.setAttachments(objectMapper.writeValueAsString(attachmentUrls));
            }
            
            int result = workSubmissionMapper.updateSubmission(submission);
            if (result > 0) {
                return Map.of(
                    "code", 200,
                    "msg", "提交更新成功",
                    "data", submission
                );
            } else {
                return Map.of("code", 500, "msg", "提交更新失败");
            }
            
        } catch (Exception e) {
            log.error("更新提交失败", e);
            throw new Exception("更新提交失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getStudentSubmission(Integer workId, String studentName) throws Exception {
        try {
            var student = userMapper.getUserByUsername(studentName);
            if (student == null) {
                return Map.of("code", 404, "msg", "学生不存在");
            }
            
            WorkSubmission submission = workSubmissionMapper.getSubmissionByWorkAndStudent(workId, student.getUser_id());
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", submission
            );
            
        } catch (Exception e) {
            log.error("获取学生提交失败", e);
            throw new Exception("获取学生提交失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getStudentSubmissions(String studentName) throws Exception {
        try {
            var student = userMapper.getUserByUsername(studentName);
            if (student == null) {
                return Map.of("code", 404, "msg", "学生不存在");
            }
            
            List<WorkSubmission> submissions = workSubmissionMapper.getSubmissionsByStudent(student.getUser_id());
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", submissions
            );
            
        } catch (Exception e) {
            log.error("获取学生提交列表失败", e);
            throw new Exception("获取学生提交列表失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getWorkSubmissions(Integer workId, String teacherName) throws Exception {
        try {
            var teacher = userMapper.getUserByUsername(teacherName);
            Work work = workMapper.getWorkById(workId);
            
            if (work == null) {
                return Map.of("code", 404, "msg", "作业不存在");
            }
            
            if (!work.getTeacherId().equals(teacher.getUser_id())) {
                return Map.of("code", 403, "msg", "您没有权限查看此作业的提交");
            }
            
            List<WorkSubmission> submissions = workSubmissionMapper.getSubmissionsByWork(workId);
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", submissions
            );
            
        } catch (Exception e) {
            log.error("获取作业提交列表失败", e);
            throw new Exception("获取作业提交列表失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> gradeSubmission(Integer submissionId, String teacherName, Integer score, String feedback) throws Exception {
        try {
            var teacher = userMapper.getUserByUsername(teacherName);
            WorkSubmission submission = workSubmissionMapper.getSubmissionById(submissionId);
            
            if (submission == null) {
                return Map.of("code", 404, "msg", "提交记录不存在");
            }
            
            Work work = workMapper.getWorkById(submission.getWorkId());
            if (!work.getTeacherId().equals(teacher.getUser_id())) {
                return Map.of("code", 403, "msg", "您没有权限批改此作业");
            }
            
            // 验证分数
            if (score < 0 || score > work.getMaxScore()) {
                return Map.of("code", 400, "msg", "分数必须在0到" + work.getMaxScore() + "之间");
            }
            
            int result = workSubmissionMapper.gradeSubmission(submissionId, score, feedback);
            if (result > 0) {
                // 发送成绩通知给学生
                try {
                    notificationService.sendGradeNotification(submissionId, submission.getStudentUsername());
                } catch (Exception e) {
                    log.warn("发送成绩通知失败", e);
                }
                
                return Map.of("code", 200, "msg", "批改成功");
            } else {
                return Map.of("code", 500, "msg", "批改失败");
            }
            
        } catch (Exception e) {
            log.error("批改作业失败", e);
            throw new Exception("批改作业失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getUngradedSubmissions(String teacherName) throws Exception {
        try {
            var teacher = userMapper.getUserByUsername(teacherName);
            if (teacher == null) {
                return Map.of("code", 404, "msg", "教师不存在");
            }
            
            List<WorkSubmission> submissions = workSubmissionMapper.getUngradedSubmissions();
            
            // 过滤出该教师的作业提交
            submissions = submissions.stream()
                .filter(s -> {
                    Work work = workMapper.getWorkById(s.getWorkId());
                    return work != null && work.getTeacherId().equals(teacher.getUser_id());
                })
                .toList();
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", submissions
            );
            
        } catch (Exception e) {
            log.error("获取待批改作业失败", e);
            throw new Exception("获取待批改作业失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getSubmissionStatistics(Integer workId) throws Exception {
        try {
            int totalSubmissions = workSubmissionMapper.countSubmissionsByWork(workId);
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalSubmissions", totalSubmissions);
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", statistics
            );
            
        } catch (Exception e) {
            log.error("获取提交统计失败", e);
            throw new Exception("获取提交统计失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> deleteSubmission(Integer submissionId, String studentName) throws Exception {
        try {
            var student = userMapper.getUserByUsername(studentName);
            WorkSubmission submission = workSubmissionMapper.getSubmissionById(submissionId);
            
            if (submission == null) {
                return Map.of("code", 404, "msg", "提交记录不存在");
            }
            
            if (!submission.getStudentId().equals(student.getUser_id())) {
                return Map.of("code", 403, "msg", "您没有权限删除此提交");
            }
            
            int result = workSubmissionMapper.deleteSubmission(submissionId);
            if (result > 0) {
                return Map.of("code", 200, "msg", "删除成功");
            } else {
                return Map.of("code", 500, "msg", "删除失败");
            }
            
        } catch (Exception e) {
            log.error("删除提交失败", e);
            throw new Exception("删除提交失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> checkSubmissionStatus(Integer workId, String studentName) throws Exception {
        try {
            var student = userMapper.getUserByUsername(studentName);
            if (student == null) {
                return Map.of("code", 404, "msg", "学生不存在");
            }
            
            Work work = workMapper.getWorkById(workId);
            if (work == null) {
                return Map.of("code", 404, "msg", "作业不存在");
            }
            
            WorkSubmission submission = workSubmissionMapper.getSubmissionByWorkAndStudent(workId, student.getUser_id());
            
            Map<String, Object> status = new HashMap<>();
            status.put("hasSubmitted", submission != null);
            status.put("isOverdue", work.getDeadline() != null && LocalDateTime.now().isAfter(work.getDeadline()));
            status.put("canSubmit", work.getStatus() == 1 && (work.getDeadline() == null || LocalDateTime.now().isBefore(work.getDeadline())));
            
            if (submission != null) {
                status.put("submissionId", submission.getSubmissionId());
                status.put("submitTime", submission.getFormattedSubmitTime());
                status.put("isGraded", submission.getScore() != null);
                status.put("score", submission.getScore());
                status.put("feedback", submission.getFeedback());
            }
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", status
            );
            
        } catch (Exception e) {
            log.error("检查提交状态失败", e);
            throw new Exception("检查提交状态失败：" + e.getMessage());
        }
    }
}
