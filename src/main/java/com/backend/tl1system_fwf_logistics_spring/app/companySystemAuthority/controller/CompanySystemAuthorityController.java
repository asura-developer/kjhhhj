package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.controller;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthorityDetailFilter;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthorityFilterDto;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthorityUpdateDto;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.service.CompanySystemAuthorityService;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.util.CompanySystemAuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.backend.tl1system_fwf_logistics_spring.base.language.SaveTitleDto;
import com.backend.tl1system_fwf_logistics_spring.base.language.TitleFilterDto;
import com.backend.tl1system_fwf_logistics_spring.util.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rest")
public class CompanySystemAuthorityController {

    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AuthorityUtil authorityUtil;
    private final CompanySystemAuthorityUtil companySystemAuthorityUtil;
    private final CompanySystemAuthorityService companySystemAuthorityService;
    private final TitleUtil titleUtil;

    @PostMapping("/v1/company-system-authority/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                          @RequestParam(required = false) Integer pageSize,
                                          @RequestBody CompanySystemAuthorityFilterDto filterDto,
                                          HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(List.of(""));

        List<String> requestFields = headers.getRequestFields() != null ? new ArrayList<>(headers.getRequestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, "");

        // LOGICAL VALIDATION

        CompanySystemAuthorityFilterDto defaultFilter = CompanySystemAuthorityFilterDto.builder()
                .search(Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null)
                .excludeCompanySystemAuthorityIds(filterDto.excludeCompanySystemAuthorityIds())
                .activeStatus(filterDto.activeStatus())
                .enableStatus(filterDto.enableStatus())
                .requestFields(requestFields)
                .sorting(sorts)
                .build();

        // DATA GENERATE
        Map<String, Object> filter = companySystemAuthorityUtil.generateListingFilter(headers, pageNum, pageSize, true, defaultFilter);
        List<String> fields = companySystemAuthorityUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = companySystemAuthorityUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> employeeAuth = companySystemAuthorityService.getList(headers, filter, fields, sorting);

        // RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(employeeAuth)
                .build();
    }

    @PostMapping("/v1/company-system-authority/list")
    public PayloadApi<?> getList(@RequestParam(required = false) Integer pageNum,
                                 @RequestParam(required = false) Integer pageSize,
                                 @RequestBody CompanySystemAuthorityFilterDto filterDto,
                                 HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        List<String> requestFields = filterDto != null && filterDto.requestFields() != null ? new ArrayList<>(filterDto.requestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("LSTCSA"), 1);

        // LOGICAL VALIDATION

        // DATA GENERATE
        Map<String, Object> filter = companySystemAuthorityUtil.generateListingFilter(headers, pageNum, pageSize, false, filterDto);
        List<String> fields = companySystemAuthorityUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = companySystemAuthorityUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> employeeAuth = companySystemAuthorityService.getList(headers, filter, fields, sorting);

        // RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(employeeAuth)
                .build();
    }

    @PostMapping("/v1/company-system-authority/detail")
    public PayloadApi<?> getDetail(@RequestBody @Valid CompanySystemAuthorityDetailFilter filterDto,
                                   HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("VIWCSA", "DTLCSA"), 1);

        // LOGICAL VALIDATION

        // DATA GENERATE

        // DATA EXECUTE
        Map<String, Object> branch = companySystemAuthorityService.getDetailByCompanySystemAuthorityId(headers, filterDto.companySystemAuthorityId());

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(branch)
                .build();
    }

    @PostMapping("/v1/company-system-authority/update")
    public PayloadApi<?> update(@RequestBody @Valid CompanySystemAuthorityUpdateDto updateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("SAVCSA", "CRTCSA"), 1);

        // LOGICAL VALIDATION
        companySystemAuthorityUtil.updateValidation(headers, updateDto);

        // DATA MAPPING
        CompanySystemAuthority companySystemAuthority = companySystemAuthorityUtil.companySystemAuthorityUpdateDtoToCompanySystemAuthority(updateDto);

        // DATA GENERATE
        CompanySystemAuthority companySystemAuthorityData = companySystemAuthorityUtil.data(headers, companySystemAuthority, 1);

        // DATA EXECUTE
        UUID companySystemAuthorityId = companySystemAuthorityService.save(headers, companySystemAuthorityData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("companySystemAuthorityId", companySystemAuthorityId);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-system-authority/company-system-authority-title/list")
    public PayloadApi<?> getCompanySystemAuthorityTitleList(@RequestBody @Valid TitleFilterDto filterDto,
                                               HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        List<Map<String, Object>> data = titleUtil.getList(headers, "company_system_authority_title", "company_system_authority_id", filterDto.parentId(), "authority_title");

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-system-authority/company-system-authority-title/save")
    public PayloadApi<?> saveCompanySystemAuthorityTitle(@RequestBody @Valid SaveTitleDto saveDto,
                                            HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        titleUtil.save(headers, "company_system_authority_title", "company_system_authority_id", "authority_title", saveDto);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();

    }

}
