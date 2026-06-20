package com.ourfourcut;

import com.ourfourcut.config.AppProperties;
import com.ourfourcut.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties({AppProperties.class, JwtProperties.class})
public class OurFourCutApplication {
    public static void main(String[] args) {
        SpringApplication.run(OurFourCutApplication.class, args);
    }
}
