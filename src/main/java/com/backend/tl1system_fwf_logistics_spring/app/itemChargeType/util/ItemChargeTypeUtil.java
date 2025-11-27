package com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.util;

import com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.repository.ItemChargeTypeRepository;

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
public class ItemChargeTypeUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ItemChargeTypeRepository itemChargeTypeRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ItemChargeTypeMapStruct itemChargeTypeMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setItemChargeTypeRepository(ItemChargeTypeRepository itemChargeTypeRepository) {
        this.itemChargeTypeRepository = itemChargeTypeRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setItemChargeTypeMapStruct(ItemChargeTypeMapStruct itemChargeTypeMapStruct) {
        this.itemChargeTypeMapStruct = itemChargeTypeMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("ist.item_charge_type_id");
        fields.add("ist.item_charge_type_code");
        fields.add("COALESCE(istt.item_charge_type_title, ist.item_charge_type_title) as item_charge_type_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ItemChargeTypeFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("itemChargeTypeCodes", filterDto != null && filterDto.itemChargeTypeCodes() != null ? filterDto.itemChargeTypeCodes() : new ArrayList<>());
        filter.put("itemChargeTypeTitle", filterDto != null ? filterDto.itemChargeTypeTitle() : null);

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

                        case "vatRate":
                            fields.add("ist.vat_rate");
                            break;

                        case "description":
                            fields.add("ist.description");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when ist.active_at <= now() and (ist.expire_at > now() or ist.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("ist.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(ist.created_by) as ist_created_by");
                            fields.add("(istcrb.username) as ist_created_by_username");
                            fields.add("(istcrb.full_name) as ist_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ist.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ist_created_at");
                            } else {
                                fields.add("(ist.created_at) as ist_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(ist.created_by) as ist_created_by");
                            fields.add("(istcrb.username) as ist_created_by_username");
                            fields.add("(istcrb.full_name) as ist_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ist.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ist_created_at");
                            } else {
                                fields.add("(ist.created_at) as ist_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(ist.updated_by) as ist_updated_by");
                            fields.add("(istupb.username) as ist_updated_by_username");
                            fields.add("(istupb.full_name) as ist_updated_by_full_name");
                            fields.add("(ist.updated_at) as ist_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(ist.updated_by) as ist_updated_by");
                            fields.add("(istupb.username) as ist_updated_by_username");
                            fields.add("(istupb.full_name) as ist_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(ist.updated_at) as ist_updated_at");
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

                    case "itemChargeTypeCode":
                        sort.put("field", "ist.item_charge_type_code");
                        sortFields.add(sort);
                        break;

                    case "itemChargeTypeTitle":
                        sort.put("field", "item_charge_type_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "ist.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "ist.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "ist.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "ist.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByItemChargeTypeId(Headers headers, UUID itemChargeTypeId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("item_charge_type as ist");
        sql.LEFT_OUTER_JOIN("item_charge_type_title as istt on istt.item_charge_type_id = ist.item_charge_type_id and istt.lang = '"+ headers.getLanguage() +"' and istt.enable_status = 1 and istt.deleted_status = 0");

        sql.WHERE("ist.item_charge_type_id" + appUtil.uuidToStringWithQuote(itemChargeTypeId));

        sql.SELECT("ist.item_charge_type_id");
        sql.SELECT("ist.item_charge_type_code");
        sql.SELECT("COALESCE(istt.item_charge_type_title, ist.item_charge_type_title) as item_charge_type_title_lang");


        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {
            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("itemChargeTypeId", appUtil.hasColumn(rs, "item_charge_type_id"));
            objMap.put("itemChargeTypeCode", appUtil.hasColumn(rs, "item_charge_type_code"));
            objMap.put("itemChargeTypeTitle", appUtil.hasColumn(rs, "item_charge_type_title_lang"));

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

    public ItemChargeType itemChargeTypeCreateDtoToItemChargeType(ItemChargeTypeCreateDto createDto){

        return itemChargeTypeMapStruct.itemChargeTypeCreateDtoToItemChargeType(createDto);
    }

    public ItemChargeType itemChargeTypeUpdateDtoToItemChargeType(ItemChargeTypeUpdateDto updateDto){

        return itemChargeTypeMapStruct.itemChargeTypeUpdateDtoToItemChargeType(updateDto);
    }

    public void createValidation(Headers headers, ItemChargeTypeCreateDto itemChargeTypeCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ItemChargeTypeUpdateDto itemChargeTypeUpdateDto){
        //LOGIC HERE
    }
    public ItemChargeType data(Headers headers, ItemChargeType itemChargeType, Integer updateStatus){

        ItemChargeType data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


