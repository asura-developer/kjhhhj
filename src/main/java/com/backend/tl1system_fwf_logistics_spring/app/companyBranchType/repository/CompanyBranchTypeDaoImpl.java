
package com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.repository;

import com.backend.tl1system_fwf_logistics_spring.app.company.util.CompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.util.CompanyBranchTypeUtil;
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
public class CompanyBranchTypeDaoImpl implements CompanyBranchTypeDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final CompanyBranchTypeUtil companyBranchTypeUtil;
    private final JdbcTemplate jdbcTemplate;
    private final CompanyUtil companyUtil;
    private final UserAuthUtil userAuthUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("companyBranchTypeId", appUtil.hasColumn(rs, "company_branch_type_id"));
            objMap.put("companyBranchTypeCode", appUtil.hasColumn(rs, "company_branch_type_code"));
            objMap.put("branchTypeTitle", appUtil.hasColumn(rs, "branch_type_title_lang"));

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "company":
                            Map<String, Object> companyMap = new LinkedHashMap<>();
                            companyMap.put("companyId", appUtil.hasColumn(rs, "company_id"));
                            companyMap.put("companyCode", appUtil.hasColumn(rs, "company_code"));
                            companyMap.put("companyTitle", appUtil.hasColumn(rs, "company_title"));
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
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cbt_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cbt_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cbt_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cbt_created_at")));
                            break;

                        case "updatedInfo":
                            Map<String, Object> updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cbt_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cbt_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cbt_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cbt_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cbt_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cbt_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cbt_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cbt_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cbt_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cbt_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cbt_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cbt_updated_at")));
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
        List<UUID> companyBranchTypeIds = (List<UUID>) filter.get("companyBranchTypeIds");
        List<String> companyBranchTypeCodes = (List<String>) filter.get("companyBranchTypeCodes");

        String branchTypeTitle = (String) filter.get("branchTypeTitle");
        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");
        String search = (String) filter.get("search");


        SQL sql = new SQL();

        sql.FROM("company_branch_type as cbt");

        sql.LEFT_OUTER_JOIN("company_branch_type_title as cbtt on cbtt.company_branch_type_id = cbt.company_branch_type_id and cbtt.lang = '"+ headers.getLanguage() +"' and cbtt.enable_status = 1 and cbtt.deleted_status = 0");

        if(aliasTables.contains("cpn") || !companyIds.isEmpty()){

            sql.LEFT_OUTER_JOIN("company as cpn on cpn.company_id = cbt.company_id");
            sql.LEFT_OUTER_JOIN("company_title as cpnt on cpnt.company_id = cpn.company_id and cpnt.lang = '"+ headers.getLanguage() +"' and cpnt.enable_status = 1 and cpnt.deleted_status = 0");
        }

        // WHERE
        sql.WHERE("cbt.visible_status = 1", "cbt.deleted_status = 0");

        if (!companyBranchTypeIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyBranchTypeIds, 1);
            sql.AND();
            sql.WHERE("cbt.company_branch_type_id" + strCondition);
        }

        if (!companyBranchTypeCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, companyBranchTypeCodes);
            sql.AND();
            sql.WHERE("lower(cbt.company_branch_type_code)" + strCondition);
        }

        if (Strings.isNotBlank(branchTypeTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, branchTypeTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(cbt.branch_type_title)" + strCondition +
                    "or lower(cbtt.branch_type_title)" + strCondition +
                    ")"
            );
        }
        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (cbt.active_at <= now() and (cbt.expire_at > now( ) or cbt.expire_at is null)) and cbt.enable_status = 1 and cbt.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }


        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("cbt.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(cbt.company_branch_type_code)" + strCondition +
                    "or lower(cbt.branch_type_title)" + strCondition +
                    "or lower(cbtt.branch_type_title)" + strCondition +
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
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "cbt.id") : sql;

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
        sql = sqlUtil.orderBy(sql, sorting, "cbt.id");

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
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "cbt.id") : sql;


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
    public Map<String, Object> getDetailByCompanyBranchTypeId(Headers headers, UUID companyBranchTypeId) {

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

