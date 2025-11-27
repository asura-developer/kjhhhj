package com.backend.tl1system_fwf_logistics_spring.app.location.util;

import com.backend.tl1system_fwf_logistics_spring.app.location.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.location.repository.LocationRepository;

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
public class LocationUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private LocationRepository locationRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private LocationMapStruct locationMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setLocationRepository(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setLocationMapStruct(LocationMapStruct locationMapStruct) {
        this.locationMapStruct = locationMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("loc.country_id");
        fields.add("COALESCE(loc.country_title" + language + ", loc.country_title) as country_title_lang");

        fields.add("loc.province_id");
        fields.add("COALESCE(loc.province_title" + language + ", loc.province_title) as province_title_lang");

        fields.add("loc.district_id");
        fields.add("COALESCE(loc.district_title" + language + ", loc.district_title) as district_title_lang");

        fields.add("loc.commune_id");
        fields.add("COALESCE(loc.commune_title" + language + ", loc.commune_title) as commune_title_lang");

        fields.add("loc.village_id");
        fields.add("COALESCE(loc.village_title" + language + ", loc.village_title) as village_title_lang");

        fields.add("CONCAT(" +
                "CASE WHEN COALESCE(loc.village_title" + language + ", loc.village_title) IS NOT NULL THEN CONCAT(COALESCE(loc.village_title" + language + ", loc.village_title), ', ') ELSE '' END, " +
                "CASE WHEN COALESCE(loc.commune_title" + language + ", loc.commune_title) IS NOT NULL THEN CONCAT(COALESCE(loc.commune_title" + language + ", loc.commune_title), ', ') ELSE '' END, " +
                "CASE WHEN COALESCE(loc.district_title" + language + ", loc.district_title) IS NOT NULL THEN CONCAT(COALESCE(loc.district_title" + language + ", loc.district_title), ', ') ELSE '' END, " +
                "CASE WHEN COALESCE(loc.province_title" + language + ", loc.province_title) IS NOT NULL THEN CONCAT(COALESCE(loc.province_title" + language + ", loc.province_title), ', ') ELSE '' END, " +
                "COALESCE(loc.country_title" + language + ", loc.country_title)" +

                ") as display_location_title"
        );

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, LocationFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 251) ? pageSize : 25));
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

                    case "countryTitle":
                        sort.put("field", "country_title_lang");
                        sortFields.add(sort);
                        break;

                    case "provinceTitle":
                        sort.put("field", "province_title_lang");
                        sortFields.add(sort);
                        break;

                    case "districtTitle":
                        sort.put("field", "district_title_lang");
                        sortFields.add(sort);
                        break;

                    case "communeTitle":
                        sort.put("field", "commune_title_lang");
                        sortFields.add(sort);
                        break;

                    case "villageTitle":
                        sort.put("field", "village_title_lang");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByLocationId(Headers headers, UUID locationId, Boolean isCheckedExist) {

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

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public Location locationCreateDtoToLocation(LocationCreateDto createDto){

        return locationMapStruct.locationCreateDtoToLocation(createDto);
    }

    public Location locationUpdateDtoToLocation(LocationUpdateDto updateDto){

        return locationMapStruct.locationUpdateDtoToLocation(updateDto);
    }

    public void createValidation(Headers headers, LocationCreateDto locationCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, LocationUpdateDto locationUpdateDto){
        //LOGIC HERE
    }
    public Location data(Headers headers, Location location, Integer updateStatus){

        Location data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


