package com.backend.tl1system_fwf_logistics_spring.app.userAuth.model;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.model.UserAuthMobileRoleSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.model.UserAuthMobileRoleAuthorityExtendSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRoleSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.model.UserAuthSystemRoleAuthorityExtendSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserAuthCreateDto(
        @NotNull
        UUID branchId,
        @NotNull
        UUID operationBranchId,
        @NotNull
        UUID companyUserPositionId,
        @NotNull
        UUID companyUserDepartmentId,
        String staffId,
        @NotBlank
        String firstName,
        @NotBlank
        String lastName,
        @NotBlank
        String fullName,
        @NotBlank
        String gender,
        @NotBlank
        String contactPhone,
        UUID profileImageId,
        @NotBlank
        String username,
        @NotBlank
        String password,
        Integer forceChangePassword,
        Integer allowChangePassword,
        Integer passwordNeverExpire,
        Integer passwordExpireInSecond,
        Integer enableStatus,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime operationActiveAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime operationExpireAt,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,

        List<UserAuthSystemRoleSaveDto> userAuthSystemRoles,
        List<UUID> deletedUserAuthSystemRoleIds,
        List<UserAuthSystemRoleAuthorityExtendSaveDto> userAuthSystemRoleAuthorityExtends,
        List<UUID> deletedUserAuthSystemRoleExtendIds,

        List<UserAuthMobileRoleSaveDto> userAuthMobileRoles,
        List<UUID> deletedUserAuthMobileRoleIds,
        List<UserAuthMobileRoleAuthorityExtendSaveDto> userAuthMobileRoleAuthorityExtends,
        List<UUID> deletedUserAuthMobileRoleExtendIds
) { }
