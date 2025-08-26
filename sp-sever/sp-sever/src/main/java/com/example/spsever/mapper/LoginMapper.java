package com.example.spsever.mapper;


import com.example.spsever.domain.Role;
import com.example.spsever.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

//数据库调用接口
@Mapper
public interface LoginMapper {

    List<User> selectByUserName(@Param("username") String username);
    //在xml配置文件中设置对应SQL语句

}