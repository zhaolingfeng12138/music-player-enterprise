package com.leth.playmanageserver.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.storage.local-path:./uploads}")
    private String localPath;

    @Value("${app.storage.access-prefix:/media/}")
    private String accessPrefix;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Paths.get(localPath).toAbsolutePath().normalize().toUri().toString();
        registry.addResourceHandler(accessPrefix + "**")
                .addResourceLocations(location);
    }
}
