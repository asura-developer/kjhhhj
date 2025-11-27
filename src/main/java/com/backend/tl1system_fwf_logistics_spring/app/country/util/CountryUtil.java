package com.backend.tl1system_fwf_logistics_spring.app.country.util;

import com.backend.tl1system_fwf_logistics_spring.app.country.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.country.repository.CountryRepository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.experimental.ExtensionMethod;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Component
@ExtensionMethod({Extension.class})
public class CountryUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CountryRepository countryRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CountryMapStruct countryMapStruct;

    public CountryUtil(CountryMapStruct countryMapStruct) {
        this.countryMapStruct = countryMapStruct;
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
    public void setCountryRepository(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }



    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("ctr.country_id");
        fields.add("ctr.country_code");
        fields.add("ctr.country_short_code");
        fields.add("COALESCE(ctrt.country_title, ctr.country_title) as country_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CountryFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        filter.put("countryCodes", filterDto != null && filterDto.countryCodes() != null ? filterDto.countryCodes() : new ArrayList<>());
        filter.put("countryShortCodes", filterDto != null && filterDto.countryShortCodes() != null ? filterDto.countryShortCodes() : new ArrayList<>());
        filter.put("countryTitle", filterDto != null ? filterDto.countryTitle() : null);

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

                        case "countryTitleNative":
                            fields.add("ctr.country_title_native");
                            break;

                        case "countryTitleGoogle":
                            fields.add("ctr.country_title_google");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when ctr.active_at <= now() and (ctr.expire_at > now() or ctr.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("ctr.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(ctr.created_by) as ctr_created_by");
                            fields.add("(ctrcrb.username) as ctr_created_by_username");
                            fields.add("(ctrcrb.full_name) as ctr_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ctr.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ctr_created_at");
                            }
                            else {
                                fields.add("(ctr.created_at) as ctr_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(ctr.created_by) as ctr_created_by");
                            fields.add("(ctrcrb.username) as ctr_created_by_username");
                            fields.add("(ctrcrb.full_name) as ctr_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ctr.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ctr_created_at");
                            }
                            else {
                                fields.add("(ctr.created_at) as ctr_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(ctr.updated_by) as ctr_updated_by");
                            fields.add("(ctrupb.username) as ctr_updated_by_username");
                            fields.add("(ctrupb.full_name) as ctr_updated_by_full_name");
                            fields.add("(ctr.updated_at) as ctr_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(ctr.updated_by) as ctr_updated_by");
                            fields.add("(ctrupb.username) as ctr_updated_by_username");
                            fields.add("(ctrupb.full_name) as ctr_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(ctr.updated_at) as ctr_updated_at");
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

                    case "countryCode":
                        sort.put("field", "ctr.country_code");
                        sortFields.add(sort);
                        break;

                    case "countryShortCode":
                        sort.put("field", "ctr.country_short_code");
                        sortFields.add(sort);
                        break;

                    case "countryTitle":
                        sort.put("field", "ctr.country_title");
                        sortFields.add(sort);
                        break;

                    case "countryTitleNative":
                        sort.put("field", "ctr.country_title_native");
                        sortFields.add(sort);
                        break;

                    case "countryTitleGoogle":
                        sort.put("field", "ctr.country_title_google");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "ctr.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "ctr.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "ctr.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "ctr.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }

    public Map<String, Object> getSelectionByCountryId(Headers headers, UUID countryId, Boolean isCheckedExist){

        String sql = new SQL(){{

            FROM("country as ctr");

            LEFT_OUTER_JOIN("country_title as ctrt on ctrt.country_id = ctr.country_id and ctrt.lang = '"+ headers.getLanguage() +"' and ctrt.enable_status = 1 and ctrt.deleted_status = 0");

            WHERE("ctr.country_id" + appUtil.uuidToStringWithQuote(countryId));

            SELECT("ctr.country_id");
            SELECT("ctr.country_code");
            SELECT("ctr.country_short_code");
            SELECT("COALESCE(ctrt.country_title, ctr.country_title) as country_title_lang");

        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("countryId", appUtil.hasColumn(rs, "country_id"));
            objMap.put("countryCode", appUtil.hasColumn(rs, "country_code"));
            objMap.put("countryShortCode", appUtil.hasColumn(rs, "country_short_code"));
            objMap.put("countryTitle", appUtil.hasColumn(rs, "country_title_lang"));

            return objMap;

        };

        try {

            return jdbcTemplate.queryForObject(sql, mapper);

        } catch (Exception e) {

            if(isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COUNTRY_ID_NOT_FOUND");

            }
            return null;
        }
    }

    public Country countryCreateDtoToCountry(CountryCreateDto createDto){

        return countryMapStruct.countryCreateDtoToCountry(createDto);
    }

    public Country countryUpdateDtoToCountry(CountryUpdateDto updateDto){

        return countryMapStruct.countryUpdateDtoToCountry(updateDto);
    }

    public void createValidation(Headers headers, CountryCreateDto countryCreateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";


        Country countryCodeExist = countryRepository.findByCountryCode(countryCreateDto.countryCode());

        if (countryCodeExist != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COUNTRY_CODE_ALREADY_EXISTS") + " :(" + countryCreateDto.countryCode() + ").";
        }

        Country countryShortCodeExist = countryRepository.findByCountryShortCode(countryCreateDto.countryShortCode());

        if (countryShortCodeExist != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COUNTRY_SHORT_CODE_ALREADY_EXISTS") + " :(" + countryCreateDto.countryShortCode() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }
    }
    public void updateValidation(Headers headers, CountryUpdateDto countryUpdateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";


        Country country = countryRepository.findByCountryId(countryUpdateDto.countryId());

        if (country == null){

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COUNTRY_ID_NOT_FOUND") + " :(" + countryUpdateDto.countryId() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public Country data(Headers headers, Country country, Integer updateStatus){

        Country data = null;

        if (updateStatus == 0) {

            data = new Country();

            data.setCountryCode(country.getCountryCode().strAccept(36));
            data.setCountryShortCode(country.getCountryShortCode().strAccept(36));

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {

            data = countryRepository.findByCountryId(country.getCountryId());

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setCountryTitle(country.getCountryTitle().strAccept(100));
        data.setCountryTitleNative(country.getCountryTitleNative().strAccept(100));
        data.setCountryTitleGoogle(country.getCountryTitleGoogle().strAccept(100));

        data.setActiveAt(country.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), country.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(country.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), country.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(country.getEnableStatus() != null ? country.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


