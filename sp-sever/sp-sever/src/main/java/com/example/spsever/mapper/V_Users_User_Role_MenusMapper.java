package com.example.spsever.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface V_Users_User_Role_MenusMapper {
    List<String> getPathsByUsername(String username);
}
