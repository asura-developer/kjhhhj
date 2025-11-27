package com.backend.tl1system_fwf_logistics_spring.security;

import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class FailureEvents {

    private final HttpServletResponse response;

    @EventListener
    public void onAuthenticationFailureBadCredential(AuthenticationFailureBadCredentialsEvent e) throws IOException {

        System.out.println(e.getException().getMessage());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpStatus.UNAUTHORIZED.value());

        final ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getOutputStream(), PayloadApi.builder()
                        .success(false)
                        .code(401)
                        .message("TOKEN_EXPIRED")
                        .error(null)
                        .payload(null)
                        .build()
        );

    }

//    public void onAccessDenied(Authentication)

}