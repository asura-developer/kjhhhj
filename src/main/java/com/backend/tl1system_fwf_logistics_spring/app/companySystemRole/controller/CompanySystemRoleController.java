package com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.controller;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.service.CompanySystemRoleService;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.util.CompanySystemRoleUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.backend.tl1system_fwf_logistics_spring.base.language.SaveTitleDto;
import com.backend.tl1system_fwf_logistics_spring.base.language.TitleFilterDto;
import com.backend.tl1system_fwf_logistics_spring.util.AuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.util.HeaderUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.TitleUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rest")
public class CompanySystemRoleController {

    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AuthorityUtil authorityUtil;
    private final CompanySystemRoleUtil companySystemRoleUtil;
    private final CompanySystemRoleService companySystemRoleService;
    private final TitleUtil titleUtil;

    @PostMapping("/v1/company-system-role/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                          @RequestParam(required = false) Integer pageSize,
                                          @RequestBody CompanySystemRoleFilterDto filterDto,
                                          HttpServletRequest request) {

        // HEADERS
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(List.of(""));

        List<String> requestFields = headers.getRequestFields() != null ? new ArrayList<>(headers.getRequestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        List<UUID> excludeCompanySystemRoleIds = (filterDto != null && filterDto.excludeCompanySystemRoleIds() != null) ? new ArrayList<>(filterDto.excludeCompanySystemRoleIds()) : new ArrayList<>();
        excludeCompanySystemRoleIds.add(UUID.fromString("28e42b39-b375-4269-869f-4dd68c36ee2a"));

        CompanySystemRoleFilterDto defaultFilter = CompanySystemRoleFilterDto
                .builder()
                .search(Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null)
                .excludeCompanySystemRoleIds(excludeCompanySystemRoleIds)
                .activeStatus(filterDto.activeStatus())
                .enableStatus(filterDto.enableStatus())
                .requestFields(requestFields)
                .sorting(sorts)
                .build();

        // DATA GENERATE
        Map<String, Object> filter = companySystemRoleUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = companySystemRoleUtil.generateListingFields(headers, requestFields, sorts);
        List<Map<String, String>> sorting = companySystemRoleUtil.generateListingSorting(sorts);

        // DATA_EXECUTE
        Map<String, Object> companySystemRolesSelection = companySystemRoleService.getCompanySystemRoleList(headers, filter, fields, sorting);

        // DATA_RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "LISTING_INFORMATION"))
                .error(null)
                .payload(companySystemRolesSelection)
                .build();
    }

    @PostMapping("/v1/company-system-role/list")
    public PayloadApi<?> getList(@RequestParam(required = false) Integer pageNum,
                                 @RequestParam(required = false) Integer pageSize,
                                 @RequestBody CompanySystemRoleFilterDto filterDto,
                                 HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        List<String> requestFields = filterDto != null && filterDto.requestFields() != null ? new ArrayList<>(filterDto.requestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("LSTSSR"), 1);

        // LOGICAL VALIDATION

        // DATA GENERATE
        Map<String, Object> filter = companySystemRoleUtil.generateListingFilter(headers, pageNum, pageSize, false, filterDto);
        List<String> fields = companySystemRoleUtil.generateListingFields(headers, requestFields, sorts);
        List<Map<String, String>> sorting = companySystemRoleUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> companySystemRoles = companySystemRoleService.getCompanySystemRoleList(headers, filter, fields, sorting);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "LISTING_INFORMATION"))
                .error(null)
                .payload(companySystemRoles)
                .build();
    }

    @PostMapping("/v1/company-system-role/detail")
    public PayloadApi<?> getDetail(@RequestBody @Valid CompanySystemRoleDetailFilterDto filterDto,
                                   HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("VIWSSR", "DTLSSR"), 1);

        // LOGICAL VALIDATION

        // DATA EXECUTE
        Map<String, Object> companySystemRoleDetail = companySystemRoleService.getDetailByCompanySystemRoleId(headers, filterDto.companySystemRoleId());

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "INFORMATION_DETAIL"))
                .error(null)
                .payload(companySystemRoleDetail)
                .build();
    }

    @PostMapping("/v1/company-system-role/create")
    public PayloadApi<?> create(@RequestBody @Valid CompanySystemRoleCreateDto createDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("SAVSSR", "CRTSSR"), 1);

        // LOGICAL VALIDATION
        companySystemRoleUtil.createValidation(headers, createDto);

        // DATA MAPPING
        CompanySystemRole companySystemRole = companySystemRoleUtil.companySystemRoleCreateDtoToCompanySystemRole(createDto);

        // DATA GENERATE
        CompanySystemRole companySystemRoleData = companySystemRoleUtil.data(headers, companySystemRole, 0);

        // DATA EXECUTE
        UUID companySystemRoleId = companySystemRoleService.save(headers, companySystemRoleData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("companySystemRoleId", companySystemRoleId);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(201)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();
    }

    @PutMapping("/v1/company-system-role/update")
    public PayloadApi<?> update(@RequestBody @Valid CompanySystemRoleUpdateDto updateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("SAVSSR", "UPDSSR"), 1);

        // LOGICAL VALIDATION
        companySystemRoleUtil.updateValidation(headers, updateDto);

        // DATA MAPPING
        CompanySystemRole companySystemRole = companySystemRoleUtil.companySystemRoleUpdateDtoToCompanySystemRole(updateDto);

        // DATA GENERATE
        CompanySystemRole companySystemRoleData = companySystemRoleUtil.data(headers, companySystemRole, 1);

        // DATA EXECUTE
        UUID companySystemRoleId = companySystemRoleService.save(headers, companySystemRoleData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("companySystemRoleId", companySystemRoleId);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(201)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();
    }

    @PostMapping("/v1/company-system-role/company-system-role-title/list")
    public PayloadApi<?> getCompanySystemRoleTitleList(@RequestBody @Valid TitleFilterDto filterDto,
                                               HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        List<Map<String, Object>> data = titleUtil.getList(headers, "company_system_role_title", "company_system_role_id", filterDto.parentId(), "role_title");

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-system-role/company-system-role-title/save")
    public PayloadApi<?> saveCompanySystemRoleTitle(@RequestBody @Valid SaveTitleDto saveDto,
                                            HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        titleUtil.save(headers, "company_system_role_title", "company_system_role_id", "role_title", saveDto);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();

    }

}
