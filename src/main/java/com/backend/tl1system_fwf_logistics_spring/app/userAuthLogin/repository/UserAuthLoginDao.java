package com.backend.tl1system_fwf_logistics_spring.app.userAuthLogin.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;

public interface UserAuthLoginDao {
    List<Map<String, Object>> selectDeviceActiveList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
    Integer recordCountDeviceActiveList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
}
