package com.example.spsever.service.impl;


import com.example.spsever.domain.Course;
import com.example.spsever.domain.User;
import com.example.spsever.dto.JobDTO;
import com.example.spsever.dto.UserProfileDTO;
import com.example.spsever.mapper.*;
import com.example.spsever.service.CourseService;
import com.example.spsever.service.MinIOService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CourseServiceImpl implements CourseService {
    private Course course;
    @Resource
    private MinIOService minIOService;
    @Resource
    private LoginMapper loginMapper;
    @Resource
    private CourseMapper courseMapper;
    @Resource
    private StudentCourseMapper studentCourseMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private CourseResourceMapper courseResourceMapper;
    @Resource
    private CourseResourceMapper resourceMapper;
    @Resource
    private JobMapper jobMapper;
    @Override
    @Transactional
    public Map<String, Object> createCourse(String name, String description,
                                            LocalDateTime startTime, LocalDateTime endTime,
                                            List<MultipartFile> files) throws Exception {

        Map<String, Object> result = new HashMap<>();
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        List<User> userList = loginMapper.selectByUserName(username);
        if (userList.isEmpty()) throw new UsernameNotFoundException("用户不存在");

        User user = userList.get(0);
        Course course1 = courseMapper.getCourseByName(name);

        if (course1 == null) {
            Course course = new Course();
            course.setName(name);
            course.setTeacherId(user.getUser_id());
            course.setStartTime(startTime);
            course.setEndTime(endTime);

            try {
                courseMapper.addCourse(course);
            } catch (Exception e) {
                courseMapper.deleteCourse(name);
                e.printStackTrace();
            }

            Integer courseId = courseMapper.getCourseIdByName(name);
            String bucketName = "course" + courseId + user.getUser_id();
            minIOService.createBucket(bucketName);

            if (files != null && !files.isEmpty()) {
                for (MultipartFile file : files) {
                    String type = detectFileType(file.getOriginalFilename());
                    String url = minIOService.uploadFile(bucketName, file);  // 返回 URL
                    resourceMapper.insertResource(courseId, url, type);      // 存入数据库
                }
            }

            // 上传课程描述为文本对象
            minIOService.uploadText(bucketName, "课程描述", description);

            result.put("course", course);
            result.put("status", "success");
            result.put("code", 200);
        } else {
            result.put("status", "fail");
            result.put("code", 400);
        }

        return result;
    }
    public String detectFileType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".gif")) {
            return "image";
        } else if (lower.endsWith(".mp4") || lower.endsWith(".avi") || lower.endsWith(".mov")) {
            return "video";
        } else {
            return "attachment";
        }
    }


    @Override
    public void deleteCourse(Integer id,String coursename) throws Exception {
        String username=SecurityContextHolder.getContext().getAuthentication().getName();
        List<User> userList = loginMapper.selectByUserName(username);//根据username从数据库查出用户
        if (userList.isEmpty()) {
            throw new UsernameNotFoundException("用户不存在");
        }
        User user = userList.get(0);//取出老师id
        courseMapper.deleteCourseByTeacherIdAndCouseName(user.getUser_id(),coursename);
        minIOService.deleteBucket(coursename+user.getUser_id().toString());
    }

    @Override
    public Map<String,Object> getMyCourses(String teacherName) throws Exception {
        Map<String,Object> result = new HashMap<>();
        List<User> userList = loginMapper.selectByUserName(teacherName);//根据username从数据库查出用户
        if (userList.isEmpty()) {
            throw new UsernameNotFoundException("用户不存在");
        }
        User user = userList.get(0);//取出老师id
        List<Course> myCourses= courseMapper.getCoursesByTeacherId(user.getUser_id());
        myCourses.forEach(course1 -> {
            course1.setStartTimeISO(course1.getFormattedStartTime());
            course1.setEndTimeISO(course1.getFormattedEndTime());
        });
        result.put("myCourses",myCourses);
        result.put("code",200);
        return result;
    }

    @Override
    public Map<String, Object> getAllCourses() throws Exception {
        Map<String, Object> result = new HashMap<>();
        List<Course> Courses= courseMapper.getCourses();
        List<Integer>teacherId=new ArrayList<>();
        Courses.forEach(course1 -> {
            course1.setStartTimeISO(course1.getFormattedStartTime());
            course1.setEndTimeISO(course1.getFormattedEndTime());
            teacherId.add(course1.getTeacherId());
        });
        List<String> teacherNickname = teacherId.stream()
                .map(userId -> userMapper.getNickNameByUserId(userId))
                .collect(Collectors.toList());
        result.put("Courses",Courses);
        result.put("teacherNickname",teacherNickname);
        result.put("code",200);
        return result;
    }

    @Override
    public Map<String, Object> choosedCourses(String studentName) throws Exception {
        Map<String,Object> result = new HashMap<>();
        List<User> userList = loginMapper.selectByUserName(studentName);//根据username从数据库查出用户
        if (userList.isEmpty()) {
            throw new UsernameNotFoundException("用户不存在");
        }
        User user = userList.get(0);//取出学生id
        List<Course> choosedCourses= studentCourseMapper.getCoursesByStudentId(user.getUser_id());
        choosedCourses.forEach(course1 -> {
            course1.setStartTimeISO(course1.getFormattedStartTime());
            course1.setEndTimeISO(course1.getFormattedEndTime());
        });
        result.put("choosedCourses",choosedCourses);
        result.put("code",200);
        return result;
    }

    @Override
    public Map<String,Object> chooseCourse(String studentName, String courseName) throws Exception {
        Map<String,Object> result = new HashMap<>();
        List<User> userList = loginMapper.selectByUserName(studentName);//根据username从数据库查出用户
        if (userList.isEmpty()) {
            throw new UsernameNotFoundException("用户不存在");
        }
        User user = userList.get(0);//取出学生id
        Integer courseId = courseMapper.getCourseIdByName(courseName);
        List<Integer>ids=studentCourseMapper.getCourseIdsByStudentId(user.getUser_id());
        if(ids.contains(courseId)){
            result.put("status", "failure");
            result.put("code", 400);
        } else {
            LocalDateTime enrollmentDate = LocalDateTime.now();
            studentCourseMapper.add(user.getUser_id(), courseId, enrollmentDate);
            result.put("status", "success");
            result.put("code", 200);
        }
        return result;
    }

    @Override
    public Map<String, Object> getCourseDetail(Integer courseId) throws Exception {
        Course course=courseMapper.getCourseById(courseId);
        course.setStartTimeISO(course.getFormattedStartTime());
        course.setEndTimeISO(course.getFormattedEndTime());
        Map<String,Object> result = new HashMap<>();
        Map<String,Object>detail=new HashMap<>();
        String teacherNickName=userMapper.getNickNameByUserId(course.getTeacherId());
        List<String> imageUrl=courseResourceMapper.selectUrlByCourseIdAndType(courseId,"image");
        List<String> videoUrl=courseResourceMapper.selectUrlByCourseIdAndType(courseId,"video");
        List<String> attachmentUrl=courseResourceMapper.selectUrlByCourseIdAndType(courseId,"attachment");
        detail.put("name",course.getName());
        detail.put("description",course.getDescription());
        detail.put("startTimeISO",course.getStartTimeISO());
        detail.put("endTimeISO",course.getEndTimeISO());
        detail.put("teacherNickName",teacherNickName);
        detail.put("images",imageUrl);
        detail.put("videos",videoUrl);
        detail.put("attachments",attachmentUrl);
        result.put("courseDetail",detail);
        result.put("status","success");
        return result;
    }

    @Override
    public Map<String, Object> publishWork(String title, String description, LocalDateTime deadline, Integer courseId, List<MultipartFile> files) throws Exception {
        Integer teacherId=courseMapper.getTeeacherIdByCourseId(courseId);
        String bucketName = "course" + courseId + teacherId;
        minIOService.createBucket(bucketName);

        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {
                String url = minIOService.uploadFile(bucketName, file);  // 返回 URL
                jobMapper.addJob(title,description,deadline,courseId,url);      // 存入数据库
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("status","success");
        result.put("code",200);
        return result;
    }

    @Override
    public Map<String, Object> getPublishedWorks(String teacherName) throws Exception {
        Integer teacherId=userMapper.getUserIdByUsername(teacherName);
        List<Course> courses=courseMapper.getCoursesByTeacherId(teacherId);
        List<Integer> courseIds = courses.stream()
                .map(course -> course.getCourseId())
                .collect(Collectors.toList());
        List<JobDTO> jobs=jobMapper.getJobs(courseIds);
        Map<String,Object> result = new HashMap<>();
        result.put("myWorks",jobs);
        result.put("status","success");
        result.put("code",200);
        return result;
    }


}
