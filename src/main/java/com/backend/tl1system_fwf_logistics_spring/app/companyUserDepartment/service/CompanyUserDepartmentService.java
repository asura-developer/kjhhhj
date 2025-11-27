package com.backend.tl1system_fwf_logistics_spring.app.companyUserDepartment.service;
import com.backend.tl1system_fwf_logistics_spring.app.companyUserDepartment.model.CompanyUserDepartment;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CompanyUserDepartmentService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, CompanyUserDepartment companyUserDepartment);

     Map<String, Object> getDetailByCompanyUserDepartmentId(Headers headers, UUID companyUserDepartmentId);
}
