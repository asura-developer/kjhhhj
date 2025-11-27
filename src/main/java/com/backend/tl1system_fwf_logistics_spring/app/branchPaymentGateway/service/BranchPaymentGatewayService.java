package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.service;
import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model.BranchCurrency;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.model.BranchPaymentGateway;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface BranchPaymentGatewayService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, BranchPaymentGateway branchPaymentGateway);

     void saveAll(Headers headers, List<BranchPaymentGateway> branchPaymentGateways, List<UUID> deletedBranchPaymentGatewayIds);

     Map<String, Object> getDetailByBranchPaymentGatewayId(Headers headers, UUID branchPaymentGatewayId);
}
