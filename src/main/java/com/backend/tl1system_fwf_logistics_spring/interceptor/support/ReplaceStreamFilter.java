package com.backend.tl1system_fwf_logistics_spring.interceptor.support;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
//@WebFilter
public class ReplaceStreamFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {

    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

        List<String> urlExclusionList = List.of(
                "/api/rest/v1/file-manager/**",
                "/file-manager/**"
        );

        HttpServletRequest httpServletRequest = (HttpServletRequest) request;

        String requestUri = httpServletRequest.getRequestURI();

        AtomicBoolean ignoreUri = new AtomicBoolean(false);

        urlExclusionList.forEach((uri) -> {

            if(uri.contains("/**")){
                uri = uri.replace("/**", "");
                if(requestUri.contains(uri)){
                    ignoreUri.set(true);
                }
            }
            else {
                if(Objects.equals(requestUri, uri)){
                    ignoreUri.set(true);
                }
            }

        });

        if(ignoreUri.get()){
            chain.doFilter(request, response);
        }
        else {
            BodyReaderWrapper bodyReaderWrapper = new BodyReaderWrapper((HttpServletRequest) request);
            chain.doFilter(bodyReaderWrapper, response);
        }

    }

    @Override
    public void destroy() {

    }
}
