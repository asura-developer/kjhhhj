
package com.backend.tl1system_fwf_logistics_spring.app.subCompany.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface SubCompanyDao {

    Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    List<Map<String, Object>> listing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    List<Map<String, Object>> exporting(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    Map<String, Object> selectSubCompanyDetailBySubCompanyId(Headers headers,UUID subCompanyId);

}

