package com.backend.tl1system_fwf_logistics_spring.app.shippingService.util;

import com.backend.tl1system_fwf_logistics_spring.app.shippingService.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shippingService.repository.ShippingServiceRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shippingServiceMethod.util.ShippingServiceMethodUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Slf4j
@Component
public class ShippingServiceUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ShippingServiceRepository shippingServiceRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ShippingServiceMapStruct shippingServiceMapStruct;
    private ShippingServiceMethodUtil shippingServiceMethodUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setShippingServiceRepository(ShippingServiceRepository shippingServiceRepository) {
        this.shippingServiceRepository = shippingServiceRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setShippingServiceMapStruct(ShippingServiceMapStruct shippingServiceMapStruct) {
        this.shippingServiceMapStruct = shippingServiceMapStruct;
    }
    @Autowired
    public void setShippingServiceMethodUtil(ShippingServiceMethodUtil shippingServiceMethodUtil) {
        this.shippingServiceMethodUtil = shippingServiceMethodUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("ssv.shipping_service_id");
        fields.add("ssv.shipping_service_code");
        fields.add("COALESCE(ssvt.shipping_service_title, ssv.shipping_service_title) as shipping_service_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers) {

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ShippingServiceFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("shippingServiceCodes", filterDto != null && filterDto.shippingServiceCodes() != null ? filterDto.shippingServiceCodes() : new ArrayList<>());
        filter.put("shippingServiceTitle", filterDto != null ? filterDto.shippingServiceTitle() : null);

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

//                            case "serviceStatus":
//                               fields.add("ssv.service_status");
//                               break;

                            case "activeStatus":
                                fields.add("(" +
                                        "   case " +
                                        "       when ssv.active_at <= now() and (ssv.expire_at > now() or ssv.expire_at is null) " +
                                        "           then 1 " +
                                        "       else 0" +
                                        "   end" +
                                        ") as active_status");
                                break;

                            case "enableStatus":
                                fields.add("ssv.enable_status");
                                break;

                            case "createdInfo":
                                fields.add("(ssv.created_by) as ssv_created_by");
                                fields.add("(ssvcrb.username) as ssv_created_by_username");
                                fields.add("(ssvcrb.full_name) as ssv_created_by_full_name");
                                if (convertTimezoneStatus == 1) {
                                    fields.add("(to_char((ssv.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ssv_created_at");
                                }
                                else {
                                    fields.add("(ssv.created_at) as ssv_created_at");
                                }
                                break;

                            case "createdBy":
                                fields.add("(ssv.created_by) as ssv_created_by");
                                fields.add("(ssvcrb.username) as ssv_created_by_username");
                                fields.add("(ssvcrb.full_name) as ssv_created_by_full_name");
                                break;

                            case "createdAt":

                                if (convertTimezoneStatus == 1) {
                                    fields.add("(to_char((ssv.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ssv_created_at");
                                }
                                else {
                                    fields.add("(ssv.created_at) as ssv_created_at");
                                }
                                break;

                            case "updatedInfo":
                                fields.add("(ssv.updated_by) as ssv_updated_by");
                                fields.add("(ssvupb.username) as ssv_updated_by_username");
                                fields.add("(ssvupb.full_name) as ssv_updated_by_full_name");
                                fields.add("(ssv.updated_at) as ssv_updated_at");
                                break;

                            case "updatedBy":
                                fields.add("(ssv.updated_by) as ssv_updated_by");
                                fields.add("(ssvupb.username) as ssv_updated_by_username");
                                fields.add("(ssvupb.full_name) as ssv_updated_by_full_name");
                                break;

                            case "updatedAt":
                                fields.add("(ssv.updated_at) as ssv_updated_at");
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

                    case "shippingServiceCode":
                        sort.put("field", "ssv.shipping_service_code");
                        sortFields.add(sort);
                        break;

                    case "shippingServiceTitle":
                        sort.put("field", "shipping_service_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "ssv.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "ssv.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "ssv.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "ssv.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByShippingServiceId(Headers headers, UUID shippingServiceId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("shipping_service as ssv");

        sql.LEFT_OUTER_JOIN("shipping_service_title as ssvt on ssvt.shipping_service_id = ssv.shipping_service_id and ssvt.lang = '"+ headers.getLanguage() +"' and ssvt.enable_status = 1 and ssvt.deleted_status = 0");

        sql.WHERE("ssv.shipping_service_id" + appUtil.uuidToStringWithQuote(shippingServiceId));

        sql.SELECT("ssv.shipping_service_id");
        sql.SELECT("ssv.shipping_service_code");
        sql.SELECT("COALESCE(ssvt.shipping_service_title, ssv.shipping_service_title) as shipping_service_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("shippingServiceId", appUtil.hasColumn(rs, "shipping_service_id"));
            objMap.put("shippingServiceCode", appUtil.hasColumn(rs, "shipping_service_code"));
            objMap.put("shippingServiceTitle", appUtil.hasColumn(rs, "shipping_service_title_lang"));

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
    public Map<String, Object> getByShippingServiceId(Headers headers, UUID shippingServiceId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("shipping_service as ssv");

        sql.LEFT_OUTER_JOIN("shipping_service_title as ssvt on ssvt.shipping_service_id = ssv.shipping_service_id and ssvt.lang = '"+ headers.getLanguage() +"' and ssvt.enable_status = 1 and ssvt.deleted_status = 0");

        sql.WHERE("ssv.shipping_service_id" + appUtil.uuidToStringWithQuote(shippingServiceId));

        sql.SELECT("ssv.shipping_service_id");
        sql.SELECT("ssv.shipping_service_code");
        sql.SELECT("COALESCE(ssvt.shipping_service_title, ssv.shipping_service_title) as shipping_service_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("shippingServiceId", appUtil.hasColumn(rs, "shipping_service_id"));
            objMap.put("shippingServiceCode", appUtil.hasColumn(rs, "shipping_service_code"));
            objMap.put("shippingServiceTitle", appUtil.hasColumn(rs, "shipping_service_title_lang"));
            objMap.put("shippingServiceMethods", shippingServiceMethodUtil.getSelectionByShippingServiceId(headers, (UUID) appUtil.hasColumn(rs, "shipping_service_id")));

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

    public ShippingService shippingServiceCreateDtoToShippingService(ShippingServiceCreateDto createDto){

        return shippingServiceMapStruct.shippingServiceCreateDtoToShippingService(createDto);
    }

    public ShippingService shippingServiceUpdateDtoToShippingService(ShippingServiceUpdateDto updateDto){

        return shippingServiceMapStruct.shippingServiceUpdateDtoToShippingService(updateDto);
    }

    public void createValidation(Headers headers, ShippingServiceCreateDto createDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ShippingServiceUpdateDto updateDto){
        //LOGIC HERE
    }
    public ShippingService data(Headers headers, ShippingService shippingService, Integer updateStatus){

        ShippingService data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


