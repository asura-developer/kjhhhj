package com.backend.tl1system_fwf_logistics_spring.app.approachStatus.util;

import com.backend.tl1system_fwf_logistics_spring.app.approachStatus.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.approachStatus.repository.ApproachStatusRepository;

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
public class ApproachStatusUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ApproachStatusRepository approachStatusRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ApproachStatusMapStruct approachStatusMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setApproachStatusRepository(ApproachStatusRepository approachStatusRepository) {
        this.approachStatusRepository = approachStatusRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setApproachStatusMapStruct(ApproachStatusMapStruct approachStatusMapStruct) {
        this.approachStatusMapStruct = approachStatusMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("apr.approach_status_id");
        fields.add("apr.approach_status_code");
        fields.add("COALESCE(aprt.approach_status_title, apr.approach_status_title) as approach_status_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ApproachStatusFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("approachStatusCodes", filterDto != null && filterDto.approachStatusCodes() != null ? filterDto.approachStatusCodes() : new ArrayList<>());
        filter.put("approachStatusTitle", filterDto != null ? filterDto.approachStatusTitle(): null);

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
                                    "       when apr.active_at <= now() and (apr.expire_at > now() or apr.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("apr.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(apr.created_by) as apr_created_by");
                            fields.add("(aprcrb.username) as apr_created_by_username");
                            fields.add("(aprcrb.full_name) as apr_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((apr.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as apr_created_at");
                            }
                            else {
                                fields.add("(apr.created_at) as apr_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(apr.created_by) as apr_created_by");
                            fields.add("(aprcrb.username) as apr_created_by_username");
                            fields.add("(aprcrb.full_name) as apr_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((apr.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as apr_created_at");
                            }
                            else {
                                fields.add("(apr.created_at) as apr_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(apr.updated_by) as apr_updated_by");
                            fields.add("(aprupb.username) as apr_updated_by_username");
                            fields.add("(aprupb.full_name) as apr_updated_by_full_name");
                            fields.add("(apr.updated_at) as apr_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(apr.updated_by) as apr_updated_by");
                            fields.add("(aprupb.username) as apr_updated_by_username");
                            fields.add("(aprupb.full_name) as apr_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(apr.updated_at) as apr_updated_at");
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

                    case "orderLevel":
                        sort.put("field", "apr.order_level");
                        sortFields.add(sort);
                        break;

                    case "approachStatusCode":
                        sort.put("field", "apr.approach_status_code");
                        sortFields.add(sort);
                        break;

                    case "approachStatusTitle":
                        sort.put("field", "approach_status_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "apr.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "apr.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "apr.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "apr.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByApproachStatusId(Headers headers, UUID approachStatusId, Boolean isCheckedExist) {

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

    public ApproachStatus approachStatusCreateDtoToApproachStatus(ApproachStatusCreateDto createDto){

        return approachStatusMapStruct.approachStatusCreateDtoToApproachStatus(createDto);
    }

    public ApproachStatus approachStatusUpdateDtoToApproachStatus(ApproachStatusUpdateDto updateDto){

        return approachStatusMapStruct.approachStatusUpdateDtoToApproachStatus(updateDto);
    }

    public void createValidation(Headers headers, ApproachStatusCreateDto approachStatusCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ApproachStatusUpdateDto approachStatusUpdateDto){
        //LOGIC HERE
    }
    public ApproachStatus data(Headers headers, ApproachStatus approachStatus, Integer updateStatus){

        ApproachStatus data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


