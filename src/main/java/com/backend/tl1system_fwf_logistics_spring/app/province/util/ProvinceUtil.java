package com.backend.tl1system_fwf_logistics_spring.app.province.util;

import com.backend.tl1system_fwf_logistics_spring.app.province.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.province.repository.ProvinceRepository;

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
public class ProvinceUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private ProvinceRepository provinceRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final ProvinceMapStruct provinceMapStruct;

    public ProvinceUtil(ProvinceMapStruct provinceMapStruct) {
        this.provinceMapStruct = provinceMapStruct;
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
    public void setProvinceRepository(ProvinceRepository provinceRepository) {
        this.provinceRepository = provinceRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("prv.province_id");
        fields.add("prv.province_code");
        fields.add("prv.province_short_code");
        fields.add("COALESCE(prvt.province_title, prv.province_title) as province_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ProvinceFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();

        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("provinceTitle", filterDto != null ? filterDto.provinceTitle() : null);
        filter.put("provinceCodes", filterDto != null && filterDto.provinceCodes() != null ? filterDto.provinceCodes() : new ArrayList<>());
        filter.put("provinceShortCodes", filterDto != null && filterDto.provinceShortCodes() != null ? filterDto.provinceShortCodes() : new ArrayList<>());
        filter.put("countryIds", filterDto != null && filterDto.countryIds() != null ? filterDto.countryIds() : new ArrayList<>());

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

                        case "country":
                        case "countryTitle":
                            fields.add("prv.country_id");
                            break;

                        case "provinceTitleNative":
                            fields.add("prv.province_title_native");
                            break;

                        case "provinceTitleGoogle":
                            fields.add("prv.province_title_google");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when prv.active_at <= now() and (prv.expire_at > now() or prv.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("prv.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(prv.created_by) as prv_created_by");
                            fields.add("(prvcrb.username) as prv_created_by_username");
                            fields.add("(prvcrb.full_name) as prv_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((prv.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as prv_created_at");
                            }
                            else {
                                fields.add("(prv.created_at) as prv_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(prv.created_by) as prv_created_by");
                            fields.add("(prvcrb.username) as prv_created_by_username");
                            fields.add("(prvcrb.full_name) as prv_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((prv.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as prv_created_at");
                            }
                            else {
                                fields.add("(prv.created_at) as prv_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(prv.updated_by) as prv_updated_by");
                            fields.add("(prvupb.username) as prv_updated_by_username");
                            fields.add("(prvupb.full_name) as prv_updated_by_full_name");
                            fields.add("(prv.updated_at) as prv_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(prv.updated_by) as prv_updated_by");
                            fields.add("(prvupb.username) as prv_updated_by_username");
                            fields.add("(prvupb.full_name) as prv_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(prv.updated_at) as prv_updated_at");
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

                    case "provinceCode":
                        sort.put("field", "prv.province_code");
                        sortFields.add(sort);
                        break;

                    case "provinceShortCode":
                        sort.put("field", "prv.province_short_code");
                        sortFields.add(sort);
                        break;

                    case "provinceTitle":
                        sort.put("field", "prv.province_title");
                        sortFields.add(sort);
                        break;

                    case "provinceTitleNative":
                        sort.put("field", "prv.province_title_native");
                        sortFields.add(sort);
                        break;

                    case "provinceTitleGoogle":
                        sort.put("field", "prv.province_title_google");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "prv.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "prv.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "prv.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "prv.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }

    public Map<String, Object> getSelectionByProvinceId(Headers headers, UUID provinceId, Boolean isCheckedExist){

        String sql = new SQL(){{

            FROM("province as prv");

            LEFT_OUTER_JOIN("province_title as prvt on prvt.province_id = prv.province_id and prvt.lang = '"+ headers.getLanguage() +"' and prvt.enable_status = 1 and prvt.deleted_status = 0");

            WHERE("prv.province_id" + appUtil.uuidToStringWithQuote(provinceId));

            SELECT("prv.province_id");
            SELECT("prv.province_code");
            SELECT("prv.province_short_code");
            SELECT("COALESCE(prvt.province_title, prv.province_title) as province_title_lang");

        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("provinceId", appUtil.hasColumn(rs, "province_id"));
            objMap.put("provinceCode", appUtil.hasColumn(rs, "province_code"));
            objMap.put("provinceShortCode", appUtil.hasColumn(rs, "province_short_code"));
            objMap.put("provinceTitle", appUtil.hasColumn(rs, "province_title_lang"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql, mapper);

        } catch (Exception e) {

            if(isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "PROVINCE_ID_NOT_FOUND");

            }

            return null;
        }
    }

    public Province provinceCreateDtoToProvince(ProvinceCreateDto createDto){

        return provinceMapStruct.provinceCreateDtoToProvince(createDto);
    }

    public Province provinceUpdateDtoToProvince(ProvinceUpdateDto updateDto){

        return provinceMapStruct.provinceUpdateDtoToProvince(updateDto);
    }

    public void createValidation(Headers headers, ProvinceCreateDto provinceCreateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Province provinceCodeExist = provinceRepository.findByProvinceCode(provinceCreateDto.provinceCode());

        if (provinceCodeExist != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PROVINCE_CODE_ALREADY_EXISTS") + " :(" + provinceCreateDto.provinceCode() + ").";
        }

        Province provinceShortCodeExist = provinceRepository.findByProvinceShortCode(provinceCreateDto.provinceShortCode());

        if (provinceShortCodeExist != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PROVINCE_SHORT_CODE_ALREADY_EXISTS") + " :(" + provinceCreateDto.provinceShortCode() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }
    public void updateValidation(Headers headers, ProvinceUpdateDto provinceUpdateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Province province = provinceRepository.findByProvinceId(provinceUpdateDto.provinceId());

        if (province == null){

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PROVINCE_ID_NOT_FOUND") + " :(" + provinceUpdateDto.provinceId() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public Province data(Headers headers, Province province, Integer updateStatus){

        Province data = null;

        if (updateStatus == 0){

            data = new Province();

            data.setProvinceCode(province.getProvinceCode().strAccept(36));
            data.setProvinceShortCode(province.getProvinceShortCode().strAccept(36));

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {

            data = provinceRepository.findByProvinceId(province.getProvinceId());

                data.setUpdatedBy(headers.getOperatedBy());
                data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setCountry(province.getCountry());
        data.setProvinceTitle(province.getProvinceTitle().strAccept(100));
        data.setProvinceTitleNative(province.getProvinceTitleNative().strAccept(100));
        data.setProvinceTitleGoogle(province.getProvinceTitleGoogle().strAccept(100));

        data.setActiveAt(province.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), province.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(province.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), province.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(province.getEnableStatus() != null ? province.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


