package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemRoleAuthority.model;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.model.CompanyCustomerSystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemRole.model.CompanyCustomerSystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model.CompanySystemRole;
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
@Table(name = "company_customer_system_role_authority")
public class CompanyCustomerSystemRoleAuthority {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID companyCustomerSystemRoleAuthorityId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_customer_system_role_id")
    private CompanyCustomerSystemRole companyCustomerSystemRole;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_customer_system_authority_id")
    private CompanyCustomerSystemAuthority companyCustomerSystemAuthority;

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
    private LocalDateTime createdAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private UserAuth updatedBy;
    private LocalDateTime updatedAt;
    private UUID groupReferenceNumber;
    @CreationTimestamp
    private LocalDateTime rowCreatedAt;

}