package com.example.spsever.domain;

import lombok.Data;
import org.springframework.stereotype.Repository;
@Data
@Repository
public class Role {
    private Integer role_id;
    private String role_name;
    private String description;
}

