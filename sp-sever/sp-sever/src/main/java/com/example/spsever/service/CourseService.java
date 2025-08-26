package com.example.spsever.service;

import com.example.spsever.domain.Course;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface CourseService {
    //老师创建课程
    Map<String, Object> createCourse(String name, String description,
                                     LocalDateTime startTime, LocalDateTime endTime,
                                     List<MultipartFile>files) throws Exception;
    //老师注销课程
    void deleteCourse(Integer id,String name) throws Exception;
    //老师查看自己的课程
    Map<String,Object> getMyCourses(String teacherName) throws Exception;
    //学生获取所有的课程
    Map<String,Object> getAllCourses() throws Exception;
    //学生获取已选课程
    Map<String,Object> choosedCourses(String studentName) throws Exception;
    //学生选课
    Map<String,Object> chooseCourse(String studentName, String courseName) throws Exception;
    Map<String,Object> getCourseDetail(Integer courseId) throws Exception;
    Map<String,Object> publishWork(String title, String description,
                                   LocalDateTime deadline, Integer courseId,
                                   List<MultipartFile>files) throws Exception;
    Map<String,Object> getPublishedWorks(String teacherName) throws Exception;

}
