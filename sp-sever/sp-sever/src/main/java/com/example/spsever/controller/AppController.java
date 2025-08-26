package com.example.spsever.controller;
import com.example.spsever.domain.User;
import com.example.spsever.dto.RegisterDTO;
import com.example.spsever.mapper.UserMapper;
import com.example.spsever.service.MinIOService;
import com.example.spsever.service.UserService;
import com.example.spsever.service.impl.AppServiceImpl;
import com.example.spsever.utils.RefreshToken;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
//Controller层，用于接受客户端请求，调用服务
@RestController
public class AppController {
    @Autowired
    private AppServiceImpl appService;
    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserService userService;
    @Autowired
    private UserMapper userMapper;

    @RequestMapping(value = "/register", method = RequestMethod.POST)
    public Map<String, Object> register(@RequestBody RegisterDTO dto) throws Exception {
        String redisKey = "captcha:" + dto.getUuid();
        String redisCode = redisTemplate.opsForValue().get(redisKey);

        if (redisCode == null) {
            return Map.of("code", 400, "msg", "验证码已过期");
        }

        if (!redisCode.equalsIgnoreCase(dto.getCode())) {
            return Map.of("code", 401, "msg", "验证码错误");
        }

        // 验证两次密码是否一致
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            return Map.of("code", 402, "msg", "两次密码不一致");
        }

        // 判断用户名是否已存在
        if (userMapper.getUserByUsername(dto.getUsername()) != null) {
            System.out.println("dto: "+userMapper.getUserByUsername(dto.getUsername()));
            return Map.of("code", 403, "msg", "用户名已存在");
        }

        // 密码加密
        String encodedPassword = passwordEncoder.encode(dto.getPassword());

        // 保存用户
        User newUser = new User();
        newUser.setUsername(dto.getUsername());
        newUser.setPassword(encodedPassword);
        newUser.setCreated(LocalDateTime.now());
        System.out.println(newUser);
        userMapper.addUser(newUser);

        // 删除验证码缓存
        redisTemplate.delete(redisKey);
        return Map.of("code", 200, "msg", "注册成功");
    }
    @RequestMapping(value = "/refreshToken",method = RequestMethod.POST)
    public Map<String,Object> refreshToken(@RequestBody RefreshToken refreshToken){
        try{
            System.out.println(refreshToken);
            return appService.refreshToken(refreshToken.getRefreshToken());
        }catch (Exception e){
            System.out.println(e);
        }
        return null;
    }
}
