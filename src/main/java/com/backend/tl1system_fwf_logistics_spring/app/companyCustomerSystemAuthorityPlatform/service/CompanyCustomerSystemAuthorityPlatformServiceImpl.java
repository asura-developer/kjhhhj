
package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.service;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.repository.CompanyCustomerSystemAuthorityPlatformDao;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.repository.CompanyCustomerSystemAuthorityPlatformRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CompanyCustomerSystemAuthorityPlatformServiceImpl implements CompanyCustomerSystemAuthorityPlatformService {

    private final CompanyCustomerSystemAuthorityPlatformDao companyCustomerSystemAuthorityPlatformDao;
    private final CompanyCustomerSystemAuthorityPlatformRepository companyCustomerSystemAuthorityPlatformRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? companyCustomerSystemAuthorityPlatformDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> companyCustomerSystemAuthorityPlatform = companyCustomerSystemAuthorityPlatformDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : companyCustomerSystemAuthorityPlatform.size()), companyCustomerSystemAuthorityPlatform);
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
    public Map<String, Object> getDetailByCompanyCustomerSystemAuthorityPlatformId(Headers headers, UUID companyCustomerSystemAuthorityPlatformId) {
        return companyCustomerSystemAuthorityPlatformDao.getDetailByCompanyCustomerSystemAuthorityPlatformId(headers, companyCustomerSystemAuthorityPlatformId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatform) {


        return null;

    }

    @Override
    public void saveAll(Headers headers, List<CompanyCustomerSystemAuthorityPlatform> companyCustomerSystemAuthorityPlatforms, List<UUID> deletedCompanyCustomerSystemAuthorityPlatformIds) {

        // DELETE RECORD
        if (deletedCompanyCustomerSystemAuthorityPlatformIds != null && !deletedCompanyCustomerSystemAuthorityPlatformIds.isEmpty()) {
            companyCustomerSystemAuthorityPlatformRepository.deleteByCompanyCustomerSystemAuthorityPlatformIds(deletedCompanyCustomerSystemAuthorityPlatformIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!companyCustomerSystemAuthorityPlatforms.isEmpty()){

            for (CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatform : companyCustomerSystemAuthorityPlatforms){

                CompanyCustomerSystemAuthorityPlatform data = null;

                if (companyCustomerSystemAuthorityPlatform.getCompanyCustomerSystemAuthorityPlatformId() == null){

                    data = new CompanyCustomerSystemAuthorityPlatform();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                }
                else {

                    data = companyCustomerSystemAuthorityPlatformRepository.findByCompanyCustomerSystemAuthorityPlatformId(companyCustomerSystemAuthorityPlatform.getCompanyCustomerSystemAuthorityPlatformId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new CompanyCustomerSystemAuthorityPlatform();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                    }

                }

                data.setCompanyCustomerSystemAuthority(companyCustomerSystemAuthorityPlatform.getCompanyCustomerSystemAuthority());
                data.setAuthorityPlatformCode(companyCustomerSystemAuthorityPlatform.getAuthorityPlatformCode());
                data.setIcon(companyCustomerSystemAuthorityPlatform.getIcon());
                data.setIconUrl(companyCustomerSystemAuthorityPlatform.getIconUrl());
                data.setImage(companyCustomerSystemAuthorityPlatform.getImage());
                data.setImageUrl(companyCustomerSystemAuthorityPlatform.getImageUrl());
                data.setTitle(companyCustomerSystemAuthorityPlatform.getTitle());
                data.setSubtitle(companyCustomerSystemAuthorityPlatform.getSubtitle());
                data.setFunctionCode(companyCustomerSystemAuthorityPlatform.getFunctionCode());
                data.setFunctionData(companyCustomerSystemAuthorityPlatform.getFunctionData());

                data.setActiveAt(companyCustomerSystemAuthorityPlatform.getActiveAt());
                data.setExpireAt(companyCustomerSystemAuthorityPlatform.getExpireAt());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(companyCustomerSystemAuthorityPlatform.getEnableStatus());
                data.setDeletedStatus(0);

                companyCustomerSystemAuthorityPlatformRepository.save(data);

            }
        }
    }
}

