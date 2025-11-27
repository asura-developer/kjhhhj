package com.backend.tl1system_fwf_logistics_spring.app.subCompany.service;

import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompany;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface SubCompanyService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListingExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, SubCompany subCompany);

     Map<String, Object> getDetailById(Headers headers, UUID subCompanyId);
}
