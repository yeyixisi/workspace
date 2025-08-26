package com.example.spsever.controller;

import com.example.spsever.mapper.CourseResourceMapper;
import com.example.spsever.service.MinIOService;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/video")
public class VideoController {

    @Resource
    private MinIOService minIOService;
    @Resource
    private CourseResourceMapper courseResourceMapper;

    private static final String BUCKET = "course-videos";

    // 教师上传课程视频，并在资源表登记
    @PreAuthorize("hasRole('Teacher')")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> upload(@RequestParam("courseId") Integer courseId,
                                      @RequestPart("file") MultipartFile file) throws Exception {
        // 对象名使用课程ID前缀，便于管理
        String objectName = "course-" + courseId + "/" + file.getOriginalFilename();
        minIOService.putObject(BUCKET, objectName, file.getInputStream(), file.getSize(), file.getContentType());
        String url = minIOService.getPresignedUrl(BUCKET, objectName);
        courseResourceMapper.insertResource(courseId, objectName, "video");

        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("status", "success");
        res.put("playUrl", url);
        return res;
    }

    // 学生/教师获取课程下视频的临时播放地址列表
    @PreAuthorize("hasAnyRole('Student','Teacher')")
    @PostMapping("/list")
    public Map<String, Object> list(@RequestBody Map<String, Integer> body) throws Exception {
        Integer courseId = body.get("courseId");
        List<String> objectNames = courseResourceMapper.selectUrlByCourseIdAndType(courseId, "video");
        // 将 MinIO 中保存的对象名转换为临时可播放URL
        List<String> urls = objectNames.stream().map(object -> {
            try {
                return minIOService.getPresignedUrl(BUCKET, object);
            } catch (Exception e) {
                return null;
            }
        }).filter(u -> u != null).toList();

        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("status", "success");
        res.put("data", urls);
        return res;
    }
}


