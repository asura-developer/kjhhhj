package com.backend.tl1system_fwf_logistics_spring.app.customer.model;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.Branch;
import com.backend.tl1system_fwf_logistics_spring.app.commune.model.Commune;
import com.backend.tl1system_fwf_logistics_spring.app.company.model.Company;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerPlatform.model.CompanyCustomerPlatform;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerType.model.CompanyCustomerType;
import com.backend.tl1system_fwf_logistics_spring.app.country.model.Country;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.model.CustomerApproachStatus;
import com.backend.tl1system_fwf_logistics_spring.app.customerCategory.model.CustomerCategory;
import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model.CustomerFileManager;
import com.backend.tl1system_fwf_logistics_spring.app.customerSector.model.CustomerSector;
import com.backend.tl1system_fwf_logistics_spring.app.customerSystemRole.model.CustomerSystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.district.model.District;
import com.backend.tl1system_fwf_logistics_spring.app.province.model.Province;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompany;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.village.model.Village;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.*;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "customer")
public class Customer {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID customerId;
    private String customerCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    @NotNull
    private Company company;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_company_id")
    private SubCompany subCompany;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operation_branch_id")
    private Branch operationBranch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_customer_id")
    private Customer parentCustomer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_customer_platform_id")
    private CompanyCustomerPlatform companyCustomerPlatform;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_category_id")
    private CustomerCategory customerCategory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_customer_type_id")
    private CompanyCustomerType companyCustomerType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_sector_id")
    private CustomerSector customerSector;

    private Integer customerStatus; // 1=Approach, 2=Awarded
    private Integer createdApproachStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_approach_status_id")
    private CustomerApproachStatus customerApproachStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "salesman_team_id")
    private SalesmanTeam salesmanTeam;

    private String accountNumber;
    private String customerName;
    private String username;
    private String password;
    private String secretPassword;
    private Integer forceChangePassword;
    private Integer allowChangePassword;
    private Integer passwordExpireInSecond;
    private LocalDateTime passwordExpireAt;
    private LocalDateTime lastChangePasswordAt;
    private LocalDateTime lastLoginAt;
    private LocalDateTime activatedLoginAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_password_by")
    private UserAuth updatedPasswordBy;
    private LocalDateTime updatedPasswordAt;

    private String verifyEmail;
    private LocalDateTime verifyEmailAt;
    private String verifyPhoneNumber;
    private LocalDateTime verifyPhoneNumberAt;

    private String firstName;
    private String lastName;
    private String fullName;
    private String gender;
    private String phoneNumber;
    private String email;
    private String faxNumber;
    private String address;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_id")
    private Country country;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "province_id")
    private Province province;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id")
    private District district;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commune_id")
    private Commune commune;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "village_id")
    private Village village;

    private Double mapLatitude;
    private Double mapLongitude;
    private String postalCode;
    private Integer podAtBranchStatus;

    private String invoicingVatTin;
    private String invoicingCustomerNameNative;
    private String invoicingCustomerNameEn;
    private String invoicingTelephone;
    private String invoicingPhoneNumber;
    private String invoicingEmail;
    private String invoicingAddressNative;
    private String invoicingAddressEn;

    private String remarkDescription;

    private LocalDateTime activeAt;
    private LocalDateTime expireAt;
    private Integer operationStatus;
    private Integer visibleStatus;
    private Integer enableStatus;
    private Integer deletedStatus;
    private String deletedRemark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deleted_by")
    private UserAuth deletedBy;

    private LocalDateTime deletedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private UserAuth createdBy;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private UserAuth updatedBy;

    private LocalDateTime updatedAt;
    private String groupReferenceNumber;
    @CreationTimestamp
    private LocalDateTime rowCreatedAt;

    @OneToMany(mappedBy = "customer")
    private List<CustomerFileManager> customerFileManagers;

    @Transient
    private String authPassword;

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<CustomerSystemRole> customerSystemRoles;

    @Transient
    private List<UUID> deletedCustomerSystemRoleIds;


}