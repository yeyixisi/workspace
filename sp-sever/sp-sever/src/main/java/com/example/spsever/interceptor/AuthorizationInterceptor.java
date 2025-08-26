package com.example.spsever.interceptor;


import com.example.spsever.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
@Slf4j
@Component
public class AuthorizationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, @NotNull HttpServletResponse response,
                             @NotNull Object handler) throws Exception {

        // 检查是否是公共端点（不需要认证的接口）
        String requestURI = request.getRequestURI();
        String[] publicEndpoints = {"/login", "/register", "/refreshToken", "/captcha/code", "/captcha/status"};
        
        for (String endpoint : publicEndpoints) {
            if (requestURI.endsWith(endpoint)) {
                log.info("Public endpoint accessed: " + requestURI);
                return true; // 公共端点直接放行
            }
        }

        // 从请求头获取token
        String token = request.getHeader("Authorization");
        if (!StringUtils.hasText(token) || !token.startsWith("Bearer ")) {
            log.error("Missing or invalid Authorization header for: " + requestURI);
            response.setStatus(403);
            return false;
        }

        token = token.substring(7);//取出token部分

        //判断token是否过期，过期返回401
        if(JwtUtil.isTokenExpired(token,JwtUtil.ACCESS_TOKEN)){
            log.error("token无效");
            response.setStatus(403);
            return false;
        }
        return true;
    }
}
