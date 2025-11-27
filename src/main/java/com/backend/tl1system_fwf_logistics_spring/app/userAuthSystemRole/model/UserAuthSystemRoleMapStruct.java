package com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserAuthSystemRoleMapStruct {

    @Mapping(target = "companySystemRole.companySystemRoleId", source = "companySystemRoleId")
    UserAuthSystemRole userAuthSystemRoleSaveDtoToUserAuthSystemRole(UserAuthSystemRoleSaveDto userAuthSystemRoleSaveDto);

}
