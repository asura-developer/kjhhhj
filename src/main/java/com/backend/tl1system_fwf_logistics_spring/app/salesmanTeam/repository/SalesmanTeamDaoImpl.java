
package com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.repository;

import com.backend.tl1system_fwf_logistics_spring.app.salesGroup.util.SalesGroupUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesTeam.util.SalesTeamUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.model.Salesman;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.repository.SalesmanRepository;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.util.SalesmanUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.swing.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class SalesmanTeamDaoImpl implements SalesmanTeamDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;
    private final SalesTeamUtil salesTeamUtil;
    private final SalesGroupUtil salesGroupUtil;
    private final SalesmanUtil salesmanUtil;
    private final AuthorityUtil authorityUtil;
    private final SalesmanTeamRepository salesmanTeamRepository;
    private final SalesmanRepository salesmanRepository;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("salesmanTeamId", appUtil.hasColumn(rs, "salesman_team_id"));
            objMap.put("salesReferenceId", appUtil.hasColumn(rs, "sales_reference_id"));

            Map<String, Object> createdByMap;
            Map<String, Object> updatedByMap;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "salesman":
                            objMap.put("salesman", salesmanUtil.getSelectionBySalesmanId(headers, (UUID) appUtil.hasColumn(rs, "slm_salesman_id"), false));

                            break;

                        case "salesTeam":

                            Map<String, Object> salesGroupMap = new LinkedHashMap<>();
                            salesGroupMap.put("salesGroupId", appUtil.hasColumn(rs, "sales_group_id"));
                            salesGroupMap.put("salesGroupCode", appUtil.hasColumn(rs, "sales_group_code"));
                            salesGroupMap.put("salesGroupTitle", appUtil.hasColumn(rs, "sales_group_title_lang"));

                            Map<String, Object> salesTeamMap = new LinkedHashMap<>();
                            salesTeamMap.put("salesTeamId", appUtil.hasColumn(rs, "sales_team_id"));
                            salesTeamMap.put("salesTeamCode", appUtil.hasColumn(rs, "sales_team_code"));
                            salesTeamMap.put("salesTeamTitle", appUtil.hasColumn(rs, "sales_team_title_lang"));
                            salesTeamMap.put("salesGroup", (salesGroupMap.get("salesGroupId") != null && salesGroupMap.get("salesGroupCode") != null && salesGroupMap.get("salesGroupTitle") != null) ? salesGroupMap : salesGroupUtil.getSelectionBySalesGroupId(headers, (UUID) salesGroupMap.get("salesGroupId"), false));

                            objMap.put("salesTeam", (salesTeamMap.get("salesTeamId") != null && salesTeamMap.get("salesTeamCode") != null && salesTeamMap.get("salesTeamTitle") != null) ? salesTeamMap : salesTeamUtil.getSelectionBySalesTeamId(headers, (UUID) salesTeamMap.get("salesTeamId"), false));

                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs,"enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "smt_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "smt_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "smt_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "smt_created_at")));
                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "smt_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "smt_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "smt_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "smt_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "smt_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "smt_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "smt_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "smt_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "smt_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "smt_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "smt_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "smt_updated_at")));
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

        List<UUID> excludeSalesmanTeamIds = (List<UUID>) filter.get("excludeSalesmanTeamIds");
        List<String> salesReferenceIds = (List<String>) filter.get("salesReferenceIds");
        Integer inAuthStatus = (Integer) filter.get("inAuthStatus");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL();

        sql.FROM("salesman_team as smt");

        sql.JOIN("sales_team as slt on slt.sales_team_id = smt.sales_team_id");
        sql.LEFT_OUTER_JOIN("sales_team_title as sltt on sltt.sales_team_id = slt.sales_team_id and sltt.lang = '"+ headers.getLanguage() +"' and sltt.enable_status = 1 and sltt.deleted_status = 0");

        sql.JOIN("salesman as slm on slm.salesman_id = smt.salesman_id");
        sql.JOIN("user_auth as uau on uau.user_auth_id = slm.user_auth_id");

        if (aliasTables.contains("slg")) {

            sql.LEFT_OUTER_JOIN("sales_group as slg on slg.sales_group_id = slt.sales_group_id");
            sql.LEFT_OUTER_JOIN("sales_group_title as slgt on slgt.sales_group_id = slg.sales_group_id and slgt.lang = '"+ headers.getLanguage() +"' and slgt.enable_status = 1 and slgt.deleted_status = 0");

            sql.AND();
            sql.WHERE("slg.enable_status = 1", "slg.deleted_status = 0");
            sql.AND();
            sql.WHERE("(slg.active_at <= now() and (slg.expire_at > now() or slg.expire_at is null))");

        }

        if (aliasTables.contains("smtcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as smtcrb on smtcrb.user_auth_id = smt.created_by");
        }

        if (aliasTables.contains("smtupb")){

            sql.LEFT_OUTER_JOIN("user_auth as smtupb on smtupb.user_auth_id = smt.updated_by");
        }

        // WHERE
        sql.WHERE("slt.company_id" + appUtil.uuidToStringWithQuote(headers.getCompany().getCompanyId()));

        sql.AND();
        sql.WHERE("slt.visible_status = 1", "slt.enable_status = 1", "slt.deleted_status = 0");
        sql.AND();
        sql.WHERE("(slt.active_at <= now() and (slt.expire_at > now() or slt.expire_at is null))");

        sql.AND();
        sql.WHERE("slm.visible_status = 1", "slm.enable_status = 1", "slm.deleted_status = 0");
        sql.AND();
        sql.WHERE("(slm.active_at <= now() and (slm.expire_at > now() or slm.expire_at is null))");

        if (inAuthStatus != null){

            if (inAuthStatus == 1){

                sql.AND();
                sql.WHERE("slm.user_auth_id" + appUtil.uuidToStringWithQuote(headers.getOperatedBy().getUserAuthId()));
            }
            else {

                if (!authorityUtil.verify(headers, List.of("ACSCSM"), 0)){

                    Salesman salesman = salesmanRepository.findByUserAuthId(headers.getOperatedBy().getUserAuthId());

                    if (salesman != null){

                        List<SalesmanTeam> salesmanTeams = salesmanTeamRepository.findBySalesmanId(salesman.getSalesmanId());
                        List<UUID> salesTeamIds = new ArrayList<>();
                        if (!salesmanTeams.isEmpty()) {

                            for (SalesmanTeam salesmanTeam : salesmanTeams) {
                                salesTeamIds.add(salesmanTeam.getSalesTeam().getSalesTeamId());
                            }

                        }

                        String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, salesTeamIds, 1);
                        sql.AND();
                        sql.WHERE("smt.sales_team_id" + strCondition);

                    }
                }
            }
        }

        sql.AND();
        sql.WHERE("smt.deleted_status = 0");

        if (excludeSalesmanTeamIds != null && !excludeSalesmanTeamIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, excludeSalesmanTeamIds, 0);
            sql.AND();
            sql.WHERE("smt.salesman_team_id" + strCondition);
        }

        if (salesReferenceIds != null && !salesReferenceIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, salesReferenceIds);
            sql.AND();
            sql.WHERE("lower(smt.sales_reference_id)" + strCondition);
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (smt.active_at <= now() and (smt.expire_at > now( ) or smt.expire_at is null)) and smt.enable_status = 1 and smt.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {

            sql.AND();
            sql.WHERE("smt.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {
            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(smt.sales_reference_id)" + strCondition +
                    "or lower(slm.account_number)" + strCondition +
                    "or lower(uau.full_name)" + strCondition +
                    "or lower(uau.first_name)" + strCondition +
                    "or lower(uau.last_name)" + strCondition +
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

        // SORTING
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "smt.id") : sql;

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
    public Map<String, Object> getDetailBySalesmanTeamId(Headers headers, UUID salesmanTeamId) {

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

