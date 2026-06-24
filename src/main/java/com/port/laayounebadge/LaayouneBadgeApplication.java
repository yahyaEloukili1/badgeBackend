package com.port.laayounebadge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import com.port.laayounebadge.config.AppProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
@EnableScheduling
public class LaayouneBadgeApplication {

    public static void main(String[] args) {
        SpringApplication.run(LaayouneBadgeApplication.class, args);
    }
}
