package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.service;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.model.UserAuthMobileRoleAuthorityExtend;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface UserAuthMobileRoleAuthorityExtendService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, UserAuthMobileRoleAuthorityExtend userAuthMobileRoleAuthorityExtend);

     void saveAll(Headers headers, List<UserAuthMobileRoleAuthorityExtend> userAuthMobileRoleAuthorityExtends, List<UUID> deletedUserAuthMobileRoleExtendIds);

     Map<String, Object> getDetailByUserAuthMobileRoleAuthorityExtendId(Headers headers, UUID userAuthMobileRoleAuthorityExtendId);
}
