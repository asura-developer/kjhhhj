package com.backend.tl1system_fwf_logistics_spring.app.customerSector.model;

import com.backend.tl1system_fwf_logistics_spring.app.commodityType.model.CommodityType;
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
@Table(name = "customer_sector")
public class CustomerSector {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID customerSectorId;

    private String customerSectorCode;

    private String customerSectorTitle;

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

}