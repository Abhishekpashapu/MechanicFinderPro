package com.mechanicfinder.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir:uploads}")
    private String baseUploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path basePath = Path.of(baseUploadDir).toAbsolutePath();

        // Serve uploaded review images
        registry.addResourceHandler("/api/uploads/reviews/**")
                .addResourceLocations("file:" + basePath.resolve("reviews") + "/")
                .setCachePeriod(3600);

        // Serve uploaded profile pictures
        registry.addResourceHandler("/api/uploads/profiles/**")
                .addResourceLocations("file:" + basePath.resolve("profiles") + "/")
                .setCachePeriod(3600);

        // Serve generated invoices
        registry.addResourceHandler("/api/uploads/invoices/**")
                .addResourceLocations("file:" + basePath.resolve("invoices") + "/")
                .setCachePeriod(3600);
    }
}
