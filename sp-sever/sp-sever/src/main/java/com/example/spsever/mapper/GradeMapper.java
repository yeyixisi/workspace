package com.example.spsever.mapper;

import com.example.spsever.domain.Grade;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 成绩Mapper接口
 */
@Mapper
public interface GradeMapper {
    
    /**
     * 插入成绩
     */
    int insertGrade(Grade grade);
    
    /**
     * 根据ID获取成绩
     */
    Grade getGradeById(@Param("gradeId") Integer gradeId);
    
    /**
     * 根据学生和课程获取成绩
     */
    List<Grade> getGradesByStudentAndCourse(@Param("studentId") Integer studentId,
                                           @Param("courseId") Integer courseId);
    
    /**
     * 根据学生获取所有成绩
     */
    List<Grade> getGradesByStudent(@Param("studentId") Integer studentId);
    
    /**
     * 根据课程获取所有成绩
     */
    List<Grade> getGradesByCourse(@Param("courseId") Integer courseId);
    
    /**
     * 根据作业获取所有成绩
     */
    List<Grade> getGradesByWork(@Param("workId") Integer workId);
    
    /**
     * 更新成绩
     */
    int updateGrade(Grade grade);
    
    /**
     * 删除成绩
     */
    int deleteGrade(@Param("gradeId") Integer gradeId);
    
    /**
     * 获取学生平均成绩
     */
    Double getAverageGradeByStudent(@Param("studentId") Integer studentId);
    
    /**
     * 获取课程平均成绩
     */
    Double getAverageGradeByCourse(@Param("courseId") Integer courseId);
    
    /**
     * 获取作业平均成绩
     */
    Double getAverageGradeByWork(@Param("workId") Integer workId);
    
    /**
     * 统计各等级人数
     */
    List<Grade> getGradeDistribution(@Param("courseId") Integer courseId);
}
