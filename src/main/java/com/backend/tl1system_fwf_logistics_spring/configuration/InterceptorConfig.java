package com.backend.tl1system_fwf_logistics_spring.configuration;

import com.backend.tl1system_fwf_logistics_spring.interceptor.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class InterceptorConfig implements WebMvcConfigurer {

    private final GeneralInterceptor generalInterceptor;
    private final WhiteListInterceptor whiteListInterceptor;
    private final LoginInterceptor loginInterceptor;
    private final NoChangePasswordCheckInterceptor noChangePasswordCheckInterceptor;
    private final SecretKeyCheckInterceptor secretKeyCheckInterceptor;
    private final TokenValidInterceptor tokenValidInterceptor;
    private final AuthorizationInterceptor authorizationInterceptor;
    private final AuditInterceptor auditInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        WebMvcConfigurer.super.addInterceptors(registry);

        // GENERAL
        registry.addInterceptor(generalInterceptor)
                        .excludePathPatterns(
                                "/file-manager/**"
                        );

        // WHITELIST
//        registry.addInterceptor(whiteListInterceptor);

        // LOGIN
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns(
                        "/api/rest/v1/auth/login"
                );

        // SECRET KEY CHECK
        registry.addInterceptor(secretKeyCheckInterceptor)
                .excludePathPatterns(
                        "/file-manager/**",
                        "/api/rest/v1/auth/generate/secret-key"
                );

        // NO CHANGE PASSWORD CHECK
        registry.addInterceptor(noChangePasswordCheckInterceptor)
                .addPathPatterns(
                        "/api/rest/v1/auth/change-password"
                );

        // TOKEN VALIDATION
        registry.addInterceptor(tokenValidInterceptor)
                .excludePathPatterns(
                        "/api/rest/v1/auth/login",
                        "/api/rest/v1/auth/logout",
                        "/api/rest/v1/auth/generate/secret-key",
                        "/file-manager/**"
                );

        // AUTHORIZATION
        registry.addInterceptor(authorizationInterceptor)
                .excludePathPatterns(
                        "/api/rest/v1/auth/login",
                        "/api/rest/v1/auth/logout",
                        "/api/rest/v1/auth/change-password",
                        "/api/rest/v1/auth/generate/secret-key",
                        "/file-manager/**"
                );

        // AUDIT CLIENT REQUEST
        registry.addInterceptor(auditInterceptor)
                .excludePathPatterns(
                        "/api/rest/v1/auth/authenticated"
                );

    }
}

