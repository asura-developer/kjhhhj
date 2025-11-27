package com.backend.tl1system_fwf_logistics_spring.exception;

import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.javassist.NotFoundException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.*;

@RestControllerAdvice
@RequiredArgsConstructor
@Order(1)
public class ApiException {
    private final MsgLocaleUtil msgLocaleUtil;

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(BadCredentialsException.class)
    public PayloadApi<?> handleBadCredentialsException(BadCredentialsException e){

        return PayloadApi.builder()
                .success(false)
                .code(401)
                .message("UNAUTHORIZED")
                .error(null)
                .payload(null)
                .build();
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public PayloadApi<?> handleValidationException(MethodArgumentNotValidException e, HttpServletRequest request){

        List<Map<String, String>> errors = new ArrayList<>();
        for (FieldError fieldError : e.getFieldErrors()) {
            Map<String, String> error = new LinkedHashMap<>();
            error.put("field", fieldError.getField());
            error.put("detail", fieldError.getDefaultMessage());
            errors.add(error);
        }

        return PayloadApi.builder()
                .success(false)
                .code(400)
                .message(errors.get(0).get("field") + " is required")
                .error(null)
                .payload(null)
                .build();
    }
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public PayloadApi<?> handleHttpMessageNotReadableException(Exception e, HttpServletRequest request) {
        System.out.println(e.getMessage());

        return PayloadApi.builder()
                .success(false)
                .code(400)
                .message("BAD_REQUEST")
                .error(e.getMessage())
                .payload(null)
                .build();
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NotFoundException.class)
    public PayloadApi<?> handleNotFoundException(NotFoundException e){

        return PayloadApi.builder()
                .success(false)
                .code(404)
                .message("NOT_FOUND")
                .error(null)
                .payload(null)
                .build();
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NoResourceFoundException.class)
    public PayloadApi<?> handleNoResourceFoundException(NoResourceFoundException e){

        return PayloadApi.builder()
                .success(false)
                .code(404)
                .message("NOT_FOUND")
                .error(null)
                .payload(null)
                .build();
    }
}
