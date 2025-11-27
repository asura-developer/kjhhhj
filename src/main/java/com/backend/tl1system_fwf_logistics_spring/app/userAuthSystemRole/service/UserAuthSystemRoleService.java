package com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.service;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRole;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.UUID;

public interface UserAuthSystemRoleService {

    void saveAll(Headers headers, List<UserAuthSystemRole> userAuthSystemRoles, List<UUID> deletedUserAuthSystemRoleIds);
}
