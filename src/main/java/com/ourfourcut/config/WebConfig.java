package com.ourfourcut.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AppProperties appProperties;

    @Autowired
    public WebConfig(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    /**
     * 업로드 파일 접근용 정적 리소스 매핑
     * - application.yml 의 app.upload-dir 값을 그대로 바라보게 구성
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadDir = appProperties.uploadDir();
        Path uploadPath = Path.of(uploadDir).toAbsolutePath().normalize();

        // 업로드 디렉토리가 없으면 자동 생성
        try {
            Files.createDirectories(uploadPath);
            Files.createDirectories(uploadPath.resolve("frames"));
            Files.createDirectories(uploadPath.resolve("photos"));
            Files.createDirectories(uploadPath.resolve("videos"));
        } catch (IOException e) {
            throw new IllegalStateException("업로드 디렉토리 생성 실패: " + uploadPath, e);
        }

        String location = uploadPath.toUri().toString();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location);
    }
}
