package com.backend.tl1system_fwf_logistics_spring.app.userAuth.controller;

import com.backend.tl1system_fwf_logistics_spring.app.userAuth.Service.UserAuthService;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Data;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.backend.tl1system_fwf_logistics_spring.mail.EmailService;
import com.backend.tl1system_fwf_logistics_spring.telegram.TelegramBot;
import com.backend.tl1system_fwf_logistics_spring.util.AuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.util.HeaderUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rest")
public class UserAuthController {

    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final UserAuthUtil userAuthUtil;
    private final UserAuthService userAuthService;
    private final AuthorityUtil authorityUtil;

    private final EmailService emailService;
    private final TelegramBot telegramBot;

    @Value("${file.path.localDirectory}")
    String directoryPath;

    @PostMapping("/v1/user-auth/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                          @RequestParam(required = false) Integer pageSize,
                                          @RequestBody UserAuthFilterDto filterDto,
                                          HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(List.of(
                "firstName",
                "lastName",
                "fullName",
                "gender",
                "contactPhone",
                "branch"
        ));

        List<String> requestFields =headers.getRequestFields() != null ? new ArrayList<>(headers.getRequestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        UserAuthFilterDto defaultFilter = UserAuthFilterDto
                .builder()
                .search(Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null)
                .branchIds(filterDto.branchIds())
                .activeStatus(1)
                .enableStatus(1)
                .sorting(sorts)
                .build();

        // DATA GENERATE
        Map<String, Object> filter = userAuthUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = userAuthUtil.generateListingFields(headers, requestFields, defaultFilter.sorting(), 0);
        List<Map<String, String>> sorting = userAuthUtil.generateListingSorting(defaultFilter.sorting());

        // DATA EXECUTE
        Map<String, Object> branch = userAuthService.getList(headers, filter, fields, sorting);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(branch)
                .build();
    }

    @PostMapping("/v1/user-auth/list")
    public PayloadApi<?> getList(@RequestParam(required = false) Integer pageNum,
                                         @RequestParam(required = false) Integer pageSize,
                                         @RequestBody UserAuthFilterDto filterDto,
                                         HttpServletRequest request){

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        List<String> requestFields = filterDto != null && filterDto.requestFields() != null ? new ArrayList<>(filterDto.requestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("LSTUAU"), 1);

        // LOGICAL VALIDATION

        // DATA MAPPING

        // DATA GENERATE
        Map<String, Object> filter = userAuthUtil.generateListingFilter(headers, pageNum, pageSize, false, filterDto);
        List<String> fields = userAuthUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = userAuthUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> branch = userAuthService.getList(headers, filter, fields, sorting);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(branch)
                .build();
    }

    @PostMapping("/v1/user-auth/detail")
    public PayloadApi<?> getDetail(@RequestBody @Valid UserAuthDetailFilterDto filterDto,
                                   HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("VIWUAU", "DTLUAU"), 1);

        // LOGICAL VALIDATION

        // DATA GENERATE

        // DATA EXECUTE
        Map<String, Object> branch = userAuthService.getDetailByUserAuthId(headers, filterDto.userAuthId());

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(branch)
                .build();
    }

    @PostMapping("/v1/user-auth/create")
    public PayloadApi<?> create(@RequestBody @Valid UserAuthCreateDto userAuthCreateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("SAVUAU", "CRTUAU"), 1);

        // LOGICAL VALIDATION
        userAuthUtil.createValidation(headers, userAuthCreateDto);

        // DATA MAPPING
        UserAuth userAuth = userAuthUtil.userAuthCreateDtoToUserAuth(userAuthCreateDto);

        // DATA GENERATE
        UserAuth userAuthData = userAuthUtil.data(headers, userAuth, 0);

        // DATA EXECUTE
        UUID userAuthId = userAuthService.save(headers, userAuthData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("userAuthId", userAuthId);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/user-auth/update")
    public PayloadApi<?> update(@RequestBody @Valid UserAuthUpdateDto updateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("SAVUAU", "UPDUAU"), 1);

        // LOGICAL VALIDATION
        userAuthUtil.updateValidation(headers, updateDto);

        // DATA MAPPING
        UserAuth userAuth = userAuthUtil.userAuthUpdateDtoToUserAuth(updateDto);

        // DATA GENERATE
        UserAuth userAuthData = userAuthUtil.data(headers, userAuth, 1);

        // DATA EXECUTE
        UUID userAuthId = userAuthService.save(headers, userAuthData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("userAuthId", userAuthId);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();
    }

    @PostMapping("/v1/user-auth/mobile-authority/favorite/save")
    public PayloadApi<?> saveMobileAuthorityFavorite(@RequestBody @Valid UserAuthSaveMobileAuthorityFavoriteDto favoriteDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION
        userAuthUtil.saveMobileAuthorityFavoriteValidation(headers, favoriteDto);

        // DATA MAPPING
        UserAuth userAuth = userAuthUtil.userAuthSaveMobileAuthorityFavoriteDtoToUserAuth(favoriteDto);

        // DATA GENERATE
        UserAuth userAuthData = userAuthUtil.saveMobileAuthorityFavoriteData(headers, userAuth);

        // DATA EXECUTE
        userAuthService.saveMobileAuthorityFavorite(headers, userAuthData);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();
    }

    @PostMapping("/v1/user-auth/mobile-authority/favorite/set-order")
    public PayloadApi<?> setMobileAuthorityFavoriteOrder(@RequestBody @Valid UserAuthSaveMobileAuthorityFavoriteDto favoriteDto,
                                                     HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION
        userAuthUtil.setMobileAuthorityFavoriteOrderValidation(headers, favoriteDto);

        // DATA MAPPING
        UserAuth userAuth = userAuthUtil.setMobileAuthorityFavoriteDtoToUserAuth(favoriteDto);

        // DATA GENERATE
        UserAuth userAuthData = userAuthUtil.setMobileAuthorityFavoriteOrderData(headers, userAuth);

        // DATA EXECUTE
        userAuthService.setMobileAuthorityFavoriteOrder(headers, userAuthData);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();
    }

    @PostMapping("/v1/user-auth/mobile-authority/favorite/list")
    public PayloadApi<?> mobileAuthorityFavoriteList(@RequestParam(required = false) Integer pageNum,
                                                     @RequestParam(required = false) Integer pageSize,
                                                     @RequestBody @Valid UserAuthMobileAuthorityFavoriteFilterDto filterDto,
                                                     HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        // DATA MAPPING

        // DATA GENERATE
        Map<String, Object> filter = userAuthUtil.generateFavoriteListingFilter(headers, pageNum, pageSize, false, filterDto);

        // DATA EXECUTE
        Map<String, Object> data = userAuthService.mobileAuthorityFavoriteList(headers, filter);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();
    }
    @PostMapping("/v1/user-auth/mobile-role/list")
    public PayloadApi<?> mobileRoleList(@RequestParam(required = false) Integer pageNum,
                                                     @RequestParam(required = false) Integer pageSize,
                                                     HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        // DATA MAPPING

        // DATA GENERATE
        Map<String, Object> filter = userAuthUtil.generateMobileRoleListingFilter(headers, pageNum, pageSize, false);

        // DATA EXECUTE
        Map<String, Object> data = userAuthService.mobileRoleList(headers, filter);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();
    }


}
