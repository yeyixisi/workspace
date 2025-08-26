package com.example.spsever.utils;

import com.example.spsever.service.MinIOService;
import io.minio.errors.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Component
public class MinioLogFlusher {

    private static final String BASE_DIR = "D:\\minio-data\\chat_logs";

    @Autowired
    private MinIOService minioService;

    /**
     * 定时任务：每5分钟扫描本地日志目录，将 .log 文件压缩上传至 MinIO 后删除。
     */
    @Scheduled(fixedRate = 3 * 1000) // 每5分钟执行一次
    public void flushLogs() {
        File baseDir = new File(BASE_DIR);
        if (!baseDir.exists()) return;
        for (File userDir : baseDir.listFiles(File::isDirectory)) {
            for (File logFile : userDir.listFiles((dir, name) -> name.endsWith(".log"))) {
                try {
                    String zipPath = compressLogFile(logFile);
                    uploadToMinIO(userDir.getName(), zipPath);
                    Files.delete(logFile.toPath());
                    Files.delete(Paths.get(zipPath));
                } catch (Exception e) {
                    System.err.println("日志上传失败: " + logFile.getName());
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 将指定的日志文件压缩为 .zip 格式，便于上传与存储。
     */
    private String compressLogFile(File logFile) throws IOException {
        String zipPath = logFile.getAbsolutePath().replace(".log", ".zip");
        try (FileOutputStream fos = new FileOutputStream(zipPath);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry entry = new ZipEntry(logFile.getName());
            zos.putNextEntry(entry);
            Files.copy(logFile.toPath(), zos);
            zos.closeEntry();
        }
        return zipPath;
    }

    /**
     * 将压缩日志文件上传至 MinIO（chatLogs 目录下），桶名为 user+userId。
     */
    private void uploadToMinIO(String userDirName, String zipFilePath) throws Exception {
        String userId = userDirName.replace("user_", "");
        String objectName = "chatLogs/" + Paths.get(zipFilePath).getFileName().toString();
        File zipFile = new File(zipFilePath);

        try (InputStream is = new FileInputStream(zipFile)) {
            minioService.putObject("user" + userId, objectName, is, zipFile.length(), "application/zip");
        }
    }
}
