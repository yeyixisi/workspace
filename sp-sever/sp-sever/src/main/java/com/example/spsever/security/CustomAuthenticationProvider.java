package com.example.spsever.security;


import com.example.spsever.service.impl.UserDetailsServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class CustomAuthenticationProvider implements AuthenticationProvider {
    @Lazy
    @Autowired
    private UserDetailsServiceImpl userDetailsService;
    
    @Lazy
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        //从传入的Authentication对象中获取用户的凭证信息
        String username = authentication.getName();
        String password = authentication.getCredentials().toString();
        //加载用户详细信息
        UserDetails user=userDetailsService.loadUserByUsername(username);
        //获取用户权限
        Collection<? extends GrantedAuthority> authorities = user.getAuthorities();
        //使用BCrypt进行密码验证
        if(username.equals(user.getUsername()) && passwordEncoder.matches(password, user.getPassword())){
            //将用户名，密码，权限传到Authentication中
            UsernamePasswordAuthenticationToken authenticationToken=new UsernamePasswordAuthenticationToken(username, password, authorities);
            return authenticationToken;
        }else {
            throw new BadCredentialsException("Invalid username or password");
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}
