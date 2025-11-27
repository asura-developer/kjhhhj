package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.controller;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.service.CompanyCustomerSystemAuthorityService;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.util.CompanyCustomerSystemAuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.backend.tl1system_fwf_logistics_spring.base.language.SaveTitleDto;
import com.backend.tl1system_fwf_logistics_spring.base.language.TitleFilterDto;
import com.backend.tl1system_fwf_logistics_spring.mail.EmailService;
import com.backend.tl1system_fwf_logistics_spring.telegram.TelegramBot;
import com.backend.tl1system_fwf_logistics_spring.util.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rest")
@Slf4j
public class CompanyCustomerSystemAuthorityController {

    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AuthorityUtil authorityUtil;
    private final CompanyCustomerSystemAuthorityService companyCustomerSystemAuthorityService;
    private final CompanyCustomerSystemAuthorityUtil companyCustomerSystemAuthorityUtil;
    private final TitleUtil titleUtil;

    private final EmailService emailService;

    @Autowired
    private TelegramBot telegramBot;

    @Value("${file.path.localDirectory}")
    String directoryPath;

    @PostMapping("/v1/company-customer-system-authority/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                              @RequestParam(required = false) Integer pageSize,
                                              @RequestBody CompanyCustomerSystemAuthorityFilterDto filterDto,
                                              HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        headers.setRequestFields(List.of(""));

        List<String> requestFields = headers.getRequestFields() != null ? new ArrayList<>(headers.getRequestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        CompanyCustomerSystemAuthorityFilterDto defaultFilter = CompanyCustomerSystemAuthorityFilterDto
               .builder()
               .search(Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null)
               .activeStatus(1)
               .enableStatus(1)
               .sorting(sorts)
               .build();

        // DATA GENERATE
        Map<String, Object> filter = companyCustomerSystemAuthorityUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = companyCustomerSystemAuthorityUtil.generateListingFields(headers, requestFields, defaultFilter.sorting(), 0);
        List<Map<String, String>> sorting = companyCustomerSystemAuthorityUtil.generateListingSorting(defaultFilter.sorting());

        // DATA EXECUTE
        Map<String, Object> companyCustomerSystemAuthority = companyCustomerSystemAuthorityService.getList(headers, filter, fields, sorting);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companyCustomerSystemAuthority)
                .build();

    }

    @PostMapping("/v1/company-customer-system-authority/list")
    public PayloadApi<?> getList(@RequestParam(required = false) Integer pageNum,
                                       @RequestParam(required = false) Integer pageSize,
                                       @RequestBody CompanyCustomerSystemAuthorityFilterDto filterDto,
                                       HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        List<String> requestFields = filterDto != null && filterDto.requestFields() != null ? new ArrayList<>(filterDto.requestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
         authorityUtil.verify(headers, List.of("LSTCCA"), 1);

        // LOGICAL VALIDATION

        // DATA GENERATE
        Map<String, Object> filter = companyCustomerSystemAuthorityUtil.generateListingFilter(headers, pageNum, pageSize, false, filterDto);
        List<String> fields = companyCustomerSystemAuthorityUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = companyCustomerSystemAuthorityUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> companyCustomerSystemAuthority = companyCustomerSystemAuthorityService.getList(headers, filter, fields, sorting);

        // RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companyCustomerSystemAuthority)
                .build();

    }

    @PostMapping("/v1/company-customer-system-authority/detail")
    public PayloadApi<?> getDetail(@RequestBody CompanyCustomerSystemAuthorityDetailDto companyCustomerSystemAuthorityDetailDto,
                                HttpServletRequest request) {

        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
         authorityUtil.verify(headers, List.of("VIWCCA", "DTLCCA"), 1);

        // LOGICAL VALIDATION

        // DATA EXECUTE
        Map<String, Object> companyCustomerSystemAuthority = companyCustomerSystemAuthorityService.getDetailByCompanyCustomerSystemAuthorityId(headers, companyCustomerSystemAuthorityDetailDto.companyCustomerSystemAuthorityId());

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companyCustomerSystemAuthority)
                .build();

    }

    @PostMapping("/v1/company-customer-system-authority/update")
    public PayloadApi<?> update(@RequestBody @Valid CompanyCustomerSystemAuthorityUpdateDto updateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
//        authorityUtil.verify(headers, List.of("SAVCCA", "CRTCCA"), 1);

        // LOGICAL VALIDATION
        companyCustomerSystemAuthorityUtil.updateValidation(headers, updateDto);

        // DATA MAPPING
        CompanyCustomerSystemAuthority companyCustomerSystemAuthority = companyCustomerSystemAuthorityUtil.companyCustomerSystemAuthorityUpdateDtoToCompanyCustomerSystemAuthority(updateDto);

        // DATA GENERATE
        CompanyCustomerSystemAuthority companyCustomerSystemAuthorityData = companyCustomerSystemAuthorityUtil.data(headers, companyCustomerSystemAuthority, 1);

        // DATA EXECUTE
        UUID companyCustomerSystemAuthorityId = companyCustomerSystemAuthorityService.save(headers, companyCustomerSystemAuthorityData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("companyCustomerSystemAuthorityId", companyCustomerSystemAuthorityId);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-customer-system-authority/company-system-authority-title/list")
    public PayloadApi<?> getCompanyCustomerSystemAuthorityTitleList(@RequestBody @Valid TitleFilterDto filterDto,
                                                            HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        List<Map<String, Object>> data = titleUtil.getList(headers, "company_customer_system_authority_title", "company_customer_system_authority_id", filterDto.parentId(), "authority_title");

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-customer-system-authority/company-system-authority-title/save")
    public PayloadApi<?> saveCompanyCustomerSystemAuthorityTitle(@RequestBody @Valid SaveTitleDto saveDto,
                                                         HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        titleUtil.save(headers, "company_customer_system_authority_title", "company_customer_system_authority_id", "authority_title", saveDto);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();

    }

}
