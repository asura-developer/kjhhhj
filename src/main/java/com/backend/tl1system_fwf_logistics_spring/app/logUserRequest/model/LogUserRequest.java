package com.backend.tl1system_fwf_logistics_spring.app.logUserRequest.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@Document(collection = "log_user_request")
public class LogUserRequest {

    @Id
    private String id;
    private String ip;
    private String endPoint;
    private String method;
    private Object bodyRequest;
    private Object requestBy;
    private LocalDateTime requestAt;


}