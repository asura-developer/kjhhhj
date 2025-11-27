package com.backend.tl1system_fwf_logistics_spring.app.userAuthLoginHistory.model;

import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.model.UserAuthDevice;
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
@Table(name = "user_auth_login_history")
public class UserAuthLoginHistory {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID userAuthLoginHistoryId;

    private String userAuthLoginHistoryCode;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_auth_id")
    private UserAuth userAuth;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_auth_device_id")
    private UserAuthDevice userAuthDevice;
    private String authTokenType;
    private String authToken;
    private LocalDateTime authActiveAt;
    private LocalDateTime logInAt;
    private LocalDateTime logOutAt;
    private String ipAddress;
    private Double latitude;
    private Double longitude;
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
    @CreationTimestamp
    private LocalDateTime createdAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private UserAuth updatedBy;
    private LocalDateTime updatedAt;
    private String groupReferenceNumber;
    @CreationTimestamp
    private LocalDateTime rowCreatedAt;

}