package com.example.spsever.filter;


import com.example.spsever.utils.JwtUtil;
import com.example.spsever.domain.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.core.AuthenticationException;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class CustomUsernamePasswordAuthenticationFilter extends UsernamePasswordAuthenticationFilter {
    //接收请求参数
    @Override
    public Authentication attemptAuthentication(HttpServletRequest req, HttpServletResponse res) throws AuthenticationException {
        if (!req.getMethod().equals("POST")) {
            throw new AuthenticationServiceException("Authentication method not supported: " + req.getMethod());
        }//判断是否为post请求
        StringBuilder str= new StringBuilder();//将会用str暂存req的数据
        User map=null;//将会用map获取req的用户信息
        try {
            BufferedReader reader = req.getReader();
            String line = null;
            while ((line = reader.readLine()) != null) {
                str.append(line);
            }//将req的数据读到str中
            map=new ObjectMapper().readValue(str.toString(), User.class);//用ObjectMapper方法将str以User类的形式转换到map
        } catch (IOException e) {
            throw new RuntimeException(e);
        }//读的过程需要用try catch

        UsernamePasswordAuthenticationToken authRequest = UsernamePasswordAuthenticationToken.unauthenticated(map.getUsername(), map.getPassword());
        //创建Authentication
        this.setDetails(req, authRequest);


        Authentication authenticationToken=this.getAuthenticationManager().authenticate(authRequest);
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        return authenticationToken;
        //返回由认证管理器认证过的Authentication
    }
    //设置/login接口登录成功以后的接口返回
    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response,
                                            FilterChain chain, Authentication authResult) throws IOException, ServletException {
        Map<String,Object> map=new HashMap<>();
        map.put("code",200);
        map.put("msg","登录成功");
        map.put("authentication",authResult);
        System.out.println("CUPAFauR:"+authResult);
        //生成token发给前端
        String username=authResult.getPrincipal().toString();
        Collection<? extends GrantedAuthority> roles = authResult.getAuthorities();
        String userRole="";
        for (GrantedAuthority authority : roles) {
            if(authority.getAuthority().equals("ROLE_Admin")) {userRole="admin";break;}
            else if(authority.getAuthority().equals("ROLE_Teacher")) {userRole="teacher";break;}
            else if(authority.getAuthority().equals("ROLE_Student")) {userRole="student";break;}
        }
        Map<String,Object> data = new HashMap<>();
        String ACCESS_TOKEN= JwtUtil.createJWT(username,userRole,JwtUtil.ACCESS_TOKEN);
        String REFRESH_TOKEN= JwtUtil.createJWT(username,userRole,JwtUtil.REFRESH_TOKEN);
        data.put("ACCESS_TOKEN",ACCESS_TOKEN);
        data.put("REFRESH_TOKEN",REFRESH_TOKEN);
        map.put("data",data);

        String str=new ObjectMapper().writeValueAsString(map);
        response.setContentType("application/json;charset=utf-8");
        System.out.println("CUPAFstr:"+str);
        response.getWriter().println(str);
    }
    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response,
                                              AuthenticationException failed) throws IOException, ServletException {
        Map<String,Object> map=new HashMap<>();
        map.put("code",302);
        map.put("msg","用户名或密码错误，登录失败");
        log.error("登录失败");
        String str=new ObjectMapper().writeValueAsString(map);
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().println(str);

    }
}