package com.backend.tl1system_fwf_logistics_spring.app.userAuth.Service;

import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface UserAuthService {

    UUID save(Headers headers, UserAuth userAuth);
    void saveMobileAuthorityFavorite(Headers headers, UserAuth userAuth);
    void setMobileAuthorityFavoriteOrder(Headers headers, UserAuth userAuth);
    Map<String, Object> mobileAuthorityFavoriteList(Headers headers, Map<String, Object> filter);
    Map<String, Object> mobileRoleList(Headers headers, Map<String, Object> filter);
    Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);
    Map<String, Object> getDetailByUserAuthId(Headers headers, UUID userAuthId);
    Map<String, Object> getListingExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);
}
