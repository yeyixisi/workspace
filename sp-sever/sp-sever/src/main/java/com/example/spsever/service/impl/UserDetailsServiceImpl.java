package com.example.spsever.service.impl;


import com.example.spsever.domain.Role;
import com.example.spsever.domain.User;
import com.example.spsever.mapper.LoginMapper;
import com.example.spsever.mapper.User_RoleMapper;
import com.example.spsever.mapper.V_Users_User_Role_MenusMapper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/*
 * @author yw~
 * @version 1.0
 */
@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private LoginMapper loginMapper;
    @Autowired
    private User_RoleMapper userRoleMapper;
    @Autowired
    private V_Users_User_Role_MenusMapper userRoleMenusMapper;//可以不使用
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.error(username);
        List<User> userList = loginMapper.selectByUserName(username);//根据username从数据库查出用户
        if (userList.isEmpty()) {
            throw new UsernameNotFoundException("用户不存在");
        }//简单的认证逻辑
//        if(userList.get(0).getLocked() == 1) {
//            throw new RuntimeException("账号已锁定");
//        }//判断是否被锁定
        User user = userList.get(0);
        List<Role>roles = userRoleMapper.getRolesByUsername(user.getUsername());
        log.warn(user.getUsername());
        System.out.println("userdetilssevice:"+roles);
        user.setRoles(roles);//传入用户的角色

        try {
            List<String> path = userRoleMenusMapper.getPathsByUsername(user.getUsername());
            List<String> list = path == null ? List.of() : path.stream().filter(Objects::nonNull).toList();
            user.setPermissions(new HashSet<>(list));
        } catch (Exception e) {
            // 视图/表不存在或查询失败时，降级为空权限，避免登录报错
            user.setPermissions(new HashSet<>());
            log.warn("Load permissions failed for user {}: {}", user.getUsername(), e.getMessage());
        }
        //45-47行是把数据库所存的角色可访问路径作为权限赋给用户，可以不使用
        UserDetailsImpl userL=new UserDetailsImpl();
        userL.setUser(userList.get(0));
        return userL;
    }
}
