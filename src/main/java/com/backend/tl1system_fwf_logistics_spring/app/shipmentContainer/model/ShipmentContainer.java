package com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model;

import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import com.backend.tl1system_fwf_logistics_spring.app.containerSize.model.ContainerSize;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.model.ShipmentContainerDetail;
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
@Table(name = "")
public class ShipmentContainer {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID shipmentContainerId;

    private String shipmentContainerCode;
    private String shipmentContainerTrackingNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id")
    private Shipment shipment;

    private String containerNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "container_size_id")
    private ContainerSize containerSize;

    private String containerSealNumber;
    private Integer totalPackageAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uom_id")
    private Uom uom;

    private Integer totalPieceAmount;
    private Double totalWeight;
    private Double totalCbm;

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

    @OneToMany(mappedBy = "shipmentContainer")
    private List<ShipmentContainerDetail> shipmentItems;

    @Transient
    private List<UUID> deletedShipmentContainerDetailIds;

}