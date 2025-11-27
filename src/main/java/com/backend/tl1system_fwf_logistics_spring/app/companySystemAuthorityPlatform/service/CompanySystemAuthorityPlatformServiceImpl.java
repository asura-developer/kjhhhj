
package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.service;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.repository.CompanySystemAuthorityPlatformDao;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.repository.CompanySystemAuthorityPlatformRepository;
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
public class CompanySystemAuthorityPlatformServiceImpl implements CompanySystemAuthorityPlatformService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CompanySystemAuthorityPlatformDao companySystemAuthorityPlatformDao;
    private final CompanySystemAuthorityPlatformRepository companySystemAuthorityPlatformRepository;
    private final CompanySystemAuthorityPlatformMapStruct companySystemAuthorityPlatformMapStruct;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? companySystemAuthorityPlatformDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> companySystemAuthorityPlatform = companySystemAuthorityPlatformDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : companySystemAuthorityPlatform.size()), companySystemAuthorityPlatform);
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
    public Map<String, Object> getDetailByCompanySystemAuthorityPlatformId(Headers headers, UUID companySystemAuthorityPlatformId) {
        return companySystemAuthorityPlatformDao.getDetailByCompanySystemAuthorityPlatformId(headers, companySystemAuthorityPlatformId);
    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<CompanySystemAuthorityPlatform> companySystemAuthorityPlatforms, List<UUID> deletedCompanySystemAuthorityPlatformIds) {

        // DELETE RECORD
        if (deletedCompanySystemAuthorityPlatformIds != null && !deletedCompanySystemAuthorityPlatformIds.isEmpty()) {
            companySystemAuthorityPlatformRepository.deleteByCompanySystemAuthorityPlatformIds(deletedCompanySystemAuthorityPlatformIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!companySystemAuthorityPlatforms.isEmpty()){

            for (CompanySystemAuthorityPlatform companySystemAuthorityPlatform : companySystemAuthorityPlatforms){

                CompanySystemAuthorityPlatform data = null;

                if (companySystemAuthorityPlatform.getCompanySystemAuthorityPlatformId() == null){

                    data = new CompanySystemAuthorityPlatform();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                }
                else {

                    data = companySystemAuthorityPlatformRepository.findByCompanySystemAuthorityPlatformId(companySystemAuthorityPlatform.getCompanySystemAuthorityPlatformId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new CompanySystemAuthorityPlatform();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                    }

                }

                data.setCompanySystemAuthority(companySystemAuthorityPlatform.getCompanySystemAuthority());
                data.setAuthorityPlatformCode(companySystemAuthorityPlatform.getAuthorityPlatformCode());
                data.setIcon(companySystemAuthorityPlatform.getIcon());
                data.setIconUrl(companySystemAuthorityPlatform.getIconUrl());
                data.setImage(companySystemAuthorityPlatform.getImage());
                data.setImageUrl(companySystemAuthorityPlatform.getImageUrl());
                data.setTitle(companySystemAuthorityPlatform.getTitle());
                data.setSubtitle(companySystemAuthorityPlatform.getSubtitle());
                data.setFunctionCode(companySystemAuthorityPlatform.getFunctionCode());
                data.setFunctionData(companySystemAuthorityPlatform.getFunctionData());

                data.setActiveAt(companySystemAuthorityPlatform.getActiveAt());
                data.setExpireAt(companySystemAuthorityPlatform.getExpireAt());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(companySystemAuthorityPlatform.getEnableStatus());
                data.setDeletedStatus(0);

                companySystemAuthorityPlatformRepository.save(data);

            }
        }
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CompanySystemAuthorityPlatform companySystemAuthorityPlatform) {


        return null;

    }

}

