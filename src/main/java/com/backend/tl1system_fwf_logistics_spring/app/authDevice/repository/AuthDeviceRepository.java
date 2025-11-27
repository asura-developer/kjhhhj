package com.backend.tl1system_fwf_logistics_spring.app.authDevice.repository;

import com.backend.tl1system_fwf_logistics_spring.app.authDevice.model.AuthDevice;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AuthDeviceRepository extends CrudRepository<AuthDevice, UUID> {

}
