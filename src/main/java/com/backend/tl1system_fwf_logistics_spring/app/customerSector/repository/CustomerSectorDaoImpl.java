
package com.backend.tl1system_fwf_logistics_spring.app.customerSector.repository;

import com.backend.tl1system_fwf_logistics_spring.app.customerSector.util.CustomerSectorUtil;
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
public class CustomerSectorDaoImpl implements CustomerSectorDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final CustomerSectorUtil customerSectorUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("customerSectorId", appUtil.hasColumn(rs, "customer_sector_id"));
            objMap.put("customerSectorCode", appUtil.hasColumn(rs, "customer_sector_code"));
            objMap.put("customerSectorTitle", appUtil.hasColumn(rs, "customer_sector_title_lang"));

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
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cse_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cse_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cse_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cse_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cse_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cse_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cse_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cse_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cse_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cse_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cse_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cse_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cse_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cse_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cse_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cse_updated_at")));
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

        List<String> customerSectorCodes = (List<String>) filter.get("customerSectorCodes");
        String customerSectorTitle = (String) filter.get("customerSectorTitle");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL();

        sql.FROM("customer_sector as cse");
        sql.LEFT_OUTER_JOIN("customer_sector_title as cset on cset.customer_sector_id = cse.customer_sector_id and cset.lang = '"+ headers.getLanguage() +"' and cset.enable_status = 1 and cset.deleted_status = 0");

        if (aliasTables.contains("csecrb")){

            sql.LEFT_OUTER_JOIN("user_auth as csecrb on csecrb.user_auth_id = cse.created_by");

        }

        if (aliasTables.contains("cseupb")){

            sql.LEFT_OUTER_JOIN("user_auth as cseupb on cseupb.user_auth_id = cse.updated_by");

        }

        // WHERE
        sql.WHERE("cse.visible_status = 1", "cse.deleted_status = 0");

        if (customerSectorCodes != null && !customerSectorCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, customerSectorCodes);
            sql.AND();
            sql.WHERE("lower(cse.customer_sector_code)" + strCondition);
        }

        if (Strings.isNotBlank(customerSectorTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, customerSectorTitle);
            sql.AND();
            sql.WHERE("(" +
                    "lower(cse.customer_sector_title)" + strCondition +
                    "or lower(cset.customer_sector_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (cse.active_at <= now() and (cse.expire_at > now( ) or cse.expire_at is null)) and cse.enable_status = 1 and cse.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("cse.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {
            String strCondition = sqlUtil.setQueryCondition(headers, search);
            sql.AND();
            sql.WHERE("(" +
                    "lower(cse.customer_sector_code)" + strCondition +
                    "or lower(cse.customer_sector_title)" + strCondition +
                    "or lower(cset.customer_sector_title)" + strCondition +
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
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "cse.customer_sector_id") : sql;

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
    public Map<String, Object> getDetailByCustomerSectorId(Headers headers, UUID customerSectorId) {

        SQL sql = new SQL();
        sql.FROM("customer_sector as cse");

        sql.WHERE("cse.customer_sector_id" + appUtil.uuidToStringWithQuote(customerSectorId));
        sql.WHERE("cse.deleted_status = 0");

        sql.SELECT("cse.customer_sector_id");
        sql.SELECT("cse.customer_sector_code");
        sql.SELECT("cse.customer_sector_title");

        sql.SELECT("cse.active_at");
        sql.SELECT("cse.expire_at");
        sql.SELECT("cse.visible_status");
        sql.SELECT("cse.enable_status");

        sql.SELECT("cse.created_by");
        sql.SELECT("cse.created_at");
        sql.SELECT("cse.updated_by");
        sql.SELECT("cse.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("customerSectorId", appUtil.hasColumn(rs,"customer_sector_id"));
            objMap.put("customerSectorCode", appUtil.hasColumn(rs,"customer_sector_code"));
            objMap.put("customerSectorTitle", appUtil.hasColumn(rs,"customer_sector_title"));

            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"expire_at")));
            objMap.put("visibleStatus", appUtil.hasColumn(rs,"visible_status"));
            objMap.put("enableStatus", appUtil.hasColumn(rs,"enable_status"));

            // created info
            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"created_at")));

            // updated info
            objMap.put("updatedBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"updated_by"), false));
            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"updated_at")));


            return objMap;
        };
        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            return null;

        }
    }
}

