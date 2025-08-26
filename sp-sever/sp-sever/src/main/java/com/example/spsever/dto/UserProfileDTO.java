package com.example.spsever.dto;

import lombok.Data;
@Data
public class UserProfileDTO {
    String username;
    String nickname;
    Integer age;
    String gender;
    String phone;
    String email;
    String avatar;
}
