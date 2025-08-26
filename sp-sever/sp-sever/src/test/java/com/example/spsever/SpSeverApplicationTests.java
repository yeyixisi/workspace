package com.example.spsever;

import com.example.spsever.mapper.CourseMapper;
import com.example.spsever.mapper.User_RoleMapper;
import com.example.spsever.service.CourseService;
import com.example.spsever.domain.Course;
import com.example.spsever.domain.Role;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
class SpSeverApplicationTests {
    @Resource
    CourseService courseService;
    @Resource
    CourseMapper courseMapper;
    @Test
    void contextLoads() throws Exception {
        courseService.deleteCourse(1,"111");
    }
}
