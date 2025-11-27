
package com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@RequiredArgsConstructor
public class BranchCurrencyDaoImpl implements BranchCurrencyDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final JdbcTemplate jdbcTemplate;

    private SQL listingSqlBuilder(Headers headers, Map<String, Object> filter, List<String> fields){

        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));
        List<UUID> excludeCurrencyIds = (List<UUID>) filter.get("excludeCurrencyIds");
        List<String> branchCurrencyCodes = (List<String>) filter.get("branchCurrencyCodes");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");
        String search = (String) filter.get("search");

        UUID branchId = headers.getOperatedBranch().getBranchId();

        SQL sql = new SQL(){};

        sql.FROM("branch_currency as bccy"); //CHANGE ALIAS TABLES

        if(aliasTables.contains("ccy") || aliasTables.contains("cr")){
            sql.JOIN("currency AS ccy ON ccy.currency_id = bccy.currency_id");
            sql.JOIN("currency_rate AS cr ON cr.currency_id = ccy.currency_id");
            sql.LEFT_OUTER_JOIN("currency_title as ccyt on ccyt.currency_id = ccy.currency_id and ccyt.lang = '"+ headers.getLanguage() +"' and ccyt.enable_status = 1 and ccyt.deleted_status = 0");
        }

        // WHERE
        sql.WHERE("bccy.visible_status = 1", "bccy.deleted_status = 0");

        if ((excludeCurrencyIds != null) && !excludeCurrencyIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, excludeCurrencyIds, 0);
            sql.AND();
            sql.WHERE("bccy.currency_id" + strCondition);

        }

        if (branchId != null) {
            sql.AND();
            sql.WHERE("bccy.branch_id" + appUtil.uuidToStringWithQuote(branchId));
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (bccy.active_at <= now() and (bccy.expire_at > now( ) or bccy.expire_at is null)) and bccy.enable_status = 1 and bccy.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("bccy.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(ccy.currency_code)" + strCondition +
                    "or lower(ccy.currency_title)" + strCondition +
                    "or lower(ccyt.currency_title)" + strCondition +
                    ")"
            );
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
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "bccy.id") : sql;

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

    @Override
    public Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, true).toString();
        return sqlUtil.recordCountAble(sql);
    }

    @Override
    public List<Map<String, Object>> getSelectionList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, false).toString();

        RowMapper<Map<String, Object>> rowMapper = (rs, rowNum) -> {
            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("currencyId", appUtil.hasColumn(rs, "currency_id"));
            objMap.put("currencyCode", appUtil.hasColumn(rs, "currency_code"));
            objMap.put("currencySymbol", appUtil.hasColumn(rs, "currency_symbol"));
            objMap.put("currencyTitle", appUtil.hasColumn(rs, "currency_title_lang"));
            objMap.put("exchangeRate", appUtil.hasColumn(rs, "exchange_rate"));
            objMap.put("rateBuyIn", appUtil.hasColumn(rs, "rate_buy_in"));
            objMap.put("rateSaleOut", appUtil.hasColumn(rs, "rate_sale_out"));
            objMap.put("rateCrossBuyIn", appUtil.hasColumn(rs, "rate_cross_buy_in"));
            objMap.put("rateCrossSaleOut", appUtil.hasColumn(rs, "rate_cross_sale_out"));
            return objMap;
        };

        return jdbcTemplate.query(sql, rowMapper);

    }

}

