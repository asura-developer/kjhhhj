package com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository;

import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UserAuthRepository extends CrudRepository<UserAuth, UUID> {

    UserAuth findUserAuthByUserAuthId(UUID userAuthId);

    @Query(
            value = "select uau.* " +
                    "from user_auth as uau " +
                    "join branch as crebrn on crebrn.branch_id = uau.branch_id " +
                    "join branch as opsbrn on opsbrn.branch_id = uau.operation_branch_id " +
                    "join company as crebrncpn on crebrncpn.company_id = crebrn.company_id " +
                    "join company as opsbrncpn on opsbrncpn.company_id = opsbrn.company_id " +
                    "where uau.username = :username " +

                    "and (uau.active_at <= now() and (uau.expire_at > now() or uau.expire_at is null))" +
                    "and (crebrn.active_at <= now() and (crebrn.expire_at > now() or crebrn.expire_at is null))" +
                    "and (opsbrn.active_at <= now() and (opsbrn.expire_at > now() or opsbrn.expire_at is null))" +
                    "and (crebrncpn.active_at <= now() and (crebrncpn.expire_at > now() or crebrncpn.expire_at is null))" +
                    "and (opsbrncpn.active_at <= now() and (opsbrncpn.expire_at > now() or opsbrncpn.expire_at is null))" +

                    "and uau.visible_status = 1 " +
                    "and uau.enable_status = 1 " +
                    "and uau.deleted_status = 0 " +

                    "and crebrn.visible_status = 1 " +
                    "and crebrn.enable_status = 1 " +
                    "and crebrn.deleted_status = 0 " +

                    "and opsbrn.visible_status = 1 " +
                    "and opsbrn.enable_status = 1 " +
                    "and opsbrn.deleted_status = 0 " +

                    "and crebrncpn.visible_status = 1 " +
                    "and crebrncpn.enable_status = 1 " +
                    "and crebrncpn.deleted_status = 0 " +

                    "and opsbrncpn.visible_status = 1 " +
                    "and opsbrncpn.enable_status = 1 " +
                    "and opsbrncpn.deleted_status = 0" ,
            nativeQuery = true
    )
    UserAuth findUserAuthActive(String username);

    @Query(
            value = "select uau.* " +
                    "from user_auth as uau " +
                    "join branch as crebrn on crebrn.branch_id = uau.branch_id " +
                    "join branch as opsbrn on opsbrn.branch_id = uau.operation_branch_id " +
                    "join company as crebrncpn on crebrncpn.company_id = crebrn.company_id " +
                    "join company as opsbrncpn on opsbrncpn.company_id = opsbrn.company_id " +
                    "where uau.user_auth_id = :userAuthId " +

                    "and (uau.active_at <= now() and (uau.expire_at > now() or uau.expire_at is null))" +
                    "and (crebrn.active_at <= now() and (crebrn.expire_at > now() or crebrn.expire_at is null))" +
                    "and (opsbrn.active_at <= now() and (opsbrn.expire_at > now() or opsbrn.expire_at is null))" +
                    "and (crebrncpn.active_at <= now() and (crebrncpn.expire_at > now() or crebrncpn.expire_at is null))" +
                    "and (opsbrncpn.active_at <= now() and (opsbrncpn.expire_at > now() or opsbrncpn.expire_at is null))" +

                    "and uau.visible_status = 1 " +
                    "and uau.enable_status = 1 " +
                    "and uau.deleted_status = 0 " +

                    "and crebrn.visible_status = 1 " +
                    "and crebrn.enable_status = 1 " +
                    "and crebrn.deleted_status = 0 " +

                    "and opsbrn.visible_status = 1 " +
                    "and opsbrn.enable_status = 1 " +
                    "and opsbrn.deleted_status = 0 " +

                    "and crebrncpn.visible_status = 1 " +
                    "and crebrncpn.enable_status = 1 " +
                    "and crebrncpn.deleted_status = 0 " +

                    "and opsbrncpn.visible_status = 1 " +
                    "and opsbrncpn.enable_status = 1 " +
                    "and opsbrncpn.deleted_status = 0" ,
            nativeQuery = true
    )
    UserAuth findByUserAuthIdActive(UUID userAuthId);

    @Query(
            value = "select * from user_auth " +
                    "where user_auth_id = :userAuthId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    UserAuth findByUserAuthId(UUID userAuthId);

    @Query(
            value = "select * from user_auth " +
                    "where username = :username",
            nativeQuery = true
    )
    UserAuth findByUsername(String username);

    @Query(
            value = "select * from user_auth " +
                    "where username = :username " +
                    "and user_auth_id != :excludeUserAuthId",
            nativeQuery = true
    )
    UserAuth findByUsername(String username, UUID excludeUserAuthId);
}
