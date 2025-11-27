package com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.repository;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.model.UserAuthSystemRoleAuthorityExtend;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
@Repository
public interface UserAuthSystemRoleAuthorityExtendRepository extends CrudRepository<UserAuthSystemRoleAuthorityExtend, UUID> {

   @Query(
           value = "select * from user_auth_system_role_authority_extend " +
                   "where user_auth_system_role_extend_id = :UserAuthSystemRoleExtendId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   UserAuthSystemRoleAuthorityExtend findByUserAuthSystemRoleExtendId(UUID UserAuthSystemRoleExtendId);

   @Query(
           value = "select * from user_auth_system_role_authority_extend " +
                   "where user_auth_id = :userAuthId " +
                   "and company_system_authority_id = :companySystemAuthorityId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0 " +
                   "limit 1 ",
           nativeQuery = true
   )
   UserAuthSystemRoleAuthorityExtend findCompanySystemAuthorityExistInUserAuth(UUID userAuthId, UUID companySystemAuthorityId);

   @Modifying
   @Query(
           value = "update user_auth_system_role_authority_extend " +
                   "set deleted_by = :deletedBy, " +
                   "deleted_at = :deletedAt, " +
                   "operation_status = 0, " +
                   "visible_status = 0, " +
                   "enable_status = 0, " +
                   "deleted_status = 1 " +
                   "where user_auth_system_role_extend_id in (:userAuthSystemRoleExtendIds) " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Integer deleteByUserAuthSystemRoleExtendIds(List<UUID> userAuthSystemRoleExtendIds, UUID deletedBy, LocalDateTime deletedAt);

}
