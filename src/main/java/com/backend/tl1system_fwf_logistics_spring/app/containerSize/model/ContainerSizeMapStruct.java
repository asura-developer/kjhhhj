package com.backend.tl1system_fwf_logistics_spring.app.containerSize.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ContainerSizeMapStruct {

     ContainerSize containerSizeCreateDtoToContainerSize(ContainerSizeCreateDto createDto);

     ContainerSize containerSizeUpdateDtoToContainerSize(ContainerSizeUpdateDto updateDto);

}
