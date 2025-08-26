package com.example.spsever.controller;

import com.example.spsever.service.WorkSubmissionService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 作业提交控制器
 */
@Slf4j
@RestController
@RequestMapping("/submission")
public class WorkSubmissionController {
    
    @Resource
    private WorkSubmissionService workSubmissionService;
    
    /**
     * 提交作业（学生）
     */
    @PreAuthorize("hasRole('Student')")
    @PostMapping(value = "/submit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> submitWork(
            @RequestParam Integer workId,
            @RequestParam String content,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws Exception {
        
        String studentName = SecurityContextHolder.getContext().getAuthentication().getName();
        return workSubmissionService.submitWork(workId, studentName, content, files);
    }
    
    /**
     * 更新提交（学生）
     */
    @PreAuthorize("hasRole('Student')")
    @PostMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> updateSubmission(
            @RequestParam Integer submissionId,
            @RequestParam String content,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws Exception {
        
        String studentName = SecurityContextHolder.getContext().getAuthentication().getName();
        return workSubmissionService.updateSubmission(submissionId, studentName, content, files);
    }
    
    /**
     * 获取学生的某个作业提交
     */
    @PreAuthorize("hasRole('Student')")
    @PostMapping("/student/detail")
    public Map<String, Object> getStudentSubmission(@RequestBody Map<String, Object> data) throws Exception {
        String studentName = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer workId = (Integer) data.get("workId");
        
        return workSubmissionService.getStudentSubmission(workId, studentName);
    }
    
    /**
     * 获取学生的所有提交
     */
    @PreAuthorize("hasRole('Student')")
    @PostMapping("/student/list")
    public Map<String, Object> getStudentSubmissions() throws Exception {
        String studentName = SecurityContextHolder.getContext().getAuthentication().getName();
        return workSubmissionService.getStudentSubmissions(studentName);
    }
    
    /**
     * 获取作业的所有提交（教师）
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping("/work/list")
    public Map<String, Object> getWorkSubmissions(@RequestBody Map<String, Object> data) throws Exception {
        String teacherName = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer workId = (Integer) data.get("workId");
        
        return workSubmissionService.getWorkSubmissions(workId, teacherName);
    }
    
    /**
     * 批改作业（教师）
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping("/grade")
    public Map<String, Object> gradeSubmission(@RequestBody Map<String, Object> data) throws Exception {
        String teacherName = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer submissionId = (Integer) data.get("submissionId");
        Integer score = (Integer) data.get("score");
        String feedback = (String) data.get("feedback");
        
        return workSubmissionService.gradeSubmission(submissionId, teacherName, score, feedback);
    }
    
    /**
     * 获取待批改的作业（教师）
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping("/ungraded")
    public Map<String, Object> getUngradedSubmissions() throws Exception {
        String teacherName = SecurityContextHolder.getContext().getAuthentication().getName();
        return workSubmissionService.getUngradedSubmissions(teacherName);
    }
    
    /**
     * 获取提交统计
     */
    @PostMapping("/statistics")
    public Map<String, Object> getSubmissionStatistics(@RequestBody Map<String, Object> data) throws Exception {
        Integer workId = (Integer) data.get("workId");
        return workSubmissionService.getSubmissionStatistics(workId);
    }
    
    /**
     * 删除提交（学生）
     */
    @PreAuthorize("hasRole('Student')")
    @PostMapping("/delete")
    public Map<String, Object> deleteSubmission(@RequestBody Map<String, Object> data) throws Exception {
        String studentName = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer submissionId = (Integer) data.get("submissionId");
        
        return workSubmissionService.deleteSubmission(submissionId, studentName);
    }
    
    /**
     * 检查提交状态（学生）
     */
    @PreAuthorize("hasRole('Student')")
    @PostMapping("/status")
    public Map<String, Object> checkSubmissionStatus(@RequestBody Map<String, Object> data) throws Exception {
        String studentName = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer workId = (Integer) data.get("workId");
        
        return workSubmissionService.checkSubmissionStatus(workId, studentName);
    }
}
