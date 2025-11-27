package com.backend.tl1system_fwf_logistics_spring.app.userAuth.model;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.model.UserAuthMobileAuthorityFavoriteMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.model.UserAuthMobileRoleMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.model.UserAuthMobileRoleAuthorityExtendMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRoleMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.model.UserAuthSystemRoleAuthorityExtendMapStruct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {
        UserAuthSystemRoleMapStruct.class,
        UserAuthSystemRoleAuthorityExtendMapStruct.class,
        UserAuthMobileRoleMapStruct.class,
        UserAuthMobileRoleAuthorityExtendMapStruct.class,
        UserAuthMobileAuthorityFavoriteMapStruct.class
    }
)
public interface UserAuthMapStruct {

    @Mapping(target = "branch.branchId", source = "branchId")
    @Mapping(target = "operationBranch.branchId", source = "operationBranchId")
    @Mapping(target = "companyUserPosition.companyUserPositionId", source = "companyUserPositionId")
    @Mapping(target = "companyUserDepartment.companyUserDepartmentId", source = "companyUserDepartmentId")
    @Mapping(target = "profileImage.fileManagerId", source = "profileImageId")
    UserAuth userAuthCreateDtoToUserAuth(UserAuthCreateDto userAuthCreateDto);

    @Mapping(target = "branch.branchId", source = "branchId")
    @Mapping(target = "operationBranch.branchId", source = "operationBranchId")
    @Mapping(target = "companyUserPosition.companyUserPositionId", source = "companyUserPositionId")
    @Mapping(target = "companyUserDepartment.companyUserDepartmentId", source = "companyUserDepartmentId")
    @Mapping(target = "profileImage.fileManagerId", source = "profileImageId")
    UserAuth userAuthUpdateDtoToUserAuth(UserAuthUpdateDto userAuthUpdateDto);

    UserAuth userAuthSaveMobileAuthorityFavoriteDtoToUserAuth(UserAuthSaveMobileAuthorityFavoriteDto userAuthSaveMobileAuthorityFavoriteDto);
}
