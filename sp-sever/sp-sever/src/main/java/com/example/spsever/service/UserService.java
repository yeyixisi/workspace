package com.example.spsever.service;

import com.example.spsever.domain.Friend;
import com.example.spsever.domain.User;
import com.example.spsever.dto.UserProfileDTO;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface UserService {
    Map<String, Object> getNickName (String username);
    Map<String, Object> updateNickName (String username, String newNickName);
    Map<String, Object> getUser (String username);
    Map<String, Object> requestFriend (String username, String friendUsername);
    Map<String, Object> getFriends (String username);
    Map<String, Object> getRequestFriends (String username);
    Map<String, Object> returnAnswer (String from,String to,String answer);
    Map<String, Object> getChatFriends (String username) throws Exception;
    Map<String, Object> getMessages (String user1,String user2) throws Exception;
    Map<String, Object> updateProfile (UserProfileDTO profileDTO);
    Map<String, Object> getProfile (String username);
}
