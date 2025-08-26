package com.example.spsever.mapper;


import com.example.spsever.domain.Role;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface User_RoleMapper {
    List<Role>getRolesByUsername(String username);
}
