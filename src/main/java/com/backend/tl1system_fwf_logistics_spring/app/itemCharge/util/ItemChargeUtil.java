package com.backend.tl1system_fwf_logistics_spring.app.itemCharge.util;

import com.backend.tl1system_fwf_logistics_spring.app.itemCharge.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.itemCharge.repository.ItemChargeRepository;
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
public class ItemChargeUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ItemChargeRepository itemChargeRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ItemChargeMapStruct itemChargeMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setItemChargeRepository(ItemChargeRepository itemChargeRepository) {
        this.itemChargeRepository = itemChargeRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setItemChargeMapStruct(ItemChargeMapStruct itemChargeMapStruct) {
        this.itemChargeMapStruct = itemChargeMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("itc.item_charge_id");
        fields.add("itc.item_charge_code");
        fields.add("COALESCE(itct.item_charge_title, itc.item_charge_title) as item_charge_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ItemChargeFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("itemChargeCodes", filterDto != null && filterDto.itemChargeCodes() != null ? filterDto.itemChargeCodes() : new ArrayList<>());
        filter.put("itemChargeTitle", filterDto != null ? filterDto.itemChargeTitle() : null);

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
                            fields.add("itc.vat_rate");
                            break;

                        case "description":
                            fields.add("itc.description");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when itc.active_at <= now() and (itc.expire_at > now() or itc.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("itc.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(itc.created_by) as itc_created_by");
                            fields.add("(itccrb.username) as itc_created_by_username");
                            fields.add("(itccrb.full_name) as itc_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((itc.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as itc_created_at");
                            } else {
                                fields.add("(itc.created_at) as itc_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(itc.created_by) as itc_created_by");
                            fields.add("(itccrb.username) as itc_created_by_username");
                            fields.add("(itccrb.full_name) as itc_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((itc.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as itc_created_at");
                            } else {
                                fields.add("(itc.created_at) as itc_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(itc.updated_by) as itc_updated_by");
                            fields.add("(itcupb.username) as itc_updated_by_username");
                            fields.add("(itcupb.full_name) as itc_updated_by_full_name");
                            fields.add("(itc.updated_at) as itc_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(itc.updated_by) as itc_updated_by");
                            fields.add("(itcupb.username) as itc_updated_by_username");
                            fields.add("(itcupb.full_name) as itc_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(itc.updated_at) as itc_updated_at");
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

                    case "itemChargeCode":
                        sort.put("field", "itc.item_charge_code");
                        sortFields.add(sort);
                        break;

                    case "itemChargeTitle":
                        sort.put("field", "item_charge_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "itc.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "itc.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "itc.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "itc.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByItemChargeId(Headers headers, UUID itemChargeId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("item_charge as itc");
        sql.LEFT_OUTER_JOIN("item_charge_title as itct on itct.item_charge_id = itc.item_charge_id and itct.lang = '"+ headers.getLanguage() +"' and itct.enable_status = 1 and itct.deleted_status = 0");

        sql.WHERE("itc.item_charge_id" + appUtil.uuidToStringWithQuote(itemChargeId));

        sql.SELECT("itc.item_charge_id");
        sql.SELECT("itc.item_charge_code");
        sql.SELECT("COALESCE(itct.item_charge_title, itc.item_charge_title) as item_charge_title_lang");


        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {
            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("itemChargeTypeId", appUtil.hasColumn(rs, "item_charge_id"));
            objMap.put("itemChargeCode", appUtil.hasColumn(rs, "item_charge_code"));
            objMap.put("itemChargeTitle", appUtil.hasColumn(rs, "item_charge_title_lang"));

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

    public ItemCharge itemChargeCreateDtoToItemCharge(ItemChargeCreateDto createDto){

        return itemChargeMapStruct.itemChargeCreateDtoToItemCharge(createDto);
    }

    public ItemCharge itemChargeUpdateDtoToItemCharge(ItemChargeUpdateDto updateDto){

        return itemChargeMapStruct.itemChargeUpdateDtoToItemCharge(updateDto);
    }

    public void createValidation(Headers headers, ItemChargeCreateDto itemChargeCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ItemChargeUpdateDto itemChargeUpdateDto){
        //LOGIC HERE
    }
    public ItemCharge data(Headers headers, ItemCharge itemCharge, Integer updateStatus){

        ItemCharge data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


