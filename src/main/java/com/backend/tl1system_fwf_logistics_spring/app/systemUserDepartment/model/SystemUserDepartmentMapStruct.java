package com.backend.tl1system_fwf_logistics_spring.app.systemUserDepartment.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SystemUserDepartmentMapStruct {

     SystemUserDepartment systemUserDepartmentCreateDtoToSystemUserDepartment(SystemUserDepartmentCreateDto systemUserDepartmentCreateDto);

     SystemUserDepartment systemUserDepartmentUpdateDtoToSystemUserDepartment(SystemUserDepartmentUpdateDto systemUserDepartmentUpdateDto);

}
