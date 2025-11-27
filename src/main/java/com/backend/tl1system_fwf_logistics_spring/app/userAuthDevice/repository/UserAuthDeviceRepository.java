package com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.repository;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.model.UserAuthDevice;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserAuthDeviceRepository extends CrudRepository<UserAuthDevice, UUID> {
    @Modifying
    @Query(
            value = "update user_auth_device " +
                    "set operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1, " +
                    "deleted_at = now() " +
                    "where user_auth_device_id in (:userAuthDeviceIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " ,
            nativeQuery = true
    )
    Integer deleteByUserAuthDeviceIds(List<UUID> userAuthDeviceIds);

    @Query(
            value = "select * from user_auth_device " +
                    "where user_auth_device_id = :userAuthDeviceId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    UserAuthDevice findByUserAuthDeviceId(UUID userAuthDeviceId);

    @Query(
            value = "select * from user_auth_device " +
                    "where user_auth_id = :userAuthId " +
                    "and device_id = :deviceId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    List<UserAuthDevice> findByUserAuthIdAndDeviceId(UUID userAuthId, UUID deviceId);

}
