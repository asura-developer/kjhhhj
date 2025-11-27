package com.backend.tl1system_fwf_logistics_spring.app.district.util;

import com.backend.tl1system_fwf_logistics_spring.app.district.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.district.model.DistrictMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.district.repository.DistrictRepository;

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
public class DistrictUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private DistrictRepository districtRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final DistrictMapStruct districtMapStruct;

    public DistrictUtil(DistrictMapStruct districtMapStruct) {
        this.districtMapStruct = districtMapStruct;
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
    public void setDistrictRepository(DistrictRepository districtRepository) {
        this.districtRepository = districtRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("dst.district_id");
        fields.add("dst.district_code");
        fields.add("dst.district_short_code");
        fields.add("COALESCE(dstt.district_title, dst.district_title) as district_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, DistrictFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("districtTitle", filterDto != null ? filterDto.districtTitle() : null);

        filter.put("districtCodes", filterDto != null && filterDto.districtCodes() != null ? filterDto.districtCodes() : new ArrayList<>());
        filter.put("districtShortCodes", filterDto != null && filterDto.districtShortCodes() != null ? filterDto.districtShortCodes() : new ArrayList<>());
        filter.put("countryIds", filterDto != null && filterDto.countryIds() != null ? filterDto.countryIds() : new ArrayList<>());
        filter.put("provinceIds", filterDto != null && filterDto.provinceIds() != null ? filterDto.provinceIds() : new ArrayList<>());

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

                        case "province":
                        case "provinceTitle":
                            fields.add("dst.province_id");
                            break;

                        case "districtTitleNative":
                            fields.add("dst.district_title_native");
                            break;

                        case "districtTitleGoogle":
                            fields.add("dst.district_title_google");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when dst.active_at <= now() and (dst.expire_at > now() or dst.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("dst.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(dst.created_by) as dst_created_by");
                            fields.add("(dstcrb.username) as dst_created_by_username");
                            fields.add("(dstcrb.full_name) as dst_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((dst.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as dst_created_at");
                            }
                            else {
                                fields.add("(dst.created_at) as dst_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(dst.created_by) as dst_created_by");
                            fields.add("(dstcrb.username) as dst_created_by_username");
                            fields.add("(dstcrb.full_name) as dst_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((dst.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as dst_created_at");
                            }
                            else {
                                fields.add("(dst.created_at) as dst_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(dst.updated_by) as dst_updated_by");
                            fields.add("(dstupb.username) as dst_updated_by_username");
                            fields.add("(dstupb.full_name) as dst_updated_by_full_name");
                            fields.add("(dst.updated_at) as dst_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(dst.updated_by) as dst_updated_by");
                            fields.add("(dstupb.username) as dst_updated_by_username");
                            fields.add("(dstupb.full_name) as dst_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(dst.updated_at) as dst_updated_at");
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

                    case "districtCode":
                        sort.put("field", "dst.district_code");
                        sortFields.add(sort);
                        break;

                    case "districtShortCode":
                        sort.put("field", "dst.district_short_code");
                        sortFields.add(sort);
                        break;

                    case "districtTitle":
                        sort.put("field", "dst.district_title");
                        sortFields.add(sort);
                        break;

                    case "districtTitleNative":
                        sort.put("field", "dst.district_title_native");
                        sortFields.add(sort);
                        break;

                    case "districtTitleGoogle":
                        sort.put("field", "dst.district_title_google");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "dst.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "dst.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "dst.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "dst.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }

    public Map<String, Object> getSelectionByDistrictId(Headers headers, UUID provinceId, Boolean isCheckedExist){

        String sql = new SQL(){{

            FROM("district as dst");

            LEFT_OUTER_JOIN("district_title as dstt on dstt.district_id = dst.district_id and dstt.lang = '"+ headers.getLanguage() +"' and dstt.enable_status = 1 and dstt.deleted_status = 0");

            WHERE("dst.district_id" + appUtil.uuidToStringWithQuote(provinceId));

            SELECT("dst.district_id");
            SELECT("dst.district_code");
            SELECT("dst.district_short_code");
            SELECT("COALESCE(dstt.district_title, dst.district_title) as district_title_lang");

        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("districtId", appUtil.hasColumn(rs, "district_id"));
            objMap.put("districtCode", appUtil.hasColumn(rs, "district_code"));
            objMap.put("districtShortCode", appUtil.hasColumn(rs, "district_short_code"));
            objMap.put("districtTitle", appUtil.hasColumn(rs, "district_title_lang"));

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

    public District districtCreateDtoToDistrict(DistrictCreateDto createDto){

        return districtMapStruct.districtCreateDtoToDistrict(createDto);
    }

    public District districtUpdateDtoToDistrict(DistrictUpdateDto updateDto){

        return districtMapStruct.districtUpdateDtoToDistrict(updateDto);
    }

    public void createValidation(Headers headers, DistrictCreateDto districtCreateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        District districtCodeExist = districtRepository.findByDistrictCode(districtCreateDto.districtCode());

        if(districtCodeExist != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DISTRICT_CODE_ALREADY_EXISTS") + " :(" + districtCreateDto.districtCode() + ").";
        }

        District districtShortCodeExist = districtRepository.findByDistrictShortCode(districtCreateDto.districtShortCode());

        if (districtShortCodeExist != null) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DISTRICT_SHORT_CODE_ALREADY_EXISTS") + " :(" + districtCreateDto.districtShortCode() + ").";
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }
    public void updateValidation(Headers headers, DistrictUpdateDto districtUpdateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        District district = districtRepository.findByDistrictId(districtUpdateDto.districtId());

        if(district == null){

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DISTRICT_ID_NOT_FOUND") + " :(" + districtUpdateDto.districtId() + ").";
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public District data(Headers headers, District district, Integer updateStatus){

        District data = null;

        if (updateStatus == 0) {

            data = new District();

            data.setDistrictCode(district.getDistrictCode().strAccept(36));
            data.setDistrictShortCode(district.getDistrictShortCode().strAccept(36));

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {

            data = districtRepository.findByDistrictId(district.getDistrictId());

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }


        data.setProvince(district.getProvince());
        data.setDistrictTitle(district.getDistrictTitle().strAccept(100));
        data.setDistrictTitleNative(district.getDistrictTitleNative().strAccept(100));
        data.setDistrictTitleGoogle(district.getDistrictTitleGoogle().strAccept(100));

        data.setActiveAt(district.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), district.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(district.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), district.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(district.getEnableStatus() != null ? district.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


