
package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.service;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.repository.UserAuthMobileRoleDao;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.repository.UserAuthMobileRoleRepository;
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
public class UserAuthMobileRoleServiceImpl implements UserAuthMobileRoleService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final UserAuthMobileRoleDao userAuthMobileRoleDao;
    private final UserAuthMobileRoleRepository userAuthMobileRoleRepository;
    private final UserAuthMobileRoleMapStruct userAuthMobileRoleMapStruct;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? userAuthMobileRoleDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> userAuthMobileRole = userAuthMobileRoleDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : userAuthMobileRole.size()), userAuthMobileRole);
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
    public Map<String, Object> getDetailByUserAuthMobileRoleId(Headers headers, UUID userAuthMobileRoleId) {
        return userAuthMobileRoleDao.getDetailByUserAuthMobileRoleId(headers, userAuthMobileRoleId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, UserAuthMobileRole userAuthMobileRole) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<UserAuthMobileRole> userAuthMobileRoles, List<UUID> deletedUserAuthMobileRoleIds) {

        //DELETE RECORD
        if (deletedUserAuthMobileRoleIds != null && !deletedUserAuthMobileRoleIds.isEmpty()) {
            userAuthMobileRoleRepository.deleteByUserAuthMobileRoleIds(deletedUserAuthMobileRoleIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!userAuthMobileRoles.isEmpty()){

            for (UserAuthMobileRole userAuthMobileRole : userAuthMobileRoles){

                UserAuthMobileRole data = null;

                if (userAuthMobileRole.getUserAuthMobileRoleId() == null){

                    data = new UserAuthMobileRole();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);
                }
                else {

                    data = userAuthMobileRoleRepository.findByUserAuthMobileRoleId(userAuthMobileRole.getUserAuthMobileRoleId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new UserAuthMobileRole();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setUserAuth(userAuthMobileRole.getUserAuth());
                data.setCompanyMobileRole(userAuthMobileRole.getCompanyMobileRole());
                data.setPrimaryStatus(userAuthMobileRole.getPrimaryStatus() != null ? userAuthMobileRole.getPrimaryStatus() : 0);

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                userAuthMobileRoleRepository.save(data);
            }
        }

    }
}

