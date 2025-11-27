package com.backend.tl1system_fwf_logistics_spring.app.device.util;

import com.backend.tl1system_fwf_logistics_spring.app.device.model.Device;
import com.backend.tl1system_fwf_logistics_spring.app.device.repository.DeviceRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DeviceUtil {

    private DeviceRepository deviceRepository;

    @Autowired
    public void setDeviceRepository(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    public Device deviceData(Headers headers){

        Device data = deviceRepository.findDeviceByNotificationDeviceToken(headers.getDeviceToken());

        if (data == null){
            data = new Device();
            data.setCompany(headers.getCompany());

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }
        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(1);
        data.setDeletedStatus(0);

        return data;
    }
}
