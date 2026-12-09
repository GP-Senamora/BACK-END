package com.senamora.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class ConfiguracaoWeb implements WebMvcConfigurer {

    @Value("${app.upload-dir}")
    private String pastaUploads;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        try {
            Path pasta = Paths.get(pastaUploads).toAbsolutePath();
            Files.createDirectories(pasta);
            registry.addResourceHandler("/uploads/**").addResourceLocations(pasta.toUri().toString());
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível criar a pasta de uploads", e);
        }
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
