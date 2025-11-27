package com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.util;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.repository.ShipmentItemChargeRepository;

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
public class ShipmentItemChargeUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ShipmentItemChargeRepository shipmentItemChargeRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ShipmentItemChargeMapStruct shipmentItemChargeMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setShipmentItemChargeRepository(ShipmentItemChargeRepository shipmentItemChargeRepository) {
        this.shipmentItemChargeRepository = shipmentItemChargeRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setShipmentItemChargeMapStruct(ShipmentItemChargeMapStruct shipmentItemChargeMapStruct) {
        this.shipmentItemChargeMapStruct = shipmentItemChargeMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("sis.shipment_item_charge_id");
        fields.add("sis.item_charge_title");
        fields.add("sis.vat_rate");
        fields.add("sis.vat_amount");
        fields.add("sis.vat_amount_usd");
        fields.add("sis.quantity");
        fields.add("sis.amount");
        fields.add("sis.amount_usd");
        fields.add("sis.total_amount");
        fields.add("sis.total_amount_usd");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ShipmentItemChargeFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("shipmentIds", filterDto != null && filterDto.shipmentIds() != null ? filterDto.shipmentIds() : new ArrayList<>());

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

                        case "currency":
                            fields.add("ccy.currency_id");
                            fields.add("ccy.currency_code");
                            fields.add("ccy.currency_symbol");
                            fields.add("COALESCE(ccyt.currency_title, ccy.currency_title) as currency_title_lang");
                            break;

                        case "itemChargeType":
                            fields.add("ist.item_charge_type_id");
                            fields.add("ist.item_charge_type_code");
                            fields.add("COALESCE(istt.item_charge_type_title, ist.item_charge_type_title) as item_charge_type_title_lang");
                            break;

                        case "companyPaymentMethod":
                            fields.add("cpm.company_payment_method_id");
                            fields.add("spm.system_payment_method_code");
                            fields.add("COALESCE(cpmt.payment_method_title, cpm.payment_method_title) as payment_method_title_lang");
                            break;

                        case "createdInfo":
                            fields.add("(sis.created_by) as sis_created_by");
                            fields.add("(siscrb.username) as sis_created_by_username");
                            fields.add("(siscrb.full_name) as sis_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((sis.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as sis_created_at");
                            }
                            else {
                                fields.add("(sis.created_at) as sis_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(sis.created_by) as sis_created_by");
                            fields.add("(siscrb.username) as sis_created_by_username");
                            fields.add("(siscrb.full_name) as sis_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((sis.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as sis_created_at");
                            }
                            else {
                                fields.add("(sis.created_at) as sis_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(sis.updated_by) as sis_updated_by");
                            fields.add("(sisupb.username) as sis_updated_by_username");
                            fields.add("(sisupb.full_name) as sis_updated_by_full_name");
                            fields.add("(sis.updated_at) as sis_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(sis.updated_by) as sis_updated_by");
                            fields.add("(sisupb.username) as sis_updated_by_username");
                            fields.add("(sisupb.full_name) as sis_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(sis.updated_at) as sis_updated_at");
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

                    case "createdBy":
                        sort.put("field", "sis.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "sis.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "sis.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "sis.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByShipmentItemChargeId(Headers headers, UUID shipmentItemChargeId, Boolean isCheckedExist) {

        String language = appUtil.getLanguage(headers);

        SQL sql = new SQL();

        sql.FROM("");

        sql.WHERE("");

        sql.SELECT("");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();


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

    public ShipmentItemCharge shipmentItemChargeCreateDtoToShipmentItemCharge(ShipmentItemChargeCreateDto createDto){

        return shipmentItemChargeMapStruct.shipmentItemChargeCreateDtoToShipmentItemCharge(createDto);
    }

    public ShipmentItemCharge shipmentItemChargeUpdateDtoToShipmentItemCharge(ShipmentItemChargeUpdateDto updateDto){

        return shipmentItemChargeMapStruct.shipmentItemChargeUpdateDtoToShipmentItemCharge(updateDto);
    }

    public void createValidation(Headers headers, ShipmentItemChargeCreateDto createDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ShipmentItemChargeUpdateDto updateDto){
        //LOGIC HERE
    }
    public ShipmentItemCharge data(Headers headers, ShipmentItemCharge shipmentItemCharge, Integer updateStatus){

        ShipmentItemCharge data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


