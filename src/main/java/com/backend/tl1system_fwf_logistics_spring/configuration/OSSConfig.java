package com.backend.tl1system_fwf_logistics_spring.configuration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Setter
@Getter
@Configuration
public class OSSConfig {


    @Value("${endpoint}")
    private String endpoint;

    @Value("${accessKey}")
    private String accessKey;

    @Value("${accessKeySecret}")
    private String accessKeySecret;

    @Value("${bucketName}")
    private String bucketName;
}
