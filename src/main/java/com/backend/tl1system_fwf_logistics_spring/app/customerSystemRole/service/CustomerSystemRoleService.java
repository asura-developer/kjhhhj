package com.backend.tl1system_fwf_logistics_spring.app.customerSystemRole.service;
import com.backend.tl1system_fwf_logistics_spring.app.customerSystemRole.model.CustomerSystemRole;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CustomerSystemRoleService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, CustomerSystemRole customerSystemRole);
     void saveAll(Headers headers, List<CustomerSystemRole> customerSystemRoles, List<UUID> deletedCustomerSystemRoleIds);

     Map<String, Object> getDetailByCustomerSystemRoleId(Headers headers, UUID customerSystemRoleId);
}
