package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.service;
import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model.BranchCurrency;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.model.BranchPaymentMethod;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface BranchPaymentMethodService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, BranchPaymentMethod branchPaymentMethod);

     void saveAll(Headers headers, List<BranchPaymentMethod> branchPaymentMethods, List<UUID> deletedBranchPaymentMethodIds);

     Map<String, Object> getDetailByBranchPaymentMethodId(Headers headers, UUID branchPaymentMethodId);
}
