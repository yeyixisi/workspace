package com.example.spsever.controller;

import com.example.spsever.service.CourseService;
import com.example.spsever.domain.Course;
import com.example.spsever.domain.User;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Slf4j
@RestController
@RequestMapping(value = "/course")
public class CourseController {
    @Resource
    private CourseService courseService;
    @PreAuthorize("hasRole('Teacher')")
    @RequestMapping(value = "/createCourse",method = RequestMethod.POST,consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String,Object> createCourse(@RequestParam String name,
                                           @RequestParam String description,
                                           @RequestParam LocalDateTime startTime,
                                           @RequestParam LocalDateTime endTime,
                                           @RequestPart(value = "files", required = false) List<MultipartFile> files) throws Exception {
        Map<String,Object> res=courseService.createCourse(name,description,startTime,endTime,files);
        return res;
    }
    @PreAuthorize("hasRole('Teacher')")
    @RequestMapping(value = "/myCourses",method = RequestMethod.POST)
    public Map<String,Object> myCourses(@RequestBody Map<String,String> data) throws Exception {
        Map<String,Object> res=courseService.getMyCourses(data.get("teacherName"));
        return res;
    }
    @PreAuthorize("hasRole('Student')")
    @RequestMapping(value = "/allCourses",method = RequestMethod.POST)
    public Map<String,Object> getAllCourses() throws Exception {
        Map<String,Object> res=courseService.getAllCourses();
        return res;
    }
    @PreAuthorize("hasRole('Student')")
    @RequestMapping(value = "/choosedCourses",method = RequestMethod.POST)
    public Map<String,Object> choosedCourses(@RequestBody Map<String,String> data) throws Exception {
        Map<String,Object> res=courseService.choosedCourses(data.get("studentName"));
        return res;
    }
    @PreAuthorize("hasRole('Student')")
    @RequestMapping(value = "/chooseCourse",method = RequestMethod.POST)
    public Map<String,Object> chooseCourse(@RequestBody Map<String,String> data) throws Exception {
        Map<String,Object> res=courseService.chooseCourse(data.get("studentName"),data.get("courseName"));
        return res;
    }
    @PreAuthorize("hasRole('Student')")
    @RequestMapping(value = "/courseDetail",method = RequestMethod.POST)
    public Map<String,Object> getCourseDetail(@RequestBody Map<String,Integer> data) throws Exception {
        Map<String,Object> res=courseService.getCourseDetail(data.get("courseId"));
        return res;
    }
    @PreAuthorize("hasRole('Teacher')")
    @RequestMapping(value = "/publishWork",method = RequestMethod.POST,consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String,Object> publishWork(@RequestParam String title,
                                          @RequestParam String description,
                                          @RequestParam LocalDateTime deadline,
                                          @RequestParam Integer courseId,
                                          @RequestPart(value = "files", required = false) List<MultipartFile> files) throws Exception {
        Map<String,Object> res=courseService.publishWork(title,description,deadline,courseId,files);
        return res;
    }
    @PreAuthorize("hasRole('Teacher')")
    @RequestMapping(value = "/publishedWorks",method = RequestMethod.POST)
    public Map<String,Object> getPublishedWorks(@RequestBody Map<String,String> data) throws Exception {
        Map<String,Object> res=courseService.getPublishedWorks(data.get("teacherName"));
        return res;
    }
}
