package com.example.spsever.mapper;

import com.example.spsever.domain.Friend;
import com.example.spsever.domain.User;
import com.example.spsever.dto.UserProfileDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    String getNickNameByUsername(String username);
    String getNickNameByUserId(Integer userId);
    void updateNickNameByUsername(@Param("username") String username, @Param("nickName") String nickName);
    List<User> getUser(String username);
    void requestFriend(Friend friend);
    void addFriend(@Param("user1") Integer uid1, @Param("user2")Integer uid2);
    void removeFriend(@Param("user1") Integer uid1, @Param("user2") Integer uid2);
    List<Integer> getRequestFriends(Integer uid);
    List<Integer> getAcceptFriends(Integer uid);
    List<Integer> getTrueRequestFriends(Integer uid);
    List<Integer> getTrueAcceptFriends(Integer uid);
    Integer getUserIdByUsername(String username);
    String getUsernameIdByUserId(Integer userId);
    User getUserById(Integer uid);
    User getUserByUsername(String username);
    void addUser(User user);
    void updateUserProfile(UserProfileDTO userProfileDTO);
    void updateAvatarUrlByUsername(String username, String avatarUrl);
    UserProfileDTO getUserProfile(String username);
    UserProfileDTO getUserProfileByUserId(Integer userId);
    
    //获取所有用户ID
    List<Integer> getAllUserIds();
    
    //为用户分配角色
    void assignUserRole(@Param("userId") Integer userId, @Param("roleId") Integer roleId);
}
