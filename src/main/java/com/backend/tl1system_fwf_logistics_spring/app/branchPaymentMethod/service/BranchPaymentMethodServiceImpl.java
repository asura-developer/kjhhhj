
package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.service;

import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.repository.BranchPaymentMethodDao;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.repository.BranchPaymentMethodRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class BranchPaymentMethodServiceImpl implements BranchPaymentMethodService {

    private final BranchPaymentMethodDao branchPaymentMethodDao;
    private final BranchPaymentMethodRepository branchPaymentMethodRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? branchPaymentMethodDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> branchPaymentMethod = branchPaymentMethodDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : branchPaymentMethod.size()), branchPaymentMethod);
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
    public Map<String, Object> getDetailByBranchPaymentMethodId(Headers headers, UUID branchPaymentMethodId) {
        return branchPaymentMethodDao.getDetailByBranchPaymentMethodId(headers, branchPaymentMethodId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, BranchPaymentMethod branchPaymentMethod) {

        return null;
    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<BranchPaymentMethod> branchPaymentMethods, List<UUID> deletedBranchPaymentMethodIds) {

        // DELETE RECORD
        if (deletedBranchPaymentMethodIds != null && !deletedBranchPaymentMethodIds.isEmpty()) {
            branchPaymentMethodRepository.deleteByBranchPaymentMethodIds(deletedBranchPaymentMethodIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!branchPaymentMethods.isEmpty()) {

            for (BranchPaymentMethod branchPaymentMethod : branchPaymentMethods) {

                BranchPaymentMethod data;

                if (branchPaymentMethod.getBranchPaymentMethodId() == null) {

                    data = new BranchPaymentMethod();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                }
                else {

                    data = branchPaymentMethodRepository.findByBranchPaymentMethodId(branchPaymentMethod.getBranchPaymentMethodId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    } else {

                        data = new BranchPaymentMethod();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setBranch(branchPaymentMethod.getBranch());
                data.setPrimaryStatus(branchPaymentMethod.getPrimaryStatus() != null ? branchPaymentMethod.getPrimaryStatus() : 0);
                data.setCompanyPaymentMethod(branchPaymentMethod.getCompanyPaymentMethod());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                branchPaymentMethodRepository.save(data);
            }
        }
    }
}

