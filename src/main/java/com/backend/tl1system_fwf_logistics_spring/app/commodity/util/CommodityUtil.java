package com.backend.tl1system_fwf_logistics_spring.app.commodity.util;

import com.backend.tl1system_fwf_logistics_spring.app.commodity.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.commodity.repository.CommodityRepository;

import com.backend.tl1system_fwf_logistics_spring.app.commodityType.model.CommodityType;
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
@ExtensionMethod(Extension.class)
public class CommodityUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CommodityRepository commodityRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CommodityMapStruct commodityMapStruct;

    public CommodityUtil(CommodityMapStruct commodityMapStruct) {
        this.commodityMapStruct = commodityMapStruct;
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
    public void setCommodityRepository(CommodityRepository commodityRepository) {
        this.commodityRepository = commodityRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }



    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields.add("cmd.commodity_id");
        fields.add("cmd.commodity_code");
        fields.add("COALESCE(cmdt.commodity_title, cmd.commodity_title) as commodity_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CommodityFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("commodityTypeIds", filterDto != null && filterDto.commodityTypeIds() != null ? filterDto.commodityTypeIds() : new ArrayList<>());
        filter.put("commodityCodes", filterDto != null && filterDto.commodityCodes() != null ? filterDto.commodityCodes() : new ArrayList<>());
        filter.put("commodityTitle", filterDto != null ? filterDto.commodityTitle() : null);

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

                        case "commodityType":
                            fields.add("cmt.commodity_type_id");
                            fields.add("cmt.commodity_type_code");
                            fields.add("COALESCE(ctt.commodity_type_title, cmt.commodity_type_title) as commodity_type_title_lang");
                            break;

                        case "commodityIconUrl":
                            fields.add("cmd.commodity_icon_url");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when cmd.active_at <= now() and (cmd.expire_at > now() or cmd.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cmd.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(cmd.created_by) as cmd_created_by");
                            fields.add("(cmdcrb.username) as cmd_created_by_username");
                            fields.add("(cmdcrb.full_name) as cmd_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cmd.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cmd_created_at");
                            }
                            else {
                                fields.add("(cmd.created_at) as cmd_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cmd.created_by) as cmd_created_by");
                            fields.add("(cmdcrb.username) as cmd_created_by_username");
                            fields.add("(cmdcrb.full_name) as cmd_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cmd.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cmt_created_at");
                            }
                            else {
                                fields.add("(cmd.created_at) as cmd_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cmd.updated_by) as cmd_updated_by");
                            fields.add("(cmdupb.username) as cmd_updated_by_username");
                            fields.add("(cmdupb.full_name) as cmd_updated_by_full_name");
                            fields.add("(cmd.updated_at) as cmd_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cmd.updated_by) as cmd_updated_by");
                            fields.add("(cmdupb.username) as cmd_updated_by_username");
                            fields.add("(cmdupb.full_name) as cmd_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cmd.updated_at) as cmd_updated_at");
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

                    case "commodityType":
                        sort.put("field", "commodity_type_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "cmd.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cmd.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cmd.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cmd.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCommodityId(Headers headers, UUID commodityId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("commodity as cmd");

        sql.LEFT_OUTER_JOIN("commodity_title as cmdt on cmdt.commodity_id = cmd.commodity_id and cmdt.lang = '"+ headers.getLanguage() +"' and cmdt.enable_status = 1 and cmdt.deleted_status = 0");

        sql.WHERE("cmd.commodity_id" + appUtil.uuidToStringWithQuote(commodityId));

        sql.SELECT("cmd.commodity_id");
        sql.SELECT("cmd.commodity_code");
        sql.SELECT("COALESCE(cmdt.commodity_title, cmd.commodity_title) as commodity_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("commodityId", appUtil.hasColumn(rs, "commodity_id"));
            objMap.put("commodityCode", appUtil.hasColumn(rs, "commodity_code"));
            objMap.put("commodityTitle", appUtil.hasColumn(rs, "commodity_title_lang"));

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

    public Commodity commodityCreateDtoToCommodity(CommodityCreateDto createDto){

        return commodityMapStruct.commodityCreateDtoToCommodity(createDto);
    }

    public Commodity commodityUpdateDtoToCommodity(CommodityUpdateDto updateDto){

        return commodityMapStruct.commodityUpdateDtoToCommodity(updateDto);
    }

    public void createValidation(Headers headers, CommodityCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Commodity commodity = commodityRepository.findByCommodityCode(createDto.commodityCode());

        if (commodity != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMMODITY_CODE_ALREADY_EXIST") + " :(" + createDto.commodityCode() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }
    }
    public void updateValidation(Headers headers, CommodityUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Commodity commodity = commodityRepository.findByCommodityId(updateDto.commodityTypeId());

        if (commodity == null){

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMMODITY_ID_NOT_FOUND") + " :(" + updateDto.commodityId() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }

    }
    public Commodity data(Headers headers, Commodity commodity, Integer updateStatus){

        Commodity data = null;

        if (updateStatus == 0){

            data = new Commodity();

            data.setCommodityCode(commodity.getCommodityCode().strAccept(36));

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {

            data = commodityRepository.findByCommodityId(commodity.getCommodityId());

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setCommodityType(commodity.getCommodityType());
        data.setCommodityTitle(commodity.getCommodityTitle().strAccept(100));
        data.setCommodityIconUrl(commodity.getCommodityIconUrl());

        data.setActiveAt(commodity.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), commodity.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(commodity.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), commodity.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(commodity.getEnableStatus() != null ? commodity.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


