package com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.service;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.model.UserAuthDevice;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.repository.UserAuthDeviceRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserAuthDeviceServiceImpl implements UserAuthDeviceService{

    private final UserAuthDeviceRepository userAuthDeviceRepository;
    @Override
    public UUID save(Headers headers, UserAuthDevice userAuthDeviceData) {
        return userAuthDeviceRepository.save(userAuthDeviceData).getUserAuthDeviceId();
    }
}
