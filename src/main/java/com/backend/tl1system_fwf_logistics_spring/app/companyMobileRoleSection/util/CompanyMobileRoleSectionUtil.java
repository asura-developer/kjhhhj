package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.util.CompanyMobileRoleAuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.repository.CompanyMobileRoleSectionRepository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class CompanyMobileRoleSectionUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CompanyMobileRoleSectionRepository companyMobileRoleSectionRepository;
    private CompanyMobileRoleAuthorityUtil companyMobileRoleAuthorityUtil;
    private MsgLocaleUtil msgLocaleUtil;
    private final CompanyMobileRoleSectionMapStruct companyMobileRoleSectionMapStruct;

    public CompanyMobileRoleSectionUtil(CompanyMobileRoleSectionMapStruct companyMobileRoleSectionMapStruct) {
        this.companyMobileRoleSectionMapStruct = companyMobileRoleSectionMapStruct;
    }

    @Autowired
    public void setCompanyMobileRoleAuthorityUtil(CompanyMobileRoleAuthorityUtil companyMobileRoleAuthorityUtil) {
        this.companyMobileRoleAuthorityUtil = companyMobileRoleAuthorityUtil;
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
    public void setCompanyMobileRoleSectionRepository(CompanyMobileRoleSectionRepository companyMobileRoleSectionRepository) {
        this.companyMobileRoleSectionRepository = companyMobileRoleSectionRepository;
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

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanyMobileRoleSectionFilterDto filterDto){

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


    public List<Map<String, Object>> getSelectionListByCompanyMobileRoleId(Headers headers, UUID companyMobileRoleId) {

        SQL sql = new SQL();

        sql.FROM("company_mobile_role_section as cmrs");

        sql.LEFT_OUTER_JOIN("company_mobile_role_section_title as cmrst on cmrst.company_mobile_role_section_id = cmrs.company_mobile_role_section_id and cmrst.lang = '"+ headers.getLanguage() +"' and cmrst.enable_status = 1 and cmrst.deleted_status = 0");
        sql.JOIN("company_mobile_role as cmr on cmr.company_mobile_role_id = cmrs.company_mobile_role_id");

        sql.WHERE("cmrs.company_mobile_role_id" + appUtil.uuidToStringWithQuote(companyMobileRoleId));
        sql.WHERE("cmrs.enable_status = 1", "cmrs.deleted_status = 0");

        sql.ORDER_BY("cmrs.section_order asc");

        sql.SELECT("cmrs.company_mobile_role_section_id");
        sql.SELECT("cmrs.company_mobile_role_section_code");
        sql.SELECT("cmrs.section_order");
        sql.SELECT("cmrs.section_title");
        sql.SELECT("COALESCE(cmrst.section_title, cmrs.section_title) as section_title_lang");

        sql.ORDER_BY("cmrs.section_order");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("companyMobileRoleSectionId", appUtil.hasColumn(rs, "company_mobile_role_section_id"));
            objMap.put("companyMobileRoleSectionCode", appUtil.hasColumn(rs,"company_mobile_role_section_code"));
            objMap.put("sectionOrder", appUtil.hasColumn(rs,"section_order"));
            objMap.put("sectionTitle", appUtil.hasColumn(rs,"section_title"));
            objMap.put("sectionTitleLang", appUtil.hasColumn(rs,"section_title_lang"));
            objMap.put("companyMobileRoleAuthorities", companyMobileRoleAuthorityUtil.selectSelectionByCompanyMobileRoleSectionId(headers, (UUID) appUtil.hasColumn(rs, "company_mobile_role_section_id"), false));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }

    public CompanyMobileRoleSection companyMobileRoleSectionCreateDtoToCompanyMobileRoleSection(CompanyMobileRoleSectionCreateDto createDto){

        return companyMobileRoleSectionMapStruct.companyMobileRoleSectionCreateDtoToCompanyMobileRoleSection(createDto);
    }

    public CompanyMobileRoleSection companyMobileRoleSectionUpdateDtoToCompanyMobileRoleSection(CompanyMobileRoleSectionUpdateDto updateDto){

        return companyMobileRoleSectionMapStruct.companyMobileRoleSectionUpdateDtoToCompanyMobileRoleSection(updateDto);
    }

    public void createValidation(Headers headers, CompanyMobileRoleSectionCreateDto companyMobileRoleSectionCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanyMobileRoleSectionUpdateDto companyMobileRoleSectionUpdateDto){
        //LOGIC HERE
    }
    public CompanyMobileRoleSection data(Headers headers, CompanyMobileRoleSection companyMobileRoleSection, Integer updateStatus){

        CompanyMobileRoleSection data = null;


        //LOGIC HERE

        return data;
    }
}


