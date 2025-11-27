package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.service;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.model.UserAuthMobileRole;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface UserAuthMobileRoleService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, UserAuthMobileRole userAuthMobileRole);

     void saveAll(Headers headers, List<UserAuthMobileRole> userAuthMobileRoles, List<UUID> deletedUserAuthMobileRoleIds);

     Map<String, Object> getDetailByUserAuthMobileRoleId(Headers headers, UUID userAuthMobileRoleId);
}
