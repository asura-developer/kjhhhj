
package com.backend.tl1system_fwf_logistics_spring.app.salesGroup.repository;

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
public class SalesGroupDaoImpl implements SalesGroupDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("salesGroupId", appUtil.hasColumn(rs, "sales_group_id"));
            objMap.put("salesGroupCode", appUtil.hasColumn(rs, "sales_group_code"));
            objMap.put("salesGroupTitle", appUtil.hasColumn(rs, "sales_group_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "slg_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "slg_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "slg_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "slg_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "slg_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "slg_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "slg_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "slg_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "slg_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "slg_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "slg_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "slg_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "slg_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "slg_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "slg_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "slg_updated_at")));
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

        List<String> salesGroupCodes = (List<String>) filter.get("salesGroupCodes");
        String salesGroupTitle = (String) filter.get("salesGroupTitle");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");

        List<UUID> excludeSalesGroupIds = (List<UUID>) filter.get("excludeSalesGroupIds");

        SQL sql = new SQL();

        sql.FROM("sales_group as slg");
        sql.LEFT_OUTER_JOIN("sales_group_title as sgt on sgt.sales_group_id = slg.sales_group_id and sgt.lang = '"+ headers.getLanguage() +"' and sgt.enable_status = 1 and sgt.deleted_status = 0");

        // WHERE
        sql.WHERE("slg.company_id" + appUtil.uuidToStringWithQuote(headers.getCompany().getCompanyId()));

        sql.AND();
        sql.WHERE("slg.visible_status = 1", "slg.deleted_status = 0");

        if (!salesGroupCodes.isEmpty()) {
            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, salesGroupCodes);
            sql.AND();
            sql.WHERE("lower(slg.sales_group_code)" + strCondition);
        }


        if (Strings.isNotBlank(salesGroupTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, salesGroupTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(slg.sales_group_title)" + strCondition +
                    "or lower(sgt.sales_group_title)" + strCondition +
                    ")"
            );
        }

        if (!excludeSalesGroupIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, excludeSalesGroupIds, 0);
            sql.AND();
            sql.WHERE("slg.sales_group_id" + strCondition);
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (slg.active_at <= now() and (slg.expire_at > now( ) or slg.expire_at is null)) and slg.enable_status = 1 and slg.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {

            sql.AND();
            sql.WHERE("slg.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {
            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(slg.sales_group_code)" + strCondition +
                    "or lower(slg.sales_group_title)" + strCondition +
                    "or lower(sgt.sales_group_title)" + strCondition +
                    ")"
            );
        }

        return sql;
    }

    private SQL listingSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount) {

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);
        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        if (aliasTables.contains("slgcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as slgcrb on slgcrb.user_auth_id = slg.created_by");
        }

        if (aliasTables.contains("slgupb")){

            sql.LEFT_OUTER_JOIN("user_auth as slgupb on slgupb.user_auth_id = slg.updated_by");
        }

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
    //    sql = !isCount ? sqlUtil.orderBy(sql, sorting, "brn.branch_id") : sql;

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

        //SAMPLE LEFT_OUTER_JOIN CREATED INTO

    //    sql.LEFT_OUTER_JOIN("user_auth as cuau on brn.created_by = cuau.user_auth_id");
    //    queryFields.add("(cuau.username) as branch_created_by");
    //    queryFields.add("(cuau.full_name) as branch_created_by_full_name");

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = sqlUtil.groupBy(sql);

        // SORTING (SAMPLE)
    //    sql = sqlUtil.orderBy(sql, sorting, "brn.branch_id");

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
    //    sql = !isCount ? sqlUtil.orderBy(sql, sorting, "brn.branch_id") : sql;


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
    public Map<String, Object> getDetailBySalesGroupId(Headers headers, UUID salesGroupId) {

        SQL sql = new SQL();

        sql.FROM("sales_group as slg");

        sql.WHERE("slg.sales_group_id" + appUtil.uuidToStringWithQuote(salesGroupId));

        sql.AND();
        sql.WHERE("slg.deleted_status = 0");

        sql.SELECT("slg.sales_group_id");
        sql.SELECT("slg.sales_group_code");
        sql.SELECT("slg.sales_group_title");
        sql.SELECT("slg.active_at");
        sql.SELECT("slg.expire_at");
        sql.SELECT("slg.enable_status");
        sql.SELECT("slg.created_by");
        sql.SELECT("slg.created_at");
        sql.SELECT("slg.updated_by");
        sql.SELECT("slg.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("salesGroupId", appUtil.hasColumn(rs, "sales_group_id"));
            objMap.put("salesGroupCode", appUtil.hasColumn(rs, "sales_group_code"));
            objMap.put("salesGroupTitle", appUtil.hasColumn(rs, "sales_group_title"));
            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"expire_at")));
            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));

            // created info
            objMap.put("createdBy", appUtil.hasColumn(rs,"created_by") != null ? userAuthUtil.getSelectionByUserAuthId(headers, appUtil.uuidFromString(appUtil.hasColumn(rs,"created_by").toString()), false) : null);
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "created_at")));

            // updated info
            objMap.put("updatedBy", appUtil.hasColumn(rs,"updated_by") != null ? userAuthUtil.getSelectionByUserAuthId(headers, appUtil.uuidFromString(appUtil.hasColumn(rs,"updated_by").toString()), false) : null);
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

