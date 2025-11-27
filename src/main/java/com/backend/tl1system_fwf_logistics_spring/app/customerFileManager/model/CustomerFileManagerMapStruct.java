package com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model;

import com.backend.tl1system_fwf_logistics_spring.app.customer.model.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {})
public interface CustomerFileManagerMapStruct {


     Customer customerFileManagerCreateDtoToCustomer(CustomerFileManagerCreateDto createDto);

     @Mapping(target = "customer.customerId", source = "customerId")
     @Mapping(target = "fileManager.fileManagerId", source = "fileManagerId")
     CustomerFileManager customerFileManagerUpdateDtoToCustomerFileManager(CustomerFileManagerUpdateDto updateDto);

     @Mapping(target = "fileManager.fileManagerId", source = "fileManagerId")
     CustomerFileManager customerFileManagerSaveDtoToCustomerFileManager(CustomerFileManagerSaveDto updateDto);

}
