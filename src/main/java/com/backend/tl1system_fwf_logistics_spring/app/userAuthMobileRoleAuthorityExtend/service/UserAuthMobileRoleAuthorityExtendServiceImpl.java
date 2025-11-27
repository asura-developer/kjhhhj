
package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.service;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.repository.UserAuthMobileRoleAuthorityExtendDao;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.repository.UserAuthMobileRoleAuthorityExtendRepository;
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
public class UserAuthMobileRoleAuthorityExtendServiceImpl implements UserAuthMobileRoleAuthorityExtendService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final UserAuthMobileRoleAuthorityExtendDao userAuthMobileRoleAuthorityExtendDao;
    private final UserAuthMobileRoleAuthorityExtendRepository userAuthMobileRoleAuthorityExtendRepository;
    private final UserAuthMobileRoleAuthorityExtendMapStruct userAuthMobileRoleAuthorityExtendMapStruct;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? userAuthMobileRoleAuthorityExtendDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> userAuthMobileRoleAuthorityExtend = userAuthMobileRoleAuthorityExtendDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : userAuthMobileRoleAuthorityExtend.size()), userAuthMobileRoleAuthorityExtend);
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
    public Map<String, Object> getDetailByUserAuthMobileRoleAuthorityExtendId(Headers headers, UUID userAuthMobileRoleAuthorityExtendId) {
        return userAuthMobileRoleAuthorityExtendDao.getDetailByUserAuthMobileRoleAuthorityExtendId(headers, userAuthMobileRoleAuthorityExtendId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, UserAuthMobileRoleAuthorityExtend userAuthMobileRoleAuthorityExtend) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<UserAuthMobileRoleAuthorityExtend> userAuthMobileRoleAuthorityExtends, List<UUID> deletedUserAuthMobileRoleExtendIds) {

        // DELETE RECORD
        if (deletedUserAuthMobileRoleExtendIds != null && !deletedUserAuthMobileRoleExtendIds.isEmpty()) {
            userAuthMobileRoleAuthorityExtendRepository.deleteByUserAuthMobileRoleExtendIds(deletedUserAuthMobileRoleExtendIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!userAuthMobileRoleAuthorityExtends.isEmpty()){

            for (UserAuthMobileRoleAuthorityExtend userAuthMobileRoleAuthorityExtend : userAuthMobileRoleAuthorityExtends){

                UserAuthMobileRoleAuthorityExtend data = null;

                if (userAuthMobileRoleAuthorityExtend.getUserAuthMobileRoleExtendId() == null){

                    data = new UserAuthMobileRoleAuthorityExtend();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                }
                else {

                    data = userAuthMobileRoleAuthorityExtendRepository.findByUserAuthMobileRoleExtendId(userAuthMobileRoleAuthorityExtend.getUserAuthMobileRoleExtendId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new UserAuthMobileRoleAuthorityExtend();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());
                    }
                }

                data.setActiveAt(userAuthMobileRoleAuthorityExtend.getActiveAt());
                data.setExpireAt(userAuthMobileRoleAuthorityExtend.getExpireAt());

                data.setUserAuth(userAuthMobileRoleAuthorityExtend.getUserAuth());
                data.setCompanySystemAuthority(userAuthMobileRoleAuthorityExtend.getCompanySystemAuthority());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                userAuthMobileRoleAuthorityExtendRepository.save(data);
            }
        }
    }
}

