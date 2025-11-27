package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserAuthMobileRoleMapStruct {

     UserAuthMobileRole userAuthMobileRoleCreateDtoToUserAuthMobileRole(UserAuthMobileRoleCreateDto userAuthMobileRoleCreateDto);

     UserAuthMobileRole userAuthMobileRoleUpdateDtoToUserAuthMobileRole(UserAuthMobileRoleUpdateDto userAuthMobileRoleUpdateDto);

     @Mapping(target = "companyMobileRole.companyMobileRoleId", source = "companyMobileRoleId")
     UserAuthMobileRole userAuthMobileRoleSaveDtoToUserAuthMobileRole(UserAuthMobileRoleSaveDto userAuthMobileRoleSaveDto);

}
