package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.repository;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.model.UserAuthMobileRoleAuthorityExtend;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
@Repository
public interface UserAuthMobileRoleAuthorityExtendRepository extends CrudRepository<UserAuthMobileRoleAuthorityExtend, UUID> {

    @Query(
            value = "select * from user_auth_mobile_role_authority_extend " +
                    "where user_auth_mobile_role_extend_id = :UserAuthMobileRoleExtendId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    UserAuthMobileRoleAuthorityExtend findByUserAuthMobileRoleExtendId(UUID UserAuthMobileRoleExtendId);

    @Query(
            value = "select * from user_auth_mobile_role_authority_extend " +
                    "where user_auth_id = :userAuthId " +
                    "and company_system_authority_id = :companySystemAuthorityId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1 ",
            nativeQuery = true
    )
    UserAuthMobileRoleAuthorityExtend findCompanySystemAuthorityExistInUserAuth(UUID userAuthId, UUID companySystemAuthorityId);

    @Modifying
    @Query(
            value = "update user_auth_mobile_role_authority_extend " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where user_auth_mobile_role_extend_id in (:userAuthMobileRoleExtendIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByUserAuthMobileRoleExtendIds(List<UUID> userAuthMobileRoleExtendIds, UUID deletedBy, LocalDateTime deletedAt);
}
