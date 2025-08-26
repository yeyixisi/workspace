package com.example.spsever.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;

@Data
public class User implements Serializable {
    private Integer user_id;
    private String username;
    private String password;
    private Integer enable;
    private Integer locked;
    private String nikename;
    private LocalDateTime created;
    private LocalDateTime updated;
    private List<Role> roles;
    private Set<String> permissions;
    @JsonIgnore
    @Override
    public boolean equals(Object obj) {
        //会话并发生效，使用username判断是否是同一个用户
        if (obj instanceof User){
            //字符串的equals方法是已经重写过的
            return ((User) obj).getUsername().equals(this.username);
        }else {
            return false;
        }
    }
}
