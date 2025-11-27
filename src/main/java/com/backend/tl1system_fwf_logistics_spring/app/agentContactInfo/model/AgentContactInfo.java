package com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model;

import com.backend.tl1system_fwf_logistics_spring.app.agent.model.Agent;
import com.backend.tl1system_fwf_logistics_spring.app.shippingService.model.ShippingService;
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
@Table(name = "agent_contact_info")
public class AgentContactInfo {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID agentContactInfoId;
    private String agentContactInfoCode;

    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private String contactFaxNumber;
    private String contactFmcNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_service_id")
    private ShippingService shippingService;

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