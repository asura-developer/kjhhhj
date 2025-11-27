package com.backend.tl1system_fwf_logistics_spring.app.site.model;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.Branch;
import com.backend.tl1system_fwf_logistics_spring.app.commune.model.Commune;
import com.backend.tl1system_fwf_logistics_spring.app.company.model.Company;
import com.backend.tl1system_fwf_logistics_spring.app.companySiteType.model.CompanySiteType;
import com.backend.tl1system_fwf_logistics_spring.app.country.model.Country;
import com.backend.tl1system_fwf_logistics_spring.app.district.model.District;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.model.FileManager;
import com.backend.tl1system_fwf_logistics_spring.app.province.model.Province;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompany;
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
@Table(name = "site")
public class Site {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID siteId;

    private String siteCode;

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
    @JoinColumn(name = "company_site_type_id")
    private CompanySiteType companySiteType;

    private String siteTitle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_id")
    private Country country;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "province_id")
    private Province province;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id")
    private District district;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commune_id")
    private Commune commune;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "village_id")
    private Village village;

    private String siteAddress;
    private String postalCode;
    private String contactPerson;
    private String contactPhone;
    private Double latitude;
    private Double longitude;
    private String timezone;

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