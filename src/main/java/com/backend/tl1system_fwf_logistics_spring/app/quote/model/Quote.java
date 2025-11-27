package com.backend.tl1system_fwf_logistics_spring.app.quote.model;

import com.backend.tl1system_fwf_logistics_spring.app.commune.model.Commune;
import com.backend.tl1system_fwf_logistics_spring.app.country.model.Country;
import com.backend.tl1system_fwf_logistics_spring.app.currency.model.Currency;
import com.backend.tl1system_fwf_logistics_spring.app.customer.model.Customer;
import com.backend.tl1system_fwf_logistics_spring.app.district.model.District;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model.MasterQuote;
import com.backend.tl1system_fwf_logistics_spring.app.province.model.Province;
import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.model.QuoteCommodity;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model.QuoteSection;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.shippingService.model.ShippingService;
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
@Table(name = "quote")
public class Quote {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID quoteId;
    private String quoteCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "master_quote_id")
    private MasterQuote masterQuote;

    private String quoteNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_service_id")
    private ShippingService shippingService;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id")
    private Currency currency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "salesman_team_id")
    private SalesmanTeam salesmanTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    private String customerName;
    private String customerAddress;
    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private String customerPosition;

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

    private Long paymentTermSecond;

    private Double totalAmount;
    private Double totalAmountUsd;
    private Double vatRate;
    private Double vatAmount;
    private Double vatAmountUsd;
    private Double grandTotalAmount;
    private Double grandTotalAmountUsd;

    private String quoteRemark;

    private LocalDateTime issuedAt;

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

    @OneToMany(mappedBy = "quote")
    private List<QuoteCommodity> quoteCommodities;

    @OneToMany(mappedBy = "quote")
    private List<QuoteSection> quoteSections;

    @Transient
    private List<UUID> deletedQuoteCommodityIds;

    @Transient
    private List<UUID> deletedQuoteSectionIds;

    @Transient
    private Integer copyStatus; // NULL=Create New or Copy New, 1=Copy Replace
}