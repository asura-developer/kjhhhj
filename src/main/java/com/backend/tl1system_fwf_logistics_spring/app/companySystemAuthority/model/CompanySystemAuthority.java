package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.CompanySystemAuthorityPlatform;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.model.CompanySystemModule;
import com.backend.tl1system_fwf_logistics_spring.app.systemAuthority.model.SystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "company_system_authority")
public class CompanySystemAuthority {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID companySystemAuthorityId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_system_module_id")
    private CompanySystemModule companySystemModule;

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

    @OneToMany(mappedBy = "companySystemAuthority")
    private List<CompanySystemAuthorityPlatform> companySystemAuthorityPlatforms;

    @Transient
    private List<UUID> deletedCompanySystemAuthorityPlatformIds;
}
