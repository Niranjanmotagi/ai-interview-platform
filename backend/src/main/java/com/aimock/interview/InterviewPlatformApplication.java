package com.aimock.interview;

import com.aimock.interview.ai.AiProperties;
import com.aimock.interview.resume.storage.StorageProperties;
import com.aimock.interview.security.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
@EnableConfigurationProperties({JwtProperties.class, AiProperties.class, StorageProperties.class})
public class InterviewPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(InterviewPlatformApplication.class, args);
    }
}
