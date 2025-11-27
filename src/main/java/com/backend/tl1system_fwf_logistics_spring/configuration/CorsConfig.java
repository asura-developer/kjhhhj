package com.backend.tl1system_fwf_logistics_spring.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(
                        "http://localhost:4200",
                        "http://192.168.0.209:4200",

                        "http://fwflogistics.tlonesystem.com",
                        "https://fwflogistics.tlonesystem.com"
                )
                .allowedMethods("PUT", "POST", "GET");
    }
}