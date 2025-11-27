package com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.repository;

import com.backend.tl1system_fwf_logistics_spring.app.company.util.CompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.util.CompanySystemModuleUtil;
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
public class CompanySystemRoleDaoImpl implements CompanySystemRoleDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final UserAuthUtil userAuthUtil;
    private final JdbcTemplate jdbcTemplate;
    private final CompanySystemModuleUtil companySystemModuleUtil;
    private final CompanyUtil companyUtil;

    //    <<<<<< COUNT_LISTING >>>>>>
    @Override
    public Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, true).toString();
        return sqlUtil.recordCountAble(sql);
    }

    //    <<<<<< COMPANY_SYSTEM_ROLE_LIST >>>>>>
    @Override
    public List<Map<String, Object>> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, false).toString();
        return jdbcTemplate.query(sql, listMapper(headers, fields));
    }

    //    <<<<<< ROW_MAPPER >>>>>>
    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? (List<String>) headers.getRequestFields()
                    : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("companySystemRoleId", appUtil.hasColumn(rs, "company_system_role_id"));
            objMap.put("companySystemRoleCode", appUtil.hasColumn(rs, "company_system_role_code"));
            objMap.put("roleTitle", appUtil.hasColumn(rs, "role_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {

                    switch (field) {

                        case "companySystemModules":
                            objMap.put("companySystemModules", companySystemModuleUtil.getSelectionByCompanySystemRoleId(headers, (UUID) appUtil.hasColumn(rs, "company_system_role_id"), false));
                            break;

                        case "company":
                            Map<String, Object> companyMap = new LinkedHashMap<>();
                            companyMap.put("companyId", appUtil.hasColumn(rs, "company_id"));
                            companyMap.put("companyCode", appUtil.hasColumn(rs, "company_code"));
                            companyMap.put("companyTitle", appUtil.hasColumn(rs, "company_title_lang"));

                            objMap.put("company", companyMap);
                            break;

                        case "activeAt":
                            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
                            break;

                        case "expireAt":
                            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "csr_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "csr_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "csr_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csr_created_at")));
                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "csr_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "csr_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "csr_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csr_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "csr_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "csr_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "csr_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csr_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "csr_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "csr_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "csr_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csr_updated_at")));
                            break;
                    }
                }
            }

            return objMap;
        };
    }

    //    <<<<<< SQL_BUILDER >>>>>>
    private SQL listingSqlBuilder(Headers headers, Map<String, Object> filter, List<String> fields) {

        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

        String search = (String) filter.get("search");
        List<UUID> excludeCompanySystemRoleIds = (List<UUID>) filter.get("excludeCompanySystemRoleIds");
        String roleTitle = (String) filter.get("roleTitle");
        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");
        List<UUID> companyIds = (List<UUID>) filter.get("companyIds");
        List<String> companySystemRoleCodes = (List<String>) filter.get("companySystemRoleCodes");

        SQL sql = new SQL() {};

        sql.FROM("company_system_role as csr");

        sql.LEFT_OUTER_JOIN("company_system_role_title as csrt on csrt.company_system_role_id = csr.company_system_role_id and csrt.lang = '"+ headers.getLanguage() +"' and csrt.enable_status = 1 and csrt.deleted_status = 0");

        if (aliasTables.contains("cpn") || !companyIds.isEmpty()) {

            sql.LEFT_OUTER_JOIN("company as cpn on cpn.company_id = csr.company_id");
            sql.LEFT_OUTER_JOIN("company_title as cpnt on cpnt.company_id = cpn.company_id and cpnt.lang = '"+ headers.getLanguage() +"' and cpnt.enable_status = 1 and cpnt.deleted_status = 0");

            if (!companyIds.isEmpty()) {

                String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyIds, 1);
                sql.WHERE("cpn.company_id" + strCondition);
            }
        }

        // WHERE CLAUSE

        UUID companyId = headers.getCompany() != null ? headers.getCompany().getCompanyId() : null;
        sql.WHERE("csr.company_id" + appUtil.uuidToStringWithQuote(companyId));

        sql.AND();
        sql.WHERE("csr.visible_status = 1", "csr.deleted_status = 0");

        if ((excludeCompanySystemRoleIds != null) && !excludeCompanySystemRoleIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, excludeCompanySystemRoleIds, 0);
            sql.AND();
            sql.WHERE("csr.company_system_role_id" + strCondition);
        }

        if (Strings.isNotBlank(roleTitle)) {

            String strCondition = sqlUtil.setQueryCondition(headers, roleTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE(
                    "(lower(csr.role_title)" + strCondition +
                            "or lower(csrt.role_title)" + strCondition +
                            ")"
            );
        }

        if (activeStatus != null) {
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (csr.active_at <= now() and (csr.expire_at > now( ) or csr.expire_at is null)) and csr.enable_status = 1 and csr.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("csr.enable_status = " + enableStatus);
        }

        if ((companySystemRoleCodes != null) && !companySystemRoleCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, companySystemRoleCodes);
            sql.AND();
            sql.WHERE("lower(csr.company_system_role_code)" + strCondition);
        }

        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(csr.company_system_role_code)" + strCondition +
                    "or lower(csr.role_title)" + strCondition +
                    "or lower(csrt.role_title)" + strCondition +
                    ")"
            );
        }

        return sql;
    }

    //    <<<<<< SQL_STATEMENT >>>>>>
    private SQL listingSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields,
                                    List<Map<String, String>> sorting, boolean isCount) {

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers, filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "csr.company_system_role_id") : sql;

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

    //    <<<<<< COMPANY_SYSTEM_ROLE_DETAIL >>>>>>
    @Override
    public Map<String, Object> getDetailByCompanySystemRoleId(Headers headers, UUID companySystemRoleId, Boolean isCheckedExist) {
        String sql = new SQL() {
            {
                FROM("company_system_role as csr");

                WHERE("csr.company_system_role_id" + appUtil.uuidToStringWithQuote(companySystemRoleId));
                WHERE("csr.deleted_status = 0");

                SELECT("csr.company_system_role_id");
                SELECT("csr.company_system_role_code");
                SELECT("csr.role_title");

                SELECT("csr.company_id");

                SELECT("csr.active_at as active_at");
                SELECT("csr.expire_at as expire_at");
                SELECT("csr.visible_status as visible_status");
                SELECT("csr.enable_status as enable_status");

                SELECT("csr.created_by");
                SELECT("csr.created_at");
                SELECT("csr.updated_by");
                SELECT("csr.updated_at");
            }
        }.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("company", companyUtil.getSelectionByCompanyId(headers, (UUID) appUtil.hasColumn(rs, "company_id"), false));
            objMap.put("companySystemModules", companySystemModuleUtil.getSelectionWithAuthorityByCompanySystemRoleId(headers, companySystemRoleId, false));

            objMap.put("companySystemRoleId", appUtil.hasColumn(rs,"company_system_role_id"));
            objMap.put("companySystemRoleCode", appUtil.hasColumn(rs,"company_system_role_code"));

            objMap.put("roleTitle", appUtil.hasColumn(rs,"role_title"));

            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"expire_at")));
            objMap.put("visibleStatus", appUtil.hasColumn(rs,"visible_status"));
            objMap.put("enableStatus", appUtil.hasColumn(rs,"enable_status"));

            // created info
            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"created_at")));

            // updated info
            objMap.put("updatedBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"updated_by"), false));
            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"updated_at")));

            return objMap;
        };
        try {

            return jdbcTemplate.queryForObject(sql, mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMPANY_SYSTEM_ROLE_NOT_FOUND");
            }

            return null;
        }
    }

    @Override
    public Map<String, Object> getSelectionListByCompanySystemRoleId(Headers headers, UUID companySystemRoleId, Boolean isCheckedExist) {

        String sql = new SQL() {{

            FROM("company_system_role as csr");

            LEFT_OUTER_JOIN("company_system_role_title as csrt on csrt.company_system_role_id = csr.company_system_role_id and csrt.lang = '"+ headers.getLanguage() +"' and csrt.enable_status = 1 and csrt.deleted_status = 0");

            WHERE("csr.company_system_role_id" + appUtil.uuidToStringWithQuote(companySystemRoleId));

            AND();
            WHERE("csr.enable_status = 1", "csr.deleted_status = 0");

            SELECT("csr.company_system_role_id");
            SELECT("csr.company_system_role_code");
            SELECT("COALESCE(csrt.role_title, csr.role_title) as role_title_lang");

        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("companySystemRoleId", appUtil.hasColumn(rs, "company_system_role_id"));
            objMap.put("companySystemRoleCode", appUtil.hasColumn(rs, "company_system_role_code"));
            objMap.put("roleTitle", appUtil.hasColumn(rs, "role_title_lang"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql, mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Company System Role ID is not found!");
            }

            return null;
        }
    }
}
