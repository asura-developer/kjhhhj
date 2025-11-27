package com.backend.tl1system_fwf_logistics_spring.app.gmtTimezone.util;

import com.backend.tl1system_fwf_logistics_spring.app.gmtTimezone.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.gmtTimezone.repository.GmtTimezoneRepository;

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
public class GmtTimezoneUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private GmtTimezoneRepository gmtTimezoneRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final GmtTimezoneMapStruct gmtTimezoneMapStruct;

    public GmtTimezoneUtil(GmtTimezoneMapStruct gmtTimezoneMapStruct) {
        this.gmtTimezoneMapStruct = gmtTimezoneMapStruct;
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
    public void setGmtTimezoneRepository(GmtTimezoneRepository gmtTimezoneRepository) {
        this.gmtTimezoneRepository = gmtTimezoneRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }



    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("gt.gmt_timezone_id");
        fields.add("gt.country_short_code");
        fields.add("gt.country_name");
        fields.add("gt.timezone");
        fields.add("gt.gmt");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, GmtTimezoneFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
    //    filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("timezone", filterDto != null ? filterDto.timezone() : null);
        filter.put("gmt", filterDto != null ? filterDto.gmt() : null);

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

                    case "timezone":
                        sort.put("field", "gt.timezone");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByGmtTimezoneId(Headers headers, UUID gmtTimezoneId, Boolean isCheckedExist) {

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

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public Map<String, Object> getSelectionByTimezone(Headers headers, String timezone, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("gmt_timezone as gt");

        sql.WHERE("gt.timezone = '" + timezone + "'");

        sql.WHERE("gt.deleted_status = 0");

        sql.SELECT("gt.gmt_timezone_id");
        sql.SELECT("gt.country_short_code");
        sql.SELECT("gt.country_name");
        sql.SELECT("gt.timezone");
        sql.SELECT("gt.gmt");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("gmtTimezoneId", appUtil.hasColumn(rs, "gmt_timezone_id"));
            objMap.put("countryShortCode", appUtil.hasColumn(rs, "country_short_code"));
            objMap.put("countryName", appUtil.hasColumn(rs, "country_name"));
            objMap.put("timezone", appUtil.hasColumn(rs, "timezone"));
            objMap.put("gmt", appUtil.hasColumn(rs, "gmt"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "TIMEZONE_NOT_FOUND");
            }
        }

        return null;
    }

    public GmtTimezone gmtTimezoneCreateDtoToGmtTimezone(GmtTimezoneCreateDto createDto){

        return gmtTimezoneMapStruct.gmtTimezoneCreateDtoToGmtTimezone(createDto);
    }

    public GmtTimezone gmtTimezoneUpdateDtoToGmtTimezone(GmtTimezoneUpdateDto updateDto){

        return gmtTimezoneMapStruct.gmtTimezoneUpdateDtoToGmtTimezone(updateDto);
    }

    public void createValidation(Headers headers, GmtTimezoneCreateDto gmtTimezoneCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, GmtTimezoneUpdateDto gmtTimezoneUpdateDto){
        //LOGIC HERE
    }
    public GmtTimezone data(Headers headers, GmtTimezone gmtTimezone, Integer updateStatus){

        GmtTimezone data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


