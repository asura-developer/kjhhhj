package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.service;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.CustomerAddress;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CustomerAddressService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, CustomerAddress customerAddress);
     void delete(Headers headers, UUID customerId, List<UUID> customerAddressIds);
     UUID setPrimary(Headers headers, UUID customerAddressId);

     void saveAll(Headers headers, List<CustomerAddress> customerAddresses, List<UUID> deletedCustomerAddressIds);

     Map<String, Object> getDetailByCustomerAddressId(Headers headers, UUID customerAddressId);
}
