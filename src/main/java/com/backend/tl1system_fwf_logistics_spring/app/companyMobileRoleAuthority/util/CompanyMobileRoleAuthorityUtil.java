package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.repository.CompanyMobileRoleAuthorityRepository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
public class CompanyMobileRoleAuthorityUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CompanyMobileRoleAuthorityRepository companyMobileRoleAuthorityRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CompanyMobileRoleAuthorityMapStruct companyMobileRoleAuthorityMapStruct;

    public CompanyMobileRoleAuthorityUtil(CompanyMobileRoleAuthorityMapStruct companyMobileRoleAuthorityMapStruct) {
        this.companyMobileRoleAuthorityMapStruct = companyMobileRoleAuthorityMapStruct;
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
    public void setCompanyMobileRoleAuthorityRepository(CompanyMobileRoleAuthorityRepository companyMobileRoleAuthorityRepository) {
        this.companyMobileRoleAuthorityRepository = companyMobileRoleAuthorityRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }



    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanyMobileRoleAuthorityFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
    //    filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());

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

                    case "":
                        sort.put("field", "");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public List<Map<String, Object>> selectSelectionByCompanyMobileRoleSectionId(Headers headers, UUID companyMobileRoleSectionId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("company_mobile_role_authority as cmra");
        sql.JOIN("company_system_authority as csa on csa.company_system_authority_id = cmra.company_system_authority_id");
        sql.LEFT_OUTER_JOIN("company_system_authority_title as csat on csat.company_system_authority_id = csa.company_system_authority_id and csat.lang = '"+ headers.getLanguage() +"' and csat.enable_status = 1 and csat.deleted_status = 0");
        sql.JOIN("system_authority as sau on sau.system_authority_id = csa.system_authority_id");

        sql.WHERE("cmra.company_mobile_role_section_id" + appUtil.uuidToStringWithQuote(companyMobileRoleSectionId));
        sql.WHERE("cmra.enable_status = 1", "cmra.deleted_status = 0", "csa.enable_status = 1", "csa.deleted_status = 0");

        sql.ORDER_BY("cmra.authority_order asc");

        sql.SELECT("cmra.company_mobile_role_authority_id");
        sql.SELECT("csa.company_system_authority_id");
        sql.SELECT("sau.system_authority_code");
        sql.SELECT("COALESCE(csat.authority_title, csa.authority_title) as authority_title_lang");
        sql.SELECT("cmra.authority_order");
        sql.SELECT("cmra.main_authority_status");
        sql.SELECT("cmra.active_at");
        sql.SELECT("cmra.expire_at");

        sql.ORDER_BY("cmra.authority_order");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("companyMobileRoleAuthorityId", appUtil.hasColumn(rs,"company_mobile_role_authority_id"));
            objMap.put("companySystemAuthorityId", appUtil.hasColumn(rs,"company_system_authority_id"));
            objMap.put("systemAuthorityCode", appUtil.hasColumn(rs,"system_authority_code"));
            objMap.put("authorityTitle", appUtil.hasColumn(rs,"authority_title_lang"));
            objMap.put("authorityOrder", appUtil.hasColumn(rs,"authority_order"));
            objMap.put("mainAuthorityStatus", appUtil.hasColumn(rs,"main_authority_status") != null ? appUtil.hasColumn(rs,"main_authority_status") : 0);
            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));
            return objMap;
        };

        try {

            return jdbcTemplate.query(sql.toString(), mapper);
        } catch (Exception e) {

            if (isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public CompanyMobileRoleAuthority companyMobileRoleAuthorityCreateDtoToCompanyMobileRoleAuthority(CompanyMobileRoleAuthorityCreateDto createDto){

        return companyMobileRoleAuthorityMapStruct.companyMobileRoleAuthorityCreateDtoToCompanyMobileRoleAuthority(createDto);
    }

    public CompanyMobileRoleAuthority companyMobileRoleAuthorityUpdateDtoToCompanyMobileRoleAuthority(CompanyMobileRoleAuthorityUpdateDto updateDto){

        return companyMobileRoleAuthorityMapStruct.companyMobileRoleAuthorityUpdateDtoToCompanyMobileRoleAuthority(updateDto);
    }

    public void createValidation(Headers headers, CompanyMobileRoleAuthorityCreateDto companyMobileRoleAuthorityCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanyMobileRoleAuthorityUpdateDto companyMobileRoleAuthorityUpdateDto){
        //LOGIC HERE
    }

    public CompanyMobileRoleAuthority data(Headers headers, CompanyMobileRoleAuthority companyMobileRoleAuthority, Integer updateStatus){

        CompanyMobileRoleAuthority data = null;


        //LOGIC HERE

        return data;
    }
}


