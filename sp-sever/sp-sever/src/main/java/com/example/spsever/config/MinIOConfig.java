package com.example.spsever.config;

import com.example.spsever.service.AvatarStorageService;
import io.minio.MinioClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinIOConfig {
    //链式构造器方式构造
    @Bean
    public MinioClient minioClient(){
        return MinioClient.builder()
                .endpoint("http://47.99.150.69:9000")
                //.endpoint("http://127.0.0.1:9000")
                .credentials("admin","123456789")
                .build();
    }
}
