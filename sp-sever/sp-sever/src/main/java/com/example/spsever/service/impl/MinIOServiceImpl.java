package com.example.spsever.service.impl;

import com.example.spsever.service.MinIOService;
import io.micrometer.core.instrument.util.IOUtils;
import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.Item;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Slf4j
@Service
public class MinIOServiceImpl implements MinIOService {
    @Resource
    MinioClient minioClient;

    @Override
    public void createBucket(String bucketName) throws Exception {
        //创建bucket
        boolean isBucketExists = minioClient.bucketExists(BucketExistsArgs.builder()
                .bucket(bucketName).build());
        if (!isBucketExists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());

        } else {
            log.debug(bucketName + "已存在");
        }
    }

    @Override
    public void deleteBucket(String bucketName) throws Exception {
        //删除bucket
        minioClient.removeBucket(RemoveBucketArgs.builder().bucket(bucketName).build());
    }

    @Override
    public String uploadFile(String bucketName, MultipartFile file) throws Exception {
        // 使用 UUID 拼接文件名，确保唯一性
        String originalFilename = file.getOriginalFilename();
        String extension = "";

        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String uniqueFileName = UUID.randomUUID().toString() + extension;

        // 上传文件到 MinIO
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(uniqueFileName)
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build()
        );

        // 返回预签名URL（临时访问链接，有效期默认7天）
        String fileUrl = minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.GET)
                        .bucket(bucketName)
                        .object(uniqueFileName)
                        .build()
        );

        return fileUrl;
    }


    @Override
    public void uploadText(String bucketName, String objectName, String content) {
        try {
            // 将字符串转为输入流，并指定Content-Type为文本类型
            InputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(inputStream, content.getBytes().length, -1)
                            .contentType("text/plain")
                            .build()
            );
            inputStream.close();
        } catch (Exception e) {
            throw new RuntimeException("上传文本失败", e);
        }
    }

    // 确保存储桶存在
    public void ensureBucketExists(String bucketName) throws Exception {
        boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!found) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        }
    }

    /**
     * 上传对象流到指定 MinIO 桶。
     * @param bucketName 目标桶名
     * @param objectName 存储对象名（路径）
     * @param stream 数据输入流
     * @param size 流大小（单位字节）
     * @param contentType 内容类型
     */
    public void putObject(String bucketName, String objectName, InputStream stream, long size, String contentType) throws Exception {
        ensureBucketExists(bucketName);
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .stream(stream, size, -1)
                        .contentType(contentType)
                        .build()
        );
    }

    @Override
    public String getPresignedUrl(String bucketName, String objectName) throws Exception {
        ensureBucketExists(bucketName);
        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.GET)
                        .bucket(bucketName)
                        .object(objectName)
                        .build()
        );
    }


    public List<InputStream> getUserChatLogZips(String userId) throws Exception {
        String bucket = "user" + userId;
        ensureBucketExists(bucket);

        List<InputStream> result = new ArrayList<>();
        Iterable<Result<Item>> items = minioClient.listObjects(
                ListObjectsArgs.builder().bucket(bucket).prefix("chatLogs/").build()
        );
        for (Result<Item> item : items) {
            String objectName = item.get().objectName();
            InputStream stream = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build()
            );
            result.add(stream);
        }
        return result;
    }

    public List<String> extractAllChatLines(String userId) throws Exception {
        List<String> result = new ArrayList<>();
        List<InputStream> zipStreams = getUserChatLogZips(userId);
        for (InputStream zipStream : zipStreams) {
            try (ZipInputStream zis = new ZipInputStream(zipStream, StandardCharsets.UTF_8)) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (!entry.getName().endsWith(".log")) {
                        // 跳过非日志文件
                        zis.closeEntry();
                        continue;
                    }

                    BufferedReader reader = new BufferedReader(new InputStreamReader(zis, StandardCharsets.UTF_8));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        result.add(line);
                    }
                    // 读取完当前entry后，closeEntry()由getNextEntry自动调用，这里不需要调用reader.close()
                }
            }
        }
        return result;
    }


    /**
     * 获取与该用户有聊天记录的用户名及频率（用于最近联系人分析）。
     */
    public Map<String, Integer> getRecentChatPartners(String userId,String username) throws Exception {
        List<String> lines = extractAllChatLines(userId);
        Map<String, Integer> frequencyMap = new HashMap<>();

        for (String line : lines) {
            // 解析形如：[时间][SENT] sender -> receiver: 内容
            String[] parts = line.split("] ");
            if (parts.length < 2) continue;

            String content = parts[1];
            if (!content.contains("->")) continue;
            String[] tokens = content.split("->");
            if (tokens.length < 2) continue;

            String sender = tokens[0].replace("[SENT]", "").replace("[RECEIVED]", "").trim();
            String receiver = tokens[1].split(":" )[0].trim();
            // 判断当前用户是发送者还是接收者
            String other = sender.equals(username) ? receiver : sender;

            frequencyMap.put(other, frequencyMap.getOrDefault(other, 0) + 1);
        }

        return frequencyMap;
    }


    // 解析指定两个用户之间的消息
    @Override
    public List<Map<String, String>> getChatMessagesBetween(String userId, String selfUsername, String targetUsername) throws Exception {
        List<String> lines = extractAllChatLines(userId);
        List<Map<String, String>> result = new ArrayList<>();

        for (String line : lines) {
            try {
                if (!line.contains("] ") || !line.contains("->")) continue;

                String[] parts = line.split("] ", 2);
                String timestampStr = parts[0].replace("[", "").trim();
                String body = parts[1];

                String[] fromTo = body.split("->");
                if (fromTo.length < 2) continue;

                String from = fromTo[0].replace("[SENT]", "").replace("[RECEIVED]", "").trim();
                String toAndMsg = fromTo[1];
                String to = toAndMsg.substring(0, toAndMsg.indexOf(":")).trim();
                String msg = toAndMsg.substring(toAndMsg.indexOf(":") + 1).trim();

                boolean isMatch = (from.equals(selfUsername) && to.equals(targetUsername)) ||
                        (to.equals(selfUsername) && from.equals(targetUsername));

                if (!isMatch) continue;

                Map<String, String> item = new HashMap<>();
                item.put("from", from.equals(selfUsername) ? "me" : "friend");
                item.put("text", msg);
                item.put("timestamp", timestampStr);
                result.add(item);
            } catch (Exception e) {
                log.warn("解析聊天记录失败: {}", line);
            }
        }

        return result;
    }
}