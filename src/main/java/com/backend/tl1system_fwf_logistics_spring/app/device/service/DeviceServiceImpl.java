package com.backend.tl1system_fwf_logistics_spring.app.device.service;

import com.backend.tl1system_fwf_logistics_spring.app.device.model.Device;
import com.backend.tl1system_fwf_logistics_spring.app.device.repository.DeviceRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;
    @Override
    public UUID save(Headers headers, Device deviceData) {
        return deviceRepository.save(deviceData).getDeviceId();
    }
}
