
package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemModule.repository;

import com.backend.tl1system_fwf_logistics_spring.app.company.util.CompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.repository.CompanyCustomerSystemAuthorityDao;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemModule.util.CompanyCustomerSystemModuleUtil;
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
public class CompanyCustomerSystemModuleDaoImpl implements CompanyCustomerSystemModuleDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final CompanyCustomerSystemModuleUtil companyCustomerSystemModuleUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;
    private final CompanyUtil companyUtil;
    private final CompanyCustomerSystemAuthorityDao companyCustomerSystemAuthorityDao;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("companyCustomerSystemModuleId", appUtil.hasColumn(rs, "company_customer_system_module_id"));
            objMap.put("systemModuleCode", appUtil.hasColumn(rs, "system_module_code"));
            objMap.put("moduleTitle", appUtil.hasColumn(rs, "module_title_lang"));

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "companyCustomerSystemAuthorities":
                            objMap.put("companyCustomerSystemAuthorities", companyCustomerSystemAuthorityDao.getSelectionByCompanyCustomerSystemModuleId(headers, (UUID) appUtil.hasColumn(rs, "company_customer_system_module_id"), false));
                            break;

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

                        case "activeAt":
                            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
                            break;

                        case "expireAt":
                            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));
                            break;

                        case "createdInfo":
                            Map<String, Object> createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "ccsm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "ccsm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "ccsm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "ccsm_created_at")));
                            break;

                        case "updatedInfo":
                            Map<String, Object> updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "ccsm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "ccsm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "ccsm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "ccsm_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "ccsm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "ccsm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "ccsm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "ccsm_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "ccsm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "ccsm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "ccsm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "ccsm_updated_at")));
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
        List<UUID> companyIds = (List<UUID>) filter.get("companyIds");
        List<String> systemModuleCodes = (List<String>) filter.get("systemModuleCodes");
        String moduleTitle = (String) filter.get("moduleTitle");
        List<UUID> excludeCompanyCustomerSystemModuleIds = (List<UUID>) filter.get("excludeCompanyCustomerSystemModuleIds");
        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");

        SQL sql = new SQL() {};

        sql.FROM("company_customer_system_module as ccsm");
        sql.JOIN("system_module as sm on sm.system_module_id = ccsm.system_module_id");
        sql.LEFT_OUTER_JOIN("company_customer_system_module_title as ccsmt on ccsmt.company_customer_system_module_id = ccsm.company_customer_system_module_id and ccsmt.lang = '" + headers.getLanguage() + "' and ccsmt.enable_status = 1 and ccsmt.deleted_status = 0");

        sql.WHERE("ccsm.visible_status = 1", "ccsm.deleted_status = 0");

        if (aliasTables.contains("cpn") || !companyIds.isEmpty()) {

            sql.LEFT_OUTER_JOIN("company as cpn on cpn.company_id = ccsm.company_id");
            sql.LEFT_OUTER_JOIN("company_title as cpnt on cpnt.company_id = cpn.company_id and cpnt.lang = '"+ headers.getLanguage() +"' and cpnt.enable_status = 1 and cpnt.deleted_status = 0");

            if (!companyIds.isEmpty()) {

                String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyIds, 1);
                sql.AND();
                sql.WHERE("cpn.company_id" + strCondition);
            }
        }


        if ((systemModuleCodes != null) && !systemModuleCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, systemModuleCodes);
            sql.AND();
            sql.WHERE("lower(sm.system_module_code)" + strCondition);
        }

        if (Strings.isNotBlank(moduleTitle)) {

            String strCondition = sqlUtil.setQueryCondition(headers, moduleTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(ccsm.module_title)" + strCondition +
                    "or lower(ccsmt.module_title)" + strCondition +
                    ")"
            );
        }

        if ((excludeCompanyCustomerSystemModuleIds != null) && !excludeCompanyCustomerSystemModuleIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, excludeCompanyCustomerSystemModuleIds, 0);
            sql.AND();
            sql.WHERE("ccsm.company_customer_system_module_id" + strCondition);
        }

        if (activeStatus != null) {
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (ccsm.active_at <= now() and (ccsm.expire_at > now( ) or ccsm.expire_at is null)) and ccsm.enable_status = 1 and ccsm.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("ccsm.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(sm.system_module_code)" + strCondition +
                    "or lower(ccsm.module_title)" + strCondition +
                    "or lower(ccsmt.module_title)" + strCondition +
                    ")"
            );
        }



        // WHERE



        //if (!companyCustomerSystemModuleCodes.isEmpty()) {


        //}


        if (activeStatus != null){


        }

        if (enableStatus != null) {


        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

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
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "ccsm.id") : sql;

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
    public Map<String, Object> getDetailByCompanyCustomerSystemModuleId(Headers headers, UUID companyCustomerSystemModuleId) {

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

