package com.backend.tl1system_fwf_logistics_spring.app.branch.model;

import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model.BranchCurrencySaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.model.BranchPaymentGatewaySaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.model.BranchPaymentMethodSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BranchUpdateDto(@NotNull UUID branchId,
                              @NotNull
                              UUID subCompanyId,
                              @NotNull
                              UUID companyBranchTypeId,
                              UUID branchImageId,
                              String branchCode,
                              @NotBlank
                              String branchTitle,
                              String postalCode,
                              String checkPointContactPerson,
                              String checkPointContactPhone,
                              String branchAddress,
                              @NotNull
                              UUID countryId,
                              @NotNull
                              UUID provinceId,
                              UUID districtId,
                              UUID communeId,
                              UUID villageId,
                              Double latitude,
                              Double longitude,
                              String timezone,
                              @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
                              LocalDateTime activeAt,
                              @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
                              LocalDateTime expireAt,
                              @NotNull
                              Integer enableStatus,
                              @NotNull
                              List<BranchCurrencySaveDto> branchCurrencies,
                              List<BranchPaymentMethodSaveDto> branchPaymentMethods,
                              List<BranchPaymentGatewaySaveDto> branchPaymentGateways,
                              List<UUID> deletedBranchCurrencyIds,
                              List<UUID> deletedBranchPaymentMethodIds,
                              List<UUID> deletedBranchPaymentGatewayIds
){
}
