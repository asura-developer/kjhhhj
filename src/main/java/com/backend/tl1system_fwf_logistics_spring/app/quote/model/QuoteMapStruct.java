package com.backend.tl1system_fwf_logistics_spring.app.quote.model;

import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.model.QuoteCommodityMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model.QuoteSectionMapStruct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",
        uses = {
                QuoteCommodityMapStruct.class,
                QuoteSectionMapStruct.class
        })
public interface QuoteMapStruct {

     @Mapping(target = "masterQuote.masterQuoteId", source = "masterQuoteId")
     @Mapping(target = "masterQuote.masterQuoteNumber", source = "masterQuoteNumber")
     @Mapping(target = "masterQuote.customer.customerId", source = "customerId")
     @Mapping(target = "salesmanTeam.salesmanTeamId", source = "salesmanTeamId")
     @Mapping(target = "shippingService.shippingServiceId", source = "shippingServiceId")
     @Mapping(target = "originCountry.countryId", source = "originCountryId")
     @Mapping(target = "originProvince.provinceId", source = "originProvinceId")
     @Mapping(target = "originDistrict.districtId", source = "originDistrictId")
     @Mapping(target = "originCommune.communeId", source = "originCommuneId")
     @Mapping(target = "originVillage.villageId", source = "originVillageId")
     @Mapping(target = "destinationCountry.countryId", source = "destinationCountryId")
     @Mapping(target = "destinationProvince.provinceId", source = "destinationProvinceId")
     @Mapping(target = "destinationDistrict.districtId", source = "destinationDistrictId")
     @Mapping(target = "destinationCommune.communeId", source = "destinationCommuneId")
     @Mapping(target = "destinationVillage.villageId", source = "destinationVillageId")
     @Mapping(target = "currency.currencyId", source = "currencyId")
     Quote quoteCreateDtoToQuote(QuoteCreateDto createDto);

     @Mapping(target = "masterQuote.masterQuoteId", source = "masterQuoteId")
     @Mapping(target = "masterQuote.customer.customerId", source = "customerId")
     @Mapping(target = "salesmanTeam.salesmanTeamId", source = "salesmanTeamId")
     @Mapping(target = "shippingService.shippingServiceId", source = "shippingServiceId")
     @Mapping(target = "originCountry.countryId", source = "originCountryId")
     @Mapping(target = "originProvince.provinceId", source = "originProvinceId")
     @Mapping(target = "originDistrict.districtId", source = "originDistrictId")
     @Mapping(target = "originCommune.communeId", source = "originCommuneId")
     @Mapping(target = "originVillage.villageId", source = "originVillageId")
     @Mapping(target = "destinationCountry.countryId", source = "destinationCountryId")
     @Mapping(target = "destinationProvince.provinceId", source = "destinationProvinceId")
     @Mapping(target = "destinationDistrict.districtId", source = "destinationDistrictId")
     @Mapping(target = "destinationCommune.communeId", source = "destinationCommuneId")
     @Mapping(target = "destinationVillage.villageId", source = "destinationVillageId")
     @Mapping(target = "currency.currencyId", source = "currencyId")
     Quote quoteUpdateDtoToQuote(QuoteUpdateDto updateDto);


}
