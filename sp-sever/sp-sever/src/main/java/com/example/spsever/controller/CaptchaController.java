package com.example.spsever.controller;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import io.jsonwebtoken.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/captcha")
@RequiredArgsConstructor
public class CaptchaController {

    private final DefaultKaptcha kaptchaProducer;
    private final StringRedisTemplate redisTemplate;

    // 生成验证码
    @GetMapping("/code")
    public Map<String, Object> getCode() throws IOException, java.io.IOException {
        String captchaText = kaptchaProducer.createText();
        BufferedImage image = kaptchaProducer.createImage(captchaText);
        String uuid = UUID.randomUUID().toString();

        // 将验证码存入 Redis，5 分钟过期
        redisTemplate.opsForValue().set("captcha:" + uuid, captchaText, Duration.ofMinutes(5));

        // 转为 Base64
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", outputStream);
        String base64Img = Base64.getEncoder().encodeToString(outputStream.toByteArray());

        return Map.of(
                "uuid", uuid,
                "img", base64Img
        );
    }

    // 判断是否开启验证码
    @GetMapping("/status")
    public Map<String, Object> getStatus() {
        return Map.of("enabled", true);
    }
}
