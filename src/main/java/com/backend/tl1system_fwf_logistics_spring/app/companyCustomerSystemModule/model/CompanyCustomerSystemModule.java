package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemModule.model;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.model.CompanyCustomerSystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.*;
import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "company_customer_system_module")
public class CompanyCustomerSystemModule {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID companyCustomerSystemModuleId;

    private String companyCustomerSystemModuleCode;

    @OneToMany(mappedBy = "companyCustomerSystemModule")
    private List<CompanyCustomerSystemAuthority> companyCustomerSystemAuthorities;

    private String moduleTitle;

    private LocalDateTime activeAt;
    private LocalDateTime expireAt;
    private Integer operationStatus;
    private Integer visibleStatus;
    private Integer enableStatus;
    private Integer deletedStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private UserAuth createdBy;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private UserAuth updatedBy;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
    @CreationTimestamp
    private LocalDateTime rowCreatedAt;

}