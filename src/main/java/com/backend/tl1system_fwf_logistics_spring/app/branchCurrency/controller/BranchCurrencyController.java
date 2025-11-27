package com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.controller;

import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model.BranchCurrencyFilterDto;
import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.service.BranchCurrencyService;
import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.util.BranchCurrencyUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.HeaderUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rest")
@Slf4j
public class BranchCurrencyController {

    private final AppUtil appUtil;
    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;

    private final BranchCurrencyService branchCurrencyService;
    private final BranchCurrencyUtil branchCurrencyUtil;

    @PostMapping("/v1/branch-currency/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                                      @RequestParam(required = false) Integer pageSize,
                                                      @RequestBody BranchCurrencyFilterDto filterDto,
                                                      HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // LOGICAL VALIDATION

        //
        BranchCurrencyFilterDto defaultFilter = new BranchCurrencyFilterDto(
                Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null,
                filterDto.excludeCurrencyIds(),
                null,
                null,
                filterDto.activeStatus(),
                filterDto.enableStatus(),
                null,
                null,
                null
        );

        // DATA GENERATE
        Map<String, Object> filter = branchCurrencyUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = branchCurrencyUtil.generateListingFields(headers, defaultFilter.requestFields(), defaultFilter.sorting(), 0);
        List<Map<String, String>> sorting = branchCurrencyUtil.generateListingSorting(defaultFilter.sorting());

        // DATA EXECUTE
        Map<String, Object> branchCurrency = new LinkedHashMap<>();
        try {
             branchCurrency = branchCurrencyService.getSelectionList(headers, filter, fields, sorting);

        }catch (Exception e){
            e.printStackTrace();
        }
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(branchCurrency)
                .build();

    }
}
