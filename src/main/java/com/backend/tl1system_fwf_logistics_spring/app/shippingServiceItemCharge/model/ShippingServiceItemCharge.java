package com.backend.tl1system_fwf_logistics_spring.app.shippingServiceItemCharge.model;

import com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.model.ChargeableOption;
import com.backend.tl1system_fwf_logistics_spring.app.currency.model.Currency;
import com.backend.tl1system_fwf_logistics_spring.app.itemCharge.model.ItemCharge;
import com.backend.tl1system_fwf_logistics_spring.app.shippingService.model.ShippingService;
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
@Table(name = "shipping_service_item_charge")
public class ShippingServiceItemCharge {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID shippingServiceItemChargeId;

    private String shippingServiceItemChargeCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_service_id")
    private ShippingService shippingService;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_charge_id")
    private ItemCharge itemCharge;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chargeable_option_id")
    private ChargeableOption chargeableOption;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id")
    private Currency currency;

    private Integer quantity;
    private Double costing;
    private Double efficiencyCost;
    private Double minSellingRate;
    private Double sellingRate;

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