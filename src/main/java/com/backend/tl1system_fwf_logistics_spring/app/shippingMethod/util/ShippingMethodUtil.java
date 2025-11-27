package com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.util;

import com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.repository.ShippingMethodRepository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;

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
public class ShippingMethodUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ShippingMethodRepository shippingMethodRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ShippingMethodMapStruct shippingMethodMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setShippingMethodRepository(ShippingMethodRepository shippingMethodRepository) {
        this.shippingMethodRepository = shippingMethodRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setShippingMethodMapStruct(ShippingMethodMapStruct shippingMethodMapStruct) {
        this.shippingMethodMapStruct = shippingMethodMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("shpm.shipping_method_id");
        fields.add("shpm.shipping_method_code");
        fields.add("COALESCE(shpmt.shipping_method_title, shpm.shipping_method_title) as shipping_method_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ShippingMethodFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("includeShippingMethodIds", filterDto != null && filterDto.includeShippingMethodIds() != null ? filterDto.includeShippingMethodIds() : new ArrayList<>());
        filter.put("shippingServiceIds", filterDto != null && filterDto.shippingServiceIds() != null ? filterDto.shippingServiceIds() : new ArrayList<>());
        filter.put("shippingMethodCodes", filterDto != null && filterDto.shippingMethodCodes() != null ? filterDto.shippingMethodCodes() : new ArrayList<>());
        filter.put("shippingMethodTitle", filterDto != null ? filterDto.shippingMethodTitle() : null);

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
                                    "       when shpm.active_at <= now() and (shpm.expire_at > now() or shpm.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("shpm.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(shpm.created_by) as shpm_created_by");
                            fields.add("(shpmcrb.username) as shpm_created_by_username");
                            fields.add("(shpmcrb.full_name) as shpm_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((shpm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as shpm_created_at");
                            }
                            else {
                                fields.add("(shpm.created_at) as shpm_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(shpm.created_by) as shpm_created_by");
                            fields.add("(shpmcrb.username) as shpm_created_by_username");
                            fields.add("(shpmcrb.full_name) as shpm_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((shpm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as shpm_created_at");
                            }
                            else {
                                fields.add("(shpm.created_at) as shpm_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(shpm.updated_by) as shpm_updated_by");
                            fields.add("(shpmupb.username) as shpm_updated_by_username");
                            fields.add("(shpmupb.full_name) as shpm_updated_by_full_name");
                            fields.add("(shpm.updated_at) as shpm_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(shpm.updated_by) as shpm_updated_by");
                            fields.add("(shpmupb.username) as shpm_updated_by_username");
                            fields.add("(shpmupb.full_name) as shpm_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(shpm.updated_at) as shpm_updated_at");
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

                    case "shippingMethodCode":
                        sort.put("field", "shpm.shipping_method_code");
                        sortFields.add(sort);
                        break;

                    case "shippingMethodTitle":
                        sort.put("field", "shipping_method_title_lang");
                        sortFields.add(sort);
                        break;

                    case "orderLevel":
                        sort.put("field", "shpm.order_level");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "shpm.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "shpm.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "shpm.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "shpm.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByShippingMethodId(Headers headers, UUID shippingMethodId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("shipping_method as shpm");

        sql.LEFT_OUTER_JOIN("shipping_method_title as shpmt on shpmt.shipping_method_id = shpm.shipping_method_id and shpmt.lang = '" + headers.getLanguage() + "' and shpmt.enable_status = 1 and shpmt.deleted_status = 0");

        sql.WHERE("shpm.shipping_method_id" + appUtil.uuidToStringWithQuote(shippingMethodId));

        sql.SELECT("shpm.shipping_method_id");
        sql.SELECT("shpm.shipping_method_code");
        sql.SELECT("COALESCE(shpmt.shipping_method_title, shpm.shipping_method_title) as shipping_method_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("shippingMethodId", appUtil.hasColumn(rs, "shipping_method_id"));
            objMap.put("shippingMethodCode", appUtil.hasColumn(rs, "shipping_method_code"));
            objMap.put("shippingMethodTitle", appUtil.hasColumn(rs, "shipping_method_title_lang"));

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

    public ShippingMethod shippingMethodCreateDtoToShippingMethod(ShippingMethodCreateDto createDto){

        return shippingMethodMapStruct.shippingMethodCreateDtoToShippingMethod(createDto);
    }

    public ShippingMethod shippingMethodUpdateDtoToShippingMethod(ShippingMethodUpdateDto updateDto){

        return shippingMethodMapStruct.shippingMethodUpdateDtoToShippingMethod(updateDto);
    }

    public void createValidation(Headers headers, ShippingMethodCreateDto shippingMethodCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ShippingMethodUpdateDto shippingMethodUpdateDto){
        //LOGIC HERE
    }
    public ShippingMethod data(Headers headers, ShippingMethod shippingMethod, Integer updateStatus){

        ShippingMethod data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


