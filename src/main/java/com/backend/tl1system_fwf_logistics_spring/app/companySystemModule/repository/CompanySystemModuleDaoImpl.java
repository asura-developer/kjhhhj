package com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.repository;

import com.backend.tl1system_fwf_logistics_spring.app.company.util.CompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository.CompanySystemAuthorityDao;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository.CompanySystemAuthorityDaoImpl;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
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
public class CompanySystemModuleDaoImpl implements CompanySystemModuleDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final CompanyUtil companyUtil;
    private final UserAuthUtil userAuthUtil;
    private final JdbcTemplate jdbcTemplate;
    private final CompanySystemAuthorityDao companySystemAuthorityDao;

    @Override
    public List<Map<String, Object>> listing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, false).toString();
        return jdbcTemplate.query(sql, listMapper(headers, fields));
    }

    @Override
    public Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, true).toString();
        return sqlUtil.recordCountAble(sql);
    }

    private SQL listingSqlBuilder(Headers headers, Map<String, Object> filter, List<String> fields) {

        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

        String search = (String) filter.get("search");
        List<UUID> companyIds = (List<UUID>) filter.get("companyIds");
        List<String> systemModuleCodes = (List<String>) filter.get("systemModuleCodes");
        String moduleTitle = (String) filter.get("moduleTitle");
        List<UUID> excludeCompanySystemModuleIds = (List<UUID>) filter.get("excludeCompanySystemModuleIds");
        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");

        SQL sql = new SQL() {};

        sql.FROM("company_system_module as csm");
        sql.JOIN("system_module as sm on sm.system_module_id = csm.system_module_id");
        sql.LEFT_OUTER_JOIN("company_system_module_title as csmt on csmt.company_system_module_id = csm.company_system_module_id and csmt.lang = '" + headers.getLanguage() + "' and csmt.enable_status = 1 and csmt.deleted_status = 0");

        if (aliasTables.contains("cpn") || !companyIds.isEmpty()) {

            sql.LEFT_OUTER_JOIN("company as cpn on cpn.company_id = csm.company_id");
            sql.LEFT_OUTER_JOIN("company_title as cpnt on cpnt.company_id = cpn.company_id and cpnt.lang = '"+ headers.getLanguage() +"' and cpnt.enable_status = 1 and cpnt.deleted_status = 0");

            if (!companyIds.isEmpty()) {

                String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyIds, 1);
                sql.WHERE("cpn.company_id" + strCondition);
            }
        }

        // WHERE CLAUSE
        sql.WHERE("csm.visible_status = 1", "csm.deleted_status = 0");

        if ((systemModuleCodes != null) && !systemModuleCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, systemModuleCodes);
            sql.AND();
            sql.WHERE("lower(sm.system_module_code)" + strCondition);
        }

        if (Strings.isNotBlank(moduleTitle)) {

            String strCondition = sqlUtil.setQueryCondition(headers, moduleTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(csm.module_title)" + strCondition +
                    "or lower(csmt.module_title)" + strCondition +
                    ")"
            );
        }

        if ((excludeCompanySystemModuleIds != null) && !excludeCompanySystemModuleIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, excludeCompanySystemModuleIds, 0);
            sql.AND();
            sql.WHERE("csm.company_system_module_id" + strCondition);
        }

        if (activeStatus != null) {
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (csm.active_at <= now() and (csm.expire_at > now( ) or csm.expire_at is null)) and csm.enable_status = 1 and csm.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("csm.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(sm.system_module_code)" + strCondition +
                    "or lower(csm.module_title)" + strCondition +
                    "or lower(csmt.module_title)" + strCondition +
                    ")"
            );
        }

        return sql;
    }

    private SQL listingSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount) {

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers, filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "module_title_lang") : sql;

        // PAGINATE
        if (!isCount) {

            int pageNum = (int) filter.get("pageNum");
            int pageSize = (int) filter.get("pageSize");

            if (pageSize > 0) {

                sql.LIMIT(pageSize);
                sql.OFFSET((long) (pageNum - 1) * pageSize);
            }
        }

        return sql;
    }

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? (List<String>) headers.getRequestFields() : new ArrayList<>();
            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("companySystemModuleId", appUtil.hasColumn(rs, "company_system_module_id"));
            objMap.put("systemModuleCode", appUtil.hasColumn(rs, "system_module_code"));
            objMap.put("moduleTitle", appUtil.hasColumn(rs, "module_title_lang"));

            if (!listFields.isEmpty()) {

                for (String field : listFields) {

                    switch (field) {

                        case "companySystemAuthorities":
                            objMap.put("companySystemAuthorities", companySystemAuthorityDao.getSelectionByCompanySystemModuleId(headers, (UUID) appUtil.hasColumn(rs, "company_system_module_id"), false));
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
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "csm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "csm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "csm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csm_created_at")));
                            break;

                        case "updatedInfo":
                            Map<String, Object> updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "csm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "csm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "csm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csm_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "csm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "csm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "csm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csm_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "csm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "csm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "csm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csm_updated_at")));
                            break;
                    }
                }
            }

            return objMap;
        };
    }
