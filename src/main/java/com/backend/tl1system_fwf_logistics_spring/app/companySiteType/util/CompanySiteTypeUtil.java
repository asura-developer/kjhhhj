package com.backend.tl1system_fwf_logistics_spring.app.companySiteType.util;

import com.backend.tl1system_fwf_logistics_spring.app.companySiteType.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companySiteType.repository.CompanySiteTypeRepository;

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
public class CompanySiteTypeUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CompanySiteTypeRepository companySiteTypeRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CompanySiteTypeMapStruct companySiteTypeMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setCompanySiteTypeRepository(CompanySiteTypeRepository companySiteTypeRepository) {
        this.companySiteTypeRepository = companySiteTypeRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCompanySiteTypeMapStruct(CompanySiteTypeMapStruct companySiteTypeMapStruct) {
        this.companySiteTypeMapStruct = companySiteTypeMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cst.company_site_type_id");
        fields.add("sst.system_site_type_code");
        fields.add("COALESCE(cstt.site_type_title, cst.site_type_title) as site_type_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanySiteTypeFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("systemSiteTypeCodes", filterDto != null && filterDto.systemSiteTypeCodes() != null ? filterDto.systemSiteTypeCodes() : new ArrayList<>());
        filter.put("siteTypeTitle", filterDto != null ? filterDto.siteTypeTitle() : null);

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

                        case "siteTypeTitle":
                            fields.add("cst.company_site_type_id");
                            fields.add("sst.system_site_type_code");
                            fields.add("COALESCE(cstt.site_type_title, cst.site_type_title) as site_type_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when cst.active_at <= now() and (cst.expire_at > now() or cst.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cst.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(cst.created_by) as cst_created_by");
                            fields.add("(cstcrb.username) as cst_created_by_username");
                            fields.add("(cstcrb.full_name) as cst_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cst.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cst_created_at");
                            }
                            else {
                                fields.add("(cst.created_at) as cst_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cst.created_by) as cst_created_by");
                            fields.add("(cstcrb.username) as cst_created_by_username");
                            fields.add("(cstcrb.full_name) as cst_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cst.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cst_created_at");
                            }
                            else {
                                fields.add("(cst.created_at) as cst_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cst.updated_by) as cst_updated_by");
                            fields.add("(cstupb.username) as cst_updated_by_username");
                            fields.add("(cstupb.full_name) as cst_updated_by_full_name");
                            fields.add("(cst.updated_at) as cst_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cst.updated_by) as cst_updated_by");
                            fields.add("(cstupb.username) as cst_updated_by_username");
                            fields.add("(cstupb.full_name) as cst_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cst.updated_at) as cst_updated_at");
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

                    case "systemSiteTypeCode":
                        sort.put("field", "sst.system_site_type_code");
                        sortFields.add(sort);
                        break;

                    case "siteTypeTitle":
                        sort.put("field", "site_type_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "cst.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cst.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cst.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cst.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCompanySiteTypeId(Headers headers, UUID companySiteTypeId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("company_site_type as cst");

        sql.LEFT_OUTER_JOIN("company_site_type_title as cstt on cstt.company_site_type_id = cst.company_site_type_id and cstt.lang = '" + headers.getLanguage() + "' and cstt.enable_status = 1 and cstt.deleted_status = 0");

        sql.WHERE("cst.company_site_type_id" + appUtil.uuidToStringWithQuote(companySiteTypeId));
        sql.WHERE("cst.enable_status = 1", "cst.deleted_status = 0");

        sql.SELECT("cst.company_site_type_id");
        sql.SELECT("cst.company_site_type_code");
        sql.SELECT("COALESCE(cstt.site_type_title, cst.site_type_title) as site_type_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("companySiteTypeId", appUtil.hasColumn(rs, "company_site_type_id"));
            objMap.put("companySiteTypCode", appUtil.hasColumn(rs, "company_site_type_code"));
            objMap.put("siteTypeTitle", appUtil.hasColumn(rs, "site_type_title_lang"));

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

    public CompanySiteType companySiteTypeCreateDtoToCompanySiteType(CompanySiteTypeCreateDto createDto){

        return companySiteTypeMapStruct.companySiteTypeCreateDtoToCompanySiteType(createDto);
    }

    public CompanySiteType companySiteTypeUpdateDtoToCompanySiteType(CompanySiteTypeUpdateDto updateDto){

        return companySiteTypeMapStruct.companySiteTypeUpdateDtoToCompanySiteType(updateDto);
    }

    public void createValidation(Headers headers, CompanySiteTypeCreateDto companySiteTypeCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanySiteTypeUpdateDto companySiteTypeUpdateDto){
        //LOGIC HERE
    }
    public CompanySiteType data(Headers headers, CompanySiteType companySiteType, Integer updateStatus){

        CompanySiteType data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


