package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.model.CompanyMobileRole;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model.CompanyMobileRoleAuthority;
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
@Table(name = "company_mobile_role_section")
public class CompanyMobileRoleSection {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID companyMobileRoleSectionId;
    private String companyMobileRoleSectionCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_mobile_role_id")
    private CompanyMobileRole companyMobileRole;

    private String sectionTitle;
    private Integer sectionOrder;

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
    private String groupReferenceNumber;
    @CreationTimestamp
    private LocalDateTime rowCreatedAt;

    @OneToMany(mappedBy = "companyMobileRoleSection")
    List<CompanyMobileRoleAuthority> companyMobileRoleAuthorities;

    @Transient
    List<UUID> deletedCompanyMobileRoleAuthorityIds;
}