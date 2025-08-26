package com.example.spsever.controller;

import com.example.spsever.service.GradeService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 成绩管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/grade")
public class GradeController {
    
    @Resource
    private GradeService gradeService;
    
    /**
     * 获取学生成绩（学生）
     */
    @PreAuthorize("hasRole('Student')")
    @PostMapping("/student/list")
    public Map<String, Object> getStudentGrades() throws Exception {
        String studentName = SecurityContextHolder.getContext().getAuthentication().getName();
        return gradeService.getStudentGrades(studentName);
    }
    
    /**
     * 获取学生在特定课程的成绩（学生）
     */
    @PreAuthorize("hasRole('Student')")
    @PostMapping("/student/course")
    public Map<String, Object> getStudentCourseGrades(@RequestBody Map<String, Object> data) throws Exception {
        String studentName = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer courseId = (Integer) data.get("courseId");
        
        return gradeService.getStudentCourseGrades(studentName, courseId);
    }
    
    /**
     * 获取课程成绩统计（教师）
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping("/course/statistics")
    public Map<String, Object> getCourseGradeStatistics(@RequestBody Map<String, Object> data) throws Exception {
        String teacherName = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer courseId = (Integer) data.get("courseId");
        
        return gradeService.getCourseGradeStatistics(courseId, teacherName);
    }
    
    /**
     * 获取作业成绩统计（教师）
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping("/work/statistics")
    public Map<String, Object> getWorkGradeStatistics(@RequestBody Map<String, Object> data) throws Exception {
        String teacherName = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer workId = (Integer) data.get("workId");
        
        return gradeService.getWorkGradeStatistics(workId, teacherName);
    }
    
    /**
     * 获取学生平均成绩（学生）
     */
    @PreAuthorize("hasRole('Student')")
    @PostMapping("/student/average")
    public Map<String, Object> getStudentAverageGrade() throws Exception {
        String studentName = SecurityContextHolder.getContext().getAuthentication().getName();
        return gradeService.getStudentAverageGrade(studentName);
    }
    
    /**
     * 导出成绩单（教师）
     */
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping("/export")
    public Map<String, Object> exportGrades(@RequestBody Map<String, Object> data) throws Exception {
        String teacherName = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer courseId = (Integer) data.get("courseId");
        
        return gradeService.exportGrades(courseId, teacherName);
    }
    
    /**
     * 获取成绩排名
     */
    @PostMapping("/ranking")
    public Map<String, Object> getGradeRanking(@RequestBody Map<String, Object> data) throws Exception {
        Integer courseId = (Integer) data.get("courseId");
        return gradeService.getGradeRanking(courseId);
    }
    
    /**
     * 获取成绩分布
     */
    @PostMapping("/distribution")
    public Map<String, Object> getGradeDistribution(@RequestBody Map<String, Object> data) throws Exception {
        Integer courseId = (Integer) data.get("courseId");
        return gradeService.getGradeDistribution(courseId);
    }
}
