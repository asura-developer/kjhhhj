
package com.backend.tl1system_fwf_logistics_spring.app.commodity.repository;

import com.backend.tl1system_fwf_logistics_spring.app.commodity.util.CommodityUtil;
import com.backend.tl1system_fwf_logistics_spring.app.commodityType.util.CommodityTypeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.apache.pdfbox.cos.COSUpdateInfo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class CommodityDaoImpl implements CommodityDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;
    private final CommodityTypeUtil commodityTypeUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("commodityId", appUtil.hasColumn(rs, "commodity_id"));
            objMap.put("commodityCode", appUtil.hasColumn(rs, "commodity_code"));
            objMap.put("commodityTitle", appUtil.hasColumn(rs, "commodity_title_lang"));

            Map<String, Object> createdByMap;
            Map<String, Object> updatedByMap;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "commodityType":
                            Map<String, Object> commodityTypeMap = new LinkedHashMap<>();
                            commodityTypeMap.put("commodityTypeId", appUtil.hasColumn(rs, "commodity_type_id"));
                            commodityTypeMap.put("commodityTypeCode", appUtil.hasColumn(rs, "commodity_type_code"));
                            commodityTypeMap.put("commodityTypeTitle", appUtil.hasColumn(rs, "commodity_type_title_lang"));

                            objMap.put("commodityType", (commodityTypeMap.get("commodityTypeId") != null && commodityTypeMap.get("commodityTypeCode") != null && commodityTypeMap.get("commodityTypeTitle") != null) ? commodityTypeMap : commodityTypeUtil.getSelectionByCommodityTypeId(headers, (UUID) commodityTypeMap.get("commodityTypeId"), false));
                            break;

                        case "commodityIconUrl":
                            objMap.put("commodityIconUrl", appUtil.hasColumn(rs, "commodity_icon_url"));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cmd_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cmd_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cmd_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cmd_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cmd_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cmd_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cmd_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cmd_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cmd_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cmd_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cmd_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cmd_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cmd_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cmd_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cmd_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cmd_updated_at")));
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

        List<UUID> commodityTypeIds = (List<UUID>) filter.get("commodityTypeIds");
        List<String> commodityCodes = (List<String>) filter.get("commodityCodes");
        String commodityTitle = (String) filter.get("commodityTitle");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL(){};

        sql.FROM("commodity as cmd");

        sql.LEFT_OUTER_JOIN("commodity_title as cmdt on cmdt.commodity_id = cmd.commodity_id and cmdt.lang = '"+ headers.getLanguage() +"' and cmdt.enable_status = 1 and cmdt.deleted_status = 0");

        if (aliasTables.contains("cmdcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as cmdcrb on cmdcrb.user_auth_id = cmd.created_by");
        }

        if (aliasTables.contains("cmdupb")){

            sql.LEFT_OUTER_JOIN("user_auth as cmdupb on cmdupb.user_auth_id = cmd.updated_by");
        }

        if(aliasTables.contains("cmt")){
            sql.JOIN("commodity_type as cmt on cmt.commodity_type_id = cmd.commodity_type_id");
            sql.LEFT_OUTER_JOIN("commodity_type_title as ctt on ctt.commodity_type_id = cmt.commodity_type_id and ctt.lang = '"+ headers.getLanguage() +"' and ctt.enable_status = 1 and ctt.deleted_status = 0");
        }

        // WHERE
        sql.WHERE("cmd.visible_status = 1", "cmd.deleted_status = 0");

        if (!commodityTypeIds.isEmpty()) {
            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, commodityTypeIds, 1);
            sql.AND();
            sql.WHERE("cmd.commodity_type_id" + strCondition);
        }

        if (!commodityCodes.isEmpty()) {
            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, commodityCodes);
            sql.AND();
            sql.WHERE("lower(cmd.commodity_code)" + strCondition);
        }

        if (!commodityTypeIds.isEmpty()) {
            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, commodityTypeIds, 1);
            sql.AND();
            sql.WHERE("cmd.commodity_type_id" + strCondition);
        }

        if (Strings.isNotBlank(commodityTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, commodityTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(cmd.commodity_title)" + strCondition +
                    "or lower(cmdt.commodity_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (cmd.active_at <= now() and (cmd.expire_at > now( ) or cmd.expire_at is null)) and cmd.enable_status = 1 and cmd.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {

            sql.AND();
            sql.WHERE("cmd.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {
            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(cmd.commodity_code)" + strCondition +
                    "or lower(cmd.commodity_title)" + strCondition +
                    "or lower(cmdt.commodity_title)" + strCondition +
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
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "cmd.commodity_id") : sql;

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
        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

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
    public Map<String, Object> getDetailByCommodityId(Headers headers, UUID commodityId) {

        SQL sql = new SQL();

        sql.FROM("commodity as cmd");

        sql.WHERE("cmd.commodity_id" + appUtil.uuidToStringWithQuote(commodityId));

        sql.AND();
        sql.WHERE("cmd.deleted_status = 0");

        sql.SELECT("cmd.commodity_id");
        sql.SELECT("cmd.commodity_code");
        sql.SELECT("cmd.commodity_type_id");
        sql.SELECT("cmd.commodity_title");
        sql.SELECT("cmd.commodity_icon_url");
        sql.SELECT("cmd.active_at");
        sql.SELECT("cmd.expire_at");
        sql.SELECT("cmd.enable_status");
        sql.SELECT("cmd.created_by");
        sql.SELECT("cmd.created_at");
        sql.SELECT("cmd.updated_by");
        sql.SELECT("cmd.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("commodityId", appUtil.hasColumn(rs, "commodity_id"));
            objMap.put("commodityCode", appUtil.hasColumn(rs, "commodity_code"));
            objMap.put("commodityType", appUtil.hasColumn(rs, "commodity_type_id") != null ? commodityTypeUtil.getSelectionByCommodityTypeId(headers, appUtil.uuidFromString(appUtil.hasColumn(rs, "commodity_type_id").toString()), false) : null);
            objMap.put("commodityTitle", appUtil.hasColumn(rs, "commodity_title"));
            objMap.put("commodityIconUrl", appUtil.hasColumn(rs, "commodity_icon_url"));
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

