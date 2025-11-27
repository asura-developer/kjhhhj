package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.util;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.repository.CompanySystemAuthorityPlatformRepository;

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
public class CompanySystemAuthorityPlatformUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CompanySystemAuthorityPlatformRepository companySystemAuthorityPlatformRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CompanySystemAuthorityPlatformMapStruct companySystemAuthorityPlatformMapStruct;

    public CompanySystemAuthorityPlatformUtil(CompanySystemAuthorityPlatformMapStruct companySystemAuthorityPlatformMapStruct) {
        this.companySystemAuthorityPlatformMapStruct = companySystemAuthorityPlatformMapStruct;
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
    public void setCompanySystemAuthorityPlatformRepository(CompanySystemAuthorityPlatformRepository companySystemAuthorityPlatformRepository) {
        this.companySystemAuthorityPlatformRepository = companySystemAuthorityPlatformRepository;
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




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanySystemAuthorityPlatformFilterDto filterDto){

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

    public List<Map<String, Object>> getSelectionListByCompanySystemAuthorityId(Headers headers, UUID companySystemAuthorityId) {

        SQL sql = new SQL();

        sql.FROM("company_system_authority_platform as csap");

        sql.LEFT_OUTER_JOIN("company_system_authority_platform_title as csapt on csapt.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapt.lang = '"+ headers.getLanguage() +"' and csapt.enable_status = 1 and csapt.deleted_status = 0");
        sql.LEFT_OUTER_JOIN("company_system_authority_platform_subtitle as csapst on csapst.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapst.lang = '"+ headers.getLanguage() +"' and csapst.enable_status = 1 and csapst.deleted_status = 0");

        sql.WHERE("csap.company_system_authority_id" + appUtil.uuidToStringWithQuote(companySystemAuthorityId));
        sql.WHERE("csap.deleted_status = 0");

        sql.SELECT("csap.company_system_authority_platform_id");
        sql.SELECT("csap.authority_platform_code");
        sql.SELECT("csap.icon");
        sql.SELECT("csap.icon_url");
        sql.SELECT("csap.image");
        sql.SELECT("csap.image_url");
        sql.SELECT("csap.title");
        sql.SELECT("COALESCE(csapt.title, csap.title) as title_lang");

        sql.SELECT("csap.subtitle");
        sql.SELECT("COALESCE(csapst.subtitle, csap.subtitle) as subtitle_lang");
        sql.SELECT("csap.function_code");
        sql.SELECT("csap.function_data");
        sql.SELECT("csap.enable_status");
        sql.SELECT("csap.active_at");
        sql.SELECT("csap.expire_at");


        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("companySystemAuthorityPlatformId", appUtil.hasColumn(rs, "company_system_authority_platform_id"));
            objMap.put("authorityPlatformCode", appUtil.hasColumn(rs, "authority_platform_code"));

            objMap.put("icon", appUtil.hasColumn(rs, "icon"));
            objMap.put("iconUrl", appUtil.hasColumn(rs, "icon_url"));
            objMap.put("image", appUtil.hasColumn(rs, "image"));
            objMap.put("imageUrl", appUtil.hasColumn(rs, "image_url"));
            objMap.put("title", appUtil.hasColumn(rs, "title"));
            objMap.put("titleLang", appUtil.hasColumn(rs, "title_lang"));
            objMap.put("subtitle", appUtil.hasColumn(rs, "subtitle"));
            objMap.put("subtitleLang", appUtil.hasColumn(rs, "subtitle_lang"));
            objMap.put("functionCode", appUtil.hasColumn(rs, "function_code"));
            objMap.put("functionData", appUtil.hasColumn(rs, "function_data"));
            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }

//    public Map<String, Object> getSelectionByCompanySystemAuthorityPlatformId(Headers headers, UUID companySystemAuthorityPlatformId, Boolean isCheckedExist) {
//
//
//        SQL sql = new SQL();
//
//        sql.FROM("");
//
//        sql.WHERE("");
//
//        sql.SELECT("");
//
//        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {
//
//            Map<String, Object> objMap = new LinkedHashMap<>();
//
//
//            return objMap;
//        };
//
//        try {
//
//            return jdbcTemplate.queryForObject(sql, mapper);
//
//        } catch (Exception e) {
//
//            if (isCheckedExist) {
//
//                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
//            }
//        }
//
//        return null;
//    }

    public CompanySystemAuthorityPlatform companySystemAuthorityPlatformCreateDtoToCompanySystemAuthorityPlatform(CompanySystemAuthorityPlatformCreateDto createDto){

        return companySystemAuthorityPlatformMapStruct.companySystemAuthorityPlatformCreateDtoToCompanySystemAuthorityPlatform(createDto);
    }

    public CompanySystemAuthorityPlatform companySystemAuthorityPlatformUpdateDtoToCompanySystemAuthorityPlatform(CompanySystemAuthorityPlatformUpdateDto updateDto){

        return companySystemAuthorityPlatformMapStruct.companySystemAuthorityPlatformUpdateDtoToCompanySystemAuthorityPlatform(updateDto);
    }

    public void createValidation(Headers headers, CompanySystemAuthorityPlatformCreateDto companySystemAuthorityPlatformCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanySystemAuthorityPlatformUpdateDto companySystemAuthorityPlatformUpdateDto){
        //LOGIC HERE
    }
    public CompanySystemAuthorityPlatform data(Headers headers, CompanySystemAuthorityPlatform companySystemAuthorityPlatform, Integer updateStatus){

        CompanySystemAuthorityPlatform data = null;


        //LOGIC HERE

        return data;
    }
}


