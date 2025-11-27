package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.repository.CompanyCustomerSystemAuthorityRepository;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.model.CompanyCustomerSystemAuthorityPlatform;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.model.CompanyCustomerSystemAuthorityPlatformSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.repository.CompanyCustomerSystemAuthorityPlatformRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.CompanySystemAuthorityPlatform;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.CompanySystemAuthorityPlatformSaveDto;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.experimental.ExtensionMethod;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Component
@ExtensionMethod({Extension.class})
public class CompanyCustomerSystemAuthorityUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CompanyCustomerSystemAuthorityRepository companyCustomerSystemAuthorityRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CompanyCustomerSystemAuthorityMapStruct companyCustomerSystemAuthorityMapStruct;
    private CompanyCustomerSystemAuthorityPlatformRepository companyCustomerSystemAuthorityPlatformRepository;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Autowired
    public void setCompanyCustomerSystemAuthorityRepository(CompanyCustomerSystemAuthorityRepository companyCustomerSystemAuthorityRepository) {
        this.companyCustomerSystemAuthorityRepository = companyCustomerSystemAuthorityRepository;
    }

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setCompanyCustomerSystemAuthorityMapStruct(CompanyCustomerSystemAuthorityMapStruct companyCustomerSystemAuthorityMapStruct) {
        this.companyCustomerSystemAuthorityMapStruct = companyCustomerSystemAuthorityMapStruct;
    }

    @Autowired
    public void setCompanyCustomerSystemAuthorityPlatformRepository(CompanyCustomerSystemAuthorityPlatformRepository companyCustomerSystemAuthorityPlatformRepository) {
        this.companyCustomerSystemAuthorityPlatformRepository = companyCustomerSystemAuthorityPlatformRepository;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("ccsa.company_customer_system_authority_id");
        fields.add("sau.system_authority_code");
        fields.add("COALESCE(ccsat.authority_title, ccsa.authority_title) as authority_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    private List<String> validAuthorityPlatformCodes(){
        return Arrays.asList("WEB", "IOS", "ANDROID");
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanyCustomerSystemAuthorityFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        filter.put("excludeCompanyCustomerSystemAuthorityIds", filterDto != null && filterDto.excludeCompanyCustomerSystemAuthorityIds() != null ? filterDto.excludeCompanyCustomerSystemAuthorityIds() : new ArrayList<>());
        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("companyCustomerSystemModuleIds", filterDto != null && filterDto.companyCustomerSystemModuleIds() != null ? filterDto.companyCustomerSystemModuleIds() : new ArrayList<>());
        filter.put("systemAuthorityCodes", filterDto != null && filterDto.systemAuthorityCodes() != null ? filterDto.systemAuthorityCodes() : new ArrayList<>());
        filter.put("authorityTitle", filterDto != null && filterDto.authorityTitle() != null ? filterDto.authorityTitle() : null);

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 251) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    public List<String> generateListingFields(Headers headers, List<String> requestFields, List<Map<String, String>> sorting, Integer convertTimezoneStatus){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();
        List<String> fieldGenerated = new ArrayList<>();

        // Default Field
        fields = listingDefaultFields(headers);

        if(requestFields != null) {

            if (requestFields.size() == 1 && requestFields.get(0).equals("*")) {

                fields = listingAllFields(headers);

            } else {

                if(sorting != null) {

                    // Merge requestFields + sortingField
                    for (Map<String, String> stringStringMap : sorting) {

                        requestFields.add(stringStringMap.get("field"));
                    }
                }

                // Add required fields
                for (String requestField : requestFields) {

                    switch (requestField) {

                        case "company":
                        case "companyTitle":
                            fields.add("cpn.company_id");
                            break;

                        case "companyCustomerSystemModule":
                            fields.add("cpncsm.company_customer_system_module_id");
                            fields.add("COALESCE(cpncsmt.module_title, cpncsm.module_title) as module_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when ccsa.active_at <= now() and (ccsa.expire_at > now() or ccsa.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("ccsa.enable_status");
                            break;

                        case "activeAt":
                            fields.add("ccsa.active_at");
                            break;

                        case "expireAt":
                            fields.add("ccsa.expire_at");
                            break;

                        case "createdInfo":
                            fields.add("(ccsa.created_by) as ccsa_created_by");
                            fields.add("(ccsacrb.username) as ccsa_created_by_username");
                            fields.add("(ccsacrb.full_name) as ccsa_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ccsa.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ccsa_created_at");
                            }
                            else {
                                fields.add("(ccsa.created_at) as ccsa_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(ccsa.created_by) as ccsa_created_by");
                            fields.add("(csacrb.username) as ccsa_created_by_username");
                            fields.add("(ccsacrb.full_name) as ccsa_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ccsa.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ccsa_created_at");
                            }
                            else {
                                fields.add("(ccsa.created_at) as ccsa_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(ccsa.updated_by) as ccsa_updated_by");
                            fields.add("(ccsapb.username) as ccsa_updated_by_username");
                            fields.add("(ccsapb.full_name) as ccsa_updated_by_full_name");
                            fields.add("(ccsa.updated_at) as ccsa_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(ccsa.updated_by) as ccsa_updated_by");
                            fields.add("(ccsapb.username) as ccsa_updated_by_username");
                            fields.add("(ccsapb.full_name) as ccsa_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(ccsa.updated_at) as ccsa_updated_at");
                            break;

                        default:
                            break;
                    }
                }
            }
        }

        // Unique fields
        HashSet<String> tableFields = new HashSet<>(fields);
        fieldGenerated = new ArrayList<>(new HashSet<>(tableFields));

        return fieldGenerated;
    }


    public List<Map<String, String>> generateListingSorting(List<Map<String, String>> sorting){

        List<Map<String, String>> sortFields = new ArrayList<>();

        if(sorting != null) {

            for (Map<String, String> sort : sorting) {

                switch (sort.get("field")) {

                    case "companyCustomerSystemModule":
                        sort.put("field", "module_title_lang");
                        sortFields.add(sort);
                        break;

                    case "systemAuthorityCode":
                        sort.put("field", "sau.system_authority_code");
                        sortFields.add(sort);
                        break;

                    case "authorityTitle":
                        sort.put("field", "authority_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "ccsa.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "ccsa.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "ccsa.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "ccsa.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCompanyCustomerSystemAuthorityId(Headers headers, UUID companyCustomerSystemAuthorityId, Boolean isCheckedExist) {

        String language = appUtil.getLanguage(headers);

        SQL sql = new SQL();

        sql.FROM("");

        sql.WHERE("");

        sql.SELECT("");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();


            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ID_NOT_FOUND");
            }
        }

        return null;
    }

    public CompanyCustomerSystemAuthority companyCustomerSystemAuthorityCreateDtoToCompanyCustomerSystemAuthority(CompanyCustomerSystemAuthorityCreateDto createDto){

        return companyCustomerSystemAuthorityMapStruct.companyCustomerSystemAuthorityCreateDtoToCompanyCustomerSystemAuthority(createDto);
    }

    public CompanyCustomerSystemAuthority companyCustomerSystemAuthorityUpdateDtoToCompanyCustomerSystemAuthority(CompanyCustomerSystemAuthorityUpdateDto updateDto){

        CompanyCustomerSystemAuthority companyCustomerSystemAuthority = companyCustomerSystemAuthorityMapStruct.companyCustomerSystemAuthorityUpdateDtoToCompanyCustomerSystemAuthority(updateDto);
        companyCustomerSystemAuthority.setCompanyCustomerSystemAuthorityPlatforms(companyCustomerSystemAuthority.getCompanyCustomerSystemAuthorityPlatforms() != null ? companyCustomerSystemAuthority.getCompanyCustomerSystemAuthorityPlatforms() : new ArrayList<>());
        companyCustomerSystemAuthority.setDeletedCompanyCustomerSystemAuthorityPlatformIds(companyCustomerSystemAuthority.getDeletedCompanyCustomerSystemAuthorityPlatformIds() != null ? companyCustomerSystemAuthority.getDeletedCompanyCustomerSystemAuthorityPlatformIds() : new ArrayList<>());

        return companyCustomerSystemAuthority;
    }

    public void createValidation(Headers headers, CompanyCustomerSystemAuthorityCreateDto createDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanyCustomerSystemAuthorityUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        CompanyCustomerSystemAuthority companyCustomerSystemAuthority = companyCustomerSystemAuthorityRepository.findByCompanyCustomerSystemAuthorityId(updateDto.companyCustomerSystemAuthorityId());

        // CHECK COMPANY SYSTEM AUTHORITY PLATFORM ID EXIST OR NOT
        if(companyCustomerSystemAuthority == null) {

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_CUSTOMER_SYSTEM_AUTHORITY_ID_NOT_FOUND") + " :(" + updateDto.companyCustomerSystemAuthorityId() + ").";
        }

        // CHECK COMPANY SYSTEM AUTHORITY PLATFORM ID IS VALID
        if (updateDto.companyCustomerSystemAuthorityPlatforms() != null && !updateDto.companyCustomerSystemAuthorityPlatforms().isEmpty()) {

            List<String> authorityPlatformCodes = new ArrayList<>();

            for (CompanyCustomerSystemAuthorityPlatformSaveDto companyCustomerSystemAuthorityPlatformSaveDto : updateDto.companyCustomerSystemAuthorityPlatforms()) {

                if (!errStatus && companyCustomerSystemAuthorityPlatformSaveDto.companyCustomerSystemAuthorityPlatformId() != null) {

                    // CHECK COMPANY SYSTEM AUTHORITY PLATFORM ID EXIST OR NOT
                    CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatform = companyCustomerSystemAuthorityPlatformRepository.findByCompanyCustomerSystemAuthorityPlatformId(companyCustomerSystemAuthorityPlatformSaveDto.companyCustomerSystemAuthorityPlatformId());

                    if (companyCustomerSystemAuthorityPlatform == null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_CUSTOMER_SYSTEM_AUTHORITY_PLATFORM_ID_NOT_FOUND") + " :(" + companyCustomerSystemAuthorityPlatformSaveDto.companyCustomerSystemAuthorityPlatformId() + ").";
                    }
                }

                // REQUIRED AUTHORITY PLATFORM CODE REQUIRE
                if (!errStatus && companyCustomerSystemAuthorityPlatformSaveDto.authorityPlatformCode().isBlank()){

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "AUTHORITY_PLATFORM_CODE_REQUIRED");
                }

                // CHECK DUPLICATE AUTHORITY PLATFORM CODE
                if (!errStatus && authorityPlatformCodes.contains(companyCustomerSystemAuthorityPlatformSaveDto.authorityPlatformCode())){

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DUPLICATE_AUTHORITY_PLATFORM_CODE") + ":(" + companyCustomerSystemAuthorityPlatformSaveDto.authorityPlatformCode() + "). ";
                }
                authorityPlatformCodes.add(companyCustomerSystemAuthorityPlatformSaveDto.authorityPlatformCode());

                // CHECK AUTHORITY PLATFORM CODE VALID
                if (!errStatus && !validAuthorityPlatformCodes().contains(companyCustomerSystemAuthorityPlatformSaveDto.authorityPlatformCode())){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "INVALID_AUTHORITY_PLATFORM_CODE") + ":(" + companyCustomerSystemAuthorityPlatformSaveDto.authorityPlatformCode() + "). ";
                }
            }
        }

        if (errStatus){
            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public CompanyCustomerSystemAuthority data(Headers headers, CompanyCustomerSystemAuthority companyCustomerSystemAuthority, Integer updateStatus){

        CompanyCustomerSystemAuthority data = null;

        if (updateStatus == 1) {

            data = companyCustomerSystemAuthorityRepository.findByCompanyCustomerSystemAuthorityId(companyCustomerSystemAuthority.getCompanyCustomerSystemAuthorityId());

            data.setAuthorityTitle(companyCustomerSystemAuthority.getAuthorityTitle().strAccept(100));

            data.setActiveAt(companyCustomerSystemAuthority.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), companyCustomerSystemAuthority.getActiveAt()) : data.getActiveAt());
            data.setExpireAt(companyCustomerSystemAuthority.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), companyCustomerSystemAuthority.getExpireAt()) : null);

            data.setOperationStatus(1);
            data.setVisibleStatus(1);
            data.setEnableStatus(companyCustomerSystemAuthority.getEnableStatus() != null ? companyCustomerSystemAuthority.getEnableStatus() : 0);
            data.setDeletedStatus(0);

            // COMPANY SYSTEM AUTHORITY PLATFORM DATA
            List<UUID> deletedCompanyCustomerSystemAuthorityPlatformIds = companyCustomerSystemAuthority.getDeletedCompanyCustomerSystemAuthorityPlatformIds() != null ? appUtil.excludeUUIDBlank(companyCustomerSystemAuthority.getDeletedCompanyCustomerSystemAuthorityPlatformIds()) : new ArrayList<>();

            List<CompanyCustomerSystemAuthorityPlatform> companyCustomerSystemAuthorityPlatforms = companyCustomerSystemAuthority.getCompanyCustomerSystemAuthorityPlatforms() != null ? companyCustomerSystemAuthority.getCompanyCustomerSystemAuthorityPlatforms() : new ArrayList<>();

            for (CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatform : companyCustomerSystemAuthorityPlatforms){

                if (companyCustomerSystemAuthority.getCompanyCustomerSystemAuthorityId() != null) {

                    CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatformExist = companyCustomerSystemAuthorityPlatformRepository.findCompanyCustomerSystemAuthorityExist(companyCustomerSystemAuthority.getCompanyCustomerSystemAuthorityId(), companyCustomerSystemAuthorityPlatform.getAuthorityPlatformCode());

                    // REPLACE COMPANY SYSTEM AUTHORITY PLATFORM ID IF ALREADY EXIST
                    if (companyCustomerSystemAuthorityPlatformExist != null){
                        if (companyCustomerSystemAuthorityPlatform.getCompanyCustomerSystemAuthorityPlatformId() == null){
                            companyCustomerSystemAuthorityPlatform.setCompanyCustomerSystemAuthorityPlatformId(companyCustomerSystemAuthorityPlatformExist.getCompanyCustomerSystemAuthorityPlatformId());
                        }
                    }

                    // REMOVE DELETED COMPANY SYSTEM AUTHORITY PLATFORM ID IF EXIST IN COMPANY SYSTEM AUTHORITY PLATFORMS
                    boolean deleteExist = false;
                    for (UUID deletedCompanyCustomerSystemAuthorityPlatformId : deletedCompanyCustomerSystemAuthorityPlatformIds) {

                        if (deletedCompanyCustomerSystemAuthorityPlatformId.equals(companyCustomerSystemAuthorityPlatform.getCompanyCustomerSystemAuthorityPlatformId())) {

                            deleteExist = true;
                            break;

                        }
                    }

                    if (deleteExist) {

                        deletedCompanyCustomerSystemAuthorityPlatformIds = appUtil.removeArrayElement(deletedCompanyCustomerSystemAuthorityPlatformIds, companyCustomerSystemAuthorityPlatform.getCompanyCustomerSystemAuthorityPlatformId());
                    }
                }
                else {
                    companyCustomerSystemAuthorityPlatform.setCompanyCustomerSystemAuthorityPlatformId(null);
                }

                companyCustomerSystemAuthorityPlatform.setAuthorityPlatformCode(companyCustomerSystemAuthorityPlatform.getAuthorityPlatformCode().strAccept(36));
                companyCustomerSystemAuthorityPlatform.setIcon(companyCustomerSystemAuthorityPlatform.getIcon());
                companyCustomerSystemAuthorityPlatform.setIconUrl(companyCustomerSystemAuthorityPlatform.getIconUrl());
                companyCustomerSystemAuthorityPlatform.setImage(companyCustomerSystemAuthorityPlatform.getImage());
                companyCustomerSystemAuthorityPlatform.setImageUrl(companyCustomerSystemAuthorityPlatform.getImageUrl());
                companyCustomerSystemAuthorityPlatform.setTitle(companyCustomerSystemAuthorityPlatform.getTitle().strAccept(100));
                companyCustomerSystemAuthorityPlatform.setSubtitle(companyCustomerSystemAuthorityPlatform.getSubtitle().strAccept(100));
                companyCustomerSystemAuthorityPlatform.setFunctionCode(companyCustomerSystemAuthorityPlatform.getFunctionCode().strAccept(36));
                companyCustomerSystemAuthorityPlatform.setFunctionData(companyCustomerSystemAuthorityPlatform.getFunctionData());

                companyCustomerSystemAuthorityPlatform.setActiveAt(appUtil.localDateTimeToUTC(headers.getTimezone(), companyCustomerSystemAuthorityPlatform.getActiveAt()));
                companyCustomerSystemAuthorityPlatform.setExpireAt(companyCustomerSystemAuthorityPlatform.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), companyCustomerSystemAuthorityPlatform.getExpireAt()) : null);

            }

            data.setCompanyCustomerSystemAuthorityPlatforms(companyCustomerSystemAuthorityPlatforms);
            data.setDeletedCompanyCustomerSystemAuthorityPlatformIds(deletedCompanyCustomerSystemAuthorityPlatformIds);

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());

        }

        return data;
    }
}


