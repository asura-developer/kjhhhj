package com.backend.tl1system_fwf_logistics_spring.app.userAuth.model;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.Branch;
import com.backend.tl1system_fwf_logistics_spring.app.company.model.Company;
import com.backend.tl1system_fwf_logistics_spring.app.companyUserDepartment.model.CompanyUserDepartment;
import com.backend.tl1system_fwf_logistics_spring.app.companyUserPosition.model.CompanyUserPosition;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.model.FileManager;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompany;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.model.UserAuthMobileAuthorityFavorite;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.model.UserAuthMobileRole;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.model.UserAuthMobileRoleAuthorityExtend;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.model.UserAuthSystemRoleAuthorityExtend;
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
@Table(name = "user_auth")
public class UserAuth {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID userAuthId;
    private String userAuthCode;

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
    @JoinColumn(name = "company_user_position_id")
    private CompanyUserPosition companyUserPosition;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_user_department_id")
    private CompanyUserDepartment companyUserDepartment;

    private String accountNumber;
    private String staffId;
    private String firstName;
    private String lastName;
    private String fullName;
    private String gender;
    private String contactPhone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_image_id")
    private FileManager profileImage;

    private String username;
    private String password;
    private String secretPassword;
    private Integer forceChangePassword;
    private Integer allowChangePassword;
    private Integer passwordExpireInSecond;
    private LocalDateTime passwordExpireAt;
    private LocalDateTime lastChangePasswordAt;
    private LocalDateTime lastLoginAt;
    private LocalDateTime activatedLoginAt;
    private LocalDateTime operationActiveAt;
    private LocalDateTime operationExpireAt;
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

    @OneToMany(mappedBy = "userAuth", fetch = FetchType.LAZY)
    private List<UserAuthSystemRole> userAuthSystemRoles;

    @OneToMany(mappedBy = "userAuth", fetch = FetchType.LAZY)
    private List<UserAuthSystemRoleAuthorityExtend> userAuthSystemRoleAuthorityExtends;

    @OneToMany(mappedBy = "userAuth", fetch = FetchType.LAZY)
    private List<UserAuthMobileRole> userAuthMobileRoles;

    @OneToMany(mappedBy = "userAuth", fetch = FetchType.LAZY)
    private List<UserAuthMobileRoleAuthorityExtend> userAuthMobileRoleAuthorityExtends;

    @OneToMany(mappedBy = "userAuth")
    List<UserAuthMobileAuthorityFavorite> userAuthMobileAuthorityFavorites;

    @Transient
    private List<UUID> deletedUserAuthSystemRoleIds;

    @Transient
    private List<UUID> deletedUserAuthSystemRoleExtendIds;

    @Transient
    private List<UUID> deletedUserAuthMobileRoleIds;

    @Transient
    private List<UUID> deletedUserAuthMobileRoleExtendIds;

    @Transient
    private List<UUID> deletedUserAuthMobileAuthorityFavoriteIds;

    @Transient
    private String authPassword;

}
