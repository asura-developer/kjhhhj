package com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.model;

import com.backend.tl1system_fwf_logistics_spring.app.agent.model.Agent;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import com.backend.tl1system_fwf_logistics_spring.app.commune.model.Commune;
import com.backend.tl1system_fwf_logistics_spring.app.country.model.Country;
import com.backend.tl1system_fwf_logistics_spring.app.district.model.District;
import com.backend.tl1system_fwf_logistics_spring.app.province.model.Province;
import com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.model.ShippingMethod;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.village.model.Village;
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
@Table(name = "shipment_route")
public class ShipmentRoute {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID shipmentRouteId;

    private String shipmentRouteCode;
    private String shipmentRouteTrackingNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id")
    private Shipment shipment;

    private String mblNumber;
    private String hblNumber;

    private String agentName;
    private String agentContactName;
    private String agentContactPhone;
    private String agentContactEmail;
    private String agentContactFaxNumber;
    private String agentContactFmcNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_country_id")
    private Country originCountry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_province_id")
    private Province originProvince;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_district_id")
    private District originDistrict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_commune_id")
    private Commune originCommune;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_village_id")
    private Village originVillage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_country_id")
    private Country destinationCountry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_province_id")
    private Province destinationProvince;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_district_id")
    private District destinationDistrict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_commune_id")
    private Commune destinationCommune;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_village_id")
    private Village destinationVillage;

    private String carrierName;
    private String vesselName;
    private String voyageNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_method_id")
    private ShippingMethod shippingMethod;

    private LocalDateTime etdAt;
    private LocalDateTime etaAt;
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

    @Override
    public String toString() {
        return "ShipmentRoute{" +
                "agent=" + agent +
                '}';
    }
}