package com.example.spsever.controller;

import com.example.spsever.service.AvatarStorageService;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.spsever.mapper.UserMapper;
import java.util.Map;

@RestController
@RequestMapping("/user/upload-avatar")
public class AvatarController {
    @Resource
    private UserMapper userMapper;
    private final AvatarStorageService avatarService;

    public AvatarController(AvatarStorageService avatarService) {
        this.avatarService = avatarService;
    }

    @PostMapping
    public ResponseEntity<?> uploadAvatar(
            @RequestParam("username") String username,
            @RequestParam("file") MultipartFile file) {

        Integer UserId=userMapper.getUserIdByUsername(username);
        try {
            String avatarUrl = avatarService.uploadUserAvatar(UserId.toString(), file);
            userMapper.updateAvatarUrlByUsername(username, avatarUrl);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "avatarUrl", avatarUrl,
                    "message", "头像上传成功"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "头像上传失败: " + e.getMessage()
            ));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAvatarUrl(
            @RequestParam("username") String username,
            @RequestParam(required = false) Integer size) {
        Integer UserId=userMapper.getUserIdByUsername(username);
        System.out.println("AvatarController.getAvatarUrl UserId="+UserId+" size="+size);
        try {
            String avatarUrl = avatarService.getAvatarUrl(UserId.toString(), size);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "avatarUrl", avatarUrl
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "获取头像失败: " + e.getMessage()
            ));
        }
    }

    @DeleteMapping
    public ResponseEntity<?> deleteAvatar(@RequestParam("username") String username) {
        Integer UserId=userMapper.getUserIdByUsername(username);
        try {
            avatarService.deleteUserAvatars(UserId.toString());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "头像删除成功"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "头像删除失败: " + e.getMessage()
            ));
        }
    }
}
