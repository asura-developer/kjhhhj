package com.backend.tl1system_fwf_logistics_spring.app.auth.service;

import com.backend.tl1system_fwf_logistics_spring.app.auth.model.ChangePasswordDto;
import com.backend.tl1system_fwf_logistics_spring.app.auth.model.LoginDto;
import com.backend.tl1system_fwf_logistics_spring.app.auth.model.ReLoginDto;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface AuthService {
    Map<String, Object> login(Headers headers, LoginDto loginDto);
    Map<String, Object> reLogin(Headers headers, ReLoginDto reLoginDto);
    void logout(Headers headers);
    Map<String, Object> getProfile(Headers headers);
    Map<String, Object> changePasswordKeepLogin(Headers headers, ChangePasswordDto changePasswordDto);
    void changePassword(Headers headers, ChangePasswordDto changePasswordDto, UserAuth userAuth);
    Map<String, Object> getDeviceActiveList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
    void terminateDevice(Headers headers, List<UUID> userAuthDeviceIds);
    void authenticated(Headers headers);
}
