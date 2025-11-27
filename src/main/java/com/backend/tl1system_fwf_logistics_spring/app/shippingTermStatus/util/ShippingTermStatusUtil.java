package com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.util;

import com.backend.tl1system_fwf_logistics_spring.app.shippingTerm.util.ShippingTermUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.repository.ShippingTermStatusRepository;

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
public class ShippingTermStatusUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ShippingTermStatusRepository shippingTermStatusRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ShippingTermStatusMapStruct shippingTermStatusMapStruct;
    private ShippingTermUtil shippingTermUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setShippingTermStatusRepository(ShippingTermStatusRepository shippingTermStatusRepository) {
        this.shippingTermStatusRepository = shippingTermStatusRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setShippingTermStatusMapStruct(ShippingTermStatusMapStruct shippingTermStatusMapStruct) {
        this.shippingTermStatusMapStruct = shippingTermStatusMapStruct;
    }
    @Autowired
    public void setShippingTermUtil(ShippingTermUtil shippingTermUtil) {
        this.shippingTermUtil = shippingTermUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("sts.shipping_term_status_id");
        fields.add("sts.shipping_term_status_code");
        fields.add("sts.shipping_term_status_title");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ShippingTermStatusFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("shippingTermStatusCodes", filterDto != null && filterDto.shippingTermStatusCodes() != null ? filterDto.shippingTermStatusCodes() : new ArrayList<>());
        filter.put("shippingTermStatusTitle", filterDto != null ? filterDto.shippingTermStatusTitle() : null);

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

                        case "shippingTerm":
                            fields.add("shptm.shipping_term_id");
                            fields.add("shptm.shipping_term_code");
                            fields.add("shptm.shipping_term_title");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when sts.active_at <= now() and (sts.expire_at > now() or sts.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("sts.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(sts.created_by) as sts_created_by");
                            fields.add("(stscrb.username) as sts_created_by_username");
                            fields.add("(stscrb.full_name) as sts_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((sts.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as sts_created_at");
                            }
                            else {
                                fields.add("(sts.created_at) as sts_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(sts.created_by) as sts_created_by");
                            fields.add("(stscrb.username) as sts_created_by_username");
                            fields.add("(stscrb.full_name) as sts_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((sts.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as sts_created_at");
                            }
                            else {
                                fields.add("(sts.created_at) as sts_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(sts.updated_by) as sts_updated_by");
                            fields.add("(stsupb.username) as sts_updated_by_username");
                            fields.add("(stsupb.full_name) as sts_updated_by_full_name");
                            fields.add("(sts.updated_at) as sts_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(sts.updated_by) as sts_updated_by");
                            fields.add("(stsupb.username) as sts_updated_by_username");
                            fields.add("(stsupb.full_name) as sts_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(sts.updated_at) as sts_updated_at");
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

                    case "shippingTermStatusCode":
                        sort.put("field", "sts.shipping_term_status_code");
                        sortFields.add(sort);
                        break;

                    case "shippingTermStatusTitle":
                        sort.put("field", "shipping_term_status_title");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "sts.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "sts.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "sts.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "sts.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByShippingTermStatusId(Headers headers, UUID shippingTermStatusId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("shipping_term_status as sts");

        sql.WHERE("sts.shipping_term_status_id" + appUtil.uuidToStringWithQuote(shippingTermStatusId));

        sql.SELECT("sts.shipping_term_status_id");
        sql.SELECT("sts.shipping_term_status_code");
        sql.SELECT("sts.shipping_term_status_title");
        sql.SELECT("sts.shipping_term_id");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("shippingTermStatusId", appUtil.hasColumn(rs, "shipping_term_status_id"));
            objMap.put("shippingTermStatusCode", appUtil.hasColumn(rs, "shipping_term_status_code"));
            objMap.put("shippingTermStatusTitle", appUtil.hasColumn(rs, "shipping_term_status_title"));
            objMap.put("shippingTerm", shippingTermUtil.getSelectionByShippingTermId(headers, (UUID) appUtil.hasColumn(rs, "shipping_term_id"), false));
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

    public ShippingTermStatus shippingTermStatusCreateDtoToShippingTermStatus(ShippingTermStatusCreateDto createDto){

        return shippingTermStatusMapStruct.shippingTermStatusCreateDtoToShippingTermStatus(createDto);
    }

    public ShippingTermStatus shippingTermStatusUpdateDtoToShippingTermStatus(ShippingTermStatusUpdateDto updateDto){

        return shippingTermStatusMapStruct.shippingTermStatusUpdateDtoToShippingTermStatus(updateDto);
    }

    public void createValidation(Headers headers, ShippingTermStatusCreateDto shippingTermStatusCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ShippingTermStatusUpdateDto shippingTermStatusUpdateDto){
        //LOGIC HERE
    }
    public ShippingTermStatus data(Headers headers, ShippingTermStatus shippingTermStatus, Integer updateStatus){

        ShippingTermStatus data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


