package com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.repository;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRole;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface UserAuthSystemRoleRepository extends CrudRepository<UserAuthSystemRole, UUID> {

    @Query(
            value = "select * from user_auth_system_role " +
                    "where user_auth_system_role_id = :userAuthSystemRoleId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    UserAuthSystemRole findByUserAuthSystemRoleId(UUID userAuthSystemRoleId);

    @Query(
            value = "select * from user_auth_system_role " +
                    "where user_auth_id = :userAuthId " +
                    "and company_system_role_id = :companySystemRoleId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1 ",
            nativeQuery = true
    )
    UserAuthSystemRole findCompanySystemRoleExistInUserAuth(UUID userAuthId, UUID companySystemRoleId);

    @Modifying
    @Query(
            value = "update user_auth_system_role " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where user_auth_system_role_id in (:userAuthSystemRoleIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByUserAuthSystemRoleIds(List<UUID> userAuthSystemRoleIds, UUID deletedBy, LocalDateTime deletedAt);
}
