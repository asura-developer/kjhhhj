package com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.model;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model.CompanySystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "company_system_role_authority")
public class CompanySystemRoleAuthority {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID companySystemRoleAuthorityId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_system_role_id")
    private CompanySystemRole companySystemRole;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_system_authority_id")
    private CompanySystemAuthority companySystemAuthority;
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
