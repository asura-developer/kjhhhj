package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.model;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.model.CompanyCustomerSystemAuthorityPlatform;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemModule.model.CompanyCustomerSystemModule;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.CompanySystemAuthorityPlatform;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.model.CompanySystemModule;
import com.backend.tl1system_fwf_logistics_spring.app.systemAuthority.model.SystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.util.*;
import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "company_customer_system_authority")
public class CompanyCustomerSystemAuthority {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID companyCustomerSystemAuthorityId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_customer_system_module_id")
    private CompanyCustomerSystemModule companyCustomerSystemModule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "system_authority_id")
    private SystemAuthority systemAuthority;

    private String authorityTitle;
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

    @OneToMany(mappedBy = "companyCustomerSystemAuthority")
    private List<CompanyCustomerSystemAuthorityPlatform> companyCustomerSystemAuthorityPlatforms;

    @Transient
    private List<UUID> deletedCompanyCustomerSystemAuthorityPlatformIds;

}