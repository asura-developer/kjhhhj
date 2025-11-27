package com.backend.tl1system_fwf_logistics_spring.app.subCompany.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SubCompanyMapStruct {

     SubCompany subCompanyCreateDtoToSubCompany(SubCompanyCreateDto subCompanyCreateDto);

     SubCompany subCompanyUpdateDtoToSubCompany(SubCompanyUpdateDto subCompanyUpdateDto);

}
