package com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MasterQuoteMapStruct {

     MasterQuote masterQuoteCreateDtoToMasterQuote(MasterQuoteCreateDto createDto);

     MasterQuote masterQuoteUpdateDtoToMasterQuote(MasterQuoteUpdateDto updateDto);

     @Mapping(target = "awardedReferenceFileManager.fileManagerId", source = "awardedReferenceFileManagerId")
     MasterQuote quoteUpdateAwardedDtoToMasterQuote(MasterQuoteUpdateAwardedDto updateDto);

     MasterQuote masterQuoteDeleteDtoToMasterQuote(MasterQuoteDeleteDto deleteDto);

}
