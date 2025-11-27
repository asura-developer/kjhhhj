package com.backend.tl1system_fwf_logistics_spring.app.company.model;

import com.backend.tl1system_fwf_logistics_spring.app.companyType.model.CompanyType;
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
@Table(name = "company")
public class Company {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID companyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "system_company_type_id")
    private CompanyType SystemCompanyType;
    private String companyCode;

    private String companyDomainName;
    private String secureCode;

    private String companyTitle;
    private Integer operationStatus;
    private LocalDateTime activeAt;
    private LocalDateTime expireAt;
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
}
