package com.backend.tl1system_fwf_logistics_spring.app.auth.controller;

import com.backend.tl1system_fwf_logistics_spring.app.auth.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.auth.service.AuthService;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.service.CompanySystemAuthorityService;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.util.UserAuthDeviceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthLogin.util.UserAuthLoginUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Data;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.backend.tl1system_fwf_logistics_spring.base.RequestBodyEncryption;
import com.backend.tl1system_fwf_logistics_spring.util.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rest")
public class AuthController {

    private final AuthUtil authUtil;
    private final com.backend.tl1system_fwf_logistics_spring.app.auth.util.AuthUtil auUtil;
    private final AppUtil appUtil;
    private final UserAuthLoginUtil userAuthLoginUtil;
    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AuthService authService;
    private final UserAuthRepository userAuthRepository;
    private final UserAuthDeviceUtil userAuthDeviceUtil;
    private final CompanySystemAuthorityService companySystemAuthorityService;

    @PostMapping("/v1/auth/login")
//    public PayloadApi<?> login(@RequestBody LoginDto loginDto, HttpServletRequest request) {
    public PayloadApi<?> login(@RequestBody @Valid RequestBodyEncryption bodyEncryption, HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // DECRYPT DATA
        LoginDto loginDto = auUtil.decryptLoginData(headers, bodyEncryption);

        // LOGICAL VALIDATION
        auUtil.loginValidation(headers, loginDto);

        // DATA GENERATE

        // DATA EXECUTE
        Map<String, Object> authMap = authService.login(headers, loginDto);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(authMap)
                .build();
    }

    @PostMapping("/v1/auth/re-login")
    public PayloadApi<?> reLogin(@RequestBody @Valid ReLoginDto reLoginDto, HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // LOGICAL VALIDATION

        // DATA GENERATE

        // DATA EXECUTE
        Map<String, Object> authMap = authService.reLogin(headers, reLoginDto);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(authMap)
                .build();
    }

    @PostMapping("/v1/auth/logout")
    public PayloadApi<?> logout(HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // LOGICAL VALIDATION

        // DATA GENERATE

        // DATA EXECUTE
        authService.logout(headers);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();
    }
    @PostMapping("/v1/auth/profile")
    public PayloadApi<?> profile(HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // LOGICAL VALIDATION

        // DATA GENERATE

        // DATA EXECUTE
        Map<String, Object> profile = authService.getProfile(headers);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(profile)
                .build();
    }
    @PostMapping("/v1/auth/unlock-screen")
    public PayloadApi<?> unlockScreen(@RequestBody @Valid UnlockScreenDto unlockScreenDto, HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // LOGICAL VALIDATION
        auUtil.unlockScreenValidation(headers, unlockScreenDto);
        // DATA GENERATE

        // DATA EXECUTE
//        authService.unlockScreen(headers, unlockScreenDto);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();
    }

    @PostMapping("/v1/auth/change-password")
    @Transactional
    public PayloadApi<?> changePassword(@RequestBody @Valid ChangePasswordDto changePasswordDto, HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // LOGICAL VALIDATION
        auUtil.changePasswordValidation(headers, changePasswordDto);

        // DATA GENERATE
        UserAuth userAuth = userAuthRepository.findUserAuthByUserAuthId(headers.getOperatedBy().getUserAuthId());

        // DATA EXECUTE
        authService.changePassword(headers, changePasswordDto, userAuth);

        if (changePasswordDto.keepLoginStatus() == 1) {

            Map<String, Object> authMap = authService.changePasswordKeepLogin(headers, changePasswordDto);

            return PayloadApi.builder()
                    .success(true)
                    .code(200)
                    .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                    .error(null)
                    .payload(authMap)
                    .build();
        }

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();
    }

    @PostMapping("/v1/auth/device-active")
    public PayloadApi<?> deviceActiveList(@RequestParam(required = false) Integer pageNum,
                                          @RequestParam(required = false) Integer pageSize,
                                          HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // LOGICAL VALIDATION

        // DATA GENERATE
        Map<String, Object> filter = userAuthLoginUtil.generateDeviceActiveListFilter(headers, pageNum, pageSize, true);
        List<String> fields = new ArrayList<>();
        List<Map<String, String>> sorting = new ArrayList<>();

        // DATA EXECUTE
        Map<String, Object> deviceActive = authService.getDeviceActiveList(headers, filter, fields, sorting);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(deviceActive)
                .build();
    }

    @PostMapping("/v1/auth/terminate-device")
    public PayloadApi<?> terminateDevice(@RequestBody @Valid TerminateDeviceDto terminateDeviceDto,
                                         HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // LOGICAL VALIDATION
        userAuthDeviceUtil.checkUserAuthDeviceIdsValid(headers, terminateDeviceDto.userAuthDeviceIds());

        // DATA GENERATE
        List<UUID> userAuthDeviceIds = terminateDeviceDto.userAuthDeviceIds();

        // DATA EXECUTE
        authService.terminateDevice(headers, userAuthDeviceIds);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();
    }

    @PostMapping("/v1/auth/token/authority")
    public PayloadApi<?> getAuthorityList(@RequestParam(required = false) Integer pageNum,
                                          @RequestParam(required = false) Integer pageSize,
                                          @RequestBody RequestAuthorityDto filterDto,
                                          HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        UserAuth userAuth = authUtil.getInfo(headers);

        if(!(Objects.equals(filterDto.sysCode(), "SYS") || Objects.equals(filterDto.sysCode(), "MOB"))){

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sysCode");
        }

        List<Map<String, Object>> companySystemAuthorities = companySystemAuthorityService.getCompanySystemAuthoritySelectionByCompanySystemRoleId(headers, userAuth.getUserAuthId(), filterDto.sysCode(), new ArrayList<>(), filterDto.roleCode(), filterDto.onlyExtend(), filterDto.requiredMenu(), filterDto.platformCode(), false);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(companySystemAuthorities))
                .build();
    }

    @PostMapping("/v1/auth/authenticated")
    public PayloadApi<?> authenticated(HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        authService.authenticated(headers);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();
    }
    @PostMapping("/v1/auth/configuration/data")
    public PayloadApi<?> configurationData(HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();
    }

    @PostMapping("/v1/auth/generate/secret-key")
    public PayloadApi<?> generateSecretKey(@RequestBody @Valid GenerateSecretKeyDto generateSecretKeyDto, HttpServletRequest request) {

        String value = generateSecretKeyDto.value();

        String secretKey = appUtil.generateHmacSHA512Base64(value);

        Map<String, String> data = new LinkedHashMap<>();
        data.put("secretKey", secretKey);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();
    }
}
