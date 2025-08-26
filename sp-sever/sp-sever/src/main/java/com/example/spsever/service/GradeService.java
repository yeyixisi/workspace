package com.example.spsever.service;

import java.util.Map;

/**
 * 成绩服务接口
 */
public interface GradeService {
    
    /**
     * 获取学生成绩
     */
    Map<String, Object> getStudentGrades(String studentName) throws Exception;
    
    /**
     * 获取学生在特定课程的成绩
     */
    Map<String, Object> getStudentCourseGrades(String studentName, Integer courseId) throws Exception;
    
    /**
     * 获取课程成绩统计
     */
    Map<String, Object> getCourseGradeStatistics(Integer courseId, String teacherName) throws Exception;
    
    /**
     * 获取作业成绩统计
     */
    Map<String, Object> getWorkGradeStatistics(Integer workId, String teacherName) throws Exception;
    
    /**
     * 计算学生平均成绩
     */
    Map<String, Object> getStudentAverageGrade(String studentName) throws Exception;
    
    /**
     * 导出成绩单
     */
    Map<String, Object> exportGrades(Integer courseId, String teacherName) throws Exception;
    
    /**
     * 获取成绩排名
     */
    Map<String, Object> getGradeRanking(Integer courseId) throws Exception;
    
    /**
     * 获取成绩分布
     */
    Map<String, Object> getGradeDistribution(Integer courseId) throws Exception;
}
