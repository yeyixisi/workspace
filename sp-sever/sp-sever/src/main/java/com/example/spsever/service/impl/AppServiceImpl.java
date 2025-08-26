package com.example.spsever.service.impl;


import com.example.spsever.service.AppService;
import com.example.spsever.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AppServiceImpl implements AppService {
    @Override
    public Map<String, Object> refreshToken(String refreshToken) {
        Map<String,Object> res = new HashMap<>();
        Map<String,Object> data = new HashMap<>();
        System.out.println(refreshToken);
        try {
            if(!JwtUtil.isTokenExpired(refreshToken,JwtUtil.REFRESH_TOKEN)){
                Claims claims = JwtUtil.parseJWT(refreshToken,JwtUtil.REFRESH_TOKEN);
                String username = claims.getSubject();
                String role = claims.get("role").toString();
                String ACCESS_TOKEN= JwtUtil.createJWT(username,role,JwtUtil.ACCESS_TOKEN);
                data.put("ACCESS_TOKEN",ACCESS_TOKEN);
                res.put("code",200);
            }else{
                res.put("code",401);
            }
        }catch (Exception e){
            System.out.println(e);
        }
        res.put("data",data);
        return res;
    }


}
