package com.backend.tl1system_fwf_logistics_spring.app.authDevice.model;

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
@Table(name = "auth_device")
public class AuthDevice {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID authDeviceId;
    private String deviceName;
    private String deviceOs;
    private String deviceOsVersion;
    private String deviceNotificationCode;
    private String deviceToken;
    @CreationTimestamp
    private LocalDateTime activatedAt;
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
