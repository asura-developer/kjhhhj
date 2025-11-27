
package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.service;

import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.repository.BranchPaymentGatewayDao;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.repository.BranchPaymentGatewayRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class BranchPaymentGatewayServiceImpl implements BranchPaymentGatewayService {

    private final BranchPaymentGatewayDao branchPaymentGatewayDao;
    private final BranchPaymentGatewayRepository branchPaymentGatewayRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? branchPaymentGatewayDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> branchPaymentGateway = branchPaymentGatewayDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : branchPaymentGateway.size()), branchPaymentGateway);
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
    public Map<String, Object> getDetailByBranchPaymentGatewayId(Headers headers, UUID branchPaymentGatewayId) {
        return branchPaymentGatewayDao.getDetailByBranchPaymentGatewayId(headers, branchPaymentGatewayId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, BranchPaymentGateway branchPaymentGateway) {

        return null;
    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<BranchPaymentGateway> branchPaymentGateways, List<UUID> deletedBranchPaymentGatewayIds) {

        // DELETE RECORD
        if (deletedBranchPaymentGatewayIds != null && !deletedBranchPaymentGatewayIds.isEmpty()) {
            branchPaymentGatewayRepository.deleteByBranchPaymentGatewayIds(deletedBranchPaymentGatewayIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!branchPaymentGateways.isEmpty()) {

            for (BranchPaymentGateway branchPaymentGateway : branchPaymentGateways) {

                BranchPaymentGateway data;

                if (branchPaymentGateway.getBranchPaymentGatewayId() == null) {

                    data = new BranchPaymentGateway();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                } else {

                    data = branchPaymentGatewayRepository.findByBranchPaymentGatewayId(branchPaymentGateway.getBranchPaymentGatewayId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    } else {

                        data = new BranchPaymentGateway();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setBranch(branchPaymentGateway.getBranch());
                data.setPrimaryStatus(branchPaymentGateway.getPrimaryStatus() != null ? branchPaymentGateway.getPrimaryStatus() : 0);
                data.setCompanyPaymentGateway(branchPaymentGateway.getCompanyPaymentGateway());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                branchPaymentGatewayRepository.save(data);
            }
        }
    }
}

