package com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.util;
import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model.BranchCurrencyFilterDto;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class BranchCurrencyUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("bccy.branch_currency_id");
        fields.add("bccy.currency_id");
        fields.add("ccy.currency_code");
        fields.add("COALESCE(ccyt.currency_title, ccy.currency_title) as currency_title_lang");
        fields.add("ccy.currency_symbol");
        fields.add("cr.exchange_rate");
        fields.add("cr.rate_buy_in");
        fields.add("cr.rate_sale_out");
        fields.add("cr.rate_cross_buy_in");
        fields.add("cr.rate_cross_sale_out");
        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }


    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, BranchCurrencyFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("excludeCurrencyIds", filterDto != null && filterDto.excludeCurrencyIds() != null ? filterDto.excludeCurrencyIds(): new ArrayList<>());
        filter.put("branchCurrencyCodes",filterDto !=null && filterDto.branchCurrencyCodes() != null ?  filterDto.branchCurrencyCodes(): new ArrayList<>());
        filter.put("branchCurrencyIds",filterDto !=null && filterDto.branchCurrencyIds() != null ?  filterDto.branchCurrencyIds(): new ArrayList<>());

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
                                    "       when bccy.active_at <= now() and (bccy.expire_at > now() or bccy.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("bccy.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(bccy.created_by) as bccy_created_by");
                            fields.add("(bccycrb.username) as bccy_created_by_username");
                            fields.add("(bccycrb.full_name) as bccy_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((bccy.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as bccy_created_at");
                            }
                            else {
                                fields.add("(bccy.created_at) as bccy_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(bccy.created_by) as bccy_created_by");
                            fields.add("(bccycrb.username) as bccy_created_by_username");
                            fields.add("(bccycrb.full_name) as bccy_created_by_full_name");
                            break;

                        case "createdAt":
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((bccy.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as bccy_created_at");
                            }
                            else {
                                fields.add("(bccy.created_at) as bccy_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(bccy.updated_by) as bccy_updated_by");
                            fields.add("(bccyupb.username) as bccy_updated_by_username");
                            fields.add("(bccyupb.full_name) as bccy_updated_by_full_name");
                            fields.add("(bccy.updated_at) as bccy_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(bccy.updated_by) as bccy_updated_by");
                            fields.add("(bccyupb.username) as bccy_updated_by_username");
                            fields.add("(bccyupb.full_name) as bccy_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(bccy.updated_at) as bccy_updated_at");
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

                        case "currencyCode":
                            sort.put("field", "ccy.currency_code");
                            sortFields.add(sort);
                            break;

                        case "currencyTitle":
                            sort.put("field", "currency_title_lang");
                            sortFields.add(sort);
                            break;

                        case "createdBy":
                            sort.put("field", "bccy.created_by");
                            sortFields.add(sort);
                            break;

                        case "createdAt":
                            sort.put("field", "bccy.created_at");
                            sortFields.add(sort);
                            break;

                        case "updatedBy":
                            sort.put("field", "bccy.updated_by");
                            sortFields.add(sort);
                            break;

                        case "updatedAt":
                            sort.put("field", "bccy.updated_at");
                            sortFields.add(sort);
                            break;

                        default:
                            break;
                    }
                }
            }

        return sortFields;
    }


    public List<Map<String, Object>> getSelectionListByBranchId(Headers headers, UUID branchId) {
        String sql = new SQL() {{
            FROM("branch_currency as bccy");
            JOIN("currency as ccy on ccy.currency_id = bccy.currency_id");
            JOIN("currency_rate as cr on cr.currency_id = ccy.currency_id");

            WHERE("bccy.branch_id" + appUtil.uuidToStringWithQuote(branchId));

            WHERE("bccy.enable_status = 1", "bccy.deleted_status = 0");
            WHERE("ccy.enable_status = 1", "ccy.deleted_status = 0");
            WHERE("cr.enable_status = 1", "cr.deleted_status = 0");

            SELECT("bccy.primary_status");
            SELECT("bccy.branch_currency_id");
            SELECT("bccy.currency_id");
            SELECT("ccy.currency_code");
            SELECT("ccy.currency_symbol");
            SELECT("cr.exchange_rate");
            SELECT("cr.rate_buy_in");
            SELECT("cr.rate_sale_out");
            SELECT("cr.rate_cross_buy_in");
            SELECT("cr.rate_cross_sale_out");
        }}.toString();
        
        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("primaryStatus", appUtil.hasColumn(rs, "primary_status"));
            objMap.put("branchCurrencyId", appUtil.hasColumn(rs, "branch_currency_id"));
            objMap.put("currencyId", appUtil.hasColumn(rs, "currency_id"));
            objMap.put("currencyCode", appUtil.hasColumn(rs, "currency_code"));
            objMap.put("currencySymbol", appUtil.hasColumn(rs, "currency_symbol"));
            objMap.put("exchangeRate", appUtil.hasColumn(rs, "exchange_rate"));
            objMap.put("rateBuyIn", appUtil.hasColumn(rs, "rate_buy_in"));
            objMap.put("rateSaleOut", appUtil.hasColumn(rs, "rate_sale_out"));
            objMap.put("rateCrossBuyIn", appUtil.hasColumn(rs, "rate_cross_buy_in"));
            objMap.put("rateCrossSaleOut", appUtil.hasColumn(rs, "rate_cross_sale_out"));
            return objMap;
        };

        return jdbcTemplate.query(sql, mapper);
    }
}


