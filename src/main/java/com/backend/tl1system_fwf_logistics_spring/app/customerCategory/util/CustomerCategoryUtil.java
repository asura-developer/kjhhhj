package com.backend.tl1system_fwf_logistics_spring.app.customerCategory.util;

import com.backend.tl1system_fwf_logistics_spring.app.customerCategory.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.customerCategory.repository.CustomerCategoryRepository;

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
public class CustomerCategoryUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CustomerCategoryRepository customerCategoryRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CustomerCategoryMapStruct customerCategoryMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setCustomerCategoryRepository(CustomerCategoryRepository customerCategoryRepository) {
        this.customerCategoryRepository = customerCategoryRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCustomerCategoryMapStruct(CustomerCategoryMapStruct customerCategoryMapStruct) {
        this.customerCategoryMapStruct = customerCategoryMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("ccg.customer_category_id");
        fields.add("ccg.customer_category_code");
        fields.add("COALESCE(ccgt.customer_category_title, ccg.customer_category_title) as customer_category_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }


    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CustomerCategoryFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("customerCategoryCodes", filterDto != null && filterDto.customerCategoryCodes() != null ? filterDto.customerCategoryCodes() : new ArrayList<>());
        filter.put("customerCategoryTitle", filterDto != null ? filterDto.customerCategoryTitle(): null);

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 501) ? pageSize : 25));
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

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when ccg.active_at <= now() and (ccg.expire_at > now() or ccg.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("ccg.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(ccg.created_by) as ccg_created_by");
                            fields.add("(ccgcrb.username) as ccg_created_by_username");
                            fields.add("(ccgcrb.full_name) as ccg_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ccg.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ccg_created_at");
                            }
                            else {
                                fields.add("(ccg.created_at) as ccg_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(ccg.created_by) as ccg_created_by");
                            fields.add("(ccgcrb.username) as ccg_created_by_username");
                            fields.add("(ccgcrb.full_name) as ccg_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ccg.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ccg_created_at");
                            }
                            else {
                                fields.add("(ccg.created_at) as ccg_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(ccg.updated_by) as ccg_updated_by");
                            fields.add("(ccgupb.username) as ccg_updated_by_username");
                            fields.add("(ccgupb.full_name) as ccg_updated_by_full_name");
                            fields.add("(ccg.updated_at) as ccg_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(ccg.updated_by) as ccg_updated_by");
                            fields.add("(ccgupb.username) as ccg_updated_by_username");
                            fields.add("(ccgupb.full_name) as ccg_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(ccg.updated_at) as ccg_updated_at");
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

                    case "customerCategoryCode":
                        sort.put("field", "ccg.customer_category_code");
                        sortFields.add(sort);
                        break;

                    case "customerCategoryTitle":
                        sort.put("field", "customer_category_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "ccg.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "ccg.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "ccg.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "ccg.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCustomerCategoryId(Headers headers, UUID customerCategoryId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("customer_category as ccg");
        sql.LEFT_OUTER_JOIN("customer_category_title as ccgt on ccgt.customer_category_id = ccg.customer_category_id and ccgt.lang = '"+ headers.getLanguage() +"' and ccgt.enable_status = 1 and ccgt.deleted_status = 0");

        sql.WHERE("ccg.customer_category_id" + appUtil.uuidToStringWithQuote(customerCategoryId));
        sql.AND();
        sql.WHERE("ccg.deleted_status = 0");

        sql.SELECT("ccg.customer_category_id");
        sql.SELECT("ccg.customer_category_code");
        sql.SELECT("COALESCE(ccgt.customer_category_title, ccg.customer_category_title) as customer_category_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("customerCategoryId", appUtil.hasColumn(rs, "customer_category_id"));
            objMap.put("customerCategoryCode", appUtil.hasColumn(rs, "customer_category_code"));
            objMap.put("customerCategoryTitle", appUtil.hasColumn(rs, "customer_category_title_lang"));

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

    public CustomerCategory customerCategoryCreateDtoToCustomerCategory(CustomerCategoryCreateDto createDto){

        return customerCategoryMapStruct.customerCategoryCreateDtoToCustomerCategory(createDto);
    }

    public CustomerCategory customerCategoryUpdateDtoToCustomerCategory(CustomerCategoryUpdateDto updateDto){

        return customerCategoryMapStruct.customerCategoryUpdateDtoToCustomerCategory(updateDto);
    }

    public void createValidation(Headers headers, CustomerCategoryCreateDto customerCategoryCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CustomerCategoryUpdateDto customerCategoryUpdateDto){
        //LOGIC HERE
    }
    public CustomerCategory data(Headers headers, CustomerCategory customerCategory, Integer updateStatus){

        CustomerCategory data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


