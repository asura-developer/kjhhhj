
package com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.util.ShippingMethodUtil;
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
public class ShippingMethodDaoImpl implements ShippingMethodDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final ShippingMethodUtil shippingMethodUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("shippingMethodId", appUtil.hasColumn(rs, "shipping_method_id"));
            objMap.put("shippingMethodCode", appUtil.hasColumn(rs, "shipping_method_code"));
            objMap.put("shippingMethodTitle", appUtil.hasColumn(rs, "shipping_method_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs,"enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "shpm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "shpm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "shpm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "shpm_created_at")));
                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "shpm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "shpm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "shpm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "shpm_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "shpm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "shpm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "shpm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "shpm_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "shpm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "shpm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "shpm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "shpm_updated_at")));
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

        List<UUID> includeShippingMethodIds = (List<UUID>) filter.get("includeShippingMethodIds");
        List<UUID> shippingServiceIds = (List<UUID>) filter.get("shippingServiceIds");

        List<String> shippingMethodCodes = (List<String>) filter.get("shippingMethodCodes");
        String shippingMethodTitle = (String) filter.get("shippingMethodTitle");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL();

        sql.FROM("shipping_method as shpm");

        sql.LEFT_OUTER_JOIN("shipping_method_title as shpmt on shpmt.shipping_method_id = shpm.shipping_method_id and shpmt.lang = '"+ headers.getLanguage() +"' and shpmt.enable_status = 1 and shpmt.deleted_status = 0");

        if (aliasTables.contains("shpmcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as shpmcrb on shpmcrb.user_auth_id = shpm.created_by");

        }

        if (aliasTables.contains("shpmupb")){

            sql.LEFT_OUTER_JOIN("user_auth as shpmupb on shpmupb.user_auth_id = shpm.updated_by");

        }

        // WHERE
        sql.WHERE("shpm.visible_status = 1", "shpm.deleted_status = 0");

        if (includeShippingMethodIds != null && !includeShippingMethodIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, includeShippingMethodIds, 1);
            sql.AND();
            sql.WHERE("shpm.shipping_method_id" + strCondition);

        }

        if (shippingServiceIds != null && !shippingServiceIds.isEmpty()) {

            sql.JOIN("shipping_service_method as ssm on ssm.shipping_method_id = shpm.shipping_method_id and ssm.enable_status = 1 and ssm.deleted_status = 0");
            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, shippingServiceIds, 1);
            sql.AND();
            sql.WHERE("ssm.shipping_service_id" + strCondition);

        }

        if (shippingMethodCodes != null && !shippingMethodCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, shippingMethodCodes);
            sql.AND();
            sql.WHERE("lower(shpm.shipping_method_code)" + strCondition);
        }

        if (Strings.isNotBlank(shippingMethodTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, shippingMethodTitle);
            sql.AND();
            sql.WHERE("(" +
                    "lower(shpm.shipping_method_title)" + strCondition +
                    "or lower(shpmt.shipping_method_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (shpm.active_at <= now() and (shpm.expire_at > now( ) or shpm.expire_at is null)) and shpm.enable_status = 1 and shpm.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("shpm.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(shpm.shipping_method_code)" + strCondition +
                    "or lower(shpm.shipping_method_title)" + strCondition +
                    "or lower(shpmt.shipping_method_title)" + strCondition +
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
        // sql = !isCount ? sqlUtil.orderBy(sql, sorting, "id") : sql;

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
    public Map<String, Object> getDetailByShippingMethodId(Headers headers, UUID shippingMethodId) {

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

