package com.backend.tl1system_fwf_logistics_spring.app.customer.model;

import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model.CustomerFileManagerSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerCreateDto(

        // General Info
        String accountNumber,
        @NotBlank
        String customerName,
        @NotNull
        UUID branchId,
        UUID parentCustomerId,
        @NotNull
        UUID customerCategoryId,
        UUID companyCustomerTypeId,
        @NotNull
        UUID customerSectorId,
        @NotNull
        Integer customerStatus, // 1=Approach, 2=Awarded
        Integer awardedRequiredStatus,
        UUID companyCustomerPlatformId,
        UUID salesmanTeamId,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus,
        String remarkDescription,

        // Contact
        String firstName,
        String lastName,
        String fullName,
        @NotBlank
        String gender,
        @NotBlank
        String phoneNumber,
        String email,
        String faxNumber,
        String address,
        UUID countryId,
        UUID provinceId,
        UUID districtId,
        UUID communeId,
        UUID villageId,
        Double mapLatitude,
        Double mapLongitude,

        // Invoicing
        String invoicingVatTin,
        String invoicingCustomerNameNative,
        String invoicingCustomerNameEn,
        String invoicingTelephone,
        String invoicingPhoneNumber,
        String invoicingEmail,
        String invoicingAddressNative,
        String invoicingAddressEn,

        // Security
        String username,
        String password,
        Integer forceChangePassword,
        Integer allowChangePassword,
        Integer passwordNeverExpire,
        Integer passwordExpireInSecond,
        String verifyEmail,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime verifyEmailAt,
        String verifyPhoneNumber,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime verifyPhoneNumberAt,
        String postalCode,
        Integer podAtBranchStatus,
        UUID operationBranchId,
        List<CustomerFileManagerSaveDto> customerFileManagers,
        List<UUID> deletedCustomerFileManagerIds,

        // Payment & Finance
        String companyPaymentMethodId,
        String paymentMethodRemark,
        String codEndorsedAccountNumber,
        String codEndorsedAccountRef,
        String codEndorsedAccountRemark,
        Double codCollectedCommission

) { }
