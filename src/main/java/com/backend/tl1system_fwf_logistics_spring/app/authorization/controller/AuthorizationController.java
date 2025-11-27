package com.backend.tl1system_fwf_logistics_spring.app.authorization.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rest")
public class AuthorizationController {

    @PostMapping("/v1/authorization/identity")
    public Boolean authorization(){
        return true;
    }
}
