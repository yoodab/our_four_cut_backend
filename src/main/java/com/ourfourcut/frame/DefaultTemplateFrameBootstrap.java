package com.ourfourcut.frame;

import com.ourfourcut.config.AppProperties;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;

@Component
public class DefaultTemplateFrameBootstrap implements ApplicationRunner {

    private static final String DEFAULT_TEMPLATE_FILENAME = "default-template-a.png";
    private static final String DEFAULT_TEMPLATE_URL = "/uploads/frames/" + DEFAULT_TEMPLATE_FILENAME;
    private static final String DEFAULT_TEMPLATE_NAME = "기본 세로 4컷";
    private static final String DEFAULT_TEMPLATE_RESOURCE = "bootstrap/default-template-a.png";
    private static final String DEFAULT_TEMPLATE_SLOTS = """
            [
              {"x_percent":0.055556,"y_percent":0.011219,"width_percent":0.888889,"height_percent":0.239342,"scale":1.0,"offset_x":0,"offset_y":0},
              {"x_percent":0.055556,"y_percent":0.257480,"width_percent":0.888889,"height_percent":0.239342,"scale":1.0,"offset_x":0,"offset_y":0},
              {"x_percent":0.055556,"y_percent":0.503740,"width_percent":0.888889,"height_percent":0.239342,"scale":1.0,"offset_x":0,"offset_y":0},
              {"x_percent":0.055556,"y_percent":0.750000,"width_percent":0.888889,"height_percent":0.239342,"scale":1.0,"offset_x":0,"offset_y":0}
            ]
            """;

    private final AppProperties appProperties;
    private final FrameRepository frameRepository;

    public DefaultTemplateFrameBootstrap(AppProperties appProperties, FrameRepository frameRepository) {
        this.appProperties = appProperties;
        this.frameRepository = frameRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!frameRepository.findTemplatesByMode(FrameMode.A).isEmpty()) {
            return;
        }

        ensureDefaultTemplateFile();

        Frame frame = new Frame();
        frame.setUser(null);
        frame.setFrameName(DEFAULT_TEMPLATE_NAME);
        frame.setImageUrl(DEFAULT_TEMPLATE_URL);
        frame.setPublic(true);
        frame.setFrameMode(FrameMode.A);
        frame.setSlotsMetadataJson(DEFAULT_TEMPLATE_SLOTS);
        frame.setCreatedAt(LocalDateTime.now());
        frameRepository.save(frame);
    }

    private void ensureDefaultTemplateFile() {
        Path uploadRoot = Path.of(appProperties.uploadDir()).toAbsolutePath().normalize();
        Path framesDir = uploadRoot.resolve("frames");
        Path target = framesDir.resolve(DEFAULT_TEMPLATE_FILENAME);

        try {
            Files.createDirectories(framesDir);
            if (Files.exists(target)) {
                return;
            }

            ClassPathResource resource = new ClassPathResource(DEFAULT_TEMPLATE_RESOURCE);
            try (InputStream in = resource.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("기본 템플릿 프레임 파일 생성 실패", e);
        }
    }
}
