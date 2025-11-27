
package com.backend.tl1system_fwf_logistics_spring.app.subCompany.repository;

import com.backend.tl1system_fwf_logistics_spring.app.company.util.CompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.util.SubCompanyUtil;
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
public class SubCompanyDaoImpl implements SubCompanyDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final CompanyUtil companyUtil;
    private final JdbcTemplate jdbcTemplate;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? (List<String>) headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            //** SAMPLE DEFAULT objMap
            objMap.put("subCompanyId", appUtil.hasColumn(rs, "sub_company_id"));
            objMap.put("subCompanyCode", appUtil.hasColumn(rs, "sub_company_code"));
            objMap.put("subCompanyTitle", appUtil.hasColumn(rs, "sub_company_title_lang"));

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {
                        case "company":
                            Map<String, Object> companyMap = new LinkedHashMap<>();
                            companyMap.put("companyId", appUtil.hasColumn(rs, "company_id"));
                            companyMap.put("companyCode", appUtil.hasColumn(rs, "company_code"));
                            companyMap.put("companyTitle", appUtil.hasColumn(rs, "company_title_lang"));
                            objMap.put("company", (companyMap.get("companyId") != null && companyMap.get("companyCode") != null && companyMap.get("companyTitle") != null) ? companyMap : companyUtil.getSelectionByCompanyId(headers, (UUID) appUtil.hasColumn(rs, "company_id"), false));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            Map<String, Object> createdByMap = new LinkedHashMap<>();
//                                createdByMap.put("userAuthId", hasColumn(rs, "branch_created_by", "String"));
//                                createdByMap.put("username", hasColumn(rs, "branch_created_by_username", "String"));
//                                createdByMap.put("fullName", hasColumn(rs, "branch_created_by_full_name", "String"));
//
//                                objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : null);
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "sub_company_created_at")));
                            break;

                        case "updatedInfo":
                            Map<String, Object> updatedByMap = new LinkedHashMap<>();
//                                updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "updated_by_user_auth_id"));
//                                updatedByMap.put("username", appUtil.hasColumn(rs, "updated_by_username"));
//                                updatedByMap.put("fullName", appUtil.hasColumn(rs, "updated_by_full_name"));

//                                objMap.put("updatedBy", Strings.isNotBlank(appUtil.hasColumn(rs, "updated_by_user_auth_id")) ? updatedByMap : null);
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "sub_company_updated_at")));
                            break;

                    }
                }
            }

            return objMap;
        };
    }


    private SQL listingSqlBuilder(Headers headers, Map<String, Object> filter, List<String> fields){

        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));
        List<UUID> companyIds = (List<UUID>) filter.get("companyIds");
        List<UUID> subCompanyIds = (List<UUID>) filter.get("subCompanyIds");
        List<String> subCompanyCodes = (List<String>) filter.get("subCompanyCodes");

        String subCompanyTitle = (String) filter.get("subCompanyTitle");
        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");
        String search = (String) filter.get("search");

        SQL sql = new SQL(){};

        sql.FROM("sub_company as scpn");
        sql.LEFT_OUTER_JOIN("sub_company_title as scpnt on scpnt.sub_company_id = scpn.sub_company_id and scpnt.lang = '"+ headers.getLanguage() +"' and scpnt.enable_status = 1 and scpnt.deleted_status = 0");

        sql.WHERE("scpn.visible_status = 1", "scpn.deleted_status = 0");

        if(aliasTables.contains("cpn")){

            sql.LEFT_OUTER_JOIN("company as cpn on cpn.company_id = scpn.company_id");
            sql.LEFT_OUTER_JOIN("company_title as cpnt on cpnt.company_id = cpn.company_id and cpnt.lang = '"+ headers.getLanguage() +"' and cpnt.enable_status = 1 and cpnt.deleted_status = 0");
        }

        if (!subCompanyIds.isEmpty()){
            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers,subCompanyIds, 1);
            sql.AND();
            sql.WHERE("scpn.sub_company_id" + strCondition);
        }

        if (!subCompanyCodes.isEmpty()){
            String strCondition = sqlUtil.setQueryConditionUniqueString(headers,subCompanyCodes);
            sql.AND();
            sql.WHERE("lower(scpn.sub_company_code)"+ strCondition);
        }

        if (!companyIds.isEmpty()) {
            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyIds, 1);
            sql.AND();
            sql.WHERE("scpn.company_id" + strCondition);
        }

        if (Strings.isNotBlank(subCompanyTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, subCompanyTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(scpn.sub_company_title)" + strCondition +
                    "or lower(scpnt.sub_company_title)" + strCondition +
                    ")"
            );
        }


        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (scpn.active_at <= now() and (scpn.expire_at > now( ) or scpn.expire_at is null)) and scpn.enable_status = 1 and scpn.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("scpn.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(scpn.sub_company_code)" + strCondition +
                    "or lower(scpn.sub_company_title)" + strCondition +
                    "or lower(scpnt.sub_company_title)" + strCondition +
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

//        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "scpn.sub_company_id") : sql;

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
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "scpn.sub_company_id") : sql;


        return sql;
    }

    @Override
    public Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, true).toString();
        return sqlUtil.recordCountAble(sql);
    }

    @Override
    public List<Map<String, Object>> listing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, false).toString();
        return jdbcTemplate.query(sql, listMapper(headers, fields));
    }

    @Override
    public List<Map<String, Object>> exporting(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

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
    public Map<String, Object> selectSubCompanyDetailBySubCompanyId(Headers headers, UUID subCompanyId) {

        String sql = new SQL() {{

        }}.toString();


        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            return objMap;
        };
        try {
            return jdbcTemplate.queryForObject(sql, mapper);
        } catch (Exception e) {
            return null;
        }
    }
}

