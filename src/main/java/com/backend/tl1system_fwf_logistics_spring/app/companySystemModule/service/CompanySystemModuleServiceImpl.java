package com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.service;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.repository.CompanySystemModuleDao;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CompanySystemModuleServiceImpl implements CompanySystemModuleService {

    private final CompanySystemModuleDao companySystemModuleDao;

//    <<<<<< COMPANY_SYSTEM_ROLE_LIST >>>>>>
    @Override
    public Map<String, Object> getCompanySystemModuleList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? companySystemModuleDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> companySystemModules = companySystemModuleDao.listing(headers, filter, fields, sorting);

        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : companySystemModules.size()), companySystemModules);
    }
}
