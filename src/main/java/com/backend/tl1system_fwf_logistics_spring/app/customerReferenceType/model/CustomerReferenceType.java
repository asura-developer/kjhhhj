package com.backend.tl1system_fwf_logistics_spring.app.customerReferenceType.model;

import com.backend.tl1system_fwf_logistics_spring.app.company.model.Company;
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
@Table(name = "customer_reference_type")
public class CustomerReferenceType {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID customerReferenceTypeId;
    private String referenceId;
    private String referenceCode;
    private String referenceValue;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;
    private String customerReferenceTypeTitle;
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
    private LocalDateTime updatedAt;
    @CreationTimestamp
    private LocalDateTime rowCreatedAt;
}
