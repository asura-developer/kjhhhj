package com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.model;

import com.backend.tl1system_fwf_logistics_spring.app.shippingTerm.model.ShippingTerm;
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
@Table(name = "shipping_term_status")
public class ShippingTermStatus {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID shippingTermStatusId;

    private String shippingTermStatusCode;
    private String shippingTermStatusTitle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_term_id")
    private ShippingTerm shippingTerm;

    private String description;
    private Integer orderLevel;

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