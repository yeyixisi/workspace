package com.example.spsever.service.impl;

import com.example.spsever.domain.Grade;
import com.example.spsever.mapper.*;
import com.example.spsever.service.GradeService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class GradeServiceImpl implements GradeService {

    @Resource
    private GradeMapper gradeMapper;
    
    @Resource
    private UserMapper userMapper;
    
    @Resource
    private CourseMapper courseMapper;
    
    @Resource
    private WorkMapper workMapper;

    @Override
    public Map<String, Object> getStudentGrades(String studentName) throws Exception {
        try {
            var student = userMapper.getUserByUsername(studentName);
            if (student == null) {
                return Map.of("code", 404, "msg", "学生不存在");
            }
            
            List<Grade> grades = gradeMapper.getGradesByStudent(student.getUser_id());
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", grades
            );
            
        } catch (Exception e) {
            log.error("获取学生成绩失败", e);
            throw new Exception("获取学生成绩失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getStudentCourseGrades(String studentName, Integer courseId) throws Exception {
        try {
            var student = userMapper.getUserByUsername(studentName);
            if (student == null) {
                return Map.of("code", 404, "msg", "学生不存在");
            }
            
            List<Grade> grades = gradeMapper.getGradesByStudentAndCourse(student.getUser_id(), courseId);
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", grades
            );
            
        } catch (Exception e) {
            log.error("获取学生课程成绩失败", e);
            throw new Exception("获取学生课程成绩失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getCourseGradeStatistics(Integer courseId, String teacherName) throws Exception {
        try {
            var teacher = userMapper.getUserByUsername(teacherName);
            var course = courseMapper.getCourseById(courseId);
            
            if (course == null) {
                return Map.of("code", 404, "msg", "课程不存在");
            }
            
            if (!course.getTeacherId().equals(teacher.getUser_id())) {
                return Map.of("code", 403, "msg", "您没有权限查看此课程成绩");
            }
            
            List<Grade> grades = gradeMapper.getGradesByCourse(courseId);
            Double averageGrade = gradeMapper.getAverageGradeByCourse(courseId);
            List<Grade> distribution = gradeMapper.getGradeDistribution(courseId);
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalStudents", grades.size());
            statistics.put("averageGrade", averageGrade != null ? averageGrade : 0.0);
            statistics.put("gradeDistribution", distribution);
            
            // 计算各等级统计
            Map<String, Long> gradeStats = new HashMap<>();
            gradeStats.put("A", grades.stream().filter(g -> g.getGrade().equals("A")).count());
            gradeStats.put("B", grades.stream().filter(g -> g.getGrade().equals("B")).count());
            gradeStats.put("C", grades.stream().filter(g -> g.getGrade().equals("C")).count());
            gradeStats.put("D", grades.stream().filter(g -> g.getGrade().equals("D")).count());
            gradeStats.put("F", grades.stream().filter(g -> g.getGrade().equals("F")).count());
            
            statistics.put("gradeStats", gradeStats);
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", statistics
            );
            
        } catch (Exception e) {
            log.error("获取课程成绩统计失败", e);
            throw new Exception("获取课程成绩统计失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getWorkGradeStatistics(Integer workId, String teacherName) throws Exception {
        try {
            var teacher = userMapper.getUserByUsername(teacherName);
            var work = workMapper.getWorkById(workId);
            
            if (work == null) {
                return Map.of("code", 404, "msg", "作业不存在");
            }
            
            if (!work.getTeacherId().equals(teacher.getUser_id())) {
                return Map.of("code", 403, "msg", "您没有权限查看此作业成绩");
            }
            
            List<Grade> grades = gradeMapper.getGradesByWork(workId);
            Double averageGrade = gradeMapper.getAverageGradeByWork(workId);
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalSubmissions", grades.size());
            statistics.put("averageGrade", averageGrade != null ? averageGrade : 0.0);
            
            // 计算分数段分布
            Map<String, Long> scoreRanges = new HashMap<>();
            scoreRanges.put("90-100", grades.stream().filter(g -> g.getScoreRate() >= 90).count());
            scoreRanges.put("80-89", grades.stream().filter(g -> g.getScoreRate() >= 80 && g.getScoreRate() < 90).count());
            scoreRanges.put("70-79", grades.stream().filter(g -> g.getScoreRate() >= 70 && g.getScoreRate() < 80).count());
            scoreRanges.put("60-69", grades.stream().filter(g -> g.getScoreRate() >= 60 && g.getScoreRate() < 70).count());
            scoreRanges.put("0-59", grades.stream().filter(g -> g.getScoreRate() < 60).count());
            
            statistics.put("scoreRanges", scoreRanges);
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", statistics
            );
            
        } catch (Exception e) {
            log.error("获取作业成绩统计失败", e);
            throw new Exception("获取作业成绩统计失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getStudentAverageGrade(String studentName) throws Exception {
        try {
            var student = userMapper.getUserByUsername(studentName);
            if (student == null) {
                return Map.of("code", 404, "msg", "学生不存在");
            }
            
            Double averageGrade = gradeMapper.getAverageGradeByStudent(student.getUser_id());
            List<Grade> allGrades = gradeMapper.getGradesByStudent(student.getUser_id());
            
            Map<String, Object> result = new HashMap<>();
            result.put("averageGrade", averageGrade != null ? averageGrade : 0.0);
            result.put("totalWorks", allGrades.size());
            
            // 按课程分组统计
            Map<String, List<Grade>> gradesByCourse = new HashMap<>();
            for (Grade grade : allGrades) {
                gradesByCourse.computeIfAbsent(grade.getCourseName(), k -> new ArrayList<>()).add(grade);
            }
            
            Map<String, Double> courseAverages = new HashMap<>();
            for (Map.Entry<String, List<Grade>> entry : gradesByCourse.entrySet()) {
                double avg = entry.getValue().stream()
                    .mapToDouble(Grade::getScoreRate)
                    .average()
                    .orElse(0.0);
                courseAverages.put(entry.getKey(), avg);
            }
            
            result.put("courseAverages", courseAverages);
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", result
            );
            
        } catch (Exception e) {
            log.error("获取学生平均成绩失败", e);
            throw new Exception("获取学生平均成绩失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> exportGrades(Integer courseId, String teacherName) throws Exception {
        try {
            var teacher = userMapper.getUserByUsername(teacherName);
            var course = courseMapper.getCourseById(courseId);
            
            if (course == null) {
                return Map.of("code", 404, "msg", "课程不存在");
            }
            
            if (!course.getTeacherId().equals(teacher.getUser_id())) {
                return Map.of("code", 403, "msg", "您没有权限导出此课程成绩");
            }
            
            List<Grade> grades = gradeMapper.getGradesByCourse(courseId);
            
            // 这里可以扩展为生成Excel文件等功能
            return Map.of(
                "code", 200,
                "msg", "导出成功",
                "data", grades
            );
            
        } catch (Exception e) {
            log.error("导出成绩失败", e);
            throw new Exception("导出成绩失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getGradeRanking(Integer courseId) throws Exception {
        try {
            List<Grade> grades = gradeMapper.getGradesByCourse(courseId);
            
            // 按成绩排序
            grades.sort((g1, g2) -> Double.compare(g2.getScoreRate(), g1.getScoreRate()));
            
            // 添加排名信息
            for (int i = 0; i < grades.size(); i++) {
                // 这里可以添加排名字段到Grade对象中
            }
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", grades
            );
            
        } catch (Exception e) {
            log.error("获取成绩排名失败", e);
            throw new Exception("获取成绩排名失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getGradeDistribution(Integer courseId) throws Exception {
        try {
            List<Grade> distribution = gradeMapper.getGradeDistribution(courseId);
            
            return Map.of(
                "code", 200,
                "msg", "获取成功",
                "data", distribution
            );
            
        } catch (Exception e) {
            log.error("获取成绩分布失败", e);
            throw new Exception("获取成绩分布失败：" + e.getMessage());
        }
    }
}
