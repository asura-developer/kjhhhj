package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.service;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model.CustomerApproachStatusFileManager;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CustomerApproachStatusFileManagerService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, CustomerApproachStatusFileManager customerApproachStatusFileManager);
     void saveAll(Headers headers, List<CustomerApproachStatusFileManager> customerApproachStatusFileManagers, List<UUID> deletedCustomerApproachStatusFileManagerIds);
     void delete(Headers headers, List<UUID> customerApproachStatusFileManagerIds);

     Map<String, Object> getDetailByCustomerApproachStatusFileManagerId(Headers headers, UUID customerApproachStatusFileManagerId);
}
