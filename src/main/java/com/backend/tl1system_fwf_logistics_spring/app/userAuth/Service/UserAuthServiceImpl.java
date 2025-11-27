package com.backend.tl1system_fwf_logistics_spring.app.userAuth.Service;

import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthDao;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.model.UserAuthMobileAuthorityFavorite;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.service.UserAuthMobileAuthorityFavoriteService;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.model.UserAuthMobileRole;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.service.UserAuthMobileRoleService;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.model.UserAuthMobileRoleAuthorityExtend;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.service.UserAuthMobileRoleAuthorityExtendService;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.service.UserAuthSystemRoleService;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.model.UserAuthSystemRoleAuthorityExtend;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.service.UserAuthSystemRoleAuthorityExtendService;
import com.backend.tl1system_fwf_logistics_spring.base.Data;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserAuthServiceImpl implements UserAuthService{

    private final UserAuthDao userAuthDao;
    private final UserAuthRepository userAuthRepository;

    private final UserAuthSystemRoleService userAuthSystemRoleService;
    private final UserAuthSystemRoleAuthorityExtendService userAuthSystemRoleAuthorityExtendService;

    private final UserAuthMobileRoleService userAuthMobileRoleService;
    private final UserAuthMobileRoleAuthorityExtendService userAuthMobileRoleAuthorityExtendService;
    private final UserAuthMobileAuthorityFavoriteService userAuthMobileAuthorityFavoriteService;

    @Override
    @Transactional
    public UUID save(Headers headers, UserAuth userAuth) {

        List<UserAuthSystemRole> userAuthSystemRoles = new ArrayList<>(userAuth.getUserAuthSystemRoles());
        List<UserAuthSystemRoleAuthorityExtend> userAuthSystemRoleAuthorityExtends = new ArrayList<>(userAuth.getUserAuthSystemRoleAuthorityExtends());

        List<UserAuthMobileRole> userAuthMobileRoles = new ArrayList<>(userAuth.getUserAuthMobileRoles());
        List<UserAuthMobileRoleAuthorityExtend> userAuthMobileRoleAuthorityExtends = new ArrayList<>(userAuth.getUserAuthMobileRoleAuthorityExtends());

        userAuthRepository.save(userAuth);

        // USER AUTH SYSTEM ROLE
        for (UserAuthSystemRole userAuthSystemRole : userAuthSystemRoles){
            userAuthSystemRole.setUserAuth(userAuth);
        }

        userAuthSystemRoleService.saveAll(headers, userAuthSystemRoles, userAuth.getDeletedUserAuthSystemRoleIds());

        // USER AUTH SYSTEM ROLE AUTHORITY EXTEND
        for (UserAuthSystemRoleAuthorityExtend userAuthSystemRoleAuthorityExtend : userAuthSystemRoleAuthorityExtends){
            userAuthSystemRoleAuthorityExtend.setUserAuth(userAuth);
        }

        userAuthSystemRoleAuthorityExtendService.saveAll(headers, userAuthSystemRoleAuthorityExtends, userAuth.getDeletedUserAuthSystemRoleExtendIds());


        // USER AUTH MOBILE ROLE
        for (UserAuthMobileRole userAuthMobileRole : userAuthMobileRoles){
            userAuthMobileRole.setUserAuth(userAuth);
        }

        userAuthMobileRoleService.saveAll(headers, userAuthMobileRoles, userAuth.getDeletedUserAuthMobileRoleIds());

        // USER AUTH MOBILE ROLE AUTHORITY EXTEND
        for (UserAuthMobileRoleAuthorityExtend userAuthMobileRoleAuthorityExtend : userAuthMobileRoleAuthorityExtends){
            userAuthMobileRoleAuthorityExtend.setUserAuth(userAuth);
        }

        userAuthMobileRoleAuthorityExtendService.saveAll(headers, userAuthMobileRoleAuthorityExtends, userAuth.getDeletedUserAuthMobileRoleExtendIds());

        return userAuth.getUserAuthId();

    }

    @Override
    public Map<String, Object> mobileAuthorityFavoriteList(Headers headers, Map<String, Object> filter){

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? userAuthDao.countMobileAuthorityFavoriteListing(headers, filter) : 0;
        List<Map<String, Object>> favorites= userAuthDao.mobileAuthorityFavoriteList(headers, filter);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : favorites.size()), favorites);

    }

    @Override
    public Map<String, Object> mobileRoleList(Headers headers, Map<String, Object> filter) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? userAuthDao.countMobileRoleListing(headers, filter) : 0;
        List<Map<String, Object>> mobileRoles= userAuthDao.mobileRoleList(headers, filter);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : mobileRoles.size()), mobileRoles);
    }

    @Override
    @Transactional
    public void saveMobileAuthorityFavorite(Headers headers, UserAuth userAuth) {

        userAuthMobileAuthorityFavoriteService.saveAll(headers, userAuth.getUserAuthMobileAuthorityFavorites(), userAuth.getDeletedUserAuthMobileAuthorityFavoriteIds());
    }
    @Override
    @Transactional
    public void setMobileAuthorityFavoriteOrder(Headers headers, UserAuth userAuth) {

        userAuthMobileAuthorityFavoriteService.setOrder(headers, userAuth.getUserAuthMobileAuthorityFavorites());
    }

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? userAuthDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> branch = userAuthDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : branch.size()), branch);
    }

    @Override
    public Map<String, Object> getDetailByUserAuthId(Headers headers, UUID userAuthId) {

        return userAuthDao.getDetailByUserAuthId(headers, userAuthId);
    }

    @Override
    public Map<String, Object> getListingExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData) {
        return null;
    }
}
