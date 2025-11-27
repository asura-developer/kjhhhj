package com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.util;

import com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.repository.ChargeableOptionRepository;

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
public class ChargeableOptionUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ChargeableOptionRepository chargeableOptionRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ChargeableOptionMapStruct chargeableOptionMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setChargeableOptionRepository(ChargeableOptionRepository chargeableOptionRepository) {
        this.chargeableOptionRepository = chargeableOptionRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setChargeableOptionMapStruct(ChargeableOptionMapStruct chargeableOptionMapStruct) {
        this.chargeableOptionMapStruct = chargeableOptionMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("chb.chargeable_option_id");
        fields.add("chb.chargeable_option_code");
        fields.add("COALESCE(chbt.chargeable_option_title, chb.chargeable_option_title) as chargeable_option_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ChargeableOptionFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("chargeableOptionCodes", filterDto != null && filterDto.chargeableOptionCodes() != null ? filterDto.chargeableOptionCodes() : new ArrayList<>());
        filter.put("chargeableOptionTitle", filterDto != null ? filterDto.chargeableOptionTitle() : null);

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
                                    "       when chb.active_at <= now() and (chb.expire_at > now() or chb.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("chb.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(chb.created_by) as chb_created_by");
                            fields.add("(chbcrb.username) as chb_created_by_username");
                            fields.add("(chbcrb.full_name) as chb_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((chb.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as chb_created_at");
                            }
                            else {
                                fields.add("(chb.created_at) as chb_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(chb.created_by) as chb_created_by");
                            fields.add("(chbcrb.username) as chb_created_by_username");
                            fields.add("(chbcrb.full_name) as chb_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((chb.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as chb_created_at");
                            }
                            else {
                                fields.add("(chb.created_at) as chb_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(chb.updated_by) as chb_updated_by");
                            fields.add("(chbupb.username) as chb_updated_by_username");
                            fields.add("(chbupb.full_name) as chb_updated_by_full_name");
                            fields.add("(chb.updated_at) as chb_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(chb.updated_by) as chb_updated_by");
                            fields.add("(chbupb.username) as chb_updated_by_username");
                            fields.add("(chbupb.full_name) as chb_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(chb.updated_at) as chb_updated_at");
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

                    case "chargeableOptionCode":
                        sort.put("field", "chb.chargeable_option_code");
                        sortFields.add(sort);
                        break;

                    case "chargeableOptionTitle":
                        sort.put("field", "chargeable_option_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "chb.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "chb.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "chb.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "chb.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByChargeableOptionId(Headers headers, UUID chargeableOptionId, Boolean isCheckedExist) {


        SQL sql = new SQL();

        sql.FROM("chargeable_option as chb");

        sql.WHERE("chb.chargeable_option_id" + appUtil.uuidToStringWithQuote(chargeableOptionId));

        sql.SELECT("chb.chargeable_option_id");
        sql.SELECT("chb.chargeable_option_code");
        sql.SELECT("chb.chargeable_option_title");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("chargeableOptionId", appUtil.hasColumn(rs, "chargeable_option_id"));
            objMap.put("chargeableOptionCode", appUtil.hasColumn(rs, "chargeable_option_code"));
            objMap.put("chargeableOptionTitle", appUtil.hasColumn(rs, "chargeable_option_title"));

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

    public ChargeableOption chargeableOptionCreateDtoToChargeableOption(ChargeableOptionCreateDto createDto){

        return chargeableOptionMapStruct.chargeableOptionCreateDtoToChargeableOption(createDto);
    }

    public ChargeableOption chargeableOptionUpdateDtoToChargeableOption(ChargeableOptionUpdateDto updateDto){

        return chargeableOptionMapStruct.chargeableOptionUpdateDtoToChargeableOption(updateDto);
    }

    public void createValidation(Headers headers, ChargeableOptionCreateDto chargeableOptionCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ChargeableOptionUpdateDto chargeableOptionUpdateDto){
        //LOGIC HERE
    }
    public ChargeableOption data(Headers headers, ChargeableOption chargeableOption, Integer updateStatus){

        ChargeableOption data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


