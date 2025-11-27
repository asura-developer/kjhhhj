package com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.model;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model.ShipmentContainer;
import com.backend.tl1system_fwf_logistics_spring.app.commodity.model.Commodity;
import com.backend.tl1system_fwf_logistics_spring.app.uom.model.Uom;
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
@Table(name = "shipment_container_detail")
public class ShipmentContainerDetail {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID shipmentContainerDetailId;

    private String shipmentContainerDetailCode;
    private String shipmentContainerDetailTrackingNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_container_id")
    private ShipmentContainer shipmentContainer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commodity_id")
    private Commodity commodity;

    private String commodityRemark;
    private String hsCode;
    private Integer packageAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uom_id")
    private Uom uom;

    private Integer pieceAmount;

    private Double dimensionLength;
    private Double dimensionWidth;
    private Double dimensionHeight;
    private Double dimensionVolume;
    private Double volumeCbm;
    private Double volumeWeight;
    private Double weightValue;
    private Double cbmValue;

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