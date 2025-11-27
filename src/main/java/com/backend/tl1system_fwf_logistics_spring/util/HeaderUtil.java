package com.backend.tl1system_fwf_logistics_spring.util;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.Branch;
import com.backend.tl1system_fwf_logistics_spring.app.branch.repository.BranchRepository;
import com.backend.tl1system_fwf_logistics_spring.app.company.model.Company;
import com.backend.tl1system_fwf_logistics_spring.app.company.repository.CompanyRepository;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompany;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.repository.SubCompanyRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.configuration.LanguageConfig;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class HeaderUtil {

    private AuthUtil authUtil;
    private AppUtil appUtil;
    private BranchRepository branchRepository;
    private CompanyRepository companyRepository;
    private SubCompanyRepository subCompanyRepository;


    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    @Autowired
    public void setAuthUtil(AuthUtil authUtil) {
        this.authUtil = authUtil;
    }

    @Autowired
    public void setBranchRepository(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    @Autowired
    public void setCompanyRepository(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }
    @Autowired
    public void setSubCompanyRepository(SubCompanyRepository subCompanyRepository) {
        this.subCompanyRepository = subCompanyRepository;
    }
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
    public Headers initHeader(HttpServletRequest request){

        String accessToken = null;
        String language = "";
        String timezone = "UTC";
        UUID currentBranchId = null;
        String deviceToken = null;
        String notificationPlatform = null;
        String devicePlatform = null;
        String deviceName = null;
        String deviceOS = null;
        String deviceVersion = null;
        String appVersion = null;
        Long buildNumber = null;
        Long requestTime = null;
        String clientIp = null;

        if(request != null){
            String bearerToken = Strings.isNotBlank(request.getHeader("Authorization")) ? request.getHeader("Authorization") : "";
            accessToken = bearerToken.replace("Bearer ", "").trim();

            if (Strings.isNotBlank(request.getHeader("Accept-Language"))){
                language = request.getHeader("Accept-Language");
                language = language.toLowerCase();

                if (language.equals("km")){
                    language = "kh";
                }
                else if (language.equals("zh")){
                    language = "cn";
                }

                Locale locale = Locale.forLanguageTag(language);
                if (!LanguageConfig.locales.contains(locale)){
                    language = "en";
                }
            }

            timezone = Strings.isNotBlank(request.getHeader("Timezone")) ? request.getHeader("Timezone") : "UTC";
            currentBranchId = Strings.isNotBlank(request.getHeader("Current-Branch-Id")) ? UUID.fromString(request.getHeader("Current-Branch-Id")) : null;
            deviceToken = Strings.isNotBlank(request.getHeader("Device-Token")) ? request.getHeader("Device-Token") : null;
            notificationPlatform = Strings.isNotBlank(request.getHeader("Notification-Platform")) ? request.getHeader("Notification-Platform") : null;
            devicePlatform = Strings.isNotBlank(request.getHeader("Device-Platform")) ? request.getHeader("Device-Platform") : null;
            deviceName = Strings.isNotBlank(request.getHeader("Device-Name")) ? request.getHeader("Device-Name") : null;
            deviceOS = Strings.isNotBlank(request.getHeader("Device-OS")) ? request.getHeader("Device-OS") : null;
            deviceVersion = Strings.isNotBlank(request.getHeader("Device-Version")) ? request.getHeader("Device-Version") : null;
            appVersion = Strings.isNotBlank(request.getHeader("App-Version")) ? request.getHeader("App-Version") : null;
            buildNumber = Strings.isNotBlank(request.getHeader("Build-Number")) && appUtil.isNumber(request.getHeader("Build-Number")) ? Long.valueOf(request.getHeader("Build-Number")) : null;
            requestTime = request.getHeader("Request-Time") != null && appUtil.isNumber(request.getHeader("Request-Time")) ? Long.valueOf(request.getHeader("Request-Time")) : null;
            clientIp = getClientIp(request);

        }

        Headers headers = new Headers();
        headers.setRequest(request);
        headers.setAccessToken(accessToken);
        headers.setLanguage(language);
        headers.setTimezone(timezone);
        headers.setCurrentBranchId(currentBranchId);
        headers.setDeviceToken(deviceToken);
        headers.setNotificationPlatform(notificationPlatform);
        headers.setDevicePlatform(devicePlatform);
        headers.setDeviceName(deviceName);
        headers.setDeviceOS(deviceOS);
        headers.setDeviceVersion(deviceVersion);
        headers.setAppVersion(appVersion);
        headers.setBuildNumber(buildNumber);
        headers.setRequestTime(requestTime);
        headers.setClientIp(clientIp);

        if (!SecurityContextHolder.getContext().getAuthentication().getName().equals("anonymousUser")){

            UserAuth auth = authUtil.getInfo(headers);

            Branch currentBranch = branchRepository.findByBranchIdActive(headers.getCurrentBranchId() != null ? headers.getCurrentBranchId() : null);
            Branch authOperationBranch = branchRepository.findByBranchIdActive(auth.getOperationBranch() != null && auth.getOperationBranch().getBranchId() != null ? auth.getOperationBranch().getBranchId() : null);

            SubCompany subCompany = subCompanyRepository.findSubCompanyBySubCompanyId(authOperationBranch.getSubCompany() != null && authOperationBranch.getSubCompany().getSubCompanyId() != null ? authOperationBranch.getSubCompany().getSubCompanyId() : null);
            Company company = companyRepository.findCompanyByCompanyId(subCompany.getCompany() != null && subCompany.getCompany().getCompanyId() != null ? subCompany.getCompany().getCompanyId() : null);

            headers.setCompany(company);
            headers.setSubCompany(subCompany);

            headers.setCurrentBranch(currentBranch);

            headers.setOperatedBranch(authOperationBranch);
            headers.setOperatedBy(auth);
        }

        headers.setOperatedAt(LocalDateTime.now());

        return headers;
    }
}
