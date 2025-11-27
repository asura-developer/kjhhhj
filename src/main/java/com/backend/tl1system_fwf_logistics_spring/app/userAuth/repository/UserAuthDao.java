package com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface UserAuthDao {

    Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
    List<Map<String, Object>> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    Integer countMobileAuthorityFavoriteListing(Headers headers, Map<String, Object> filter);
    List<Map<String, Object>> mobileAuthorityFavoriteList(Headers headers, Map<String, Object> filter);
    Integer countMobileRoleListing(Headers headers, Map<String, Object> filter);
    List<Map<String, Object>> mobileRoleList(Headers headers, Map<String, Object> filter);

    List<Map<String, Object>> export(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    Map<String, Object> getDetailByUserAuthId(Headers headers, UUID userAuthId);

    Map<String, Object> getProfileByUsername(Headers headers, String username, Boolean isCheckedExist);
    Map<String, Object> getAuthProfileByUsername(Headers headers, String username, Boolean isCheckedExist);
}
