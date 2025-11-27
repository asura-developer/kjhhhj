
package com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shippingTerm.util.ShippingTermUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.util.ShippingTermStatusUtil;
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
public class ShippingTermStatusDaoImpl implements ShippingTermStatusDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final ShippingTermStatusUtil shippingTermStatusUtil;
    private final JdbcTemplate jdbcTemplate;
    private final ShippingTermUtil shippingTermUtil;
    private final UserAuthUtil userAuthUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("shippingTermStatusId", appUtil.hasColumn(rs, "shipping_term_status_id"));
            objMap.put("shippingTermStatusCode", appUtil.hasColumn(rs, "shipping_term_status_code"));
            objMap.put("shippingTermStatusTitle", appUtil.hasColumn(rs, "shipping_term_status_title"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "shippingTerm":
                            Map<String, Object> shippingTermMap = new LinkedHashMap<>();
                            shippingTermMap.put("shippingTermId", appUtil.hasColumn(rs, "shipping_term_id"));
                            shippingTermMap.put("shippingTermCode", appUtil.hasColumn(rs, "shipping_term_code"));
                            shippingTermMap.put("shippingTermTitle", appUtil.hasColumn(rs, "shipping_term_title"));

                            objMap.put("shippingTerm", (shippingTermMap.get("shippingTermId") != null && shippingTermMap.get("shippingTermCode") != null && shippingTermMap.get("shippingTermTitle") != null) ? shippingTermMap : shippingTermUtil.getSelectionByShippingTermId(headers, (UUID) shippingTermMap.get("shippingTermId"), false));
                            break;

//                        case "serviceStatus":
//                            objMap.put("serviceStatus", appUtil.hasColumn(rs, "service_status"));
//                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "sts_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "sts_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "sts_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "sts_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "sts_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "sts_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "sts_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "sts_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "sts_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "sts_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "sts_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "sts_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "sts_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "sts_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "sts_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "sts_updated_at")));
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

        List<String> shippingTermStatusCodes = (List<String>) filter.get("shippingTermStatusCodes");
        String shippingTermStatusTitle = (String) filter.get("shippingTermStatusTitle");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");

        SQL sql = new SQL();

        sql.FROM("shipping_term_status as sts");

        sql.JOIN("shipping_term as shptm on shptm.shipping_term_id = sts.shipping_term_id");

        if (aliasTables.contains("stscrb")){

            sql.LEFT_OUTER_JOIN("user_auth as stscrb on stscrb.user_auth_id = sts.created_by");

        }

        if (aliasTables.contains("stsupb")){

            sql.LEFT_OUTER_JOIN("user_auth as stsupb on stsupb.user_auth_id = sts.updated_by");

        }

        // WHERE
        sql.WHERE("sts.visible_status = 1", "sts.deleted_status = 0");

        if (shippingTermStatusCodes != null && !shippingTermStatusCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, shippingTermStatusCodes);
            sql.AND();
            sql.WHERE("lower(sts.shipping_term_status_code)" + strCondition);
        }

        if (Strings.isNotBlank(shippingTermStatusTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, shippingTermStatusTitle);
            sql.AND();
            sql.WHERE("(" +
                    "lower(sts.shipping_term_status_title)" + strCondition +
                    "or lower(shptm.shipping_term_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (sts.active_at <= now() and (sts.expire_at > now( ) or sts.expire_at is null)) and sts.enable_status = 1 and sts.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("sts.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(sts.shipping_term_status_code)" + strCondition +
                    "or lower(sts.shipping_term_status_title)" + strCondition +
                    "or lower(shptm.shipping_term_title)" + strCondition +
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
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "sts.id") : sql;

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
    public Map<String, Object> getDetailByShippingTermStatusId(Headers headers, UUID shippingTermStatusId) {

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

