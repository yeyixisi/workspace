package com.example.spsever.service;

import io.minio.*;
import io.minio.errors.MinioException;
import io.minio.http.Method;
import io.minio.messages.Item;
import jakarta.annotation.Resource;
import org.imgscalr.Scalr;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class AvatarStorageService {

    @Resource
    private MinioClient minioClient;

    // 缩略图尺寸列表
    private final List<Integer> thumbnailSizes = Arrays.asList(32, 64, 150);

    /**
     * 上传用户头像，生成缩略图，返回访问原图的URL
     */
    public String uploadUserAvatar(String userId, MultipartFile file)
            throws IOException, MinioException, NoSuchAlgorithmException, InvalidKeyException {

        // 校验文件是否图片
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("只支持图片文件");
        }

        String extension = getFileExtension(file.getOriginalFilename());
        String fileName = UUID.randomUUID() + "." + extension;

        String objectKey = buildObjectKey("original", fileName);

        // 上传原图
        uploadObject(file.getInputStream(), file.getSize(), contentType, objectKey,userId);

        // 生成缩略图
        byte[] imageBytes = file.getBytes();
        generateAndUploadThumbnails(userId, imageBytes, extension);

        // 返回访问URL
        return getAccessUrl(objectKey,userId);
    }

    /**
     * 获取头像访问URL
     * size为空返回原图，size指定返回缩略图URL
     */
    public String getAvatarUrl(String userId, Integer size)
            throws MinioException, NoSuchAlgorithmException, InvalidKeyException, IOException {

        String type = size == null ? "original" : "thumbnail";
        String fileName = size == null ? "latest" : size + "x" + size;

        String objectKey = buildObjectKey(type, fileName);
        return getAccessUrl(objectKey,userId);
    }

    /**
     * 删除用户所有头像（原图+缩略图）
     */
    public void deleteUserAvatars(String userId)
            throws MinioException, NoSuchAlgorithmException, InvalidKeyException, IOException {

        Iterable<Result<Item>> items = minioClient.listObjects(
                ListObjectsArgs.builder()
                        .bucket("user"+userId)
                        .build());

        for (Result<Item> result : items) {
            String objectName = result.get().objectName();
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket("user"+userId)
                    .object(objectName)
                    .build());
        }
    }

    // ---------- 私有辅助方法 ----------

    private String buildObjectKey(String type, String fileName) {
        // 对象路径格式：userId/avatar/type/fileName
        return String.format("avatar/%s/%s", type, fileName);
    }

    private void uploadObject(InputStream stream, long size, String contentType, String objectKey,String userId)
            throws MinioException, NoSuchAlgorithmException, InvalidKeyException, IOException {
        minioClient.putObject(PutObjectArgs.builder()
                .bucket("user"+userId)
                .object(objectKey)
                .stream(stream, size, -1)
                .contentType(contentType)
                .build());
    }

    private void generateAndUploadThumbnails(String userId, byte[] imageBytes, String extension)
            throws IOException, MinioException, NoSuchAlgorithmException, InvalidKeyException {
        BufferedImage srcImage;
        try (InputStream is = new ByteArrayInputStream(imageBytes)) {
            srcImage = ImageIO.read(is);
        }

        for (int size : thumbnailSizes) {
            BufferedImage thumbnail = Scalr.resize(srcImage, size);
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            ImageIO.write(thumbnail, extension, os);

            String objectKey = buildObjectKey("thumbnail", size + "x" + size + "." + extension);

            try (InputStream is = new ByteArrayInputStream(os.toByteArray())) {
                uploadObject(is, os.size(), "image/" + extension, objectKey,userId);
            }
        }
    }

    private String getAccessUrl(String objectKey,String userId)
            throws MinioException, NoSuchAlgorithmException, InvalidKeyException, IOException {

        return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                .method(Method.GET)
                .bucket("user"+userId)
                .object(objectKey)
                .expiry(7, TimeUnit.DAYS)
                .build());
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "png";
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }
}
