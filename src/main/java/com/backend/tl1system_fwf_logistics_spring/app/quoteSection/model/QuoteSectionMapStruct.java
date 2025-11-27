package com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model;

import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model.QuoteItemChargeMapStruct;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {
        QuoteItemChargeMapStruct.class
})
public interface QuoteSectionMapStruct {

     QuoteSection quoteSectionCreateDtoToQuoteSection(QuoteSectionCreateDto createDto);

     QuoteSection quoteSectionUpdateDtoToQuoteSection(QuoteSectionUpdateDto updateDto);

     QuoteSection quoteSectionSaveDtoToQuoteSection(QuoteSectionSaveDto updateDto);

}
