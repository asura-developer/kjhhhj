package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerPlatform.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerPlatform.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerPlatform.repository.CompanyCustomerPlatformRepository;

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
public class CompanyCustomerPlatformUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CompanyCustomerPlatformRepository companyCustomerPlatformRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CompanyCustomerPlatformMapStruct companyCustomerPlatformMapStruct;

    public CompanyCustomerPlatformUtil(CompanyCustomerPlatformMapStruct companyCustomerPlatformMapStruct) {
        this.companyCustomerPlatformMapStruct = companyCustomerPlatformMapStruct;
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
    public void setCompanyCustomerPlatformRepository(CompanyCustomerPlatformRepository companyCustomerPlatformRepository) {
        this.companyCustomerPlatformRepository = companyCustomerPlatformRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    private List<String> listingDefaultFields(Headers headers) {

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("ccp.company_customer_platform_id");
        fields.add("ccp.company_customer_platform_code");
        fields.add("COALESCE(ccpt.customer_platform_title, ccp.customer_platform_title) as customer_platform_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanyCustomerPlatformFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();

        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("customerPlatformTitle", filterDto != null ? filterDto.customerPlatformTitle() : null);

        filter.put("excludeCompanyCustomerPlatformIds", filterDto != null && filterDto.excludeCompanyCustomerPlatformIds() != null ? filterDto.excludeCompanyCustomerPlatformIds() : new ArrayList<>());
        filter.put("companyCustomerPlatformCodes", filterDto != null && filterDto.companyCustomerPlatformCodes() != null ? filterDto.companyCustomerPlatformCodes() : new ArrayList<>());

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
                            fields.add("cpn.company_code");
                            fields.add("COALESCE(cpnt.company_title, cpn.company_title) as company_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when ccp.active_at <= now() and (ccp.expire_at > now() or ccp.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("ccp.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(ccp.created_by) as ccp_created_by");
                            fields.add("(ccpcrb.username) as ccp_created_by_username");
                            fields.add("(ccpcrb.full_name) as ccp_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ccp.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ccp_created_at");
                            } else {
                                fields.add("(ccp.created_at) as ccp_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(ccp.created_by) as ccp_created_by");
                            fields.add("(ccpcrb.username) as ccp_created_by_username");
                            fields.add("(ccpcrb.full_name) as ccp_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ccp.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ccp_created_at");
                            } else {
                                fields.add("(ccp.created_at) as ccp_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(ccp.updated_by) as ccp_updated_by");
                            fields.add("(ccpupb.username) as ccp_updated_by_username");
                            fields.add("(ccpupb.full_name) as ccp_updated_by_full_name");
                            fields.add("(ccp.updated_at) as ccp_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(ccp.updated_by) as ccp_updated_by");
                            fields.add("(ccpupb.username) as ccp_updated_by_username");
                            fields.add("(ccpupb.full_name) as ccp_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(ccp.updated_at) as ccp_updated_at");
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

                    case "companyCustomerPlatformCode":
                        sort.put("field", "ccp.company_customer_platform_code");
                        sortFields.add(sort);
                        break;

                    case "customerPlatformTitle":
                        sort.put("field", "ccp.customer_platform_title");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "ccp.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "ccp.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "ccp.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "ccp.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCompanyCustomerPlatformId(Headers headers, UUID companyCustomerPlatformId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("company_customer_platform as ccp");
        sql.LEFT_OUTER_JOIN("company_customer_platform_title as ccpt on ccpt.company_customer_platform_id = ccp.company_customer_platform_id and ccpt.lang = '"+ headers.getLanguage() +"' and ccpt.enable_status = 1 and ccpt.deleted_status = 0");

        sql.WHERE("ccp.company_customer_platform_id" + appUtil.uuidToStringWithQuote(companyCustomerPlatformId));
        sql.WHERE("ccp.deleted_status = 0");

        sql.SELECT("ccp.company_customer_platform_id");
        sql.SELECT("ccp.company_customer_platform_code");
        sql.SELECT("COALESCE(ccpt.customer_platform_title, ccp.customer_platform_title) as customer_platform_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("companyCustomerPlatformId", appUtil.hasColumn(rs, "company_customer_platform_id"));
            objMap.put("companyCustomerPlatformCode", appUtil.hasColumn(rs, "company_customer_platform_code"));
            objMap.put("customerPlatformTitle", appUtil.hasColumn(rs, "customer_platform_title_lang"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMPANY_CUSTOMER_PLATFORM_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public CompanyCustomerPlatform companyCustomerPlatformCreateDtoToCompanyCustomerPlatform(CompanyCustomerPlatformCreateDto createDto){

        return companyCustomerPlatformMapStruct.companyCustomerPlatformCreateDtoToCompanyCustomerPlatform(createDto);
    }

    public CompanyCustomerPlatform companyCustomerPlatformUpdateDtoToCompanyCustomerPlatform(CompanyCustomerPlatformUpdateDto updateDto){

        return companyCustomerPlatformMapStruct.companyCustomerPlatformUpdateDtoToCompanyCustomerPlatform(updateDto);
    }

    public void createValidation(Headers headers, CompanyCustomerPlatformCreateDto companyCustomerPlatformCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanyCustomerPlatformUpdateDto companyCustomerPlatformUpdateDto){
        //LOGIC HERE
    }
    public CompanyCustomerPlatform data(Headers headers, CompanyCustomerPlatform companyCustomerPlatform, Integer updateStatus){

        CompanyCustomerPlatform data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


