package com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model;

import com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.model.ChargeableOption;
import com.backend.tl1system_fwf_logistics_spring.app.currency.model.Currency;
import com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.model.ItemChargeType;
import com.backend.tl1system_fwf_logistics_spring.app.quote.model.Quote;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model.QuoteSection;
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
@Table(name = "quote_item_charge")
public class QuoteItemCharge {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID quoteItemChargeId;
    private String quoteItemChargeCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quote_section_id")
    private QuoteSection quoteSection;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quote_id")
    private Quote quote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_charge_type_id")
    private ItemChargeType itemChargeType;
    private String itemChargeTitle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chargeable_option_id")
    private ChargeableOption chargeableOption;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id")
    private Currency currency;

    private Double amount;
    private Double amountUsd;
    private Double quantity;
    private Double totalAmount;
    private Double totalAmountUsd;
    private Double vatRate;
    private Double vatAmount;
    private Double vatAmountUsd;
    private Double grandTotalAmount;
    private Double grandTotalAmountUsd;
    private Double exchangeRate;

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
