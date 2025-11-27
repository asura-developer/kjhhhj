package com.backend.tl1system_fwf_logistics_spring.app.userAuthLoginHistory.repository;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthLoginHistory.model.UserAuthLoginHistory;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserAuthLoginHistoryRepository extends CrudRepository<UserAuthLoginHistory, UUID> {

    @Query(
            value = "select * from user_auth_login_history " +
                    "where auth_token = :authToken " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1",

            nativeQuery = true
    )
    UserAuthLoginHistory findByAuthToken(String authToken);

    @Modifying
    @Query(
            value = "update user_auth_login_history " +
                    "set log_out_at = now(), " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1, " +
                    "deleted_at = now(), " +
                    "deleted_by = :deletedBy " +
                    "where auth_token = :authToken ",
            nativeQuery = true
    )
    Integer logOutByAuthToken(String authToken, UUID deletedBy);
    @Modifying
    @Query(
            value = "update user_auth_login_history " +
                    "set operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1, " +
                    "deleted_at = now(), " +
                    "deleted_by = :deletedBy " +
                    "where auth_token = :authToken ",
            nativeQuery = true
    )
    Integer deleteByAuthToken(String authToken, UUID deletedBy);

    @Modifying
    @Query(
            value = "update user_auth_login_history " +
                    "set operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1, " +
                    "deleted_at = now(), " +
                    "deleted_by = :deletedBy " +
                    "where user_auth_id = :userAuthId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByUserAuthId(UUID userAuthId, UUID deletedBy);

    @Modifying
    @Query(
            value = "update user_auth_login_history " +
                    "set operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1, " +
                    "deleted_at = now(), " +
                    "deleted_by = :deletedBy " +
                    "where user_auth_device_id in (:userAuthDeviceIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByUserAuthDeviceIds(List<UUID> userAuthDeviceIds, UUID deletedBy);

    @Modifying
    @Query(
            value = "update user_auth_login_history " +
                    "set operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1, " +
                    "deleted_at = now() " +
                    "where user_auth_device_id in (:userAuthDeviceIds) ",
            nativeQuery = true
    )
    Integer deleteByUserAuthDeviceIds(List<UUID> userAuthDeviceIds);
}
