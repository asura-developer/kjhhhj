package com.backend.tl1system_fwf_logistics_spring.app.shipment.model;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.Branch;
import com.backend.tl1system_fwf_logistics_spring.app.commune.model.Commune;
import com.backend.tl1system_fwf_logistics_spring.app.company.model.Company;
import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.model.CompanyPaymentMethod;
import com.backend.tl1system_fwf_logistics_spring.app.country.model.Country;
import com.backend.tl1system_fwf_logistics_spring.app.currency.model.Currency;
import com.backend.tl1system_fwf_logistics_spring.app.customer.model.Customer;
import com.backend.tl1system_fwf_logistics_spring.app.district.model.District;
import com.backend.tl1system_fwf_logistics_spring.app.incoterm.model.Incoterm;
import com.backend.tl1system_fwf_logistics_spring.app.logisticService.model.LogisticService;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model.MasterQuote;
import com.backend.tl1system_fwf_logistics_spring.app.province.model.Province;
import com.backend.tl1system_fwf_logistics_spring.app.quote.model.Quote;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.model.ShipmentCheckPoint;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model.ShipmentContainer;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.model.ShipmentItemCharge;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentReimbursementItemCharge.model.ShipmentReimbursementItemCharge;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.model.ShipmentRoute;
import com.backend.tl1system_fwf_logistics_spring.app.shippingService.model.ShippingService;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTerm.model.ShippingTerm;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.model.ShippingTermStatus;
import com.backend.tl1system_fwf_logistics_spring.app.site.model.Site;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompany;
import com.backend.tl1system_fwf_logistics_spring.app.uom.model.Uom;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.village.model.Village;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "shipment")
public class Shipment {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID shipmentId;

    private String shipmentCode;
    private String shipmentTrackingNumber;
    private String mblNumber;
    private String hblNumber;
    private String jobNumber;
    private String blCode;
    private String invoicePackingNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_company_id")
    private SubCompany subCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operation_branch_id")
    private Branch operationBranch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logistics_service_id")
    private LogisticService logisticService;

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "final_destination_agent_id")
//    private Agent finalDestinationAgent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_service_id")
    private ShippingService shippingService;

//    private Integer serviceStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_term_id")
    private ShippingTerm shippingTerm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_term_status_id")
    private ShippingTermStatus shippingTermStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incoterm_id")
    private Incoterm incoterm;

    private String shipper;
    private String shipperName;
    private String shipperPhoneNumber;
    private String shipperEmail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipper_country_id")
    private Country shipperCountry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipper_province_id")
    private Province shipperProvince;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipper_district_id")
    private District shipperDistrict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipper_commune_id")
    private Commune shipperCommune;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipper_village_id")
    private Village shipperVillage;

    private String shipperAddress;

    private String consignee;
    private String consigneeName;
    private String consigneePhoneNumber;
    private String consigneeEmail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_country_id")
    private Country consigneeCountry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_province_id")
    private Province consigneeProvince;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_district_id")
    private District consigneeDistrict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_commune_id")
    private Commune consigneeCommune;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_village_id")
    private Village consigneeVillage;

    private String consigneeAddress;

    private String notifyParty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_receipt_country_id")
    private Country placeOfReceiptCountry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_receipt_province_id")
    private Province placeOfReceiptProvince;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_receipt_district_id")
    private District placeOfReceiptDistrict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_receipt_commune_id")
    private Commune placeOfReceiptCommune;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_receipt_village_id")
    private Village placeOfReceiptVillage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loading_site_id")
    private Site loadingSite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discharge_site_id")
    private Site dischargeSite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_delivery_country_id")
    private Country placeOfDeliveryCountry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_delivery_province_id")
    private Province placeOfDeliveryProvince;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_delivery_district_id")
    private District placeOfDeliveryDistrict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_delivery_commune_id")
    private Commune placeOfDeliveryCommune;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_delivery_village_id")
    private Village placeOfDeliveryVillage;

    private String preCarriageBy;
//    private String finalDestinationCarrierName;
//    private String finalDestinationVoyageNumber;
    private Integer totalPackageAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uom_id")
    private Uom uom;

    private Integer totalPieceAmount;
    private Double totalWeight;
    private Double totalCbm;
    private LocalDateTime originEtdAt;
//    private LocalDateTime finalEtaDestinationAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "freight_currency_id")
    private Currency freightCurrency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_payment_method_id")
    private CompanyPaymentMethod companyPaymentMethod;

    private Integer issuedBillStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issued_bill_branch_id")
    private Branch issuedBillBranch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issued_bill_by")
    private UserAuth issuedBillBy;

    private LocalDateTime issuedBillAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "master_quote_id")
    private MasterQuote masterQuote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quote_id")
    private Quote quote;

    private String authorizationTo;
    private Integer authorizationStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "authorization_branch_id")
    private Branch authorizationBranch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "authorization_by")
    private UserAuth authorizationBy;

    private LocalDateTime authorizationAt;

    private Integer shipmentClosedStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_closed_by")
    private UserAuth shipmentClosedBy;

    private LocalDateTime shipmentClosedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_shipment_check_point_id")
    private ShipmentCheckPoint lastShipmentCheckPoint;

    private String shippingMark;
    private String shipmentRemark;
    private String description;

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

    @OneToMany(mappedBy = "shipment")
    private List<ShipmentContainer> shipmentContainers;

    @OneToMany(mappedBy = "shipment")
    private List<ShipmentRoute> shipmentRoutes;

    @OneToMany(mappedBy = "shipment")
    private List<ShipmentItemCharge> shipmentItemCharges;

    @OneToMany(mappedBy = "shipment")
    private List<ShipmentReimbursementItemCharge> shipmentReimbursementItemCharges;

    @Transient
    private List<UUID> deletedShipmentContainerIds;
    @Transient
    private List<UUID> deletedShipmentRouteIds;
}