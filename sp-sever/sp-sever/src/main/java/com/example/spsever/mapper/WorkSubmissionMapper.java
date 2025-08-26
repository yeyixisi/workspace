package com.example.spsever.mapper;

import com.example.spsever.domain.WorkSubmission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 作业提交Mapper接口
 */
@Mapper
public interface WorkSubmissionMapper {
    
    /**
     * 提交作业
     */
    int insertSubmission(WorkSubmission submission);
    
    /**
     * 根据ID获取提交
     */
    WorkSubmission getSubmissionById(@Param("submissionId") Integer submissionId);
    
    /**
     * 根据作业ID和学生ID获取提交
     */
    WorkSubmission getSubmissionByWorkAndStudent(@Param("workId") Integer workId, 
                                                @Param("studentId") Integer studentId);
    
    /**
     * 根据作业ID获取所有提交
     */
    List<WorkSubmission> getSubmissionsByWork(@Param("workId") Integer workId);
    
    /**
     * 根据学生ID获取提交列表
     */
    List<WorkSubmission> getSubmissionsByStudent(@Param("studentId") Integer studentId);
    
    /**
     * 更新提交
     */
    int updateSubmission(WorkSubmission submission);
    
    /**
     * 删除提交
     */
    int deleteSubmission(@Param("submissionId") Integer submissionId);
    
    /**
     * 批改作业（更新分数和反馈）
     */
    int gradeSubmission(@Param("submissionId") Integer submissionId,
                       @Param("score") Integer score,
                       @Param("feedback") String feedback);
    
    /**
     * 根据状态获取提交
     */
    List<WorkSubmission> getSubmissionsByStatus(@Param("status") Integer status);
    
    /**
     * 统计作业的提交数量
     */
    int countSubmissionsByWork(@Param("workId") Integer workId);
    
    /**
     * 统计学生的提交数量
     */
    int countSubmissionsByStudent(@Param("studentId") Integer studentId);
    
    /**
     * 获取未批改的提交
     */
    List<WorkSubmission> getUngradedSubmissions();
    
    /**
     * 获取逾期提交
     */
    List<WorkSubmission> getOverdueSubmissions();
}
