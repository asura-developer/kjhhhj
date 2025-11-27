package com.backend.tl1system_fwf_logistics_spring.app.device.service;

import com.backend.tl1system_fwf_logistics_spring.app.device.model.Device;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.UUID;

public interface DeviceService {
    UUID save(Headers headers, Device deviceData);
}
