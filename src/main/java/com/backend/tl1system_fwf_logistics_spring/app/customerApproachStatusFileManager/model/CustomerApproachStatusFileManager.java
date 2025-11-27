package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model;

import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.model.CustomerApproachStatus;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.model.FileManager;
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
@Table(name = "customer_approach_status_file_manager")
public class CustomerApproachStatusFileManager {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID customerApproachStatusFileManagerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_approach_status_id")
    private CustomerApproachStatus customerApproachStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_manager_id")
    private FileManager fileManager;

    private String fileTitle;
    private String fileDescription;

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