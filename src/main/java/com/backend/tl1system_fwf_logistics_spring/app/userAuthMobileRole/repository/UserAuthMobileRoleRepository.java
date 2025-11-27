package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.repository;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.model.UserAuthMobileRole;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface UserAuthMobileRoleRepository extends CrudRepository<UserAuthMobileRole, UUID> {
    @Query(
            value = "select * from user_auth_mobile_role " +
                    "where user_auth_mobile_role_id = :userAuthMobileRoleId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    UserAuthMobileRole findByUserAuthMobileRoleId(UUID userAuthMobileRoleId);

    @Query(
            value = "select * from user_auth_mobile_role " +
                    "where user_auth_id = :userAuthId " +
                    "and company_mobile_role_id = :companyMobileRoleId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1 ",
            nativeQuery = true
    )
    UserAuthMobileRole findCompanyMobileRoleExistInUserAuth(UUID userAuthId, UUID companyMobileRoleId);

    @Modifying
    @Query(
            value = "update user_auth_mobile_role " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where user_auth_mobile_role_id in (:userAuthMobileRoleId) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",

            nativeQuery = true
    )
    Integer deleteByUserAuthMobileRoleIds(List<UUID> userAuthMobileRoleId, UUID deletedBy, LocalDateTime deletedAt);
}
