package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.repository.CompanyMobileRoleRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model.CompanyMobileRoleAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model.CompanyMobileRoleAuthoritySaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.repository.CompanyMobileRoleAuthorityRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model.CompanyMobileRoleSection;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model.CompanyMobileRoleSectionSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.repository.CompanyMobileRoleSectionRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository.CompanySystemAuthorityRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.experimental.ExtensionMethod;
import org.apache.ibatis.jdbc.SQL;
import org.jacoco.agent.rt.internal_43f5073.core.internal.flow.IFrame;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
@ExtensionMethod({Extension.class})
public class CompanyMobileRoleUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CompanyMobileRoleRepository companyMobileRoleRepository;
    private CompanyMobileRoleSectionRepository companyMobileRoleSectionRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CompanyMobileRoleMapStruct companyMobileRoleMapStruct;
    private CompanyMobileRoleAuthorityRepository companyMobileRoleAuthorityRepository;
    private CompanySystemAuthorityRepository companySystemAuthorityRepository;

    @Autowired
    public void setCompanySystemAuthorityRepository(CompanySystemAuthorityRepository companySystemAuthorityRepository) {
        this.companySystemAuthorityRepository = companySystemAuthorityRepository;
    }

    @Autowired
    public void setCompanyMobileRoleSectionRepository(CompanyMobileRoleSectionRepository companyMobileRoleSectionRepository) {
        this.companyMobileRoleSectionRepository = companyMobileRoleSectionRepository;
    }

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
    public void setCompanyMobileRoleRepository(CompanyMobileRoleRepository companyMobileRoleRepository) {
        this.companyMobileRoleRepository = companyMobileRoleRepository;
    }

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setCompanyMobileRoleMapStruct(CompanyMobileRoleMapStruct companyMobileRoleMapStruct) {
        this.companyMobileRoleMapStruct = companyMobileRoleMapStruct;
    }

    @Autowired
    public void setCompanyMobileRoleAuthorityRepository(CompanyMobileRoleAuthorityRepository companyMobileRoleAuthorityRepository) {
        this.companyMobileRoleAuthorityRepository = companyMobileRoleAuthorityRepository;
    }

    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cmr.company_mobile_role_id");
        fields.add("cmr.company_mobile_role_code");
        fields.add("COALESCE(cmrt.role_title, cmr.role_title) as role_title_lang");

        return fields;
    }

    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanyMobileRoleFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("excludeCompanyMobileRoleIds", filterDto != null && filterDto.excludeCompanyMobileRoleIds() != null ? filterDto.excludeCompanyMobileRoleIds() : new ArrayList<>());
        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("companyMobileRoleCodes", filterDto != null && filterDto.companyMobileRoleCodes() != null ? filterDto.companyMobileRoleCodes() : new ArrayList<>());
        filter.put("roleTitle", filterDto != null && filterDto.roleTitle() != null ? filterDto.roleTitle() : null);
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

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when cmr.active_at <= now() and (cmr.expire_at > now() or cmr.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cmr.enable_status");
                            break;

                        case "activeAt":
                            fields.add("cmr.active_at");
                            break;

                        case "expireAt":
                            fields.add("cmr.expire_at");
                            break;

                        case "createdInfo":
                            fields.add("(cmr.created_by) as cmr_created_by");
                            fields.add("(cmrcrb.username) as cmr_created_by_username");
                            fields.add("(cmrcrb.full_name) as cmr_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cmr.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cmr_created_at");
                            }
                            else {
                                fields.add("(cmr.created_at) as cmr_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cmr.created_by) as cmr_created_by");
                            fields.add("(cmrcrb.username) as cmr_created_by_username");
                            fields.add("(cmrcrb.full_name) as cmr_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cmr.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cmr_created_at");
                            }
                            else {
                                fields.add("(cmr.created_at) as cmr_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cmr.updated_by) as cmr_updated_by");
                            fields.add("(cmrupb.username) as cmr_updated_by_username");
                            fields.add("(cmrupb.full_name) as cmr_updated_by_full_name");
                            fields.add("(cmr.updated_at) as cmr_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cmr.updated_by) as cmr_updated_by");
                            fields.add("(cmrupb.username) as cmr_updated_by_username");
                            fields.add("(cmrupb.full_name) as cmr_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cmr.updated_at) as cmr_updated_at");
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

                    case "companyMobileRoleCode":
                        sort.put("field", "cmr.company_mobile_role_code");
                        sortFields.add(sort);
                        break;

                    case "roleTitle":
                        sort.put("field", "cmr.role_title");
                        break;

                    case "createdBy":
                        sort.put("field", "cmr.created_by");
                        break;

                    case "createdAt":
                        sort.put("field", "cmr.created_at");
                        break;

                    case "updatedBy":
                        sort.put("field", "cmr.updated_by");
                        break;

                    case "updatedAt":
                        sort.put("field", "cmr.updated_at");
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }

    public Map<String, Object> getSelectionByCompanyMobileRoleId(Headers headers, UUID companyMobileRoleId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("company_mobile_role as cmr");
        sql.WHERE("cmr.company_mobile_role_id" + appUtil.uuidToStringWithQuote(companyMobileRoleId));
        sql.SELECT("cmr.company_mobile_role_id");
        sql.SELECT("cmr.company_mobile_role_code");
        sql.SELECT("COALESCE(cmrt.role_title, cmr.role_title) as role_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("companyMobileRoleId", appUtil.hasColumn(rs, "company_mobile_role_id"));
            objMap.put("companyMobileRoleCode", appUtil.hasColumn(rs, "company_mobile_role_code"));
            objMap.put("roleTitle", appUtil.hasColumn(rs, "role_title"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMPANY_MOBILE_ROLE_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public CompanyMobileRole companyMobileRoleCreateDtoToCompanyMobileRole(CompanyMobileRoleCreateDto createDto){

        return companyMobileRoleMapStruct.companyMobileRoleCreateDtoToCompanyMobileRole(createDto);
    }

    public CompanyMobileRole companyMobileRoleUpdateDtoToCompanyMobileRole(CompanyMobileRoleUpdateDto updateDto){

        return companyMobileRoleMapStruct.companyMobileRoleUpdateDtoToCompanyMobileRole(updateDto);
    }

    public void createValidation(Headers headers, CompanyMobileRoleCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        // CHECK COMPANY MOBILE ROLE CODE FORMAT

        // CHECK COMPANY MOBILE ROLE CODE EXIST
        CompanyMobileRole companyMobileRole = companyMobileRoleRepository.findByCompanyMobileRoleCode(createDto.companyMobileRoleCode().trim());

        if(!errStatus && companyMobileRole != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ROLE_CODE_ALREADY_EXIST") + " :(" + createDto.companyMobileRoleCode() + ").";
        }

        if (createDto.companyMobileRoleSections() != null && !createDto.companyMobileRoleSections().isEmpty()) {

            List<String> companyMobileRoleCodes = new ArrayList<>();

            List<String> companyMobileRoleSectionCodes = new ArrayList<>();
            for (CompanyMobileRoleSectionSaveDto companyMobileRoleSectionDto : createDto.companyMobileRoleSections()) {

                // VERIFY COMPANY MOBILE ROLE SECTION CODE
                if (companyMobileRoleSectionDto.companyMobileRoleSectionCode() != null) {

                    CompanyMobileRoleSection companyMobileRoleSection = companyMobileRoleSectionRepository.findByCompanyMobileRoleSectionCode(companyMobileRoleSectionDto.companyMobileRoleSectionCode());

                    if (!errStatus && companyMobileRoleSection != null) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_SECTION_CODE_ALREADY_EXIST") + " :(" + companyMobileRoleSectionDto.companyMobileRoleSectionCode() + ").";
                    }
                }
                else {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_SECTION_CODE_REQUIRED");
                }

                // CHECK DUPLICATE COMPANY MOBILE ROLE SELECTION CODE
                if (!errStatus && companyMobileRoleSectionCodes.contains(companyMobileRoleSectionDto.companyMobileRoleSectionCode())){

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DUPLICATE_COMPANY_MOBILE_ROLE_SECTION_CODE") + " :(" + companyMobileRoleSectionDto.companyMobileRoleSectionCode() + ").";
                }

                companyMobileRoleSectionCodes.add(companyMobileRoleSectionDto.companyMobileRoleSectionCode());


                // CHECK COMPANY SYSTEM AUTHORITY EXIST OR NOT
                if (!errStatus && companyMobileRoleSectionDto.companyMobileRoleAuthorities() != null) {

                    List<UUID> companySystemAuthorityIds = new ArrayList<>();
                    for (CompanyMobileRoleAuthoritySaveDto companyMobileRoleAuthority : companyMobileRoleSectionDto.companyMobileRoleAuthorities()) {

                        // REQUIRED COMPANY SYSTEM AUTHORITY ID
                        if (!errStatus && companyMobileRoleAuthority.companySystemAuthorityId() == null){

                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_AUTHORITY_ID_REQUIRED");
                        }

                        // CHECK DUPLICATE COMPANY SYSTEM AUTHORITY ID
                        if (!errStatus && companySystemAuthorityIds.contains(companyMobileRoleAuthority.companySystemAuthorityId())){

                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DUPLICATE_COMPANY_SYSTEM_AUTHORITY_ID") + " :(" + companyMobileRoleAuthority.companySystemAuthorityId() + ")."; ;
                        }
                        companySystemAuthorityIds.add(companyMobileRoleAuthority.companySystemAuthorityId());


                        // CHECK COMPANY SYSTEM AUTHORITY VALID
                        CompanySystemAuthority companySystemAuthorityDB = companySystemAuthorityRepository.findByCompanySystemAuthorityId(companyMobileRoleAuthority.companySystemAuthorityId());

                        if (!errStatus && companySystemAuthorityDB == null) {

                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_AUTHORITY_ID_NOT_FOUND") + " :(" + companyMobileRoleAuthority.companySystemAuthorityId() + ").";
                        }
                    }
                }
            }
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public void updateValidation(Headers headers, CompanyMobileRoleUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        CompanyMobileRole companyMobileRole = companyMobileRoleRepository.findByCompanyMobileRoleId(updateDto.companyMobileRoleId());

        // CHECK COMPANY MOBILE ROLE ID EXIST OR NOT
        if(!errStatus && companyMobileRole == null) {

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_ID_NOT_FOUND") + " :(" + updateDto.companyMobileRoleId() + ").";
        }

        // CHECK COMPANY MOBILE ROLE CODE EXIST OR NOT
        CompanyMobileRole companyMobileRoleExist = companyMobileRoleRepository.findByCompanyMobileRoleCode(updateDto.companyMobileRoleCode(), updateDto.companyMobileRoleId());

        if(!errStatus && companyMobileRoleExist != null) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_CODE_ALREADY_EXIST") + " :(" + updateDto.companyMobileRoleCode() + ").";
        }

        // CHECK COMPANY MOBILE ROLE SECTION IS VALID
        if (updateDto.companyMobileRoleSections() != null && !updateDto.companyMobileRoleSections().isEmpty()) {

            List<String> companyMobileRoleSectionCodes = new ArrayList<>();
            for (CompanyMobileRoleSectionSaveDto companyMobileRoleSectionDto : updateDto.companyMobileRoleSections()) {

                if (!errStatus && companyMobileRoleSectionDto.companyMobileRoleSectionId() != null) {

                    // CHECK COMPANY MOBILE ROLE EXIST OR NOT
                    CompanyMobileRoleSection companyMobileRoleSectionDB = companyMobileRoleSectionRepository.findByCompanyMobileRoleSectionId(companyMobileRoleSectionDto.companyMobileRoleSectionId());

                    if (!errStatus && companyMobileRoleSectionDB == null) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_SECTION_ID_NOT_FOUND") + " :(" + companyMobileRoleSectionDto.companyMobileRoleSectionId() + ").";
                    }
                }

                // REQUIRED COMPANY MOBILE ROLE SELECTION CODE
                if (!errStatus && companyMobileRoleSectionDto.companyMobileRoleSectionCode().isBlank()){

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_SECTION_CODE_REQUIRED");
                }

                // CHECK DUPLICATE COMPANY MOBILE ROLE SELECTION CODE
                if (!errStatus && companyMobileRoleSectionCodes.contains(companyMobileRoleSectionDto.companyMobileRoleSectionCode())){

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DUPLICATE_COMPANY_MOBILE_ROLE_SECTION_CODE") + " :(" + companyMobileRoleSectionDto.companyMobileRoleSectionCode() + ").";
                }
                companyMobileRoleSectionCodes.add(companyMobileRoleSectionDto.companyMobileRoleSectionCode());

                // CHECK COMPANY MOBILE ROLE SELECTION CODE EXIST
                if (!errStatus && companyMobileRoleSectionDto.companyMobileRoleSectionId() == null){

                    // CHECK COMPANY MOBILE ROLE SECTION CODE EXIST OR NOT
                    CompanyMobileRoleSection companyMobileRoleSectionDB = companyMobileRoleSectionRepository.findByCompanyMobileRoleSectionCode(companyMobileRoleSectionDto.companyMobileRoleSectionCode());

                    if (companyMobileRoleSectionDB != null) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_SECTION_CODE_ALREADY_EXIST") + " :(" + companyMobileRoleSectionDto.companyMobileRoleSectionCode() + ").";
                    }
                }
                else {

                    // CHECK COMPANY MOBILE ROLE CODE EXIST OR NOT
                    CompanyMobileRoleSection companyMobileRoleSectionDB = companyMobileRoleSectionRepository.findByCompanyMobileRoleSectionCode(companyMobileRoleSectionDto.companyMobileRoleSectionCode(), companyMobileRoleSectionDto.companyMobileRoleSectionId());

                    if (companyMobileRoleSectionDB != null) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_SECTION_CODE_ALREADY_EXIST") + " :(" + companyMobileRoleSectionDto.companyMobileRoleSectionCode() + ").";
                    }
                }

                // CHECK VALID COMPANY MOBILE ROLE AUTHORITY AND COMPANY SYSTEM AUTHORITY VALID
                if (!errStatus && companyMobileRoleSectionDto.companyMobileRoleAuthorities() != null) {

                    List<UUID> companySystemAuthorityIds = new ArrayList<>();
                    for(CompanyMobileRoleAuthoritySaveDto companyMobileRoleAuthority : companyMobileRoleSectionDto.companyMobileRoleAuthorities()) {

                        // REQUIRED COMPANY SYSTEM AUTHORITY ID
                        if (!errStatus && companyMobileRoleAuthority.companySystemAuthorityId() == null){

                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_AUTHORITY_ID_REQUIRED");
                        }

                        // CHECK DUPLICATE COMPANY SYSTEM AUTHORITY ID
                        if (!errStatus && companySystemAuthorityIds.contains(companyMobileRoleAuthority.companySystemAuthorityId())){

                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DUPLICATE_COMPANY_SYSTEM_AUTHORITY_ID") + " :(" + companyMobileRoleAuthority.companySystemAuthorityId() + ")."; ;
                        }
                        companySystemAuthorityIds.add(companyMobileRoleAuthority.companySystemAuthorityId());

                        // CHECK COMPANY MOBILE ROLE AUTHORITY EXIST OR NOT
                        if (!errStatus && companyMobileRoleAuthority.companyMobileRoleAuthorityId() != null ) {

                            CompanyMobileRoleAuthority companyMobileRoleAuthorityDB = companyMobileRoleAuthorityRepository.findByCompanyMobileRoleAuthorityId(companyMobileRoleAuthority.companyMobileRoleAuthorityId());

                            if (companyMobileRoleAuthorityDB == null) {

                                errStatus = true;
                                errCode = HttpStatus.BAD_REQUEST;
                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_AUTHORITY_ID_NOT_FOUND") + " :(" + companyMobileRoleAuthority.companySystemAuthorityId() + ").";
                            }
                        }

                        // CHECK COMPANY SYSTEM AUTHORITY EXIST OR NOT
                        CompanySystemAuthority companySystemAuthorityDB = companySystemAuthorityRepository.findByCompanySystemAuthorityId(companyMobileRoleAuthority.companySystemAuthorityId());

                        if (!errStatus && companySystemAuthorityDB == null) {

                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_AUTHORITY_ID_NOT_FOUND") + " :(" + companyMobileRoleAuthority.companySystemAuthorityId() + ").";
                        }
                    }
                }
            }
        }

        // VERIFY COMPANY MOBILE ROLE SECTION DELETED IDS
        if (!errStatus && updateDto.deletedCompanyMobileRoleSectionIds() != null && !updateDto.deletedCompanyMobileRoleSectionIds().isEmpty()){

            for (UUID deletedCompanyMobileRoleSectionId : updateDto.deletedCompanyMobileRoleSectionIds()) {

                CompanyMobileRoleSection companyMobileRoleSection = companyMobileRoleSectionRepository.findByCompanyMobileRoleSectionId(deletedCompanyMobileRoleSectionId);

                if (companyMobileRoleSection != null) {

                    if (!errStatus && companyMobileRole.getCompanyMobileRoleId() != companyMobileRoleSection.getCompanyMobileRole().getCompanyMobileRoleId()) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DELETED_COMPANY_MOBILE_ROLE_SECTION_ID_IS_NOT_UNDER_THIS_COMPANY_MOBILE_ROLE") + " :(" + deletedCompanyMobileRoleSectionId + ").";
                    }

                    // VERIFY COMPANY MOBILE ROLE AUTHORITY DELETED IDS
                    if (!errStatus && companyMobileRoleSection.getDeletedCompanyMobileRoleAuthorityIds() != null) {

                        for (UUID deletedCompanyMobileRoleAuthorityId : companyMobileRoleSection.getDeletedCompanyMobileRoleAuthorityIds()) {

                            CompanyMobileRoleAuthority companyMobileRoleAuthorityDB = companyMobileRoleAuthorityRepository.findByCompanyMobileRoleAuthorityId(deletedCompanyMobileRoleAuthorityId);

                            if (!errStatus && companyMobileRoleSection.getCompanyMobileRoleSectionId() != companyMobileRoleAuthorityDB.getCompanyMobileRoleSection().getCompanyMobileRoleSectionId()) {

                                errStatus = true;
                                errCode = HttpStatus.BAD_REQUEST;
                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DELETED_COMPANY_MOBILE_ROLE_AUTHORITY_ID_IS_NOT_UNDER_THIS_COMPANY_MOBILE_ROLE_SECTION") + " :(" + deletedCompanyMobileRoleSectionId + ").";
                            }
                        }
                    }
                }
            }
        }

        if (errStatus){
            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public CompanyMobileRole data(Headers headers, CompanyMobileRole companyMobileRole, Integer updateStatus){

        CompanyMobileRole data = null;

        if (updateStatus == 0) {

            data = new CompanyMobileRole();
            data.setCompanyMobileRoleCode(companyMobileRole.getCompanyMobileRoleCode().strAccept(36));
            data.setCompany(headers.getCompany());
            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        } else {

            data = companyMobileRoleRepository.findByCompanyMobileRoleId(companyMobileRole.getCompanyMobileRoleId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setRoleTitle(companyMobileRole.getRoleTitle().strAccept(100));

        data.setActiveAt(companyMobileRole.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), companyMobileRole.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(companyMobileRole.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), companyMobileRole.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(companyMobileRole.getEnableStatus() != null ? companyMobileRole.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        // COMPANY MOBILE ROLE AUTHORITY DATA
        List<UUID> deleteCompanyMobileRoleSectionIds = companyMobileRole.getDeletedCompanyMobileRoleSectionIds() != null ? companyMobileRole.getDeletedCompanyMobileRoleSectionIds() : new ArrayList<>();

        List<CompanyMobileRoleSection> companyMobileRoleSections = companyMobileRole.getCompanyMobileRoleSections() != null ? companyMobileRole.getCompanyMobileRoleSections() : new ArrayList<>();

        for (CompanyMobileRoleSection companyMobileRoleSection : companyMobileRoleSections){

            List<UUID> deletedCompanyMobileRoleAuthorityIds = companyMobileRoleSection.getDeletedCompanyMobileRoleAuthorityIds() != null ? appUtil.excludeUUIDBlank(companyMobileRoleSection.getDeletedCompanyMobileRoleAuthorityIds()) : new ArrayList<>();
            List<CompanyMobileRoleAuthority> companyMobileRoleAuthorities = companyMobileRoleSection.getCompanyMobileRoleAuthorities() != null ? companyMobileRoleSection.getCompanyMobileRoleAuthorities() : new ArrayList<>();

            if (!companyMobileRoleAuthorities.isEmpty()) {

                // REPLACE COMPANY MOBILE AUTHORITY ID IF IT ALREADY EXIST IN SYSTEM
                for (CompanyMobileRoleAuthority companyMobileRoleAuthority : companyMobileRoleAuthorities) {

                    UUID companySystemAuthorityId = companyMobileRoleAuthority.getCompanySystemAuthority() != null ? companyMobileRoleAuthority.getCompanySystemAuthority().getCompanySystemAuthorityId() : null;

                    if (companySystemAuthorityId != null) {

                        CompanyMobileRoleAuthority companyMobileRoleAuthorityExist = companyMobileRoleAuthorityRepository.findCompanySystemAuthorityExistInCompanyMobileRoleSection(companyMobileRoleSection.getCompanyMobileRoleSectionId(), companySystemAuthorityId);

                        if (companyMobileRoleAuthorityExist != null){

                            if (companyMobileRoleAuthority.getCompanyMobileRoleAuthorityId() == null) {

                                companyMobileRoleAuthority.setCompanyMobileRoleAuthorityId(companyMobileRoleAuthorityExist.getCompanyMobileRoleAuthorityId());
                            }

                            // REMOVE COMPANY MOBILE ROLE AUTHORITY DELETED ARRAY IF IT EXIST IN COMPANY MOBILE ROLE AUTHORITY LIST
                            boolean deleteExist = false;
                            for (UUID deletedCompanyMobileRoleAuthorityId : deletedCompanyMobileRoleAuthorityIds){

                                if (deletedCompanyMobileRoleAuthorityId.equals(companyMobileRoleAuthority.getCompanyMobileRoleAuthorityId())){

                                    deleteExist = true;
                                    break;

                                }
                            }

                            if (deleteExist){

                                deletedCompanyMobileRoleAuthorityIds = appUtil.removeArrayElement(deletedCompanyMobileRoleAuthorityIds, companyMobileRoleAuthority.getCompanyMobileRoleAuthorityId());

                            }
                        }

                        companyMobileRoleAuthority.setMainAuthorityStatus(companyMobileRoleAuthority.getMainAuthorityStatus() != null ? companyMobileRoleAuthority.getMainAuthorityStatus() : 0);
                        companyMobileRoleAuthority.setAuthorityOrder(companyMobileRoleAuthority.getAuthorityOrder());

                        companyMobileRoleAuthority.setActiveAt(appUtil.localDateTimeToUTC(headers.getTimezone(), companyMobileRoleAuthority.getActiveAt()));
                        companyMobileRoleAuthority.setExpireAt( companyMobileRoleAuthority.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), companyMobileRoleAuthority.getExpireAt()) : null);
                    }

                }
            }

            companyMobileRoleSection.setSectionTitle(companyMobileRoleSection.getSectionTitle().strAccept(100));

            companyMobileRoleSection.setSectionOrder(companyMobileRoleSection.getSectionOrder());

            companyMobileRoleSection.setActiveAt(appUtil.localDateTimeToUTC(headers.getTimezone(), companyMobileRoleSection.getActiveAt()));
            companyMobileRoleSection.setExpireAt( companyMobileRoleSection.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), companyMobileRoleSection.getExpireAt()) : null);

            companyMobileRoleSection.setDeletedCompanyMobileRoleAuthorityIds(deletedCompanyMobileRoleAuthorityIds);
            companyMobileRoleSection.setCompanyMobileRoleAuthorities(companyMobileRoleAuthorities);

            // REMOVE COMPANY MOBILE ROLE SECTION DELETED ARRAY IF IT EXIST IN COMPANY MOBILE ROLE SECTION LIST
            boolean deleteExist = false;
            for (UUID deleteCompanyMobileRoleSectionId : deleteCompanyMobileRoleSectionIds){

                if (deleteCompanyMobileRoleSectionId.equals(companyMobileRoleSection.getCompanyMobileRoleSectionId())){

                    deleteExist = true;
                    break;

                }
            }

            if (deleteExist){

                deleteCompanyMobileRoleSectionIds = appUtil.removeArrayElement(deleteCompanyMobileRoleSectionIds, companyMobileRoleSection.getCompanyMobileRoleSectionId());

            }

        }

        data.setDeletedCompanyMobileRoleSectionIds(deleteCompanyMobileRoleSectionIds);
        data.setCompanyMobileRoleSections(companyMobileRoleSections);

        return data;
    }

}


