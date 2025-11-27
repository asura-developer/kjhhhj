package com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.service;
import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model.CustomerFileManager;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CustomerFileManagerService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, CustomerFileManager customerFileManager);
     void delete(Headers headers, List<UUID> customerFileManagerIds);

     void saveAll(Headers headers, List<CustomerFileManager> customerFileManagers);

     Map<String, Object> getDetailByCustomerFileManagerId(Headers headers, UUID customerFileManagerId);
}
