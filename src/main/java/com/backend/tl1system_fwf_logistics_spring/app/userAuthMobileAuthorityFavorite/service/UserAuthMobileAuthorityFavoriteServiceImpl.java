
package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.service;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.repository.UserAuthMobileAuthorityFavoriteDao;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.repository.UserAuthMobileAuthorityFavoriteRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.model.UserAuthMobileRole;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRole;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserAuthMobileAuthorityFavoriteServiceImpl implements UserAuthMobileAuthorityFavoriteService {

    private final AppUtil appUtil;
    private final UserAuthMobileAuthorityFavoriteDao userAuthMobileAuthorityFavoriteDao;
    private final UserAuthMobileAuthorityFavoriteRepository userAuthMobileAuthorityFavoriteRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? userAuthMobileAuthorityFavoriteDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> userAuthMobileAuthorityFavorite = userAuthMobileAuthorityFavoriteDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : userAuthMobileAuthorityFavorite.size()), userAuthMobileAuthorityFavorite);
    }

    @Override
    public Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, List<ColumnUtil> columnData){

        // Match Data & Columns
        List<Map<String, Object>> rowData = new ArrayList<>();

        Map<String, Object> exportData = new LinkedHashMap<>();
        exportData.put("columnData", columnData);
        exportData.put("rowData", rowData);

        return exportData;
    }

    @Override
    public Map<String, Object> getDetailByUserAuthMobileAuthorityFavoriteId(Headers headers, UUID userAuthMobileAuthorityFavoriteId) {
        return userAuthMobileAuthorityFavoriteDao.getDetailByUserAuthMobileAuthorityFavoriteId(headers, userAuthMobileAuthorityFavoriteId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, UserAuthMobileAuthorityFavorite userAuthMobileAuthorityFavorite) {

        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<UserAuthMobileAuthorityFavorite> userAuthMobileAuthorityFavorites, List<UUID> deletedUserAuthMobileAuthorityFavoriteIds) {

        //DELETE RECORD
        if (deletedUserAuthMobileAuthorityFavoriteIds != null && !deletedUserAuthMobileAuthorityFavoriteIds.isEmpty()) {
            userAuthMobileAuthorityFavoriteRepository.deleteByUserAuthMobileAuthorityFavoriteIds(deletedUserAuthMobileAuthorityFavoriteIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!userAuthMobileAuthorityFavorites.isEmpty()){

            for (UserAuthMobileAuthorityFavorite userAuthMobileAuthorityFavorite : userAuthMobileAuthorityFavorites){

                UserAuthMobileAuthorityFavorite data = null;

                if (userAuthMobileAuthorityFavorite.getUserAuthMobileAuthorityFavoriteId() == null){

                    data = new UserAuthMobileAuthorityFavorite();

                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                }
                else {

                    data = userAuthMobileAuthorityFavoriteRepository.findByUserAuthMobileAuthorityFavoriteId(userAuthMobileAuthorityFavorite.getUserAuthMobileAuthorityFavoriteId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new UserAuthMobileAuthorityFavorite();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setUserAuth(userAuthMobileAuthorityFavorite.getUserAuth());
                data.setCompanySystemAuthority(userAuthMobileAuthorityFavorite.getCompanySystemAuthority());

                Integer favoriteOrder = userAuthMobileAuthorityFavoriteRepository.findMaxFavoriteOrderByUserAuthId(userAuthMobileAuthorityFavorite.getUserAuth().getUserAuthId());

                data.setFavoriteOrder(favoriteOrder != null ? favoriteOrder + 1 : 1);

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);
                data.setDeletedBy(null);
                data.setDeletedAt(null);

                userAuthMobileAuthorityFavoriteRepository.save(data);

            }
        }
    }

    @Override
    @Transactional
    public void setOrder(Headers headers, List<UserAuthMobileAuthorityFavorite> userAuthMobileAuthorityFavorites) {

        if (!userAuthMobileAuthorityFavorites.isEmpty()) {

            for (UserAuthMobileAuthorityFavorite userAuthMobileAuthorityFavorite : userAuthMobileAuthorityFavorites) {

                UserAuthMobileAuthorityFavorite data = userAuthMobileAuthorityFavoriteRepository.findByUserAuthMobileAuthorityFavoriteId(userAuthMobileAuthorityFavorite.getUserAuthMobileAuthorityFavoriteId());

                if (data != null){

                    data.setFavoriteOrder(userAuthMobileAuthorityFavorite.getFavoriteOrder());

                    data.setUpdatedBy(headers.getOperatedBy());
                    data.setUpdatedAt(headers.getOperatedAt());

                    userAuthMobileAuthorityFavoriteRepository.save(data);
                }
            }
        }
    }
}

