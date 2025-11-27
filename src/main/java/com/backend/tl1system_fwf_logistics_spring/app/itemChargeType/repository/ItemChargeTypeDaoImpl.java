
package com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.repository;

import com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.util.ItemChargeTypeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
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
public class ItemChargeTypeDaoImpl implements ItemChargeTypeDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final ItemChargeTypeUtil itemChargeTypeUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("itemChargeTypeId", appUtil.hasColumn(rs, "item_charge_type_id"));
            objMap.put("itemChargeTypeCode", appUtil.hasColumn(rs, "item_charge_type_code"));
            objMap.put("itemChargeTypeTitle", appUtil.hasColumn(rs, "item_charge_type_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "vatRate":
                            objMap.put("vatRate", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_rate"), 2));
                            break;

                        case "description":
                            objMap.put("description", appUtil.hasColumn(rs, "description"));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "ist_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "ist_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "ist_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "ist_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "ist_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "ist_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "ist_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "ist_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "ist_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "ist_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "ist_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "ist_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "ist_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "ist_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "ist_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "ist_updated_at")));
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

        List<String> itemChargeTypeCodes = (List<String>) filter.get("itemChargeTypeCodes");
        String itemChargeTypeTitle = (String) filter.get("itemChargeTypeTitle");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL();

        sql.FROM("item_charge_type as ist");

        sql.LEFT_OUTER_JOIN("item_charge_type_title as istt on istt.item_charge_type_id = ist.item_charge_type_id and istt.lang = '"+ headers.getLanguage() +"' and istt.enable_status = 1 and istt.deleted_status = 0");

        if (aliasTables.contains("csmcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as csmcrb on csmcrb.user_auth_id = csm.created_by");
        }

        if (aliasTables.contains("csmupb")) {

            sql.LEFT_OUTER_JOIN("user_auth as csmupb on csmupb.user_auth_id = csm.updated_by");
        }

        // WHERE
        sql.WHERE("ist.company_id" + appUtil.uuidToStringWithQuote(headers.getCompany().getCompanyId()));

        sql.AND();
        sql.WHERE("ist.visible_status = 1", "ist.deleted_status = 0");

        if (!itemChargeTypeCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, itemChargeTypeCodes);
            sql.AND();
            sql.WHERE("lower(ist.item_charge_type_code)" + strCondition);

        }

        if (Strings.isNotBlank(itemChargeTypeTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, itemChargeTypeTitle);
            sql.AND();
            sql.WHERE("(" +
                    "lower(ist.item_charge_type_title)" + strCondition +
                    "or lower(istt.item_charge_type_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null){

            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (ist.active_at <= now() and (ist.expire_at > now( ) or ist.expire_at is null)) and ist.enable_status = 1 and ist.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {

            sql.AND();
            sql.WHERE("ist.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {
            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(ist.item_charge_type_code)" + strCondition +
                    "or lower(ist.item_charge_type_title)" + strCondition +
                    "or lower(istt.item_charge_type_title)" + strCondition +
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
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "ist.id") : sql;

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
    public Map<String, Object> getDetailByItemChargeTypeId(Headers headers, UUID itemChargeTypeId) {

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