//    <<<<<< END_COMPANY_SYSTEM_MODULE_LIST >>>>>>


    //    <<<<<< START_COMPANY_SYSTEM_MODULE_DETAIL >>>>>>
    @Override
    public Map<String, Object> selectDetailByCompanySystemRoleId(Headers headers, UUID companySystemModuleId) {

        String sql = new SQL() {{

            FROM("company_system_module as csm");

            WHERE("csm.deleted_status = 0 and csm.enable_status");

            SELECT("csm.company_system_module_id");
            SELECT("sm.system_module_code");
            SELECT("csm.module_title");

            SELECT("csm.company_id");
            SELECT("csm.company_code");
            SELECT("csm.company_title");

            SELECT("(" +
                    "case " +
                    "   when (csm.active_at <= now() and (csm.expire_at > now( ) or csm.expire_at is null)) " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") as active_status"
            );

            SELECT("csm.active_at as active_at");
            SELECT("csm.expire_at as expire_at");
            SELECT("csm.visible_status as visible_status");
            SELECT("csm.enable_status as enable_status");

            SELECT("csm.created_by");
            SELECT("csm.created_at");
            SELECT("csm.updated_by");
            SELECT("csm.updated_at");
        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            Map<String, Object> companyMap = new LinkedHashMap<>();

            companyMap.put("companyId", appUtil.hasColumn(rs, "company_id"));
            companyMap.put("companyCode", appUtil.hasColumn(rs, "company_code"));
            companyMap.put("companyTitle", appUtil.hasColumn(rs, "company_title"));
            objMap.put("company", companyMap);

            objMap.put("companySystemModuleId", appUtil.hasColumn(rs, "company_system_module_id"));
            objMap.put("systemModuleCode", appUtil.hasColumn(rs, "system_module_code"));
            objMap.put("moduleTitle", appUtil.hasColumn(rs, "module_title"));

            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));
            objMap.put("visibleStatus", appUtil.hasColumn(rs, "visible_status"));
            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));

            // Created Info
            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "created_at")));

            // Updated Info
            objMap.put("updatedBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "updated_by"), false));
            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "updated_at")));

            return objMap;
        };
        try {

            return jdbcTemplate.queryForObject(sql, mapper);
        } catch (Exception e) {

            return null;
        }
    }

    //    <<<<<< COMPANY_SYSTEM_ROLE_SELECTION >>>>>>
    @Override
    public List<Map<String, Object>> selectSelectionByCompanySystemRoleId(Headers headers, UUID companySystemRoleId, Boolean isCheckedExist) {

        String language = headers.getLanguage() != null ? "_" + headers.getLanguage() : "";

        String sql = new SQL() {{
            SELECT_DISTINCT("csm.company_system_module_id");
            SELECT("sm.system_module_code");
            SELECT("COALESCE(csmt.module_title, csm.module_title) as module_title_lang");
            FROM("company_system_module as csm");
            JOIN("system_module sm on sm.system_module_id = csm.system_module_id");
            JOIN("company_system_authority csa on csa.company_system_module_id = csm.company_system_module_id");
            JOIN("company_system_role_authority csrau on csrau.company_system_authority_id = csa.company_system_authority_id");
            WHERE("csrau.company_system_role_id" + appUtil.uuidToStringWithQuote(companySystemRoleId));
            AND();
            WHERE("sm.enable_status = 1",
                    "sm.deleted_status = 0"
            );
            AND();
            WHERE("csm.enable_status = 1",
                    "csm.deleted_status = 0"
            );
            AND();
            WHERE("csa.enable_status = 1",
                    "csa.deleted_status = 0"
            );
            AND();
            WHERE("csrau.enable_status = 1",
                    "csrau.deleted_status = 0"
            );
        }}.toString();

        var mapper = new RowMapper<Map<String, Object>>() {
            @Override
            public Map<String, Object> mapRow(ResultSet rs, int rowNum) throws SQLException {
                Map<String, Object> objMap = new LinkedHashMap<>();
                objMap.put("companySystemModuleId", appUtil.hasColumn(rs, "company_system_module_id"));
                objMap.put("systemModuleCode", appUtil.hasColumn(rs, "system_module_code"));
                objMap.put("moduleTitle", appUtil.hasColumn(rs, "module_title"));
                return objMap;
            }
        };
        try {

            return jdbcTemplate.query(sql, mapper);
        } catch (Exception e) {

            if (isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMPANY_SYSTEM_MODULE_NOT_FOUND");
            }
            return null;
        }
    }
}