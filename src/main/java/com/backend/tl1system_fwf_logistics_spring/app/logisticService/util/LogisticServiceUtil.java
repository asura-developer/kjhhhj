package com.backend.tl1system_fwf_logistics_spring.app.logisticService.util;

import com.backend.tl1system_fwf_logistics_spring.app.logisticService.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.logisticService.repository.LogisticServiceRepository;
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

import java.util.*;

@Component
public class LogisticServiceUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private LogisticServiceRepository logisticServiceRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private LogisticServiceMapStruct logisticServiceMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setLogisticServiceRepository(LogisticServiceRepository logisticServiceRepository) {
        this.logisticServiceRepository = logisticServiceRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setLogisticServiceMapStruct(LogisticServiceMapStruct logisticServiceMapStruct) {
        this.logisticServiceMapStruct = logisticServiceMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("lgs.logistics_service_id");
        fields.add("lgs.logistics_service_code");
        fields.add("COALESCE(lgst.logistics_service_title, lgs.logistics_service_title) as logistics_service_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, LogisticServiceFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("logisticsServiceCodes", filterDto != null && filterDto.logisticServiceCodes() != null ? filterDto.logisticServiceCodes() : new ArrayList<>());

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
                                    "       when lgs.active_at <= now() and (lgs.expire_at > now() or lgs.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("lgs.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(lgs.created_by) as lgs_created_by");
                            fields.add("(lgscrb.username) as lgs_created_by_username");
                            fields.add("(lgscrb.full_name) as lgs_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((lgs.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as lgs_created_at");
                            }
                            else {
                                fields.add("(lgs.created_at) as lgs_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(lgs.created_by) as lgs_created_by");
                            fields.add("(lgscrb.username) as lgs_created_by_username");
                            fields.add("(lgscrb.full_name) as lgs_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((lgs.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as lgs_created_at");
                            }
                            else {
                                fields.add("(lgs.created_at) as lgs_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(lgs.updated_by) as lgs_updated_by");
                            fields.add("(lgsupb.username) as lgs_updated_by_username");
                            fields.add("(lgsupb.full_name) as lgs_updated_by_full_name");
                            fields.add("(lgs.updated_at) as lgs_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(lgs.updated_by) as lgs_updated_by");
                            fields.add("(lgsupb.username) as lgs_updated_by_username");
                            fields.add("(lgsupb.full_name) as lgs_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(lgs.updated_at) as lgs_updated_at");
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

                    case "logisticsServiceCode":
                        sort.put("field", "lgs.logistics_service_code");
                        sortFields.add(sort);
                        break;

                    case "logisticsServiceTitle":
                        sort.put("field", "COALESCE(lgst.logistics_service_title, lgs.logistics_service_title)");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "lgs.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "lgs.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "lgs.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "lgs.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByLogisticServiceId(Headers headers, UUID logisticServiceId, Boolean isCheckedExist) {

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

    public LogisticService logisticServiceCreateDtoToLogisticService(LogisticServiceCreateDto createDto){

        return logisticServiceMapStruct.logisticServiceCreateDtoToLogisticService(createDto);
    }

    public LogisticService logisticServiceUpdateDtoToLogisticService(LogisticServiceUpdateDto updateDto){

        return logisticServiceMapStruct.logisticServiceUpdateDtoToLogisticService(updateDto);
    }

    public void createValidation(Headers headers, LogisticServiceCreateDto logisticServiceCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, LogisticServiceUpdateDto logisticServiceUpdateDto){
        //LOGIC HERE
    }
    public LogisticService data(Headers headers, LogisticService logisticService, Integer updateStatus){

        LogisticService data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


