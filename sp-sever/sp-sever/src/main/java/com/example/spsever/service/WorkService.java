package com.example.spsever.service;

import com.example.spsever.domain.Work;
import com.example.spsever.dto.WorkDTO;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 作业服务接口
 */
public interface WorkService {
    
    /**
     * 创建作业
     */
    Map<String, Object> createWork(String teacherName, WorkDTO workDTO, List<MultipartFile> files) throws Exception;
    
    /**
     * 更新作业
     */
    Map<String, Object> updateWork(Integer workId, WorkDTO workDTO, List<MultipartFile> files) throws Exception;
    
    /**
     * 删除作业
     */
    Map<String, Object> deleteWork(Integer workId, String teacherName) throws Exception;
    
    /**
     * 根据ID获取作业详情
     */
    Map<String, Object> getWorkDetail(Integer workId) throws Exception;
    
    /**
     * 获取教师的作业列表
     */
    Map<String, Object> getTeacherWorks(String teacherName) throws Exception;
    
    /**
     * 获取课程的作业列表
     */
    Map<String, Object> getCourseWorks(Integer courseId) throws Exception;
    
    /**
     * 获取学生可见的作业列表（已选课程的作业）
     */
    Map<String, Object> getStudentWorks(String studentName) throws Exception;
    
    /**
     * 发布作业（改变状态）
     */
    Map<String, Object> publishWork(Integer workId, String teacherName) throws Exception;
    
    /**
     * 结束作业（改变状态）
     */
    Map<String, Object> endWork(Integer workId, String teacherName) throws Exception;
    
    /**
     * 获取即将到期的作业
     */
    Map<String, Object> getUpcomingWorks(Integer hours) throws Exception;
    
    /**
     * 统计作业数据
     */
    Map<String, Object> getWorkStatistics(String teacherName) throws Exception;
}
