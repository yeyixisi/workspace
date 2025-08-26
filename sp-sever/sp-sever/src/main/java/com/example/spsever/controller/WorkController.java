package com.example.spsever.controller;

import com.example.spsever.dto.WorkDTO;
import com.example.spsever.service.WorkService;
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
 * 作业管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/work")
public class WorkController {
    
    @Resource
    private WorkService workService;
    
    /**
     * 创建作业（教师）
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> createWork(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam Integer courseId,
            @RequestParam String deadline,
            @RequestParam(defaultValue = "100") Integer maxScore,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws Exception {
        
        String teacherName = SecurityContextHolder.getContext().getAuthentication().getName();
        
        WorkDTO workDTO = new WorkDTO();
        workDTO.setTitle(title);
        workDTO.setDescription(description);
        workDTO.setCourseId(courseId);
        workDTO.setDeadline(java.time.LocalDateTime.parse(deadline));
        workDTO.setMaxScore(maxScore);
        
        return workService.createWork(teacherName, workDTO, files);
    }
    
    /**
     * 更新作业（教师）
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> updateWork(
            @RequestParam Integer workId,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String deadline,
            @RequestParam Integer maxScore,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws Exception {
        
        WorkDTO workDTO = new WorkDTO();
        workDTO.setTitle(title);
        workDTO.setDescription(description);
        workDTO.setDeadline(java.time.LocalDateTime.parse(deadline));
        workDTO.setMaxScore(maxScore);
        
        return workService.updateWork(workId, workDTO, files);
    }
    
    /**
     * 删除作业（教师）
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping("/delete")
    public Map<String, Object> deleteWork(@RequestBody Map<String, Object> data) throws Exception {
        String teacherName = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer workId = (Integer) data.get("workId");
        
        return workService.deleteWork(workId, teacherName);
    }
    
    /**
     * 获取作业详情
     */
    @PostMapping("/detail")
    public Map<String, Object> getWorkDetail(@RequestBody Map<String, Object> data) throws Exception {
        Integer workId = (Integer) data.get("workId");
        return workService.getWorkDetail(workId);
    }
    
    /**
     * 获取教师的作业列表
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping("/teacher/list")
    public Map<String, Object> getTeacherWorks() throws Exception {
        String teacherName = SecurityContextHolder.getContext().getAuthentication().getName();
        return workService.getTeacherWorks(teacherName);
    }
    
    /**
     * 获取课程作业列表
     */
    @PostMapping("/course/list")
    public Map<String, Object> getCourseWorks(@RequestBody Map<String, Object> data) throws Exception {
        Integer courseId = (Integer) data.get("courseId");
        return workService.getCourseWorks(courseId);
    }
    
    /**
     * 获取学生可见的作业列表
     */
    @PreAuthorize("hasRole('Student')")
    @PostMapping("/student/list")
    public Map<String, Object> getStudentWorks() throws Exception {
        String studentName = SecurityContextHolder.getContext().getAuthentication().getName();
        return workService.getStudentWorks(studentName);
    }
    
    /**
     * 发布作业（教师）
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping("/publish")
    public Map<String, Object> publishWork(@RequestBody Map<String, Object> data) throws Exception {
        String teacherName = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer workId = (Integer) data.get("workId");
        
        return workService.publishWork(workId, teacherName);
    }
    
    /**
     * 结束作业（教师）
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping("/end")
    public Map<String, Object> endWork(@RequestBody Map<String, Object> data) throws Exception {
        String teacherName = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer workId = (Integer) data.get("workId");
        
        return workService.endWork(workId, teacherName);
    }
    
    /**
     * 获取即将到期的作业
     */
    @PostMapping("/upcoming")
    public Map<String, Object> getUpcomingWorks(@RequestBody Map<String, Object> data) throws Exception {
        Integer hours = data.get("hours") != null ? (Integer) data.get("hours") : 24;
        return workService.getUpcomingWorks(hours);
    }
    
    /**
     * 获取作业统计（教师）
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping("/statistics")
    public Map<String, Object> getWorkStatistics() throws Exception {
        String teacherName = SecurityContextHolder.getContext().getAuthentication().getName();
        return workService.getWorkStatistics(teacherName);
    }
}
