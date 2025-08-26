package com.example.spsever.utils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

public class LocalChatLogger {
    private static final String BASE_DIR = "D:\\minio-data\\chat_logs";
    private static final Map<String, ReentrantLock> userLocks = new ConcurrentHashMap<>();

    /**
     * 将聊天记录写入本地日志文件。
     * 日志文件以用户ID和小时为单位命名（如 chat_2025-06-25_21.log），确保并发写入安全。
     */
    public static void appendToLocalLog(String userId, String content) throws IOException {
        String timeSuffix = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH"));
        String dirPath = BASE_DIR + "/user_" + userId;
        String fileName = "chat_" + timeSuffix + ".log";
        Path filePath = Paths.get(dirPath, fileName);

        Files.createDirectories(filePath.getParent());
        ReentrantLock lock = userLocks.computeIfAbsent(userId, k -> new ReentrantLock());

        lock.lock();
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(content);
            writer.newLine();
        } finally {
            lock.unlock();
        }
    }
}