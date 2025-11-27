package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.controller;

import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.service.BranchPaymentGatewayService;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.util.BranchPaymentGatewayUtil;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Data;
import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.*;
import com.backend.tl1system_fwf_logistics_spring.mail.EmailService;
import com.backend.tl1system_fwf_logistics_spring.telegram.TelegramBot;
import com.backend.tl1system_fwf_logistics_spring.util.*;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rest")
@Slf4j
public class BranchPaymentGatewayController {

    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AuthorityUtil authorityUtil;
    private final BranchPaymentGatewayService branchPaymentGatewayService;
    private final BranchPaymentGatewayUtil branchPaymentGatewayUtil;

    @Autowired
    private TelegramBot telegramBot;

    @Value("${file.path.localDirectory}")
    String directoryPath;

    @PostMapping("/v1/branch-payment-gateway/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                              @RequestParam(required = false) Integer pageSize,
                                              @RequestBody BranchPaymentGatewayFilterDto filterDto,
                                              HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        headers.setRequestFields(List.of(""));

        List<String> requestFields = headers.getRequestFields() != null ? new ArrayList<>(headers.getRequestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        BranchPaymentGatewayFilterDto defaultFilter = BranchPaymentGatewayFilterDto
               .builder()
               .search(Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null)
                .excludeCompanyPaymentGatewayIds(filterDto.excludeCompanyPaymentGatewayIds())
               .activeStatus(1)
               .enableStatus(1)
               .sorting(sorts)
               .build();

        // DATA GENERATE
        Map<String, Object> filter = branchPaymentGatewayUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = branchPaymentGatewayUtil.generateListingFields(headers, requestFields, defaultFilter.sorting(), 0);
        List<Map<String, String>> sorting = branchPaymentGatewayUtil.generateListingSorting(defaultFilter.sorting());

        // DATA EXECUTE
        Map<String, Object> branchPaymentGateway = branchPaymentGatewayService.getList(headers, filter, fields, sorting);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(branchPaymentGateway)
                .build();
    }
}
