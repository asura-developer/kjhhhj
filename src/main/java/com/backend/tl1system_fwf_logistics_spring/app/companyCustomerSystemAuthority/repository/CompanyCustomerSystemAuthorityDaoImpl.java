
package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.repository;

import com.backend.tl1system_fwf_logistics_spring.app.company.util.CompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.util.CompanyCustomerSystemAuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.util.CompanyCustomerSystemAuthorityPlatformUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class CompanyCustomerSystemAuthorityDaoImpl implements CompanyCustomerSystemAuthorityDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final UserAuthUtil userAuthUtil;
    private final CompanyUtil companyUtil;
    private final CompanyCustomerSystemAuthorityPlatformUtil companyCustomerSystemAuthorityPlatformUtil;
    private final JdbcTemplate jdbcTemplate;
    private final MsgLocaleUtil msgLocaleUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("companyCustomerSystemAuthorityId", appUtil.hasColumn(rs, "company_customer_system_authority_id"));
            objMap.put("systemAuthorityCode", appUtil.hasColumn(rs, "system_authority_code"));
            objMap.put("authorityTitle", appUtil.hasColumn(rs, "authority_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "company":
                            Map<String, Object> companyMap = new LinkedHashMap<>();
                            companyMap.put("companyId", appUtil.hasColumn(rs, "company_id"));
                            companyMap.put("companyCode", appUtil.hasColumn(rs, "company_code"));
                            companyMap.put("companyTitle", appUtil.hasColumn(rs, "company_title_lang"));

                            objMap.put("company", (companyMap.get("companyId") != null && companyMap.get("companyCode") != null && companyMap.get("companyTitle") != null) ? companyMap : companyUtil.getSelectionByCompanyId(headers, (UUID) companyMap.get("companyId"), false));
                            break;

                        case "companyCustomerSystemModule":
                            Map<String, Object> companyCustomerSystemModuleMap = new LinkedHashMap<>();
                            companyCustomerSystemModuleMap.put("companyCustomerSystemModuleId", appUtil.hasColumn(rs,"company_customer_system_module_id"));
                            companyCustomerSystemModuleMap.put("moduleTitle", appUtil.hasColumn(rs,"module_title_lang"));

                            objMap.put("companyCustomerSystemModule", companyCustomerSystemModuleMap);
                            break;

                        case "activeAt":
                            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"active_at")));
                            break;

                        case "expireAt":
                            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"expire_at")));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs,"active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs,"enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "ccsa_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "ccsa_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "ccsa_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "ccsa_created_at")));
                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "ccsa_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "ccsa_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "ccsa_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "ccsa_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "ccsa_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "ccsa_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "ccsa_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "ccsa_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "ccsa_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "ccsa_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "ccsa_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "ccsa_updated_at")));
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

        List<UUID> excludeCompanyCustomerSystemAuthorityIds = (List<UUID>) filter.get("excludeCompanyCustomerSystemAuthorityIds");
        List<UUID> companyCustomerSystemModuleIds = (List<UUID>) filter.get("companyCustomerSystemModuleIds");
        List<String> systemAuthorityCodes = (List<String>) filter.get("systemAuthorityCodes");
        String authorityTitle = (String) filter.get("authorityTitle");
        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");
        List<UUID> companyIds = (List<UUID>) filter.get("companyIds");

        SQL sql = new SQL(){};

        sql.FROM("company_customer_system_authority as ccsa");

        sql.JOIN("system_authority as sau on sau.system_authority_id = ccsa.system_authority_id");
        sql.LEFT_OUTER_JOIN("company_customer_system_authority_title as ccsat on ccsat.company_customer_system_authority_id = ccsa.company_customer_system_authority_id and ccsat.lang = '"+ headers.getLanguage() +"' and ccsat.enable_status = 1 and ccsat.deleted_status = 0");

        sql.WHERE("ccsa.visible_status = 1", "ccsa.deleted_status = 0");

        if (aliasTables.contains("ccsacrb")) {

            sql.LEFT_OUTER_JOIN("user_auth as ccsacrb on ccsacrb.user_auth_id = ccsa.created_by");
        }

        if (aliasTables.contains("ccsapb")){

            sql.LEFT_OUTER_JOIN("user_auth as ccsapb on ccsapb.user_auth_id = ccsa.updated_by");
        }

        if(aliasTables.contains("cpn") || aliasTables.contains("cpncsm") || !companyIds.isEmpty()){

            sql.LEFT_OUTER_JOIN("company_customer_system_module as cpncsm on cpncsm.company_customer_system_module_id = ccsa.company_customer_system_module_id");
            sql.LEFT_OUTER_JOIN("company as cpn on cpn.company_id = cpncsm.company_id");
            sql.LEFT_OUTER_JOIN("company_customer_system_module_title as cpncsmt on cpncsmt.company_customer_system_module_id = cpncsm.company_customer_system_module_id and cpncsmt.lang = '"+ headers.getLanguage() +"' and cpncsmt.enable_status = 1 and cpncsmt.deleted_status = 0");

            if (companyIds != null && !companyIds.isEmpty()) {

                String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyIds, 1);
                sql.AND();
                sql.WHERE("cpn.company_id" + strCondition);
            }
        }


        if (companyCustomerSystemModuleIds != null && !companyCustomerSystemModuleIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyCustomerSystemModuleIds, 1);
            sql.AND();
            sql.WHERE("ccsa.company_customer_system_module_id" + strCondition);
        }

        if ((excludeCompanyCustomerSystemAuthorityIds != null) && !excludeCompanyCustomerSystemAuthorityIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, excludeCompanyCustomerSystemAuthorityIds, 0);
            sql.AND();
            sql.WHERE("ccsa.company_customer_system_authority_id" + strCondition);
        }

        if (Strings.isNotBlank(authorityTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, authorityTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(ccsa.authority_title)" + strCondition +
                    "or lower(ccsat.authority_title)" + strCondition +
                    ")"
            );
        }

        if (systemAuthorityCodes != null) {

            if (!systemAuthorityCodes.isEmpty()) {

                String strCondition = sqlUtil.setQueryConditionUniqueString(headers, systemAuthorityCodes);
                sql.AND();
                sql.WHERE("lower(sau.system_authority_code)" + strCondition);
            }
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (ccsa.active_at <= now() and (ccsa.expire_at > now( ) or ccsa.expire_at is null)) and ccsa.enable_status = 1 and ccsa.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("ccsa.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(ccsa.authority_title)" + strCondition +
                    "or lower(ccsat.authority_title)" + strCondition +
                    "or lower(sau.system_authority_code)" + strCondition +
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
        // sql = !isCount ? sqlUtil.orderBy(sql, sorting, "id") : sql;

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
    public Map<String, Object> getDetailByCompanyCustomerSystemAuthorityId(Headers headers, UUID companyCustomerSystemAuthorityId) {

        SQL sql = new SQL();

        sql.FROM("company_customer_system_authority as ccsa");
        sql.JOIN("system_authority as sau on sau.system_authority_id = ccsa.system_authority_id");

        sql.WHERE("ccsa.company_customer_system_authority_id" + appUtil.uuidToStringWithQuote(companyCustomerSystemAuthorityId));

        sql.AND();
        sql.WHERE("ccsa.deleted_status = 0");

        sql.SELECT("ccsa.company_customer_system_authority_id");
        sql.SELECT("sau.system_authority_code");
        sql.SELECT("ccsa.authority_title");
        sql.SELECT("ccsa.active_at");
        sql.SELECT("ccsa.expire_at");
        sql.SELECT("ccsa.enable_status");

        sql.SELECT("ccsa.created_by");
        sql.SELECT("ccsa.created_at");
        sql.SELECT("ccsa.updated_by");
        sql.SELECT("ccsa.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("companyCustomerSystemAuthorityId", appUtil.hasColumn(rs, "company_customer_system_authority_id"));
            objMap.put("systemAuthorityCode", appUtil.hasColumn(rs, "system_authority_code"));
            objMap.put("authorityTitle", appUtil.hasColumn(rs, "authority_title"));

            objMap.put("companyCustomerSystemAuthorityPlatforms", companyCustomerSystemAuthorityPlatformUtil.getSelectionListByCompanyCustomerSystemAuthorityId(headers, companyCustomerSystemAuthorityId));

            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));
            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));

            // created info
            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "created_at")));

            // updated info
            objMap.put("updatedBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "updated_by"), false));
            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "updated_at")));


            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            return null;
        }
    }

    @Override
    public List<Map<String, Object>> getSelectionByCompanyCustomerSystemRoleIdAndCompanyCustomerSystemModuleId(Headers headers, UUID companyCustomerSystemRoleId, UUID companyCustomerSystemModuleId, Boolean isCheckedExist) {

        String language = headers.getLanguage() != null ? "_" + headers.getLanguage() : "";

        SQL sql = new SQL(){};

        sql.FROM("company_customer_system_authority as ccsa");

        sql.LEFT_OUTER_JOIN("company_customer_system_authority_title as ccsat on ccsat.company_customer_system_authority_id = ccsa.company_customer_system_authority_id and ccsat.lang = '"+ headers.getLanguage() +"' and ccsat.enable_status = 1 and ccsat.deleted_status = 0");
        sql.JOIN("system_authority as sau on ccsa.system_authority_id = sau.system_authority_id");
        sql.LEFT_OUTER_JOIN("company_customer_system_role_authority as ccsra on ccsa.company_customer_system_authority_id = ccsra.company_customer_system_authority_id " +
                "and ccsra.id = ( " +
                "   select max(id) " +
                "   from company_customer_system_role_authority " +
                "   where company_customer_system_authority_id = ccsra.company_customer_system_authority_id " +
                "   and company_customer_system_role_id" + appUtil.uuidToStringWithQuote(companyCustomerSystemRoleId) + " " +
                "   and enable_status = 1 and deleted_status = 0" +
                ")"
        );

        sql.WHERE("ccsa.company_customer_system_module_id" + appUtil.uuidToStringWithQuote(companyCustomerSystemModuleId));

        sql.AND();
        sql.WHERE("ccsa.enable_status = 1", "ccsa.deleted_status = 0");

        sql.AND();
        sql.WHERE("sau.enable_status = 1", "sau.deleted_status = 0");

        sql.SELECT("ccsra.company_customer_system_role_authority_id");
        sql.SELECT("ccsa.company_customer_system_authority_id");
        sql.SELECT("sau.system_authority_code");
        sql.SELECT("COALESCE(ccsat.authority_title, ccsa.authority_title) as authority_title_lang");
        sql.SELECT("ccsra.active_at as active_at");
        sql.SELECT("ccsra.expire_at as expire_at");

        sql.ORDER_BY("authority_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("companyCustomerSystemRoleAuthorityId", appUtil.hasColumn(rs, "company_customer_system_role_authority_id"));
            objMap.put("companyCustomerSystemAuthorityId", appUtil.hasColumn(rs, "company_customer_system_authority_id"));
            objMap.put("systemAuthorityCode", appUtil.hasColumn(rs, "system_authority_code"));
            objMap.put("authorityTitle", appUtil.hasColumn(rs, "authority_title_lang"));
            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));
            objMap.put("selected", appUtil.hasColumn(rs, "company_customer_system_role_authority_id") == null ? 0 : 1);

            return objMap;
        };

        try {

            return jdbcTemplate.query(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, msgLocaleUtil.setMessage(headers.getRequest(), "AUTHORITY_ID_NOT_FOUND"));

            }

            return new ArrayList<>();
        }

    }

    @Override
    public List<Map<String, Object>> getSelectionByCompanyCustomerSystemModuleId(Headers headers, UUID companyCustomerSystemModuleId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("company_customer_system_authority ccsa");

        sql.JOIN("system_authority as sysau on sysau.system_authority_id = ccsa.system_authority_id");
        sql.JOIN("company_customer_system_module as csm on csm.company_customer_system_module_id = ccsa.company_customer_system_module_id");
        sql.LEFT_OUTER_JOIN("company_customer_system_authority_title as ccsat on ccsat.company_customer_system_authority_id = ccsa.company_customer_system_authority_id and ccsat.lang = '"+ headers.getLanguage() +"' and ccsat.enable_status = 1 and ccsat.deleted_status = 0");

        sql.WHERE("csm.company_customer_system_module_id" + appUtil.uuidToStringWithQuote(companyCustomerSystemModuleId));

        sql.AND();
        sql.WHERE("ccsa.deleted_status = 0", "ccsa.deleted_status = 0");

        sql.AND();
        sql.WHERE("sysau.enable_status = 1", "sysau.deleted_status = 0");

        sql.AND();
        sql.WHERE("csm.enable_status = 1", "csm.deleted_status = 0");

        sql.SELECT("ccsa.company_customer_system_authority_id");
        sql.SELECT("sysau.system_authority_code");
        sql.SELECT("COALESCE(ccsat.authority_title, ccsa.authority_title) as authority_title_lang");
        sql.SELECT("ccsa.active_at");
        sql.SELECT("ccsa.expire_at");

        var mapper = new RowMapper<Map<String, Object>>() {
            @Override
            public Map<String, Object> mapRow(ResultSet rs, int rowNum) throws SQLException {

                Map<String, Object> objMap = new LinkedHashMap<>();
                objMap.put("companyCustomerSystemAuthorityId", appUtil.hasColumn(rs, "company_customer_system_authority_id"));
                objMap.put("systemAuthorityCode", appUtil.hasColumn(rs, "system_authority_code"));
                objMap.put("authorityTitle", appUtil.hasColumn(rs, "authority_title_lang"));
                objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
                objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));

                return objMap;
            }
        };

        if (isCheckedExist) {

            throw new ResponseStatusException(HttpStatus.NOT_FOUND, msgLocaleUtil.setMessage(headers.getRequest(), "AUTHORITY_ID_NOT_FOUND"));

        }

        return jdbcTemplate.query(sql.toString(), mapper);
    }
}

