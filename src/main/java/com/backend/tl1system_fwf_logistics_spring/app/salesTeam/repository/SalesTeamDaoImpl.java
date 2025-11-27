
package com.backend.tl1system_fwf_logistics_spring.app.salesTeam.repository;

import com.backend.tl1system_fwf_logistics_spring.app.salesGroup.util.SalesGroupUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesTeam.util.SalesTeamUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.util.SalesmanUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.util.SalesmanTeamUtil;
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
public class SalesTeamDaoImpl implements SalesTeamDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final UserAuthUtil userAuthUtil;
    private final SalesGroupUtil salesGroupUtil;
    private final JdbcTemplate jdbcTemplate;
    private final SalesmanTeamUtil salesmanTeamUtil;
    private final SalesmanUtil salesmanUtil;

    private Long getTotalMember(UUID saleTeamId) {

        SQL sql = new SQL();

        sql.FROM("salesman_team as smt");

        sql.SELECT("count(*) AS total_member");

        sql.WHERE("smt.sales_team_id" + appUtil.uuidToStringWithQuote(saleTeamId));

        sql.AND();
        sql.WHERE("smt.enable_status = 1", "smt.deleted_status = 0");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("totalMember", appUtil.hasColumn(rs, "total_member"));

            return objMap;
        };

        try {

            Map<String, Object> result = jdbcTemplate.queryForObject(sql.toString(), mapper);

            return result != null && result.get("totalMember") != null ? (Long) result.get("totalMember") : 0L;

        } catch (Exception e) {

            return 0L;

        }

    }
    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("salesTeamId", appUtil.hasColumn(rs, "sales_team_id"));
            objMap.put("salesTeamCode", appUtil.hasColumn(rs, "sales_team_code"));
            objMap.put("salesTeamTitle", appUtil.hasColumn(rs, "sales_team_title_lang"));
            objMap.put("totalMember", getTotalMember((UUID) appUtil.hasColumn(rs, "sales_team_id")));

            Map<String, Object> createdByMap;
            Map<String, Object> updatedByMap;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "salesGroup":
                            Map<String, Object> salesGroupMap = new LinkedHashMap<>();
                            salesGroupMap.put("salesGroupId", appUtil.hasColumn(rs, "slg_sales_group_id"));
                            salesGroupMap.put("salesGroupCode", appUtil.hasColumn(rs, "slg_sales_group_code"));
                            salesGroupMap.put("salesGroupTitle", appUtil.hasColumn(rs, "sales_group_title_lang"));

                            objMap.put("salesGroup", (salesGroupMap.get("salesGroupId") != null && salesGroupMap.get("salesGroupCode") != null && salesGroupMap.get("salesGroupTitle") != null) ? salesGroupMap : salesGroupUtil.getSelectionBySalesGroupId(headers, (UUID) salesGroupMap.get("salesGroupId"), false));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "slt_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "slt_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "slt_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "slt_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "slt_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "slt_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "slt_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "slt_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "slt_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "slt_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "slt_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "slt_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "slt_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "slt_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "slt_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "slt_updated_at")));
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

        List<UUID> salesGroupIds = (List<UUID>) filter.get("salesGroupIds");
        List<String> salesTeamCodes = (List<String>) filter.get("salesTeamCodes");
        String salesTeamTitle = (String) filter.get("salesTeamTitle");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");
        List<UUID> excludeSalesTeamIds = (List<UUID>) filter.get("excludeSalesTeamIds");

        SQL sql = new SQL();

        sql.FROM("sales_team as slt");

        sql.LEFT_OUTER_JOIN("sales_team_title as sltt on sltt.sales_team_id = slt.sales_team_id and sltt.lang = '"+ headers.getLanguage() +"' and sltt.enable_status = 1 and sltt.deleted_status = 0");
        sql.JOIN("sales_group as slg on slg.sales_group_id = slt.sales_group_id");
        sql.LEFT_OUTER_JOIN("sales_group_title as sgt on sgt.sales_group_id = slg.sales_group_id and sgt.lang = '"+ headers.getLanguage() +"' and sgt.enable_status = 1 and sgt.deleted_status = 0");

        // WHERE
        sql.WHERE("slg.company_id" + appUtil.uuidToStringWithQuote(headers.getCompany().getCompanyId()));

        sql.AND();
        sql.WHERE("slt.visible_status = 1", "slt.deleted_status = 0");

        sql.AND();
        sql.WHERE("slg.visible_status = 1", "slg.deleted_status = 0");


        if (!salesGroupIds.isEmpty()) {
            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, salesGroupIds, 1);
            sql.AND();
            sql.WHERE("slt.sales_group_id" + strCondition);
        }

        if (!salesTeamCodes.isEmpty()) {
            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, salesTeamCodes);
            sql.AND();
            sql.WHERE("lower(slt.sales_team_code)" + strCondition);
        }


        if (Strings.isNotBlank(salesTeamTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, salesTeamTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(slt.sales_team_title)" + strCondition +
                    "or lower(slt.sales_team_title)" + strCondition +
                    ")"
            );
        }

        if (!excludeSalesTeamIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, excludeSalesTeamIds, 0);
            sql.AND();
            sql.WHERE("slt.sales_team_id" + strCondition);
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (slt.active_at <= now() and (slt.expire_at > now( ) or slt.expire_at is null)) and slt.enable_status = 1 and slt.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {

            sql.AND();
            sql.WHERE("slt.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {
            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(slt.sales_team_code)" + strCondition +
                    "or lower(slt.sales_team_title)" + strCondition +
                    "or lower(slt.sales_team_title)" + strCondition +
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

        if (aliasTables.contains("sltcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as sltcrb on sltcrb.user_auth_id = slt.created_by");
        }

        if (aliasTables.contains("sltupb")){

            sql.LEFT_OUTER_JOIN("user_auth as sltupb on sltupb.user_auth_id = slt.updated_by");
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
    private List<Map<String, Object>> getSalesmanBySalesTeamId(Headers headers, UUID salesTeamId){

        SQL sql = new SQL();

        sql.FROM("salesman_team as smt");

        sql.WHERE("smt.sales_team_id" + appUtil.uuidToStringWithQuote(salesTeamId));

        sql.WHERE("smt.deleted_status = 0");

        sql.SELECT("*");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("salesmanTeamId", appUtil.hasColumn(rs, "salesman_team_id"));
            objMap.put("salesReferenceId", appUtil.hasColumn(rs, "sales_reference_id"));
            objMap.put("salesman", salesmanUtil.getSelectionBySalesmanId(headers, (UUID) appUtil.hasColumn(rs, "salesman_id"), false));
            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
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
    public Map<String, Object> getDetailBySalesTeamId(Headers headers, UUID salesTeamId) {

        SQL sql = new SQL();

        sql.FROM("sales_team as slt");

        sql.WHERE("slt.sales_team_id" + appUtil.uuidToStringWithQuote(salesTeamId));

        sql.AND();
        sql.WHERE("slt.deleted_status = 0");

        sql.SELECT("slt.sales_group_id");
        sql.SELECT("slt.sales_team_id");
        sql.SELECT("slt.sales_team_code");
        sql.SELECT("slt.sales_team_title");
        sql.SELECT("slt.active_at");
        sql.SELECT("slt.expire_at");
        sql.SELECT("slt.enable_status");
        sql.SELECT("slt.created_by");
        sql.SELECT("slt.created_at");
        sql.SELECT("slt.updated_by");
        sql.SELECT("slt.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("salesGroup", salesGroupUtil.getSelectionBySalesGroupId(headers, appUtil.uuidFromString(appUtil.hasColumn(rs, "sales_group_id").toString()), false));

            objMap.put("salesTeamId", appUtil.hasColumn(rs, "sales_team_id"));
            objMap.put("salesTeamCode", appUtil.hasColumn(rs, "sales_team_code"));
            objMap.put("salesTeamTitle", appUtil.hasColumn(rs, "sales_team_title"));
            objMap.put("salesmanTeams", getSalesmanBySalesTeamId(headers, (UUID) appUtil.hasColumn(rs, "sales_team_id")));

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

