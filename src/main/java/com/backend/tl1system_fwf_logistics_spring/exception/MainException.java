package com.backend.tl1system_fwf_logistics_spring.exception;

import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
@RequiredArgsConstructor
@Order(2)
public class MainException {

    @ExceptionHandler(ResponseStatusException.class)
    public PayloadApi<?> handleResponseStatusException(ResponseStatusException e, HttpServletResponse response) {
        response.setStatus(e.getStatusCode().value());
        return PayloadApi.builder()
                .success(false)
                .code(e.getStatusCode().value())
                .message(e.getReason())
                .error(e.getMessage())
                .payload(null)
                .build();
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public PayloadApi<?> handleMainException(Exception e, HttpServletRequest request) {

        System.out.println(e.getMessage());

        return PayloadApi.builder()
                .success(false)
                .code(500)
                .message("SOMETHING_WENT_WRONG")
                .error(e.getMessage())
                .payload(null)
                .build();
    }

}
