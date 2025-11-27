package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerApproachStatusFileManagerMapStruct {

     CustomerApproachStatusFileManager customerApproachStatusFileManagerCreateDtoToCustomerApproachStatusFileManager(CustomerApproachStatusFileManagerCreateDto createDto);

     CustomerApproachStatusFileManager customerApproachStatusFileManagerUpdateDtoToCustomerApproachStatusFileManager(CustomerApproachStatusFileManagerUpdateDto updateDto);

     @Mapping(target = "fileManager.fileManagerId", source = "fileManagerId")
     CustomerApproachStatusFileManager customerApproachStatusFileManagerSaveDtoToCustomerApproachStatusFileManager(CustomerApproachStatusFileManagerSaveDto saveDto);


}
