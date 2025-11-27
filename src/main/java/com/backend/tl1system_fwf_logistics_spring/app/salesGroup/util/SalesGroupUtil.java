package com.backend.tl1system_fwf_logistics_spring.app.salesGroup.util;

import com.backend.tl1system_fwf_logistics_spring.app.salesGroup.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.salesGroup.repository.SalesGroupRepository;

import com.backend.tl1system_fwf_logistics_spring.app.salesTeam.model.SalesTeam;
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
public class SalesGroupUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private SalesGroupRepository salesGroupRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final SalesGroupMapStruct salesGroupMapStruct;

    public SalesGroupUtil(SalesGroupMapStruct salesGroupMapStruct) {
        this.salesGroupMapStruct = salesGroupMapStruct;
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
    public void setSalesGroupRepository(SalesGroupRepository salesGroupRepository) {
        this.salesGroupRepository = salesGroupRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }



    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields.add("slg.sales_group_id");
        fields.add("slg.sales_group_code");
        fields.add("COALESCE(sgt.sales_group_title, slg.sales_group_title) as sales_group_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }


    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, SalesGroupFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("salesGroupCodes", filterDto != null && filterDto.salesGroupCodes() != null ? filterDto.salesGroupCodes() : new ArrayList<>());
        filter.put("salesGroupTitle", filterDto != null ? filterDto.salesGroupTitle() : null);
        filter.put("excludeSalesGroupIds", filterDto != null && filterDto.excludeSalesGroupIds() != null ? filterDto.excludeSalesGroupIds() : new ArrayList<>());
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
                                    "       when slg.active_at <= now() and (slg.expire_at > now() or slg.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("slg.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(slg.created_by) as slg_created_by");
                            fields.add("(slgcrb.username) as slg_created_by_username");
                            fields.add("(slgcrb.full_name) as slg_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((slg.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as slg_created_at");
                            }
                            else {
                                fields.add("(slg.created_at) as slg_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(slg.created_by) as slg_created_by");
                            fields.add("(slgcrb.username) as slg_created_by_username");
                            fields.add("(slgcrb.full_name) as slg_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((slg.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as slg_created_at");
                            }
                            else {
                                fields.add("(slg.created_at) as slg_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(slg.updated_by) as slg_updated_by");
                            fields.add("(slgupb.username) as slg_updated_by_username");
                            fields.add("(slgupb.full_name) as slg_updated_by_full_name");
                            fields.add("(slg.updated_at) as slg_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(slg.updated_by) as slg_updated_by");
                            fields.add("(slgupb.username) as slg_updated_by_username");
                            fields.add("(slgupb.full_name) as slg_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(slg.updated_at) as slg_updated_at");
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

                    case "salesGroupCode":
                        sort.put("field", "slg.sales_group_code");
                        sortFields.add(sort);
                        break;

                    case "salesGroupTitle":
                        sort.put("field", "sales_group_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "slg.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "slg.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "slg.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "slg.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionBySalesGroupId(Headers headers, UUID salesGroupId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("sales_group as slg");

        sql.LEFT_OUTER_JOIN("sales_group_title as sgt on sgt.sales_group_id = slg.sales_group_id and sgt.lang = '"+ headers.getLanguage() +"' and sgt.enable_status = 1 and sgt.deleted_status = 0");

        sql.WHERE("slg.sales_group_id" + appUtil.uuidToStringWithQuote(salesGroupId));

        sql.AND();
        sql.WHERE("slg.deleted_status = 0");

        sql.SELECT("slg.sales_group_id");
        sql.SELECT("slg.sales_group_code");
        sql.SELECT("COALESCE(sgt.sales_group_title, slg.sales_group_title) as sales_group_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("salesGroupId", appUtil.hasColumn(rs, "sales_group_id"));
            objMap.put("salesGroupCode", appUtil.hasColumn(rs, "sales_group_code"));
            objMap.put("salesGroupTitle", appUtil.hasColumn(rs, "sales_group_title_lang"));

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

    public SalesGroup salesGroupCreateDtoToSalesGroup(SalesGroupCreateDto createDto){

        return salesGroupMapStruct.salesGroupCreateDtoToSalesGroup(createDto);
    }

    public SalesGroup salesGroupUpdateDtoToSalesGroup(SalesGroupUpdateDto updateDto){

        return salesGroupMapStruct.salesGroupUpdateDtoToSalesGroup(updateDto);
    }

    public void createValidation(Headers headers, SalesGroupCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        // CHECK CODE EXIST
        SalesGroup salesGroup = salesGroupRepository.findBySalesGroupCode(createDto.salesGroupCode().trim());

        if(salesGroup != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SALES_GROUP_CODE_ALREADY_EXIST") + " :(" + createDto.salesGroupCode() + ").";
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }
    public void updateValidation(Headers headers, SalesGroupUpdateDto salesGroupUpdateDto){
        //LOGIC HERE
    }
    public SalesGroup data(Headers headers, SalesGroup salesGroup, Integer updateStatus){

        SalesGroup data = null;

        if (updateStatus == 0){

            data = new SalesGroup();

            data.setSalesGroupCode(salesGroup.getSalesGroupCode());

            data.setCompany(headers.getCompany());

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {

            data = salesGroupRepository.findBySalesGroupId(salesGroup.getSalesGroupId());

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setSalesGroupTitle(salesGroup.getSalesGroupTitle().strAccept(100));
        data.setActiveAt(salesGroup.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), salesGroup.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(salesGroup.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), salesGroup.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(salesGroup.getEnableStatus() != null ? salesGroup.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


