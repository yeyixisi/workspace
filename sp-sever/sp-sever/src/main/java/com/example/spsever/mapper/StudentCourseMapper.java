package com.example.spsever.mapper;


import com.example.spsever.domain.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Mapper
public interface StudentCourseMapper {
    //根据学生id查询课程，输入:学生id，输出:课程列表
    List<Course> getCoursesByStudentId(Integer Student_id);
    //添加选课信息
    void add(@Param("studentId") Integer studentId,
             @Param("courseId") Integer courseId,
             @Param("enrollmentDate") LocalDateTime enrollment_date);
    //根据学生id找到所选课程id
    List<Integer> getCourseIdsByStudentId(Integer Student_id);
    
    //根据课程ID获取学生ID列表
    List<Integer> getStudentIdsByCourse(@Param("courseId") Integer courseId);
}
