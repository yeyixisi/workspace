package com.example.spsever.controller;


import com.example.spsever.mapper.UserMapper;
import com.example.spsever.service.MinIOService;
import com.example.spsever.service.UserService;
import com.example.spsever.utils.LocalChatLogger;
import com.example.spsever.domain.Message;
import jakarta.annotation.Resource;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
public class MessageController {

    @Resource
    private SimpUserRegistry userRegistry;
    @Resource
    private SimpMessagingTemplate messagingTemplate;
    @Resource
    private UserService userService;
    @Resource
    private UserMapper userMapper;
    @Resource
    private MinIOService minioService;
    private final Map<String, Object> lockMap = new ConcurrentHashMap<>();

    public void printConnectedUsers() {
        userRegistry.getUsers().stream()
                .map(u -> u.getName())
                .forEach(System.out::println);
    }
    
    @MessageMapping("/hello")
    @SendTo("/topic/greetings")
    public String greeting(String message) throws Exception {
        Thread.sleep(1000); // simulated delay
        printConnectedUsers();
        return message;
    }

    @MessageMapping("/chat")
    public void handleChat(@Payload Message message) throws Exception {
        System.out.println("收到聊天消息: " + message);
        System.out.println("目标用户: " + message.getToUsername());

        // 检查目标用户是否在线
        SimpUser targetUser = userRegistry.getUser(message.getToUsername());
        if (targetUser == null) {
            System.out.println("目标用户不在线: " + message.getToUsername());
            // 可以选择将消息存储到数据库或文件中以供离线时读取
        }

        String fromUserId = userMapper.getUserIdByUsername(message.getFromUsername()).toString();
        String toUserId = userMapper.getUserIdByUsername(message.getToUsername()).toString();
        
        if (message.getMessage() != null && message.getToUsername() != null) {
            try {
                // 发送给目标用户
                messagingTemplate.convertAndSendToUser(message.getToUsername(), "/queue/chat", message);
                
                // 记录日志
                String fromUser = message.getFromUsername();
                LocalChatLogger.appendToLocalLog(fromUserId,
                        formatLogEntry(fromUser, message.getToUsername(), message.getMessage(), "SENT"));

                LocalChatLogger.appendToLocalLog(toUserId,
                        formatLogEntry(fromUser, message.getToUsername(), message.getMessage(), "RECEIVED"));
            } catch (Exception e) {
                System.err.println("发送消息失败: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("消息内容或目标用户为空");
        }
    }
    
    // 格式化日志条目
    private String formatLogEntry(String from, String to, String content, String direction) {
        return String.format("[%s][%s] %s -> %s: %s",
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                direction,
                from,
                to,
                content
        );
    }
    
    @MessageMapping("/requestFriend")
    public void handleRequestFriend(@Payload Map<String,Object> message) throws Exception {
        System.out.println("收到好友请求: " + message);
        
        if (message.get("fromUsername") != null && message.get("toUsername") != null) {
            String fromUsername = message.get("fromUsername").toString();
            String toUsername = message.get("toUsername").toString();
            
            // 检查目标用户是否在线
            SimpUser targetUser = userRegistry.getUser(toUsername);
            if (targetUser == null) {
                System.out.println("目标用户不在线: " + toUsername);
            }
            
            Integer fromId = userMapper.getUserIdByUsername(fromUsername);
            Integer acceptId = userMapper.getUserIdByUsername(toUsername);
            List<Integer> acceptIds = userMapper.getAcceptFriends(fromId);

            if (acceptIds.contains(acceptId)) {
                System.out.println("已经加过了");
            } else {
                try {
                    messagingTemplate.convertAndSendToUser(toUsername, "/queue/requestFriend", message);
                    userService.requestFriend(fromUsername, toUsername);
                } catch (Exception e) {
                    System.err.println("发送好友请求失败: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } else {
            System.out.println("好友请求参数不完整");
        }
    }
}