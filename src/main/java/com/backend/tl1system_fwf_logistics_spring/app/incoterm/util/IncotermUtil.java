package com.backend.tl1system_fwf_logistics_spring.app.incoterm.util;

import com.backend.tl1system_fwf_logistics_spring.app.incoterm.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.incoterm.repository.IncotermRepository;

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
public class IncotermUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private IncotermRepository incotermRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private IncotermMapStruct incotermMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setIncotermRepository(IncotermRepository incotermRepository) {
        this.incotermRepository = incotermRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setIncotermMapStruct(IncotermMapStruct incotermMapStruct) {
        this.incotermMapStruct = incotermMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("ico.incoterm_id");
        fields.add("ico.incoterm_code");
        fields.add("ico.incoterm_title");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, IncotermFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("incotermCodes", filterDto != null && filterDto.incotermCodes() != null ? filterDto.incotermCodes() : new ArrayList<>());
        filter.put("incotermTitle", filterDto != null ? filterDto.incotermTitle() : null);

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

                        case "description":
                            fields.add("ico.description");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when ico.active_at <= now() and (ico.expire_at > now() or ico.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("ico.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(ico.created_by) as ico_created_by");
                            fields.add("(icocrb.username) as ico_created_by_username");
                            fields.add("(icocrb.full_name) as ico_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ico.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ico_created_at");
                            }
                            else {
                                fields.add("(ico.created_at) as ico_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(ico.created_by) as ico_created_by");
                            fields.add("(icocrb.username) as ico_created_by_username");
                            fields.add("(icocrb.full_name) as ico_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ico.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ico_created_at");
                            }
                            else {
                                fields.add("(ico.created_at) as ico_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(ico.updated_by) as ico_updated_by");
                            fields.add("(icoupb.username) as ico_updated_by_username");
                            fields.add("(icoupb.full_name) as ico_updated_by_full_name");
                            fields.add("(ico.updated_at) as ico_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(ico.updated_by) as ico_updated_by");
                            fields.add("(icoupb.username) as ico_updated_by_username");
                            fields.add("(icoupb.full_name) as ico_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(ico.updated_at) as ico_updated_at");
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

                    case "incotermCode":
                        sort.put("field", "ico.incoterm_code");
                        sortFields.add(sort);
                        break;

                    case "incotermTitle":
                        sort.put("field", "incoterm_title");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "ico.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "ico.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "ico.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "ico.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByIncotermId(Headers headers, UUID incotermId, Boolean isCheckedExist) {

        String language = appUtil.getLanguage(headers);

        SQL sql = new SQL();

        sql.FROM("incoterm as ico");

        sql.WHERE("ico.incoterm_id" + appUtil.uuidToStringWithQuote(incotermId));

        sql.SELECT("ico.incoterm_id");
        sql.SELECT("ico.incoterm_code");
        sql.SELECT("ico.incoterm_title");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("incotermId", appUtil.hasColumn(rs, "incoterm_id"));
            objMap.put("incotermCode", appUtil.hasColumn(rs, "incoterm_code"));
            objMap.put("incotermTitle", appUtil.hasColumn(rs, "incoterm_title"));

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

    public Incoterm incotermCreateDtoToIncoterm(IncotermCreateDto createDto){

        return incotermMapStruct.incotermCreateDtoToIncoterm(createDto);
    }

    public Incoterm incotermUpdateDtoToIncoterm(IncotermUpdateDto updateDto){

        return incotermMapStruct.incotermUpdateDtoToIncoterm(updateDto);
    }

    public void createValidation(Headers headers, IncotermCreateDto incotermCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, IncotermUpdateDto incotermUpdateDto){
        //LOGIC HERE
    }
    public Incoterm data(Headers headers, Incoterm incoterm, Integer updateStatus){

        Incoterm data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


