package com.backend.tl1system_fwf_logistics_spring.base;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.Branch;
import com.backend.tl1system_fwf_logistics_spring.app.company.model.Company;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompany;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Headers {
    private HttpServletRequest request;
    private String accessToken;
    private String language;
    private String timezone;
    private Company company;
    private SubCompany subCompany;
    private UUID currentBranchId;
    private Branch currentBranch;
    private String deviceToken;
    private String notificationPlatform;
    private String devicePlatform;
    private String deviceName;
    private String deviceOS;
    private String deviceVersion;
    private String appVersion;
    private Long buildNumber;

    private Branch operatedBranch;
    private UserAuth operatedBy;
    private LocalDateTime operatedAt;

    private Long requestTime;
    private String clientIp;

    private List<String> requestFields;
}
