package com.backend.tl1system_fwf_logistics_spring.app.branch.service;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.branch.repository.BranchDao;
import com.backend.tl1system_fwf_logistics_spring.app.branch.repository.BranchRepository;
import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model.BranchCurrency;
import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.service.BranchCurrencyService;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.model.BranchPaymentGateway;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.service.BranchPaymentGatewayService;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.model.BranchPaymentMethod;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.service.BranchPaymentMethodService;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {

    private final BranchDao branchDao;
    private final BranchRepository branchRepository;
    private final BranchCurrencyService branchCurrencyService;
    private final BranchPaymentMethodService branchPaymentMethodService;
    private final BranchPaymentGatewayService branchPaymentGatewayService;

    @Override
    @Transactional
    public UUID save(Headers headers, Branch branch) {

        // BRANCH
        List<BranchCurrency> branchCurrencies = new ArrayList<>(branch.getBranchCurrencies());
        List<BranchPaymentMethod> branchPaymentMethods = new ArrayList<>(branch.getBranchPaymentMethods());
        List<BranchPaymentGateway> branchPaymentGateways = new ArrayList<>(branch.getBranchPaymentGateways());

        branchRepository.save(branch);

        // BRANCH CURRENCY
        for (BranchCurrency branchCurrency : branchCurrencies) {
            branchCurrency.setBranch(branch);
        }
        branchCurrencyService.saveAll(headers, branchCurrencies, branch.getDeletedBranchCurrencyIds());

        // BRANCH PAYMENT METHOD
        for (BranchPaymentMethod branchPaymentMethod : branchPaymentMethods) {
            branchPaymentMethod.setBranch(branch);
        }
        branchPaymentMethodService.saveAll(headers, branchPaymentMethods, branch.getDeletedBranchPaymentMethodIds());

        // BRANCH PAYMENT GATEWAY
        for (BranchPaymentGateway branchPaymentGateway : branchPaymentGateways) {
            branchPaymentGateway.setBranch(branch);
        }
        branchPaymentGatewayService.saveAll(headers, branchPaymentGateways, branch.getDeletedBranchPaymentGatewayIds());

        return branch.getBranchId();

    }
    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? branchDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> branch = branchDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : branch.size()), branch);
    }

    public Map<String, Object> getListingExport(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, List<ColumnUtil> columnData){

        // Data
        List<Map<String, Object>> branches = branchDao.export(headers, filter, fields, sorting);

        // Match Data & Columns
        List<Map<String, Object>> rowData = new ArrayList<>();

        for (Map<String, Object> branch : branches) {

            Map<String, Object> row = new LinkedHashMap<>();

            for(ColumnUtil column : columnData){

                if(column.getField() != null) { row.put(column.getField(), branch.get(column.getField()));}
            }

            rowData.add(row);
        }

        Map<String, Object> exportData = new LinkedHashMap<>();
        exportData.put("columnData", columnData);
        exportData.put("rowData", rowData);

        return exportData;
    }

    @Override
    public Map<String, Object> getDetailByBranchId(Headers headers, UUID branchId) {
        return branchDao.getDetailByBranchId(headers, branchId);
    }


}
