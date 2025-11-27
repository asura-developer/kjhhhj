package com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.service;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.model.UserAuthDevice;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.UUID;

public interface UserAuthDeviceService {
    UUID save(Headers headers, UserAuthDevice userAuthDeviceData);
}
