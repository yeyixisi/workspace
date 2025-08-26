package com.example.spsever.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

public interface MinIOService {
    void createBucket(String bucketName) throws Exception;
    void deleteBucket(String bucketName) throws Exception;
    String uploadFile(String bucketName, MultipartFile file) throws Exception;
    void uploadText(String bucketName, String objectName, String content);
    void ensureBucketExists(String bucketName)throws Exception;
    void putObject(String bucketName, String objectName, InputStream stream, long size, String contentType) throws Exception;
    Map<String, Integer> getRecentChatPartners(String userId,String username) throws Exception;
    List<Map<String, String>> getChatMessagesBetween(String userId, String selfUsername, String targetUsername) throws Exception;

    // 生成对象的预签名访问URL
    String getPresignedUrl(String bucketName, String objectName) throws Exception;
}
