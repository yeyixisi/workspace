package com.example.spsever.service.impl;

import com.example.spsever.dto.UserProfileDTO;
import com.example.spsever.mapper.UserMapper;
import com.example.spsever.service.MinIOService;
import com.example.spsever.service.UserService;
import com.example.spsever.domain.Friend;
import com.example.spsever.domain.User;
import com.example.spsever.utils.DTOStringCleaner;
import com.example.spsever.utils.MinioLogFlusher;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.Null;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
public class UserServiceImpl implements UserService {
    @Resource
    private UserMapper userMapper;
    @Resource
    MinIOService minIOService;
    @Resource
    MinioLogFlusher minioLogFlusher;
    @Override
    public Map<String, Object> getNickName(String username) {
        String nickName=userMapper.getNickNameByUsername(username);
        Map<String,Object> map=new HashMap<>();
        map.put("nickName",nickName);
        map.put("username",username);
        map.put("code",200);
        map.put("status","success");
        return map;
    }

    @Override
    public Map<String, Object> updateNickName(String username,String newNickName) {
        userMapper.updateNickNameByUsername(username,newNickName);
        Map<String,Object> map=new HashMap<>();
        map.put("code",200);
        map.put("status","success");
        return map;
    }

    @Override
    public Map<String, Object> getUser(String username) {
        List<User> users=userMapper.getUser(username);
        Map<String,Object> map=new HashMap<>();
        map.put("users",users);
        map.put("查询字段",username);
        map.put("code",200);
        map.put("status","success");
        return map;
    }

    @Override
    public Map<String, Object> requestFriend(String username, String friendUsername) {
        Integer requestUserId=userMapper.getUserIdByUsername(username);
        Integer acceptUserId=userMapper.getUserIdByUsername(friendUsername);
        Friend friend=new Friend();
        friend.setRequester_id(requestUserId);
        friend.setAcceptor_id(acceptUserId);
        userMapper.requestFriend(friend);
        Map<String,Object> map=new HashMap<>();
        map.put("requestor",username);
        map.put("acceptor",friendUsername);
        map.put("code",200);
        map.put("status","success");
        return map;
    }

    @Override
    public Map<String, Object> getFriends(String username) {
        Integer UserId=userMapper.getUserIdByUsername(username);
        List<Integer> requestFriends=userMapper.getTrueRequestFriends(UserId);
        System.out.println("requestFriends"+requestFriends);
        List<Integer> acceptFriends=userMapper.getTrueAcceptFriends(UserId);
        System.out.println("acceptFriends"+acceptFriends);
        List<Integer> friends = Stream.concat(requestFriends.stream(), acceptFriends.stream())
                .distinct()
                .collect(Collectors.toList());
        System.out.println("uid:"+friends);
        List<UserProfileDTO> friendUsers = friends.stream()
                .map(userId -> userMapper.getUserProfileByUserId(userId))
                .collect(Collectors.toList());
        Map<String,Object> map=new HashMap<>();
        map.put("username",username);
        map.put("friends",friendUsers);
        map.put("code",200);
        map.put("status","success");
        return map;
    }
    public Map<String, Object> getRequestFriends(String username) {
        Integer UserId=userMapper.getUserIdByUsername(username);
        List<Integer> requestFriends=userMapper.getRequestFriends(UserId);
        List<UserProfileDTO> friendUsers = requestFriends.stream()
                .map(userId -> userMapper.getUserProfileByUserId(userId))
                .collect(Collectors.toList());
        Map<String,Object> map=new HashMap<>();
        map.put("username",username);
        map.put("friends",friendUsers);
        map.put("code",200);
        map.put("status","success");
        return map;
    }

    @Override
    public Map<String, Object> returnAnswer(String from, String to, String answer) {
        Map<String, Object> map =new HashMap<>();
        if(answer.equals("accept")){
            Integer requestUserId=userMapper.getUserIdByUsername(from);
            Integer acceptUserId=userMapper.getUserIdByUsername(to);
            userMapper.addFriend(requestUserId,acceptUserId);
            map.put("requestor",to);
            map.put("acceptor",from);
            map.put("code",200);
            map.put("status","success");
            return map;
        }else {
            Integer requestUserId=userMapper.getUserIdByUsername(from);
            Integer acceptUserId=userMapper.getUserIdByUsername(to);
            userMapper.removeFriend(requestUserId,acceptUserId);
            map.put("requestor",to);
            map.put("acceptor",from);
            map.put("code",200);
            map.put("status","success");
            return map;
        }
    }

    @Override
    public Map<String, Object> getChatFriends(String username) throws Exception {
        Map<String,Object> res=new HashMap<>();
        String uId=userMapper.getUserIdByUsername(username).toString();
        Map<String,Integer>uIds=minIOService.getRecentChatPartners(uId,username);
        // 将 Map 的 keySet 转换为 List 并放入返回的 Map 中
        List<String> friendList = new ArrayList<>(uIds.keySet());
        List<UserProfileDTO> friendUsers = friendList.stream()
                .map(userName -> userMapper.getUserProfile(userName))
                .collect(Collectors.toList());
        res.put("friends",friendUsers);
        res.put("code",200);
        res.put("status","success");
        return res;
    }

    @Override
    public Map<String, Object> getMessages(String user1, String user2) throws Exception {
        Map<String,Object> res=new HashMap<>();
        //minioLogFlusher.flushLogs();
        String uId=userMapper.getUserIdByUsername(user1).toString();
        List<Map<String, String>>chatMessages=minIOService.getChatMessagesBetween(uId,user1,user2);
        // 处理时间戳，去掉小数部分
        for (Map<String, String> message : chatMessages) {
            String timestamp = message.get("timestamp");
            if (timestamp != null && timestamp.contains(".")) {
                // 截取到"."之前的部分
                String formatted = timestamp.substring(0, timestamp.indexOf("."));
                message.put("timestamp", formatted);
            }
        }
        res.put("data",chatMessages);
        res.put("code",200);
        res.put("status","success");
        return res;
    }

    @Override
    public Map<String, Object> updateProfile(UserProfileDTO profileDTO) {
        DTOStringCleaner.clean(profileDTO);
        userMapper.updateUserProfile(profileDTO);
        Map<String,Object> res=new HashMap<>();
        res.put("code",200);
        res.put("status","success");
        return res;
    }

    @Override
    public Map<String, Object> getProfile(String username) {
        UserProfileDTO profileDTO=userMapper.getUserProfile(username);
        Map<String,Object> res=new HashMap<>();
        System.out.println("myprofile: "+profileDTO);
        res.put("data",profileDTO);
        res.put("code",200);
        res.put("status","success");
        return res;
    }

}
