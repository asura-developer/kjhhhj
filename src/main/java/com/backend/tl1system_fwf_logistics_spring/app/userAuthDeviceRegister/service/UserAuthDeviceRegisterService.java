package com.backend.tl1system_fwf_logistics_spring.app.userAuthDeviceRegister.service;

import com.backend.tl1system_fwf_logistics_spring.app.device.model.Device;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

public interface UserAuthDeviceRegisterService {
    void save(Headers headers, Device deviceData);
}
