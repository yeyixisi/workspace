package com.example.spsever;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ImportResource;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling  // 必须加这个注解
@ImportResource(locations={"classpath:mykaptcha.xml"})
public class SpSeverApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpSeverApplication.class, args);
    }

}
