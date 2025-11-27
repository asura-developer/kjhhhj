package com.backend.tl1system_fwf_logistics_spring;

import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

import java.util.TimeZone;

@SpringBootApplication
@EntityScan({
        "com.backend.tl1system_fwf_logistics_spring.app.*"
})
@EnableMongoRepositories(basePackages = "com.backend.tl1system_fwf_logistics_spring.app.logUserRequest.repository")

public class TL1SystemFWFLogisticsSpringApplication {

    public static void main(String[] args) {


        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(TL1SystemFWFLogisticsSpringApplication.class, args);

//        try {
//            System.out.println("key: " + AppUtil.aesGenerateKey());
//        }
//        catch (Exception e){
//            throw new RuntimeException();
//        }
    }
}

