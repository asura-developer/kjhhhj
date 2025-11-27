package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.util;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository.CompanySystemAuthorityRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.CompanySystemAuthorityPlatform;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.CompanySystemAuthorityPlatformSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.repository.CompanySystemAuthorityPlatformRepository;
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
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
@ExtensionMethod({Extension.class})
public class CompanySystemAuthorityUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CompanySystemAuthorityRepository companySystemAuthorityRepository;
    private CompanySystemAuthorityPlatformRepository companySystemAuthorityPlatformRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CompanySystemAuthorityMapStruct companySystemAuthorityMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Autowired
    public void setSqlUtil(SqlUtil sqlUtil) {
        this.sqlUtil = sqlUtil;
    }

    @Autowired
    public void setCompanySystemAuthorityRepository(CompanySystemAuthorityRepository companySystemAuthorityRepository) {
        this.companySystemAuthorityRepository = companySystemAuthorityRepository;
    }

    @Autowired
    public void setCompanySystemAuthorityPlatformRepository(CompanySystemAuthorityPlatformRepository companySystemAuthorityPlatformRepository) {
        this.companySystemAuthorityPlatformRepository = companySystemAuthorityPlatformRepository;
    }

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setCompanySystemAuthorityMapStruct(CompanySystemAuthorityMapStruct companySystemAuthorityMapStruct) {
        this.companySystemAuthorityMapStruct = companySystemAuthorityMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("csa.company_system_authority_id");
        fields.add("sau.system_authority_code");
        fields.add("COALESCE(csat.authority_title, csa.authority_title) as authority_title_lang");

        return fields;
    }

    private List<String> validAuthorityPlatformCodes(){
        return Arrays.asList("WEB", "IOS", "ANDROID");
    }

    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanySystemAuthorityFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("excludeCompanySystemAuthorityIds", filterDto != null && filterDto.excludeCompanySystemAuthorityIds() != null ? filterDto.excludeCompanySystemAuthorityIds() : new ArrayList<>());
        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("companySystemModuleIds", filterDto != null && filterDto.companySystemModuleIds() != null ? filterDto.companySystemModuleIds() : new ArrayList<>());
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

                        case "companySystemModule":
                            fields.add("cpnsm.company_system_module_id");
                            fields.add("COALESCE(cpnsmt.module_title, cpnsm.module_title) as module_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when csa.active_at <= now() and (csa.expire_at > now() or csa.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("csa.enable_status");
                            break;

                        case "activeAt":
                            fields.add("csa.active_at");
                            break;

                        case "expireAt":
                            fields.add("csa.expire_at");
                            break;

                        case "createdInfo":
                            fields.add("(csa.created_by) as csa_created_by");
                            fields.add("(csacrb.username) as csa_created_by_username");
                            fields.add("(csacrb.full_name) as csa_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((csa.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as csa_created_at");
                            }
                            else {
                                fields.add("(csa.created_at) as csa_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(csa.created_by) as csa_created_by");
                            fields.add("(csacrb.username) as csa_created_by_username");
                            fields.add("(csacrb.full_name) as csa_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((csa.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as csa_created_at");
                            }
                            else {
                                fields.add("(csa.created_at) as csa_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(csa.updated_by) as csa_updated_by");
                            fields.add("(csapb.username) as csa_updated_by_username");
                            fields.add("(csapb.full_name) as csa_updated_by_full_name");
                            fields.add("(csa.updated_at) as csa_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(csa.updated_by) as csa_updated_by");
                            fields.add("(csapb.username) as csa_updated_by_username");
                            fields.add("(csapb.full_name) as csa_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(csa.updated_at) as csa_updated_at");
                            break;

                        default:
                            break;
                    }
                }
            }
        }

        // Unique fields
        return new ArrayList<>(new HashSet<>(fields));
    }

    public List<Map<String, String>> generateListingSorting(List<Map<String, String>> sorting){

        List<Map<String, String>> sortFields = new ArrayList<>();

        if(sorting != null) {

            for (Map<String, String> sort : sorting) {

                switch (sort.get("field")) {

                    case "companySystemModule":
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
                        sort.put("field", "csa.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "csa.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "csa.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "csa.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }

    public CompanySystemAuthority companySystemAuthorityCreateDtoToCompanySystemAuthority(CompanySystemAuthorityCreateDto createDto){

        return companySystemAuthorityMapStruct.companySystemAuthorityCreateDtoToCompanySystemAuthority(createDto);
    }

    public CompanySystemAuthority companySystemAuthorityUpdateDtoToCompanySystemAuthority(CompanySystemAuthorityUpdateDto updateDto){

        CompanySystemAuthority companySystemAuthority = companySystemAuthorityMapStruct.companySystemAuthorityUpdateDtoToCompanySystemAuthority(updateDto);
        companySystemAuthority.setCompanySystemAuthorityPlatforms(companySystemAuthority.getCompanySystemAuthorityPlatforms() != null ? companySystemAuthority.getCompanySystemAuthorityPlatforms() : new ArrayList<>());
        companySystemAuthority.setDeletedCompanySystemAuthorityPlatformIds(companySystemAuthority.getDeletedCompanySystemAuthorityPlatformIds() != null ? companySystemAuthority.getDeletedCompanySystemAuthorityPlatformIds() : new ArrayList<>());
        return companySystemAuthority;
    }

    public SQL userAuthSystemRoleAuthoritySql(Headers headers){

        SQL authoritySql = new SQL();

        authoritySql.FROM("user_auth_system_role as uasr");

        authoritySql.JOIN("company_system_role_authority as csra on csra.company_system_role_id = uasr.company_system_role_id");

        authoritySql.WHERE("uasr.user_auth_id" + appUtil.uuidToStringWithQuote(headers.getOperatedBy().getUserAuthId()));

        authoritySql.AND();
        authoritySql.WHERE("uasr.enable_status = 1", "uasr.deleted_status = 0");

        authoritySql.AND();
        authoritySql.WHERE("(uasr.active_at <= now() and (uasr.expire_at > now() or uasr.expire_at is null))");

        authoritySql.AND();
        authoritySql.WHERE("csra.enable_status = 1", "csra.deleted_status = 0");

        authoritySql.AND();
        authoritySql.WHERE("(csra.active_at <= now() and (csra.expire_at > now() or csra.expire_at is null))");

        authoritySql.SELECT("csra.company_system_authority_id");



        SQL extendSql = new SQL();

        extendSql.FROM("user_auth_system_role_authority_extend as uasrae");

        extendSql.WHERE("uasrae.user_auth_id" + appUtil.uuidToStringWithQuote(headers.getOperatedBy().getUserAuthId()));

        extendSql.AND();
        extendSql.WHERE("uasrae.enable_status = 1", "uasrae.deleted_status = 0");

        extendSql.AND();
        extendSql.WHERE("(uasrae.active_at <= now() and (uasrae.expire_at > now() or uasrae.expire_at is null))");

        extendSql.SELECT("uasrae.company_system_authority_id");

        SQL sql = new SQL();

        sql.FROM("((" + authoritySql + ") UNION (" + extendSql + ")) as authority");

        sql.SELECT("authority.company_system_authority_id");

        sql.GROUP_BY("authority.company_system_authority_id");

        return sql;
    }

//    public void createValidation(Headers headers, CompanyMobileRoleCreateDto createDto){
//
//        boolean errStatus = false;
//        HttpStatusCode errCode = null;
//        String errMessage = "";
//
//        // CHECK COMPANY MOBILE ROLE CODE FORMAT
//
//        // CHECK COMPANY MOBILE ROLE CODE EXIST
//        CompanyMobileRole companyMobileRole = companyMobileRoleRepository.findByCompanyMobileRoleCode(createDto.companyMobileRoleCode().trim());
//
//        if(!errStatus && companyMobileRole != null){
//
//            errStatus = true;
//            errCode = HttpStatus.BAD_REQUEST;
//            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ROLE_CODE_ALREADY_EXIST") + " :(" + createDto.companyMobileRoleCode() + ").";
//        }
//
//        if (createDto.companyMobileRoleSections() != null && !createDto.companyMobileRoleSections().isEmpty()) {
//
//            List<String> companyMobileRoleCodes = new ArrayList<>();
//
//            for (CompanyMobileRoleSectionSaveDto companyMobileRoleSectionDto : createDto.companyMobileRoleSections()) {
//
//                // VERIFY COMPANY MOBILE ROLE SECTION CODE
//                if (companyMobileRoleSectionDto.companyMobileRoleSectionCode() != null) {
//
//                    CompanyMobileRoleSection companyMobileRoleSection = companyMobileRoleSectionRepository.findByCompanyMobileRoleSectionCode(companyMobileRoleSectionDto.companyMobileRoleSectionCode());
//
//                    if (!errStatus && companyMobileRoleSection != null) {
//
//                        errStatus = true;
//                        errCode = HttpStatus.BAD_REQUEST;
//                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_SECTION_CODE_ALREADY_EXIST") + " :(" + companyMobileRoleSectionDto.companyMobileRoleSectionCode() + ").";
//                    }
//                }
//                else {
//
//                    errStatus = true;
//                    errCode = HttpStatus.BAD_REQUEST;
//                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_SECTION_CODE_REQUIRED");
//                }
//
//                // CHECK COMPANY SYSTEM AUTHORITY EXIST OR NOT
//                if (!errStatus && companyMobileRoleSectionDto.companyMobileRoleAuthorities() != null) {
//
//                    for (CompanyMobileRoleAuthoritySaveDto authority : companyMobileRoleSectionDto.companyMobileRoleAuthorities()) {
//
//                        if (!errStatus && authority.companySystemAuthorityId() != null ) {
//
//                            CompanySystemAuthority companySystemAuthorityDB = companySystemAuthorityRepository.findByCompanySystemAuthorityId(authority.companySystemAuthorityId());
//
//                            if (!errStatus && companySystemAuthorityDB == null) {
//
//                                errStatus = true;
//                                errCode = HttpStatus.BAD_REQUEST;
//                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_AUTHORITY_ID_NOT_FOUND") + " :(" + authority.companySystemAuthorityId() + ").";
//                            }
//                        }
//                    }
//                }
//            }
//        }
//
//        if(errStatus){
//
//            throw new ResponseStatusException(errCode, errMessage);
//        }
//    }
//
    public void updateValidation(Headers headers, CompanySystemAuthorityUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        CompanySystemAuthority companySystemAuthority = companySystemAuthorityRepository.findByCompanySystemAuthorityId(updateDto.companySystemAuthorityId());

        // CHECK COMPANY SYSTEM AUTHORITY PLATFORM ID EXIST OR NOT
        if(!errStatus && companySystemAuthority == null) {

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_AUTHORITY_ID_NOT_FOUND") + " :(" + updateDto.companySystemAuthorityId() + ").";
        }

        // CHECK COMPANY SYSTEM AUTHORITY PLATFORM ID IS VALID
        if (updateDto.companySystemAuthorityPlatforms() != null && !updateDto.companySystemAuthorityPlatforms().isEmpty()) {

            List<String> authorityPlatformCodes = new ArrayList<>();

            for (CompanySystemAuthorityPlatformSaveDto companySystemAuthorityPlatformSaveDto : updateDto.companySystemAuthorityPlatforms()) {

                if (!errStatus && companySystemAuthorityPlatformSaveDto.companySystemAuthorityPlatformId() != null) {

                    // CHECK COMPANY SYSTEM AUTHORITY PLATFORM ID EXIST OR NOT
                    CompanySystemAuthorityPlatform companySystemAuthorityPlatform = companySystemAuthorityPlatformRepository.findByCompanySystemAuthorityPlatformId(companySystemAuthorityPlatformSaveDto.companySystemAuthorityPlatformId());

                    if (!errStatus && companySystemAuthorityPlatform == null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_AUTHORITY_PLATFORM_ID_NOT_FOUND") + " :(" + companySystemAuthorityPlatformSaveDto.companySystemAuthorityPlatformId() + ").";
                    }
                }

                // REQUIRED AUTHORITY PLATFORM CODE REQUIRE
                if (!errStatus && companySystemAuthorityPlatformSaveDto.authorityPlatformCode().isBlank()){

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "AUTHORITY_PLATFORM_CODE_REQUIRED");
                }

                // CHECK DUPLICATE AUTHORITY PLATFORM CODE
                if (!errStatus && authorityPlatformCodes.contains(companySystemAuthorityPlatformSaveDto.authorityPlatformCode())){

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DUPLICATE_AUTHORITY_PLATFORM_CODE") + ":(" + companySystemAuthorityPlatformSaveDto.authorityPlatformCode() + "). ";
                }
                authorityPlatformCodes.add(companySystemAuthorityPlatformSaveDto.authorityPlatformCode());

                // CHECK AUTHORITY PLATFORM CODE VALID
                if (!errStatus && !validAuthorityPlatformCodes().contains(companySystemAuthorityPlatformSaveDto.authorityPlatformCode())){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "INVALID_AUTHORITY_PLATFORM_CODE") + ":(" + companySystemAuthorityPlatformSaveDto.authorityPlatformCode() + "). ";
                }
            }
        }

        // VERIFY DELETED COMPANY SYSTEM AUTHORITY PLATFORM ID
        if (!errStatus && updateDto.deletedCompanySystemAuthorityPlatformIds() != null && !updateDto.deletedCompanySystemAuthorityPlatformIds().isEmpty()){

            for (UUID deletedCompanySystemAuthorityPlatformId : updateDto.deletedCompanySystemAuthorityPlatformIds()) {

                CompanySystemAuthorityPlatform companySystemAuthorityPlatform = companySystemAuthorityPlatformRepository.findByCompanySystemAuthorityPlatformId(deletedCompanySystemAuthorityPlatformId);

                if (companySystemAuthorityPlatform != null) {

                    if (!errStatus && companySystemAuthority.getCompanySystemAuthorityId() != companySystemAuthorityPlatform.getCompanySystemAuthority().getCompanySystemAuthorityId()) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DELETED_COMPANY_SYSTEM_AUTHORITY_PLATFORM_ID_IS_NOT_UNDER_THIS_COMPANY_SYSTEM_AUTHORITY") + " :(" + deletedCompanySystemAuthorityPlatformId + ").";
                    }
                }
            }
        }

        if (errStatus){
            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public CompanySystemAuthority data(Headers headers, CompanySystemAuthority companySystemAuthority, Integer updateStatus){

        CompanySystemAuthority data = null;

        if (updateStatus == 1) {

            data = companySystemAuthorityRepository.findByCompanySystemAuthorityId(companySystemAuthority.getCompanySystemAuthorityId());

            data.setAuthorityTitle(companySystemAuthority.getAuthorityTitle().strAccept(100));

            data.setActiveAt(companySystemAuthority.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), companySystemAuthority.getActiveAt()) : data.getActiveAt());
            data.setExpireAt(companySystemAuthority.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), companySystemAuthority.getExpireAt()) : null);

            data.setOperationStatus(1);
            data.setVisibleStatus(1);
            data.setEnableStatus(companySystemAuthority.getEnableStatus() != null ? companySystemAuthority.getEnableStatus() : 0);
            data.setDeletedStatus(0);

            // COMPANY SYSTEM AUTHORITY PLATFORM DATA
            List<UUID> deletedCompanySystemAuthorityPlatformIds = companySystemAuthority.getDeletedCompanySystemAuthorityPlatformIds() != null ? appUtil.excludeUUIDBlank(companySystemAuthority.getDeletedCompanySystemAuthorityPlatformIds()) : new ArrayList<>();

            List<CompanySystemAuthorityPlatform> companySystemAuthorityPlatforms = companySystemAuthority.getCompanySystemAuthorityPlatforms() != null ? companySystemAuthority.getCompanySystemAuthorityPlatforms() : new ArrayList<>();

            for (CompanySystemAuthorityPlatform companySystemAuthorityPlatform : companySystemAuthorityPlatforms){

                if (companySystemAuthority.getCompanySystemAuthorityId() != null) {

                    CompanySystemAuthorityPlatform companySystemAuthorityPlatformExist = companySystemAuthorityPlatformRepository.findCompanySystemAuthorityExist(companySystemAuthority.getCompanySystemAuthorityId(), companySystemAuthorityPlatform.getAuthorityPlatformCode());

                    // REPLACE COMPANY SYSTEM AUTHORITY PLATFORM ID IF ALREADY EXIST
                    if (companySystemAuthorityPlatformExist != null){
                        if (companySystemAuthorityPlatform.getCompanySystemAuthorityPlatformId() == null){
                            companySystemAuthorityPlatform.setCompanySystemAuthorityPlatformId(companySystemAuthorityPlatformExist.getCompanySystemAuthorityPlatformId());
                        }
                    }

                    // REMOVE DELETED COMPANY SYSTEM AUTHORITY PLATFORM ID IF EXIST IN COMPANY SYSTEM AUTHORITY PLATFORMS
                    boolean deleteExist = false;
                    for (UUID deletedCompanySystemAuthorityPlatformId : deletedCompanySystemAuthorityPlatformIds) {

                        if (deletedCompanySystemAuthorityPlatformId.equals(companySystemAuthorityPlatform.getCompanySystemAuthorityPlatformId())) {

                            deleteExist = true;
                            break;

                        }
                    }

                    if (deleteExist) {

                        deletedCompanySystemAuthorityPlatformIds = appUtil.removeArrayElement(deletedCompanySystemAuthorityPlatformIds, companySystemAuthorityPlatform.getCompanySystemAuthorityPlatformId());
                    }
                }
                else {
                    companySystemAuthorityPlatform.setCompanySystemAuthorityPlatformId(null);
                }

                companySystemAuthorityPlatform.setAuthorityPlatformCode(companySystemAuthorityPlatform.getAuthorityPlatformCode().strAccept(36));
                companySystemAuthorityPlatform.setIcon(companySystemAuthorityPlatform.getIcon());
                companySystemAuthorityPlatform.setIconUrl(companySystemAuthorityPlatform.getIconUrl());
                companySystemAuthorityPlatform.setImage(companySystemAuthorityPlatform.getImage());
                companySystemAuthorityPlatform.setImageUrl(companySystemAuthorityPlatform.getImageUrl());
                companySystemAuthorityPlatform.setTitle(companySystemAuthorityPlatform.getTitle().strAccept(100));
                companySystemAuthorityPlatform.setSubtitle(companySystemAuthorityPlatform.getSubtitle().strAccept(100));
                companySystemAuthorityPlatform.setFunctionCode(companySystemAuthorityPlatform.getFunctionCode().strAccept(36));
                companySystemAuthorityPlatform.setFunctionData(companySystemAuthorityPlatform.getFunctionData());

                companySystemAuthorityPlatform.setActiveAt(appUtil.localDateTimeToUTC(headers.getTimezone(), companySystemAuthorityPlatform.getActiveAt()));
                companySystemAuthorityPlatform.setExpireAt(companySystemAuthorityPlatform.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), companySystemAuthorityPlatform.getExpireAt()) : null);

            }

            data.setCompanySystemAuthorityPlatforms(companySystemAuthorityPlatforms);
            data.setDeletedCompanySystemAuthorityPlatformIds(deletedCompanySystemAuthorityPlatformIds);

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());

        }

        return data;
    }
}
