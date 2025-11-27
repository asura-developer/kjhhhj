package com.backend.tl1system_fwf_logistics_spring.app.userAuthDeviceRegister.service;

import com.backend.tl1system_fwf_logistics_spring.app.device.model.Device;
import com.backend.tl1system_fwf_logistics_spring.app.device.service.DeviceService;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.service.UserAuthDeviceService;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserAuthDeviceRegisterServiceImpl implements UserAuthDeviceRegisterService{

    private final DeviceService deviceService;
    private final UserAuthDeviceService userAuthDeviceService;
    @Override
    public void save(Headers headers, Device deviceData) {

        UUID deviceId = deviceService.save(headers, deviceData);


    }
}
