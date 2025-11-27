package com.backend.tl1system_fwf_logistics_spring.app.currency.model;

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
@Table(name = "currency")
public class Currency {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID currencyId;

    private String currencyCode;
    private String currencySymbol;
    private String currencyTitle;

    private LocalDateTime activeAt;
    private LocalDateTime expireAt;
    private Integer operationStatus;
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