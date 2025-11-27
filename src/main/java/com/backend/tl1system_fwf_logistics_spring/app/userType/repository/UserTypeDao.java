package com.backend.tl1system_fwf_logistics_spring.app.userType.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.Map;
import java.util.UUID;

public interface UserTypeDao {
    Map<String, Object> selectUserTypeSelectionByUserTypeId(Headers headers, UUID userTypeId, Boolean isCheckedExist);
}
