package com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface UserAuthSystemRoleDao {
    List<Map<String, Object>> getListByUserAuthId(Headers headers, UUID userAuthId, Boolean isCheckedExist);

}
