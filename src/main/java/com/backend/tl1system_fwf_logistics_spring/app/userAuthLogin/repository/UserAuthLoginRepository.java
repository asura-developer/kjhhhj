package com.backend.tl1system_fwf_logistics_spring.app.userAuthLogin.repository;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthLogin.model.UserAuthLogin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserAuthLoginRepository extends JpaRepository<UserAuthLogin, UUID> {

    @Query(
            value = "select * from user_auth_login " +
                    "where auth_token = :authToken " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1",

            nativeQuery = true
    )
    UserAuthLogin findByAuthToken(String authToken);

    @Modifying
    @Query(
            value = "delete from user_auth_login " +
                    "where auth_token = :authToken ",
            nativeQuery = true
    )
    Integer permanentDeleteByAuthToken(String authToken);

    @Modifying
    @Query(
            value = "delete from user_auth_login " +
                    "where user_auth_id = :userAuthId ",
            nativeQuery = true
    )
    Integer permanentDeleteByUserAuthId(UUID userAuthId);

    @Modifying
    @Query(
            value = "delete from user_auth_login " +
                    "where user_auth_device_id in (:userAuthDeviceIds) ",
            nativeQuery = true
    )
    Integer permanentDeleteByUserAuthDeviceIds(List<UUID> userAuthDeviceIds);

}
