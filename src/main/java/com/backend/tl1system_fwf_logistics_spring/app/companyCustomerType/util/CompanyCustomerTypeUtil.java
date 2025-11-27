package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerType.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerType.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerType.repository.CompanyCustomerTypeRepository;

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
public class CompanyCustomerTypeUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CompanyCustomerTypeRepository companyCustomerTypeRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CompanyCustomerTypeMapStruct companyCustomerTypeMapStruct;

    public CompanyCustomerTypeUtil(CompanyCustomerTypeMapStruct companyCustomerTypeMapStruct) {
        this.companyCustomerTypeMapStruct = companyCustomerTypeMapStruct;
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
    public void setCompanyCustomerTypeRepository(CompanyCustomerTypeRepository companyCustomerTypeRepository) {
        this.companyCustomerTypeRepository = companyCustomerTypeRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cct.company_customer_type_id");
        fields.add("sct.system_customer_type_code");
        fields.add("COALESCE(cctt.customer_type_title, cct.customer_type_title) as customer_type_title_lang");

        return fields;
    }

    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanyCustomerTypeFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        filter.put("customerTypeTitle", filterDto != null ? filterDto.customerTypeTitle() : null);

        filter.put("excludeCompanyCustomerTypeIds", filterDto != null && filterDto.excludeCompanyCustomerTypeIds() != null ? filterDto.excludeCompanyCustomerTypeIds() : new ArrayList<>());
        filter.put("companyCustomerTypeCodes", filterDto != null && filterDto.companyCustomerTypeCodes() != null ? filterDto.companyCustomerTypeCodes() : new ArrayList<>());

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
                                    "       when cct.active_at <= now() and (cct.expire_at > now() or cct.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cct.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(cct.created_by) as cct_created_by");
                            fields.add("(cctcrb.username) as cct_created_by_username");
                            fields.add("(cctcrb.full_name) as cct_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cct.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cct_created_at");
                            } else {
                                fields.add("(cct.created_at) as cct_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cct.created_by) as cct_created_by");
                            fields.add("(cctcrb.username) as cct_created_by_username");
                            fields.add("(cctcrb.full_name) as cct_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cct.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cct_created_at");
                            } else {
                                fields.add("(cct.created_at) as cct_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cct.updated_by) as cct_updated_by");
                            fields.add("(cctupb.username) as cct_updated_by_username");
                            fields.add("(cctupb.full_name) as cct_updated_by_full_name");
                            fields.add("(cct.updated_at) as cct_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cct.updated_by) as cct_updated_by");
                            fields.add("(cctupb.username) as cct_updated_by_username");
                            fields.add("(cctupb.full_name) as cct_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cct.updated_at) as cct_updated_at");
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

                    case "companyCustomerTypeCode":
                        sort.put("field", "cct.company_customer_type_code");
                        sortFields.add(sort);
                        break;

                    case "customerTypeTitle":
                        sort.put("field", "customer_type_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "cct.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cct.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cct.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cct.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCompanyCustomerTypeId(Headers headers, UUID companyCustomerTypeId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("company_customer_type as cct");
        sql.LEFT_OUTER_JOIN("company_customer_type_title as cctt on cctt.company_customer_type_id = cct.company_customer_type_id and cctt.lang = '"+ headers.getLanguage() +"' and cctt.enable_status = 1 and cctt.deleted_status = 0");

        sql.WHERE("cct.company_customer_type_id" + appUtil.uuidToStringWithQuote(companyCustomerTypeId));
        sql.AND();
        sql.WHERE("cct.deleted_status = 0");

        sql.SELECT("cct.company_customer_type_id");
        sql.SELECT("cct.company_customer_type_code");
        sql.SELECT("COALESCE(cctt.customer_type_title, cct.customer_type_title) as customer_type_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("companyCustomerTypeId", appUtil.hasColumn(rs, "company_customer_type_id"));
            objMap.put("companyCustomerTypeCode", appUtil.hasColumn(rs, "company_customer_type_code"));
            objMap.put("customerTypeTitle", appUtil.hasColumn(rs, "customer_type_title_lang"));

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

    public CompanyCustomerType companyCustomerTypeCreateDtoToCompanyCustomerType(CompanyCustomerTypeCreateDto createDto){

        return companyCustomerTypeMapStruct.companyCustomerTypeCreateDtoToCompanyCustomerType(createDto);
    }

    public CompanyCustomerType companyCustomerTypeUpdateDtoToCompanyCustomerType(CompanyCustomerTypeUpdateDto updateDto){

        return companyCustomerTypeMapStruct.companyCustomerTypeUpdateDtoToCompanyCustomerType(updateDto);
    }

    public void createValidation(Headers headers, CompanyCustomerTypeCreateDto companyCustomerTypeCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanyCustomerTypeUpdateDto companyCustomerTypeUpdateDto){
        //LOGIC HERE
    }
    public CompanyCustomerType data(Headers headers, CompanyCustomerType companyCustomerType, Integer updateStatus){

        CompanyCustomerType data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


