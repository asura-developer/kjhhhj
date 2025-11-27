
package com.backend.tl1system_fwf_logistics_spring.app.checkPoint.repository;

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

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class CheckPointDaoImpl implements CheckPointDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;



    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("checkPointId", appUtil.hasColumn(rs, "check_point_id"));
            objMap.put("checkPointCode", appUtil.hasColumn(rs, "check_point_code"));
            objMap.put("checkPointTitle", appUtil.hasColumn(rs, "check_point_title_lang"));

            Map<String, Object> createdByMap;
            Map<String, Object> updatedByMap;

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
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "chp_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "chp_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "chp_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "chp_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "chp_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "chp_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "chp_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "chp_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "chp_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "chp_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "chp_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "chp_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "chp_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "chp_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "chp_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "chp_updated_at")));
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

        List<String> checkPointCodes = (List<String>) filter.get("checkPointCodes");
        String checkPointTitle = (String) filter.get("checkPointTitle");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");

        SQL sql = new SQL();

        sql.FROM("check_point as chp");

        sql.LEFT_OUTER_JOIN("check_point_title as cpt on cpt.check_point_id = chp.check_point_id and cpt.lang = '"+ headers.getLanguage() +"' and cpt.enable_status = 1 and cpt.deleted_status = 0");

        if (aliasTables.contains("chpcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as chpcrb on chpcrb.user_auth_id = chp.created_by");
        }

        if (aliasTables.contains("chpupb")){

            sql.LEFT_OUTER_JOIN("user_auth as chpupb on chpupb.user_auth_id = chp.updated_by");
        }

        // WHERE
        sql.WHERE("chp.visible_status = 1", "chp.deleted_status = 0");

        if (!checkPointCodes.isEmpty()) {
            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, checkPointCodes);
            sql.AND();
            sql.WHERE("lower(chp.check_point_code)" + strCondition);
        }


        if (Strings.isNotBlank(checkPointTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, checkPointTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(chp.check_point_title)" + strCondition +
                    "or lower(cpt.check_point_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (chp.active_at <= now() and (chp.expire_at > now( ) or chp.expire_at is null)) and chp.enable_status = 1 and chp.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {

            sql.AND();
            sql.WHERE("chp.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {
            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(chp.check_point_code)" + strCondition +
                    "or lower(chp.check_point_title)" + strCondition +
                    "or lower(cpt.check_point_title)" + strCondition +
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

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "chp.order_status") : sql;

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
    public Map<String, Object> getDetailByCheckPointId(Headers headers, UUID checkPointId) {

        SQL sql = new SQL();

        sql.FROM("check_point as chp");

        sql.WHERE("chp.check_point_id" + appUtil.uuidToStringWithQuote(checkPointId));

        sql.AND();
        sql.WHERE("chp.deleted_status = 0");

        sql.SELECT("chp.check_point_id");
        sql.SELECT("chp.check_point_code");
        sql.SELECT("chp.check_point_status_code");
        sql.SELECT("chp.check_point_title");
        sql.SELECT("chp.next_word_title");
        sql.SELECT("chp.push_notification_status");
        sql.SELECT("chp.notification_title");
        sql.SELECT("chp.notification_message");
        sql.SELECT("chp.icon_url");
        sql.SELECT("chp.active_at");
        sql.SELECT("chp.expire_at");
        sql.SELECT("chp.enable_status");
        sql.SELECT("chp.created_by");
        sql.SELECT("chp.created_at");
        sql.SELECT("chp.updated_by");
        sql.SELECT("chp.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("checkPointId", appUtil.hasColumn(rs, "check_point_id"));
            objMap.put("checkPointCode", appUtil.hasColumn(rs, "check_point_code"));
            objMap.put("checkPointStatusCode", appUtil.hasColumn(rs, "check_point_status_code"));
            objMap.put("checkPointTitle", appUtil.hasColumn(rs, "check_point_title"));
            objMap.put("nextWordTitle", appUtil.hasColumn(rs, "next_word_title"));
            objMap.put("pushNotificationStatus", appUtil.hasColumn(rs, "push_notification_status"));
            objMap.put("notificationTitle", appUtil.hasColumn(rs, "notification_title"));
            objMap.put("notificationMessage", appUtil.hasColumn(rs, "notification_message"));
            objMap.put("iconUrl", appUtil.hasColumn(rs, "icon_url"));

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

