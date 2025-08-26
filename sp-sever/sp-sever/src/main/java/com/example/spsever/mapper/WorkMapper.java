package com.example.spsever.mapper;

import com.example.spsever.domain.Work;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 作业Mapper接口
 */
@Mapper
public interface WorkMapper {
    
    /**
     * 创建作业
     */
    int insertWork(Work work);
    
    /**
     * 根据ID获取作业
     */
    Work getWorkById(@Param("workId") Integer workId);
    
    /**
     * 根据课程ID获取作业列表
     */
    List<Work> getWorksByCourseId(@Param("courseId") Integer courseId);
    
    /**
     * 根据教师获取作业列表
     */
    List<Work> getWorksByTeacher(@Param("teacherId") Integer teacherId);
    
    /**
     * 获取所有作业（分页）
     */
    List<Work> getAllWorks(@Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 更新作业
     */
    int updateWork(Work work);
    
    /**
     * 删除作业
     */
    int deleteWork(@Param("workId") Integer workId);
    
    /**
     * 根据状态获取作业
     */
    List<Work> getWorksByStatus(@Param("status") Integer status);
    
    /**
     * 获取即将到期的作业
     */
    List<Work> getWorksByDeadline(@Param("deadline") LocalDateTime deadline);
    
    /**
     * 统计教师的作业数量
     */
    int countWorksByTeacher(@Param("teacherId") Integer teacherId);
    
    /**
     * 统计课程的作业数量
     */
    int countWorksByCourse(@Param("courseId") Integer courseId);
}
