package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.repository.CompanyCustomerSystemAuthorityPlatformRepository;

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

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Component
public class CompanyCustomerSystemAuthorityPlatformUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CompanyCustomerSystemAuthorityPlatformRepository companyCustomerSystemAuthorityPlatformRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CompanyCustomerSystemAuthorityPlatformMapStruct companyCustomerSystemAuthorityPlatformMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setCompanyCustomerSystemAuthorityPlatformRepository(CompanyCustomerSystemAuthorityPlatformRepository companyCustomerSystemAuthorityPlatformRepository) {
        this.companyCustomerSystemAuthorityPlatformRepository = companyCustomerSystemAuthorityPlatformRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCompanyCustomerSystemAuthorityPlatformMapStruct(CompanyCustomerSystemAuthorityPlatformMapStruct companyCustomerSystemAuthorityPlatformMapStruct) {
        this.companyCustomerSystemAuthorityPlatformMapStruct = companyCustomerSystemAuthorityPlatformMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanyCustomerSystemAuthorityPlatformFilterDto filterDto){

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


    public Map<String, Object> getSelectionByCompanyCustomerSystemAuthorityPlatformId(Headers headers, UUID companyCustomerSystemAuthorityPlatformId, Boolean isCheckedExist) {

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

    public List<Map<String, Object>> getSelectionListByCompanyCustomerSystemAuthorityId(Headers headers, UUID companyCustomerSystemAuthorityId) {

        SQL sql = new SQL();

        sql.FROM("company_customer_system_authority_platform as ccsap");

        sql.LEFT_OUTER_JOIN("company_customer_system_authority_platform_title as ccsapt on ccsapt.company_customer_system_authority_platform_id = ccsap.company_customer_system_authority_platform_id and ccsapt.lang = '"+ headers.getLanguage() +"' and ccsapt.enable_status = 1 and ccsapt.deleted_status = 0");
        sql.LEFT_OUTER_JOIN("company_customer_system_authority_platform_subtitle as ccsapst on ccsapst.company_customer_system_authority_platform_id = ccsap.company_customer_system_authority_platform_id and ccsapst.lang = '"+ headers.getLanguage() +"' and ccsapst.enable_status = 1 and ccsapst.deleted_status = 0");

        sql.WHERE("ccsap.company_customer_system_authority_id" + appUtil.uuidToStringWithQuote(companyCustomerSystemAuthorityId));
        sql.WHERE("ccsap.deleted_status = 0");

        sql.SELECT("ccsap.company_customer_system_authority_platform_id");
        sql.SELECT("ccsap.authority_platform_code");
        sql.SELECT("ccsap.icon");
        sql.SELECT("ccsap.icon_url");
        sql.SELECT("ccsap.image");
        sql.SELECT("ccsap.image_url");
        sql.SELECT("ccsap.title");
        sql.SELECT("COALESCE(ccsapt.title, ccsap.title) as title_lang");

        sql.SELECT("ccsap.subtitle");
        sql.SELECT("COALESCE(ccsapst.subtitle, ccsap.subtitle) as subtitle_lang");
        sql.SELECT("ccsap.function_code");
        sql.SELECT("ccsap.function_data");
        sql.SELECT("ccsap.enable_status");
        sql.SELECT("ccsap.active_at");
        sql.SELECT("ccsap.expire_at");


        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("companyCustomerSystemAuthorityPlatformId", appUtil.hasColumn(rs, "company_customer_system_authority_platform_id"));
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

    public CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatformCreateDtoToCompanyCustomerSystemAuthorityPlatform(CompanyCustomerSystemAuthorityPlatformCreateDto createDto){

        return companyCustomerSystemAuthorityPlatformMapStruct.companyCustomerSystemAuthorityPlatformCreateDtoToCompanyCustomerSystemAuthorityPlatform(createDto);
    }

    public CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatformUpdateDtoToCompanyCustomerSystemAuthorityPlatform(CompanyCustomerSystemAuthorityPlatformUpdateDto updateDto){

        return companyCustomerSystemAuthorityPlatformMapStruct.companyCustomerSystemAuthorityPlatformUpdateDtoToCompanyCustomerSystemAuthorityPlatform(updateDto);
    }

    public void createValidation(Headers headers, CompanyCustomerSystemAuthorityPlatformCreateDto companyCustomerSystemAuthorityPlatformCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanyCustomerSystemAuthorityPlatformUpdateDto companyCustomerSystemAuthorityPlatformUpdateDto){
        //LOGIC HERE
    }
    public CompanyCustomerSystemAuthorityPlatform data(Headers headers, CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatform, Integer updateStatus){

        CompanyCustomerSystemAuthorityPlatform data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


