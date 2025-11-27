package com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.util;

import com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.util.ChargeableOptionUtil;
import com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.util.ItemChargeTypeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.repository.QuoteItemChargeRepository;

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
public class QuoteItemChargeUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private QuoteItemChargeRepository quoteItemChargeRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private QuoteItemChargeMapStruct quoteItemChargeMapStruct;
    private ItemChargeTypeUtil itemChargeTypeUtil;
    private ChargeableOptionUtil chargeableOptionUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setQuoteItemChargeRepository(QuoteItemChargeRepository quoteItemChargeRepository) {
        this.quoteItemChargeRepository = quoteItemChargeRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setQuoteItemChargeMapStruct(QuoteItemChargeMapStruct quoteItemChargeMapStruct) {
        this.quoteItemChargeMapStruct = quoteItemChargeMapStruct;
    }
    @Autowired
    public void setItemChargeTypeUtil(ItemChargeTypeUtil itemChargeTypeUtil) {
        this.itemChargeTypeUtil = itemChargeTypeUtil;
    }
    @Autowired
    public void setChargeableOptionUtil(ChargeableOptionUtil chargeableOptionUtil) {
        this.chargeableOptionUtil = chargeableOptionUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("qis.quote_item_charge_id");
        fields.add("qis.item_charge_title");
        fields.add("qis.vat_rate");
        fields.add("qis.vat_amount");
        fields.add("qis.vat_amount_usd");
        fields.add("qis.quantity");
        fields.add("qis.amount");
        fields.add("qis.amount_usd");
        fields.add("qis.total_amount");
        fields.add("qis.total_amount_usd");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, QuoteItemChargeFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("quoteIds", filterDto != null && filterDto.quoteIds() != null ? filterDto.quoteIds() : new ArrayList<>());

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

                        case "chargeableOption":
                            fields.add("chb.chargeable_option_id");
                            fields.add("chb.chargeable_option_code");
                            fields.add("COALESCE(chbt.chargeable_option_title, chb.chargeable_option_title) as chargeable_option_title_lang");
                            break;


                        case "createdInfo":
                            fields.add("(qis.created_by) as qis_created_by");
                            fields.add("(qiscrb.username) as qis_created_by_username");
                            fields.add("(qiscrb.full_name) as qis_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((qis.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as qis_created_at");
                            }
                            else {
                                fields.add("(qis.created_at) as qis_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(qis.created_by) as qis_created_by");
                            fields.add("(qiscrb.username) as qis_created_by_username");
                            fields.add("(qiscrb.full_name) as qis_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((qis.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as qis_created_at");
                            }
                            else {
                                fields.add("(qis.created_at) as qis_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(qis.updated_by) as qis_updated_by");
                            fields.add("(qisupb.username) as qis_updated_by_username");
                            fields.add("(qisupb.full_name) as qis_updated_by_full_name");
                            fields.add("(qis.updated_at) as qis_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(qis.updated_by) as qis_updated_by");
                            fields.add("(qisupb.username) as qis_updated_by_username");
                            fields.add("(qisupb.full_name) as qis_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(qis.updated_at) as qis_updated_at");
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
                        sort.put("field", "qis.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "qis.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "qis.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "qis.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByQuoteItemChargeId(Headers headers, UUID quoteItemChargeId, Boolean isCheckedExist) {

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

    public List<Map<String, Object>> getListByQuoteId(Headers headers, UUID quoteId, Boolean isCheckedExist) {
        SQL sql = new SQL();

        sql.FROM("quote_item_charge qis");

        sql.WHERE("qis.quote_id" + appUtil.uuidToStringWithQuote(quoteId));

        sql.AND();
        sql.WHERE("qis.enable_status = 1", "qis.deleted_status = 0");

        sql.SELECT("qis.quote_item_charge_id");
        sql.SELECT("qis.item_charge_title");
        sql.SELECT("qis.item_charge_type_id");
        sql.SELECT("qis.chargeable_option_id");
        sql.SELECT("qis.total_amount");
        sql.SELECT("qis.total_amount_usd");
        sql.SELECT("qis.amount");
        sql.SELECT("qis.amount_usd");
        sql.SELECT("qis.quantity");
        sql.SELECT("qis.vat_amount");
        sql.SELECT("qis.vat_amount_usd");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("quoteItemChargeId", appUtil.hasColumn(rs, "quote_item_charge_id"));
            objMap.put("itemChargeTitle", appUtil.hasColumn(rs, "item_charge_title"));
            objMap.put("itemChargeType", itemChargeTypeUtil.getSelectionByItemChargeTypeId(headers, (UUID) appUtil.hasColumn(rs, "item_charge_type_id"), false));
            objMap.put("chargeableOption", chargeableOptionUtil.getSelectionByChargeableOptionId(headers, (UUID) appUtil.hasColumn(rs, "chargeable_option_id"), false));
            objMap.put("amount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "amount"), 2));
            objMap.put("amountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "amount_usd"), 2));
            objMap.put("quantity", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "quantity"), 3));
            objMap.put("vatAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_amount"), 2));
            objMap.put("vatAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_amount_usd"), 2));
            objMap.put("totalAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_amount"), 2));
            objMap.put("totalAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_amount_usd"), 2));

            return objMap;
        };

        try {

            return jdbcTemplate.query(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ID_NOT_FOUND");
            }
        }

        return null;
    }

    public List<Map<String, Object>> getListByQuoteSectionId(Headers headers, UUID quoteSectionId, Boolean isCheckedExist) {
        SQL sql = new SQL();

        sql.FROM("quote_item_charge qis");

        sql.JOIN("quote_section as qse on qse.quote_section_id = qis.quote_section_id and qse.enable_status = 1 and qse.deleted_status = 0");

        sql.WHERE("qis.quote_section_id" + appUtil.uuidToStringWithQuote(quoteSectionId));

        sql.AND();
        sql.WHERE("qis.enable_status = 1", "qis.deleted_status = 0");

        sql.SELECT("qis.quote_item_charge_id");
        sql.SELECT("qis.item_charge_title");
        sql.SELECT("qis.item_charge_type_id");
        sql.SELECT("qis.chargeable_option_id");
        sql.SELECT("qis.quantity");
        sql.SELECT("qis.amount");
        sql.SELECT("qis.amount_usd");
        sql.SELECT("qis.total_amount");
        sql.SELECT("qis.total_amount_usd");
        sql.SELECT("qis.vat_rate");
        sql.SELECT("qis.vat_amount");
        sql.SELECT("qis.vat_amount_usd");
        sql.SELECT("qis.grand_total_amount");
        sql.SELECT("qis.grand_total_amount_usd");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("quoteItemChargeId", appUtil.hasColumn(rs, "quote_item_charge_id"));
            objMap.put("itemChargeTitle", appUtil.hasColumn(rs, "item_charge_title"));
            objMap.put("itemChargeType", itemChargeTypeUtil.getSelectionByItemChargeTypeId(headers, (UUID) appUtil.hasColumn(rs, "item_charge_type_id"), false));
            objMap.put("chargeableOption", chargeableOptionUtil.getSelectionByChargeableOptionId(headers, (UUID) appUtil.hasColumn(rs, "chargeable_option_id"), false));
            objMap.put("quantity", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "quantity"), 3));
            objMap.put("amount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "amount"), 2));
            objMap.put("amountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "amount_usd"), 2));
            objMap.put("totalAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_amount"), 2));
            objMap.put("totalAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_amount_usd"), 2));
            objMap.put("vatRate", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_rate"), 2));
            objMap.put("vatAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_amount"), 2));
            objMap.put("vatAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_amount_usd"), 2));
            objMap.put("grandTotalAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "grand_total_amount"), 2));
            objMap.put("grandTotalAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "grand_total_amount_usd"), 2));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);

    }

    public QuoteItemCharge quoteItemChargeCreateDtoToQuoteItemCharge(QuoteItemChargeCreateDto createDto){

        return quoteItemChargeMapStruct.quoteItemChargeCreateDtoToQuoteItemCharge(createDto);
    }

    public QuoteItemCharge quoteItemChargeUpdateDtoToQuoteItemCharge(QuoteItemChargeUpdateDto updateDto){

        return quoteItemChargeMapStruct.quoteItemChargeUpdateDtoToQuoteItemCharge(updateDto);
    }

    public void createValidation(Headers headers, QuoteItemChargeCreateDto quoteItemChargeCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, QuoteItemChargeUpdateDto quoteItemChargeUpdateDto){
        //LOGIC HERE
    }
    public QuoteItemCharge data(Headers headers, QuoteItemCharge quoteItemCharge, Integer updateStatus){

        QuoteItemCharge data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


