package com.example.spsever.mapper;


import com.example.spsever.domain.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CourseMapper {
    //添加课程，输入:课程，输出:无
    void addCourse(Course course);
    //修改
    //void updateCourse(Course course);
    //删除课程，输入:课程名称，输出:无
    void deleteCourse(String course_name);
    //根据老师id和课程名删除课程
    void deleteCourseByTeacherIdAndCouseName(@Param("teacherId") Integer Teacher_id,
                                             @Param("courseName") String course_name);
    //根据名称查询课程，输入:课程名称，输出:课程
    Course getCourseByName(String course_name);
    //根据id查询课程，输入:课程名称，输出:课程
    Course getCourseById(Integer courseId);
    Integer getTeeacherIdByCourseId(Integer courseId);
    //查询全部课程，输入:无，输出:课程列表
    List<Course> getCourses();
    //根据老师id查询课程，输入:老师id，输出:课程列表
    List<Course> getCoursesByTeacherId(Integer Teacher_id);
    //根据老师id和课程名查找课程
    Course getCoursesByTeacherIdAndCouseName(@Param("teacherId") Integer Teacher_id,
                                             @Param("courseName") String course_name);
    //根据学生id查询课程，输入:老师id，输出:课程列表
    //List<Course> getCoursesByStudentId(@Param("studentId") Integer studentId);
    //根据课程名称查询课程id，输入:课程名称，输出:课程id
    Integer getCourseIdByName(@Param("courseName") String courseName);
    
    //根据学生ID获取课程ID列表
    List<Integer> getStudentCourseIds(@Param("studentId") Integer studentId);
}
