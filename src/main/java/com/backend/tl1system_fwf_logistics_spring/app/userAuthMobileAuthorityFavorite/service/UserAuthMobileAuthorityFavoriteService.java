package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.service;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.model.UserAuthMobileAuthorityFavorite;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface UserAuthMobileAuthorityFavoriteService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, UserAuthMobileAuthorityFavorite userAuthMobileAuthorityFavorite);

     void saveAll(Headers headers, List<UserAuthMobileAuthorityFavorite> userAuthMobileAuthorityFavorites, List<UUID> deletedUserAuthMobileAuthorityFavoriteIds);
     void setOrder(Headers headers, List<UserAuthMobileAuthorityFavorite> userAuthMobileAuthorityFavorites);

     Map<String, Object> getDetailByUserAuthMobileAuthorityFavoriteId(Headers headers, UUID userAuthMobileAuthorityFavoriteId);
}
