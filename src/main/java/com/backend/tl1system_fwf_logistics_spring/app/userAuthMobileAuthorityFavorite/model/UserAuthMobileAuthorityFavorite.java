package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.model;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model.CompanyMobileRoleAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model.CompanyMobileRoleSection;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthority;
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
@Table(name = "user_auth_mobile_authority_favorite")
public class UserAuthMobileAuthorityFavorite {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID userAuthMobileAuthorityFavoriteId;

    private String userAuthMobileAuthorityFavoriteCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_auth_id")
    private UserAuth userAuth;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_system_authority_id")
    private CompanySystemAuthority companySystemAuthority;

    private Integer favoriteOrder;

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