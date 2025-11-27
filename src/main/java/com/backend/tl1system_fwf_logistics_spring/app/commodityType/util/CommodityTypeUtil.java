package com.backend.tl1system_fwf_logistics_spring.app.commodityType.util;

import com.backend.tl1system_fwf_logistics_spring.app.commodityType.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.commodityType.repository.CommodityTypeRepository;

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
public class CommodityTypeUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CommodityTypeRepository commodityTypeRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CommodityTypeMapStruct commodityTypeMapStruct;

    public CommodityTypeUtil(CommodityTypeMapStruct commodityTypeMapStruct) {
        this.commodityTypeMapStruct = commodityTypeMapStruct;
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
    public void setCommodityTypeRepository(CommodityTypeRepository commodityTypeRepository) {
        this.commodityTypeRepository = commodityTypeRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }



    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields.add("cmt.commodity_type_id");
        fields.add("cmt.commodity_type_code");
        fields.add("COALESCE(ctt.commodity_type_title, cmt.commodity_type_title) as commodity_type_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }


    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CommodityTypeFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("commodityTypeCodes", filterDto != null && filterDto.commodityTypeCodes() != null ? filterDto.commodityTypeCodes() : new ArrayList<>());
        filter.put("commodityTypeTitle", filterDto != null ? filterDto.commodityTypeTitle() : null);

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

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when cmt.active_at <= now() and (cmt.expire_at > now() or cmt.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cmt.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(cmt.created_by) as cmt_created_by");
                            fields.add("(cmtcrb.username) as cmt_created_by_username");
                            fields.add("(cmtcrb.full_name) as cmt_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cmt.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cmt_created_at");
                            }
                            else {
                                fields.add("(cmt.created_at) as cmt_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cmt.created_by) as cmt_created_by");
                            fields.add("(cmtcrb.username) as cmt_created_by_username");
                            fields.add("(cmtcrb.full_name) as cmt_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cmt.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cmt_created_at");
                            }
                            else {
                                fields.add("(cmt.created_at) as cmt_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cmt.updated_by) as cmt_updated_by");
                            fields.add("(cmtupb.username) as cmt_updated_by_username");
                            fields.add("(cmtupb.full_name) as cmt_updated_by_full_name");
                            fields.add("(cmt.updated_at) as cmt_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cmt.updated_by) as cmt_updated_by");
                            fields.add("(cmtupb.username) as cmt_updated_by_username");
                            fields.add("(cmtupb.full_name) as cmt_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cmt.updated_at) as cmt_updated_at");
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

                    case "commodityTypeTitle":
                        sort.put("field", "commodity_type_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "cmt.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cmt.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cmt.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cmt.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }

    public Map<String, Object> getSelectionByCommodityTypeId(Headers headers, UUID commodityTypeId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("commodity_type as cmt");
        sql.LEFT_OUTER_JOIN("commodity_type_title as ctt on ctt.commodity_type_id = cmt.commodity_type_id and ctt.lang = '"+ headers.getLanguage() +"' and ctt.enable_status = 1 and ctt.deleted_status = 0");

        sql.WHERE("cmt.commodity_type_id" + appUtil.uuidToStringWithQuote(commodityTypeId));

        sql.AND();
        sql.WHERE("cmt.deleted_status = 0");

        sql.SELECT("cmt.commodity_type_id");
        sql.SELECT("cmt.commodity_type_code");
        sql.SELECT("COALESCE(ctt.commodity_type_title, cmt.commodity_type_title) as commodity_type_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("commodityTypeId", appUtil.hasColumn(rs, "commodity_type_id"));
            objMap.put("commodityTypeCode", appUtil.hasColumn(rs, "commodity_type_code"));
            objMap.put("commodityTypeTitle", appUtil.hasColumn(rs, "commodity_type_title_lang"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMMODITY_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public CommodityType commodityTypeCreateDtoToCommodityType(CommodityTypeCreateDto createDto){

        return commodityTypeMapStruct.commodityTypeCreateDtoToCommodityType(createDto);
    }

    public CommodityType commodityTypeUpdateDtoToCommodityType(CommodityTypeUpdateDto updateDto){

        return commodityTypeMapStruct.commodityTypeUpdateDtoToCommodityType(updateDto);
    }

    public void createValidation(Headers headers, CommodityTypeCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        CommodityType commodityType = commodityTypeRepository.findByCommodityTypeCode(createDto.commodityTypeCode());

        if (commodityType != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMMODITY_TYPE_CODE_ALREADY_EXIST") + " :(" + createDto.commodityTypeCode() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }
    }
    public void updateValidation(Headers headers, CommodityTypeUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        CommodityType commodityType = commodityTypeRepository.findByCommodityTypeId(updateDto.commodityTypeId());

        if (commodityType == null){

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMMODITY_TYPE_ID_NOT_FOUND") + " :(" + updateDto.commodityTypeId() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }
    }
    public CommodityType data(Headers headers, CommodityType commodityType, Integer updateStatus){

        CommodityType data = null;

        if (updateStatus == 0){

            data = new CommodityType();

            data.setCommodityTypeCode(commodityType.getCommodityTypeCode().strAccept(36));
            data.setCompany(headers.getCompany());

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {

            data = commodityTypeRepository.findByCommodityTypeId(commodityType.getCommodityTypeId());

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }
        data.setCommodityTypeTitle(commodityType.getCommodityTypeTitle().strAccept(100));

        data.setActiveAt(commodityType.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), commodityType.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(commodityType.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), commodityType.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(commodityType.getEnableStatus() != null ? commodityType.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


