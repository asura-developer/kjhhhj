
package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.repository;

import com.backend.tl1system_fwf_logistics_spring.app.approachStatus.util.ApproachStatusUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customer.util.CustomerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.util.CustomerApproachStatusUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class CustomerApproachStatusDaoImpl implements CustomerApproachStatusDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final CustomerApproachStatusUtil customerApproachStatusUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;
    private final ApproachStatusUtil approachStatusUtil;
    private final CustomerUtil customerUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {
            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();


            // DEFAULT RESPONSE
             objMap.put("customerApproachStatusId", appUtil.hasColumn(rs, "customer_approach_status_id"));

            Map<String, Object> customerMap;
            Map<String, Object> approachStatusMap;
            Map<String, Object> createdByMap;
            Map<String, Object> updatedByMap;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "customer":
                            customerMap = new LinkedHashMap<>();
                            customerMap.put("customerId", appUtil.hasColumn(rs, "customer_id"));
                            customerMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
                            customerMap.put("username", appUtil.hasColumn(rs, "username"));
                            customerMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
                            customerMap.put("customerName", appUtil.hasColumn(rs, "customer_name"));

                            objMap.put("customer", (customerMap.get("customerId") != null && customerMap.get("accountNumber") != null && customerMap.get("username") != null && customerMap.get("fullName") != null && customerMap.get("customerName") != null) ? customerMap : customerUtil.getSelectionByCustomerId(headers, (UUID) customerMap.get("customerId"), false));
                            break;

                        case "approachStatus":
                            approachStatusMap = new LinkedHashMap<>();
                            approachStatusMap.put("approachStatusId", appUtil.hasColumn(rs, "approach_status_id"));
                            approachStatusMap.put("approachStatusCode", appUtil.hasColumn(rs, "approach_status_code"));
                            approachStatusMap.put("approachStatusTitle", appUtil.hasColumn(rs, "approach_status_title_lang"));

                            objMap.put("approachStatus", (approachStatusMap.get("approachStatusId") != null && approachStatusMap.get("approachStatusCode") != null && approachStatusMap.get("approachStatusTitle") != null) ? approachStatusMap : approachStatusUtil.getSelectionByApproachStatusId(headers, (UUID) approachStatusMap.get("approachStatusId"), false));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs,"enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cas_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cas_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cas_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cas_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cas_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cas_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cas_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cas_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cas_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cas_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cas_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cas_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cas_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cas_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cas_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cas_updated_at")));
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

        UUID customerId = (UUID) filter.get("customerId");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");

        SQL sql = new SQL();

        sql.FROM("customer_approach_status as cas");
        sql.JOIN("customer as csm on csm.customer_id = cas.customer_id");
        sql.JOIN("approach_status as apr on apr.approach_status_id = cas.approach_status_id");
        sql.LEFT_OUTER_JOIN("approach_status_title as aprt on aprt.approach_status_id = apr.approach_status_id and aprt.lang = '"+ headers.getLanguage() +"' and aprt.enable_status = 1 and aprt.deleted_status = 0");

        if (aliasTables.contains("cascrb")){

            sql.LEFT_OUTER_JOIN("user_auth as cascrb on cascrb.user_auth_id = cas.created_by");

        }

        if (aliasTables.contains("casupb")){

            sql.LEFT_OUTER_JOIN("user_auth as casupb on casupb.user_auth_id = cas.updated_by");

        }

        // WHERE
        sql.WHERE("cas.visible_status = 1", "cas.deleted_status = 0");

        if (customerId != null) {
            sql.AND();
            sql.WHERE("cas.customer_id" + appUtil.uuidToStringWithQuote(customerId));
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (cas.active_at <= now() and (cas.expire_at > now( ) or cas.expire_at is null)) and cas.enable_status = 1 and cas.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("cas.enable_status = " + enableStatus);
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
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "cas.customer_approach_status_id") : sql;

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
//         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "id") : sql;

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
    public Map<String, Object> getDetailByCustomerApproachStatusId(Headers headers, UUID customerApproachStatusId) {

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

