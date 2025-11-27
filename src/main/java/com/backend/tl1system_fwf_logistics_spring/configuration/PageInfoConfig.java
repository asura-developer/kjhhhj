package com.backend.tl1system_fwf_logistics_spring.configuration;

import com.backend.tl1system_fwf_logistics_spring.base.PageInfoMixin;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.pagehelper.PageInfo;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PageInfoConfig {
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();

        // Register JavaTimeModule for handling date and time types
        objectMapper.registerModule(new JavaTimeModule());

        // Create and register a module with PageInfo mixin
        SimpleModule pageInfoModule = new SimpleModule();
        pageInfoModule.setMixInAnnotation(PageInfo.class, PageInfoMixin.class);
        objectMapper.registerModule(pageInfoModule);

        // Configure other ObjectMapper settings if needed
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
//        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return objectMapper;
    }
}
