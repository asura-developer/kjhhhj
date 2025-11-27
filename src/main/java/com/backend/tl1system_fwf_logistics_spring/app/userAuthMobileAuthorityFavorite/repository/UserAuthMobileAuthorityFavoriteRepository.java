package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.repository;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.model.UserAuthMobileAuthorityFavorite;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRole;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface UserAuthMobileAuthorityFavoriteRepository extends CrudRepository<UserAuthMobileAuthorityFavorite, UUID> {

    @Query(
            value = "select * from user_auth_mobile_authority_favorite " +
                    "where user_auth_mobile_authority_favorite_id = :userAuthMobileAuthorityFavoriteId ",
            nativeQuery = true
    )
    UserAuthMobileAuthorityFavorite findByUserAuthMobileAuthorityFavoriteId(UUID userAuthMobileAuthorityFavoriteId);

    @Modifying
    @Query(
            value = "update user_auth_mobile_authority_favorite " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where user_auth_mobile_authority_favorite_id in (:userAuthMobileAuthorityFavoriteIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",

            nativeQuery = true
    )
    Integer deleteByUserAuthMobileAuthorityFavoriteIds(List<UUID> userAuthMobileAuthorityFavoriteIds, UUID deletedBy, LocalDateTime deletedAt);

    @Query(
            value = "select * from user_auth_mobile_authority_favorite " +
                    "where user_auth_id = :userAuthId " +
                    "and company_system_authority_id = :companySystemAuthorityId " +
                    "limit 1 ",
            nativeQuery = true
    )
    UserAuthMobileAuthorityFavorite findCompanySystemAuthorityIdExistInUserAuth(UUID userAuthId, UUID companySystemAuthorityId);

    @Query(
            value = "select max(favorite_order) from user_auth_mobile_authority_favorite " +
                    "where user_auth_id = :userAuthId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 ",
            nativeQuery = true
    )
    Integer findMaxFavoriteOrderByUserAuthId(UUID userAuthId);


}
