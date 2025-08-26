package com.example.spsever.controller;

import com.example.spsever.dto.UserProfileDTO;
import com.example.spsever.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping(value = "/user",method = RequestMethod.POST)
public class UserController {
    @Resource
    private UserService userService;
    @PreAuthorize("hasRole('Student')")
    @RequestMapping(value = "/getNickName",method = RequestMethod.POST)
    public Map<String,Object> getNickName(@RequestBody Map<String,String> data) throws Exception {
        Map<String,Object> res=userService.getNickName(data.get("username"));
        return res;
    }
    @PreAuthorize("hasRole('Student')")
    @RequestMapping(value = "/getUser",method = RequestMethod.POST)
    public Map<String,Object> getUser(@RequestBody Map<String,String> data) throws Exception {
        Map<String,Object> res=userService.getUser(data.get("username"));
        return res;
    }
    @PreAuthorize("hasRole('Student')")
    @RequestMapping(value = "/requestFriend",method = RequestMethod.POST)
    public Map<String,Object> requestFriend(@RequestBody Map<String,String> data) throws Exception {
        Map<String,Object> res=userService.requestFriend(data.get("username"),data.get("friendUsername"));
        return res;
    }
    @PreAuthorize("hasRole('Student')")
    @RequestMapping(value = "/return-friend-request-answer",method = RequestMethod.POST)
    public Map<String,Object> addFriend(@RequestBody Map<String,String> data) throws Exception {
        Map<String,Object> res=userService.returnAnswer(data.get("from"),data.get("to"),data.get("answer"));
        return res;
    }
    @PreAuthorize("hasRole('Student')")
    @RequestMapping(value = "/get-friend-users",method = RequestMethod.POST)
    public Map<String,Object> getFriends(@RequestBody Map<String,String> data) throws Exception {
        Map<String,Object> res=userService.getFriends(data.get("username"));
        return res;
    }
    /*
    * 用于获取用户最近聊天用户列表
    * 参数
    * username*/
    @PreAuthorize("hasRole('Student')")
    @RequestMapping(value = "/get-chat-users",method = RequestMethod.POST)
    public Map<String,Object> getChatUsers(@RequestBody Map<String,String> data) throws Exception {
        Map<String,Object> res=userService.getChatFriends(data.get("username"));
        return res;
    }
    /*
    * 用于获取用户近期消息列表
    * 参数
    * fromUsername，toUsername*/
    @RequestMapping(value = "/get-message",method = RequestMethod.POST)
    public Map<String,Object>getMessage(@RequestBody Map<String,String> data) throws Exception {
        System.out.println(data);
        Map<String,Object> res=userService.getMessages(data.get("fromUsername"),data.get("toUsername"));
        return res;
    }
    /*
    * 用于获取用户的请求好友列表
    * 参数
    * username*/
    @PreAuthorize("hasRole('Student')")
    @RequestMapping(value = "/get-friend-requests",method = RequestMethod.POST)
    public Map<String,Object> getRequestUsers(@RequestBody Map<String,String> data) throws Exception {
        Map<String,Object> res=userService.getRequestFriends(data.get("username"));
        return res;
    }
    /*
    用于更新用户信息
    * 参数
    * username,nickname*/
    @RequestMapping(value = "/update-profile",method = RequestMethod.POST)
    public Map<String,Object> updateProfile(@RequestBody UserProfileDTO userProfileDTO) throws Exception {
        System.out.println("UserProfileDTO: "+userProfileDTO);
        Map<String,Object> res=userService.updateProfile(userProfileDTO);
        return res;
    }
    @RequestMapping(value = "/profile",method = RequestMethod.POST)
    public Map<String,Object> getProfile(@RequestBody Map<String,String> data) throws Exception {
        Map<String,Object> res=userService.getProfile(data.get("username"));
        return res;
    }
}
