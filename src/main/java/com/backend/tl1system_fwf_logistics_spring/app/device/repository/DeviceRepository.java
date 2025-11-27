package com.backend.tl1system_fwf_logistics_spring.app.device.repository;

import com.backend.tl1system_fwf_logistics_spring.app.device.model.Device;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DeviceRepository extends CrudRepository<Device, UUID> {
    Device findDeviceByNotificationDeviceToken(String notificationDeviceToken);
}
