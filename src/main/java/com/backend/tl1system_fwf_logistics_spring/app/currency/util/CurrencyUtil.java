package com.backend.tl1system_fwf_logistics_spring.app.currency.util;

import com.backend.tl1system_fwf_logistics_spring.app.currency.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.currency.model.Currency;
import com.backend.tl1system_fwf_logistics_spring.app.currency.repository.CurrencyRepository;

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
public class CurrencyUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CurrencyRepository currencyRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CurrencyMapStruct currencyMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setCurrencyRepository(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCurrencyMapStruct(CurrencyMapStruct currencyMapStruct) {
        this.currencyMapStruct = currencyMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("ccy.currency_id");
        fields.add("ccy.currency_code");
        fields.add("COALESCE(ccyt.currency_title, ccy.currency_title) as currency_title_lang");
        fields.add("ccy.currency_symbol");
        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("ccy.currency_id");
        fields.add("ccy.currency_code");
        fields.add("COALESCE(ccyt.currency_title, ccy.currency_title) as currency_title_lang");
        fields.add("ccy.currency_symbol");

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CurrencyFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        filter.put("currencyIds", filterDto != null && filterDto.currencyIds() != null && !filterDto.currencyIds().isEmpty() ? filterDto.currencyIds() : new ArrayList<>());
        filter.put("currencyCodes", filterDto != null && filterDto.currencyCodes() != null && !filterDto.currencyCodes().isEmpty() ? filterDto.currencyCodes() : new ArrayList<>());
        filter.put("excludeCurrencyIds", filterDto != null && filterDto.excludeCurrencyIds() != null && !filterDto.excludeCurrencyIds().isEmpty() ? filterDto.excludeCurrencyIds() : new ArrayList<>());

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 251) ? pageSize : 25));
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
                                    "       when ccy.active_at <= now() and (ccy.expire_at > now() or ccy.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("ccy.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(ccy.created_by) as ccy_created_by");
                            fields.add("(ccycrb.username) as ccy_created_by_username");
                            fields.add("(ccycrb.full_name) as ccy_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ccy.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ccy_created_at");
                            }
                            else {
                                fields.add("(ccy.created_at) as ccy_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(ccy.created_by) as ccy_created_by");
                            fields.add("(ccycrb.username) as ccy_created_by_username");
                            fields.add("(ccycrb.full_name) as ccy_created_by_full_name");
                            break;

                        case "createdAt":
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((ccy.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ccy_created_at");
                            }
                            else {
                                fields.add("(ccy.created_at) as ccy_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(ccy.updated_by) as ccy_updated_by");
                            fields.add("(ccyupb.username) as ccy_updated_by_username");
                            fields.add("(ccyupb.full_name) as ccy_updated_by_full_name");
                            fields.add("(ccy.updated_at) as ccy_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(ccy.updated_by) as ccy_updated_by");
                            fields.add("(ccyupb.username) as ccy_updated_by_username");
                            fields.add("(ccyupb.full_name) as ccy_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(ccy.updated_at) as ccy_updated_at");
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
                        sort.put("field", "ccy.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "ccy.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "ccy.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "ccy.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCurrencyId(Headers headers, UUID currencyId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("currency as ccy");
        sql.LEFT_OUTER_JOIN("currency_title as ccyt on ccyt.currency_id = ccy.currency_id and ccyt.lang = '"+ headers.getLanguage() +"' and ccyt.enable_status = 1 and ccyt.deleted_status = 0");

        sql.WHERE("ccy.currency_id" + appUtil.uuidToStringWithQuote(currencyId));

        sql.SELECT("ccy.currency_id");
        sql.SELECT("ccy.currency_code");
        sql.SELECT("ccy.currency_symbol");
        sql.SELECT("COALESCE(ccyt.currency_title, ccy.currency_title) as currency_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("currencyId", appUtil.hasColumn(rs, "currency_id"));
            objMap.put("currencyCode", appUtil.hasColumn(rs, "currency_code"));
            objMap.put("currencySymbol", appUtil.hasColumn(rs, "currency_symbol"));
            objMap.put("currencyTitle", appUtil.hasColumn(rs, "currency_title_lang"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CURRENCY_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public Currency currencyCreateDtoToCurrency(CurrencyCreateDto createDto){

        return currencyMapStruct.currencyCreateDtoToCurrency(createDto);
    }

    public Currency currencyUpdateDtoToCurrency(CurrencyUpdateDto updateDto){

        return currencyMapStruct.currencyUpdateDtoToCurrency(updateDto);
    }

    public void createValidation(Headers headers, CurrencyCreateDto currencyCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CurrencyUpdateDto currencyUpdateDto){
        //LOGIC HERE
    }
    public Currency data(Headers headers, Currency currency, Integer updateStatus){

        Currency data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


