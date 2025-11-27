package com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.service;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;

public interface CompanySystemModuleService {

//    <<<<<< COMPANY_SYSTEM_ROLE_LIST >>>>>>
    Map<String, Object> getCompanySystemModuleList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
}