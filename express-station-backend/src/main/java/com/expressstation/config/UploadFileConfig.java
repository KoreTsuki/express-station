package com.expressstation.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class UploadFileConfig implements WebMvcConfigurer {

    private static final Path UPLOAD_ROOT_PATH = Paths.get(System.getProperty("user.home"), ".express-station", "uploads")
            .toAbsolutePath()
            .normalize();
    private static final Path LEGACY_UPLOAD_ROOT_PATH = Paths.get(System.getProperty("user.dir"), "uploads")
            .toAbsolutePath()
            .normalize();

    public static Path getUploadRootPath() {
        return UPLOAD_ROOT_PATH;
    }

    public static Path getLegacyUploadRootPath() {
        return LEGACY_UPLOAD_ROOT_PATH;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(
                        UPLOAD_ROOT_PATH.toUri().toString(),
                        LEGACY_UPLOAD_ROOT_PATH.toUri().toString()
                );
    }
}
