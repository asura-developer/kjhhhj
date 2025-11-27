package com.backend.tl1system_fwf_logistics_spring.interceptor;

import com.backend.tl1system_fwf_logistics_spring.app.logUserRequest.model.LogUserRequest;
import com.backend.tl1system_fwf_logistics_spring.app.logUserRequest.repository.LogUserRequestRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.HeaderUtil;
import com.backend.tl1system_fwf_logistics_spring.util.JsonUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.util.Strings;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class AuditInterceptor implements HandlerInterceptor {

    private JsonUtil jsonUtil;
    private HeaderUtil headerUtil;
    private LogUserRequestRepository logUserRequestRepository;

    @Autowired
    public void setJsonUtil(JsonUtil jsonUtil) {
        this.jsonUtil = jsonUtil;
    }
    @Autowired
    public void setHeaderUtil(HeaderUtil headerUtil) {
        this.headerUtil = headerUtil;
    }

    @Autowired
    public void setLogUserRequestRepository(LogUserRequestRepository logUserRequestRepository) {
        this.logUserRequestRepository = logUserRequestRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        Headers headers = headerUtil.initHeader(request);
        String body = IOUtils.toString(request.getInputStream(), StandardCharsets.UTF_8);

        boolean isJasonArray = false;

        if (Strings.isNotBlank(body)) {
            try {
                new JSONObject(body);
            } catch (Exception e1) {
                try {
                    new JSONArray(body);
                    isJasonArray = true;
                } catch (Exception e2) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid json format!");
                }
            }
        }

        JSONObject jsonObj = null;
        JSONArray jsonArr = null;
        Map<String, Object> data = new LinkedHashMap<>();

        if (!isJasonArray) {

            jsonObj = new JSONObject(Strings.isNotBlank(body) ? body : "{}");

            jsonUtil.replaceNullValues(jsonObj);
            data.putAll(jsonUtil.toMap(jsonObj));
        }
        else {
            jsonArr = new JSONArray(Strings.isNotBlank(body) ? body : "[]");

            jsonUtil.replaceNullValues(jsonArr);
            data.put("data", jsonArr.toList());

        }
        jsonUtil.replaceJsonNullWithJavaNull(data);

        LogUserRequest logUserRequest = new LogUserRequest();

        Map<String, Object> requestBy = new LinkedHashMap<>();

        if (headers.getOperatedBy() != null) {
            requestBy.put("userId", headers.getOperatedBy().getUserAuthId().toString());
            requestBy.put("username", headers.getOperatedBy().getUsername());
            requestBy.put("fullName", headers.getOperatedBy().getFullName());
        }
        else {
            requestBy = null;
        }

        logUserRequest.setIp(headers.getClientIp());
        logUserRequest.setEndPoint(request.getRequestURI());
        logUserRequest.setMethod(request.getMethod());
        logUserRequest.setBodyRequest(Strings.isNotBlank(body) ? data : null);
        logUserRequest.setRequestBy(requestBy);
        logUserRequest.setRequestAt(LocalDateTime.now());

        logUserRequestRepository.save(logUserRequest);

        return true;

    }

//    private void serializeEncrypt(List<Object> data, String fileName) {
//
//        try (FileOutputStream fileOut = new FileOutputStream(fileName);
//             ObjectOutputStream objectOut = new ObjectOutputStream(fileOut)) {
//
//            ObjectMapper objectMapper = new ObjectMapper();
//            objectMapper.registerModule(new JavaTimeModule());
//            objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
//            objectMapper.configure(com.fasterxml.jackson.databind.SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
//
//            objectOut.writeObject(appUtil.aesEncrypt(objectMapper.writeValueAsString(data)));
//
//        } catch (IOException e) {
//            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.toString());
//        }
//    }
//
//    private List<Object> deserializeDecrypt(String fileName) {
//
//        try (FileInputStream fileIn = new FileInputStream(fileName);
//             ObjectInputStream objectIn = new ObjectInputStream(fileIn)) {
//
//            String data = appUtil.aesDecrypt(objectIn.readObject().toString());
//            ObjectMapper objectMapper = new ObjectMapper();
//
//            return objectMapper.readValue(data, new TypeReference<>() {});
//
//        } catch (IOException | ClassNotFoundException e) {
//            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.toString());
//        }
//    }

}
