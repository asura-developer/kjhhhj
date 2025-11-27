package com.backend.tl1system_fwf_logistics_spring.app.uom.util;

import com.backend.tl1system_fwf_logistics_spring.app.uom.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.uom.repository.UomRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
public class UomUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private UomRepository uomRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private UomMapStruct uomMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setUomRepository(UomRepository uomRepository) {
        this.uomRepository = uomRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setUomMapStruct(UomMapStruct uomMapStruct) {
        this.uomMapStruct = uomMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("uom.uom_id");
        fields.add("uom.uom_code");
        fields.add("COALESCE(uomt.uom_title, uom.uom_title) as uom_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, UomFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("uomCodes", filterDto != null && filterDto.uomCodes() != null ? filterDto.uomCodes() : new ArrayList<>());
        filter.put("uomTitle", filterDto != null ? filterDto.uomTitle() : null);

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

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when uom.active_at <= now() and (uom.expire_at > now() or uom.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("uom.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(uom.created_by) as uom_created_by");
                            fields.add("(uomcrb.username) as uom_created_by_username");
                            fields.add("(uomcrb.full_name) as uom_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((uom.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as uom_created_at");
                            }
                            else {
                                fields.add("(uom.created_at) as uom_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(uom.created_by) as uom_created_by");
                            fields.add("(uomcrb.username) as uom_created_by_username");
                            fields.add("(uomcrb.full_name) as uom_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((uom.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as uom_created_at");
                            }
                            else {
                                fields.add("(uom.created_at) as uom_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(uom.updated_by) as uom_updated_by");
                            fields.add("(uomupb.username) as uom_updated_by_username");
                            fields.add("(uomupb.full_name) as uom_updated_by_full_name");
                            fields.add("(uom.updated_at) as uom_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(uom.updated_by) as uom_updated_by");
                            fields.add("(uomupb.username) as uom_updated_by_username");
                            fields.add("(uomupb.full_name) as uom_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(uom.updated_at) as uom_updated_at");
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

                    case "uomCode":
                        sort.put("field", "uom.uom_code");
                        sortFields.add(sort);
                        break;

                    case "uomTitle":
                        sort.put("field", "uom_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "uom.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "uom.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "uom.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "uom.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }

    public Map<String, Object> getSelectionByUomId(Headers headers, UUID uomId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("uom as uom");

        sql.LEFT_OUTER_JOIN("uom_title as uomt on uomt.uom_id = uom.uom_id and uomt.lang = '" + headers.getLanguage() + "' and uomt.enable_status = 1 and uomt.deleted_status = 0");

        sql.WHERE("uom.uom_id" + appUtil.uuidToStringWithQuote(uomId));

        sql.SELECT("uom.uom_id");
        sql.SELECT("uom.uom_code");
        sql.SELECT("COALESCE(uomt.uom_title, uom.uom_title) as uom_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("uomId", appUtil.hasColumn(rs, "uom_id"));
            objMap.put("uomCode", appUtil.hasColumn(rs, "uom_code"));
            objMap.put("uomTitle", appUtil.hasColumn(rs, "uom_title_lang"));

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

    public Uom uomCreateDtoToUom(UomCreateDto createDto){

        return uomMapStruct.uomCreateDtoToUom(createDto);
    }

    public Uom uomUpdateDtoToUom(UomUpdateDto updateDto){

        return uomMapStruct.uomUpdateDtoToUom(updateDto);
    }

    public void createValidation(Headers headers, UomCreateDto uomCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, UomUpdateDto uomUpdateDto){
        //LOGIC HERE
    }
    public Uom data(Headers headers, Uom uom, Integer updateStatus){

        Uom data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


