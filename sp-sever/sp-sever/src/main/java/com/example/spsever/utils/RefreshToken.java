package com.example.spsever.utils;

import lombok.Data;
import org.springframework.stereotype.Repository;

@Repository
@Data
public class RefreshToken {
    private String refreshToken;
}
