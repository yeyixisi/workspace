package com.example.spsever.service;

import com.example.spsever.dto.WorkSubmissionDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 作业提交服务接口
 */
public interface WorkSubmissionService {
    
    /**
     * 提交作业
     */
    Map<String, Object> submitWork(Integer workId, String studentName, 
                                  String content, List<MultipartFile> files) throws Exception;
    
    /**
     * 更新作业提交
     */
    Map<String, Object> updateSubmission(Integer submissionId, String studentName,
                                        String content, List<MultipartFile> files) throws Exception;
    
    /**
     * 获取学生的提交详情
     */
    Map<String, Object> getStudentSubmission(Integer workId, String studentName) throws Exception;
    
    /**
     * 获取学生的所有提交
     */
    Map<String, Object> getStudentSubmissions(String studentName) throws Exception;
    
    /**
     * 获取作业的所有提交（教师查看）
     */
    Map<String, Object> getWorkSubmissions(Integer workId, String teacherName) throws Exception;
    
    /**
     * 批改作业
     */
    Map<String, Object> gradeSubmission(Integer submissionId, String teacherName,
                                       Integer score, String feedback) throws Exception;
    
    /**
     * 获取待批改的作业
     */
    Map<String, Object> getUngradedSubmissions(String teacherName) throws Exception;
    
    /**
     * 获取提交统计
     */
    Map<String, Object> getSubmissionStatistics(Integer workId) throws Exception;
    
    /**
     * 删除提交
     */
    Map<String, Object> deleteSubmission(Integer submissionId, String studentName) throws Exception;
    
    /**
     * 检查提交状态
     */
    Map<String, Object> checkSubmissionStatus(Integer workId, String studentName) throws Exception;
}
