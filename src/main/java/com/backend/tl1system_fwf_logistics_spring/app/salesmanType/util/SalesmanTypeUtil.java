package com.backend.tl1system_fwf_logistics_spring.app.salesmanType.util;

import com.backend.tl1system_fwf_logistics_spring.app.salesmanType.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanType.repository.SalesmanTypeRepository;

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
public class SalesmanTypeUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private SalesmanTypeRepository salesmanTypeRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final SalesmanTypeMapStruct salesmanTypeMapStruct;

    public SalesmanTypeUtil(SalesmanTypeMapStruct salesmanTypeMapStruct) {
        this.salesmanTypeMapStruct = salesmanTypeMapStruct;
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
    public void setSalesmanTypeRepository(SalesmanTypeRepository salesmanTypeRepository) {
        this.salesmanTypeRepository = salesmanTypeRepository;
    }

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }


    private List<String> listingDefaultFields(Headers headers) {

        List<String> fields = new ArrayList<>();

        fields.add("slmt.salesman_type_id");
        fields.add("slmt.salesman_type_code");
        fields.add("COALESCE(slmtt.salesman_type_title, slmt.salesman_type_title) as salesman_type_title_lang");

        return fields;
    }

    private List<String> listingAllFields(Headers headers) {

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }


    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, SalesmanTypeFilterDto filterDto) {

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("salesmanTypeCodes", filterDto != null && filterDto.salesmanTypeCodes() != null ? filterDto.salesmanTypeCodes() : new ArrayList<>());
        filter.put("salesmanTypeTitle", filterDto != null ? filterDto.salesmanTypeTitle() : null);

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 251) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    public List<String> generateListingFields(Headers headers, List<String> requestFields, List<Map<String, String>> sorting, Integer convertTimezoneStatus) {

        List<String> fields = new ArrayList<>();
        List<String> fieldGenerated = new ArrayList<>();

        // Default Field
        fields = listingDefaultFields(headers);

        if (requestFields != null) {

            if (requestFields.size() == 1 && requestFields.get(0).equals("*")) {

                fields = listingAllFields(headers);

            } else {

                if (sorting != null) {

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
                                    "       when slmt.active_at <= now() and (slmt.expire_at > now() or slmt.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("slmt.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(slmt.created_by) as slmt_created_by");
                            fields.add("(slmtcrb.username) as slmt_created_by_username");
                            fields.add("(slmtcrb.full_name) as slmt_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((slmt.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as slmt_created_at");
                            } else {
                                fields.add("(slmt.created_at) as slmt_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(slmt.created_by) as slmt_created_by");
                            fields.add("(slmtcrb.username) as slmt_created_by_username");
                            fields.add("(slmtcrb.full_name) as slmt_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((slmt.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as slmt_created_at");
                            } else {
                                fields.add("(slmt.created_at) as slmt_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(slmt.updated_by) as slmt_updated_by");
                            fields.add("(slmtupb.username) as slmt_updated_by_username");
                            fields.add("(slmtupb.full_name) as slmt_updated_by_full_name");
                            fields.add("(slmt.updated_at) as slmt_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(slmt.updated_by) as slmt_updated_by");
                            fields.add("(slmtupb.username) as slmt_updated_by_username");
                            fields.add("(slmtupb.full_name) as slmt_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(slmt.updated_at) as slmt_updated_at");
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


    public List<Map<String, String>> generateListingSorting(List<Map<String, String>> sorting) {

        List<Map<String, String>> sortFields = new ArrayList<>();

        if (sorting != null) {

            for (Map<String, String> sort : sorting) {

                switch (sort.get("field")) {

                    case "salesmanTypeTitle":
                        sort.put("field", "salesman_type_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "slmt.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "slmt.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "slmt.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "slmt.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionBySalesmanTypeId(Headers headers, UUID salesmanTypeId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("salesman_type as slmt");
        sql.LEFT_OUTER_JOIN("salesman_type_title as slmtt on slmtt.salesman_type_id = slmt.salesman_type_id and slmtt.lang = '" + headers.getLanguage() + "' and slmtt.enable_status = 1 and slmtt.deleted_status = 0");
        sql.WHERE("slmt.salesman_type_id" + appUtil.uuidToStringWithQuote(salesmanTypeId));
        sql.AND();
        sql.WHERE("slmt.deleted_status = 0");
        sql.SELECT("slmt.salesman_type_id");
        sql.SELECT("slmt.salesman_type_code");
        sql.SELECT("COALESCE(slmtt.salesman_type_title, slmt.salesman_type_title) as salesman_type_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("salesmanTypeId", appUtil.hasColumn(rs, "salesman_type_id"));
            objMap.put("salesmanTypeCode", appUtil.hasColumn(rs, "salesman_type_code"));
            objMap.put("salesmanTypeTitle", appUtil.hasColumn(rs, "salesman_type_title_lang"));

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

    public SalesmanType salesmanTypeCreateDtoToSalesmanType(SalesmanTypeCreateDto createDto) {

        return salesmanTypeMapStruct.salesmanTypeCreateDtoToSalesmanType(createDto);
    }

    public SalesmanType salesmanTypeUpdateDtoToSalesmanType(SalesmanTypeUpdateDto updateDto) {

        return salesmanTypeMapStruct.salesmanTypeUpdateDtoToSalesmanType(updateDto);
    }

    public void createValidation(Headers headers, SalesmanTypeCreateDto salesmanTypeCreateDto) {
        //LOGIC HERE
    }

    public void updateValidation(Headers headers, SalesmanTypeUpdateDto salesmanTypeUpdateDto) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        SalesmanType salesmanType = salesmanTypeRepository.findBySalesmanTypeId(salesmanTypeUpdateDto.salesmanTypeId());

        if (salesmanType == null) {

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SALESMAN_TYPE_ID_NOT_FOUND");
        }
        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public SalesmanType data(Headers headers, SalesmanType salesmanType, Integer updateStatus) {

        SalesmanType data = null;

        if (updateStatus == 0) {

            data = new SalesmanType();
            data.setSalesmanTypeCode(salesmanType.getSalesmanTypeCode().strAccept(36));
            data.setCompany(headers.getCompany());

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        } else {

            data = salesmanTypeRepository.findBySalesmanTypeId(salesmanType.getSalesmanTypeId());

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setSalesmanTypeTitle(salesmanType.getSalesmanTypeTitle().strAccept(100));
        data.setActiveAt(salesmanType.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), salesmanType.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(salesmanType.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), salesmanType.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(salesmanType.getEnableStatus() != null ? salesmanType.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


