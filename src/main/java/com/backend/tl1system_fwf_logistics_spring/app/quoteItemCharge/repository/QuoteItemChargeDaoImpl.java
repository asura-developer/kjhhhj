
package com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.repository;

import com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.util.ChargeableOptionUtil;
import com.backend.tl1system_fwf_logistics_spring.app.currency.util.CurrencyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.util.ItemChargeTypeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.util.QuoteItemChargeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@RequiredArgsConstructor
public class QuoteItemChargeDaoImpl implements QuoteItemChargeDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final QuoteItemChargeUtil quoteItemChargeUtil;
    private final JdbcTemplate jdbcTemplate;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CurrencyUtil currencyUtil;
    private final ChargeableOptionUtil chargeableOptionUtil;
    private final UserAuthUtil userAuthUtil;
    private final ItemChargeTypeUtil itemChargeTypeUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("quoteItemChargeId", appUtil.hasColumn(rs, "quote_item_charge_id"));
            objMap.put("itemChargeTitle", appUtil.hasColumn(rs, "item_charge_title"));
            objMap.put("vatRate", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_rate"), 2));
            objMap.put("vatAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_amount"), 2));
            objMap.put("vatAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_amount_usd"), 2));
            objMap.put("quantity", appUtil.hasColumn(rs, "quantity"));
            objMap.put("amount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "amount"), 2));
            objMap.put("amountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "amount_usd"), 2));
            objMap.put("totalAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_amount"), 2));
            objMap.put("totalAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_amount_usd"), 2));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "currency":
                            Map<String, Object> currencyMap = new LinkedHashMap<>();
                            currencyMap.put("currencyId", appUtil.hasColumn(rs, "currency_id"));
                            currencyMap.put("currencyCode", appUtil.hasColumn(rs, "currency_code"));
                            currencyMap.put("currencySymbol", appUtil.hasColumn(rs, "currency_symbol"));
                            currencyMap.put("currencyTitle", appUtil.hasColumn(rs, "currency_title_lang"));
                            objMap.put("currency", (currencyMap.get("currencyId") != null && currencyMap.get("currencyCode") != null && currencyMap.get("currencyTitle") != null) ? currencyMap : currencyUtil.getSelectionByCurrencyId(headers, (UUID) currencyMap.get("currencyId"), false));
                            break;

                        case "itemChargeType":
                            Map<String, Object> itemChargeTypeMap = new LinkedHashMap<>();
                            itemChargeTypeMap.put("itemChargeTypeId", appUtil.hasColumn(rs, "item_charge_type_id"));
                            itemChargeTypeMap.put("itemChargeTypeCode", appUtil.hasColumn(rs, "item_charge_type_code"));
                            itemChargeTypeMap.put("itemChargeTypeTitle", appUtil.hasColumn(rs, "item_charge_type_title_lang"));
                            objMap.put("itemChargeType", (itemChargeTypeMap.get("itemChargeTypeId") != null && itemChargeTypeMap.get("itemChargeTypeCode") != null && itemChargeTypeMap.get("itemChargeTypeTitle") != null) ? itemChargeTypeMap : itemChargeTypeUtil.getSelectionByItemChargeTypeId(headers, (UUID) itemChargeTypeMap.get("itemChargeTypeId"), false));
                            break;

                        case "chargeableOption":
                            Map<String, Object> chargeableOptionMap = new LinkedHashMap<>();
                            chargeableOptionMap.put("chargeableOptionId", appUtil.hasColumn(rs, "chargeable_option_id"));
                            chargeableOptionMap.put("chargeableOptionCode", appUtil.hasColumn(rs, "chargeable_option_code"));
                            chargeableOptionMap.put("chargeableOptionTitle", appUtil.hasColumn(rs, "chargeable_option_title_lang"));
                            objMap.put("chargeableOption", (chargeableOptionMap.get("chargeableOptionId") != null && chargeableOptionMap.get("chargeableOptionCode") != null && chargeableOptionMap.get("chargeableOptionTitle") != null) ? chargeableOptionMap : chargeableOptionUtil.getSelectionByChargeableOptionId(headers, (UUID) chargeableOptionMap.get("chargeableOptionId"), false));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "qis_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "qis_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "qis_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "qis_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "qis_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "qis_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "qis_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "qis_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "qis_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "qis_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "qis_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "qis_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "qis_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "qis_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "qis_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "qis_updated_at")));
                            break;


                        default:
                            break;

                    }
                }
            }

            return objMap;
        };
    }


    private SQL listingSqlBuilder(Headers headers, Map<String, Object> filter, List<String> fields){

        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

        String search = (String) filter.get("search");

        List<UUID> quoteIds = (List<UUID>) filter.get("quoteIds");


        SQL sql = new SQL();

        sql.FROM("quote_item_charge as qis"); //CHANGE ALIAS TABLES

        if (aliasTables.contains("qiscrb")){

            sql.LEFT_OUTER_JOIN("user_auth as qiscrb on qiscrb.user_auth_id = qis.created_by");

        }

        if (aliasTables.contains("qisupb")){

            sql.LEFT_OUTER_JOIN("user_auth as qisupb on qisupb.user_auth_id = qis.updated_by");

        }

        if (aliasTables.contains("ccy")){
            sql.LEFT_OUTER_JOIN("currency as ccy on ccy.currency_id = qis.currency_id");
            sql.LEFT_OUTER_JOIN("currency_title as ccyt on ccyt.currency_id = ccy.currency_id and ccyt.lang = '"+ headers.getLanguage() +"' and ccyt.enable_status = 1 and ccyt.deleted_status = 0");
        }

        if (aliasTables.contains("ist")){
            sql.LEFT_OUTER_JOIN("item_charge_type as ist on ist.item_charge_type_id = qis.item_charge_type_id");
            sql.LEFT_OUTER_JOIN("item_charge_type_title as istt on istt.item_charge_type_id = ist.item_charge_type_id and istt.lang = '"+ headers.getLanguage() +"' and istt.enable_status = 1 and istt.deleted_status = 0");
        }

        if(aliasTables.contains("chb")) {

            sql.LEFT_OUTER_JOIN("chargeable_option as chb on chb.chargeable_option_id = qis.chargeable_option_id");
            sql.LEFT_OUTER_JOIN("chargeable_option_title as chbt on chbt.chargeable_option_id = chb.chargeable_option_id and chbt.lang = '"+ headers.getLanguage() +"' and chbt.enable_status = 1 and chbt.deleted_status = 0");
        }

        // WHERE
        sql.WHERE("qis.visible_status = 1", "qis.enable_status = 1", "qis.deleted_status = 0");

        if (quoteIds != null && !quoteIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, quoteIds, 1);
            sql.AND();
            sql.WHERE("qis.quote_id" + strCondition);
        }

        return sql;
    }

    private SQL listingSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount) {

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "qis.id") : sql;

        // PAGINATE
        if(!isCount) {

            int pageNum = (int) filter.get("pageNum");
            int pageSize = (int) filter.get("pageSize");

            if (pageSize > 0) {

                sql.LIMIT(pageSize);
                sql.OFFSET((long) (pageNum - 1) * pageSize);
            }
        }

        return sql;
    }

    private SQL listingExportSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting){

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = sqlUtil.groupBy(sql);

        // SORTING (SAMPLE)
        // sql = sqlUtil.orderBy(sql, sorting, "id");

        return sql;
    }

    private SQL listingExportSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount){

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
        // sql = !isCount ? sqlUtil.orderBy(sql, sorting, "id") : sql;

        return sql;
    }

    @Override
    public Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, true).toString();
        return sqlUtil.recordCountAble(sql);
    }

    @Override
    public List<Map<String, Object>> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, false).toString();
        return jdbcTemplate.query(sql, listMapper(headers, fields));
    }

    @Override
    public List<Map<String, Object>> export(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingExportSqlStatement(headers, filter, fields, sorting).toString();
        return jdbcTemplate.queryForList(sql);
    }

    public List<Map<String, Object>> listingExporting(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, Integer exportFileStatus){

        String sql = listingExportSqlStatement(headers, filter, fields, sorting, false).toString();
        List<Map<String, Object>> dataSet = jdbcTemplate.query(sql, listMapper(headers, fields));

        switch (exportFileStatus){

            case 1: // CSV File

                break;
            case 2: // Excel (2017)

                break;
            case 3: // PDF

                break;
            default: // NOTHING

                break;
        }

        return dataSet;
    }


    @Override
    public Map<String, Object> getDetailByQuoteItemChargeId(Headers headers, UUID quoteItemChargeId) {

        String language = appUtil.getLanguage(headers);
        SQL sql = new SQL();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            return null;

        }
    }
}

