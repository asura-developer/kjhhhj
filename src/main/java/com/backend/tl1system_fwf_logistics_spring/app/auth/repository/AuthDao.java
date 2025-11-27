package com.backend.tl1system_fwf_logistics_spring.app.auth.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.Map;

public interface AuthDao {
    Map<String, Object> getByUsername(Headers headers, String username, Boolean isCheckedExist);
}
