
package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.repository;

import com.backend.tl1system_fwf_logistics_spring.app.company.util.CompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.repository.CompanyMobileRoleSectionDao;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.util.CompanyMobileRoleSectionUtil;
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
public class CompanyMobileRoleDaoImpl implements CompanyMobileRoleDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final UserAuthUtil userAuthUtil;
    private final JdbcTemplate jdbcTemplate;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CompanyUtil companyUtil;
    private final CompanyMobileRoleSectionDao companyMobileRoleSectionDao;
    private final CompanyMobileRoleSectionUtil companyMobileRoleSectionUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? (List<String>) headers.getRequestFields() : new ArrayList<>();
            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("companyMobileRoleId", appUtil.hasColumn(rs, "company_mobile_role_id"));
            objMap.put("companyMobileRoleCode", appUtil.hasColumn(rs, "company_mobile_role_code"));
            objMap.put("roleTitle", appUtil.hasColumn(rs, "role_title_lang"));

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

                        case "companyMobileRoleSections":
                            objMap.put("companyMobileRoleSections", companyMobileRoleSectionDao.getSelectionListByCompanyMobileRoleId(headers, (UUID) appUtil.hasColumn(rs, "company_mobile_role_id")));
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
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cmr_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cmr_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cmr_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cmr_created_at")));
                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cmr_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cmr_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cmr_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cmr_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cmr_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cmr_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cmr_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cmr_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cmr_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cmr_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cmr_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cmr_updated_at")));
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
        List<UUID> excludeCompanyMobileRoleIds = (List<UUID>) filter.get("excludeCompanyMobileRoleIds");
        String roleTitle = (String) filter.get("roleTitle");
        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");
        List<UUID> companyIds = (List<UUID>) filter.get("companyIds");
        List<String> companyMobileRoleCodes = (List<String>) filter.get("companyMobileRoleCodes");

        SQL sql = new SQL();

        sql.FROM("company_mobile_role as cmr");

        sql.LEFT_OUTER_JOIN("company_mobile_role_title as cmrt on cmrt.company_mobile_role_id = cmr.company_mobile_role_id and cmrt.lang = '"+ headers.getLanguage() +"' and cmrt.enable_status = 1 and cmrt.deleted_status = 0");

        if (aliasTables.contains("cmrcrb")) {

            sql.LEFT_OUTER_JOIN("user_auth as cmrcrb on cmrcrb.user_auth_id = cmr.created_by");
        }

        if (aliasTables.contains("cmrupb")){

            sql.LEFT_OUTER_JOIN("user_auth as cmrupb on cmrupb.user_auth_id = cmr.updated_by");
        }

        sql.WHERE("cmr.visible_status = 1", "cmr.deleted_status = 0");

        if (companyIds != null) {

            if(aliasTables.contains("cpn") || !companyIds.isEmpty()){

                sql.LEFT_OUTER_JOIN("company as cpn on cpn.company_id = cmr.company_id");
                sql.LEFT_OUTER_JOIN("company_title as cpnt on cpnt.company_id = cpn.company_id and cpnt.lang = '"+ headers.getLanguage() +"' and cpnt.enable_status = 1 and cpnt.deleted_status = 0");

                if (companyIds != null && !companyIds.isEmpty()) {

                    String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyIds, 1);
                    sql.AND();
                    sql.WHERE("cpn.company_id" + strCondition);
                }
            }
        }

        if ((excludeCompanyMobileRoleIds != null) && !excludeCompanyMobileRoleIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, excludeCompanyMobileRoleIds, 0);
            sql.AND();
            sql.WHERE("cmr.company_mobile_role_id" + strCondition);
        }

        if (Strings.isNotBlank(roleTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, roleTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(cmr.role_title)" + strCondition +
                    "or lower(cmrt.role_title)" + strCondition +
                    ")"
            );
        }

        if (companyMobileRoleCodes != null) {

            if (!companyMobileRoleCodes.isEmpty()) {

                String strCondition = sqlUtil.setQueryConditionUniqueString(headers, companyMobileRoleCodes);
                sql.AND();
                sql.WHERE("lower(cmr.company_mobile_role_code)" + strCondition);
            }
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (cmr.active_at <= now() and (cmr.expire_at > now( ) or cmr.expire_at is null)) and cmr.enable_status = 1 and cmr.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("cmr.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(cmr.company_mobile_role_code)" + strCondition +
                    "or lower(cmr.role_title)" + strCondition +
                    "or lower(cmrt.role_title)" + strCondition +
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
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "cmr.company_mobile_role_id") : sql;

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
    public Map<String, Object> getDetailByCompanyMobileRoleId(Headers headers, UUID companyMobileRoleId) {

        String sql = new SQL() {{
            FROM("company_mobile_role as cmr");

            WHERE("company_mobile_role_id" + appUtil.uuidToStringWithQuote(companyMobileRoleId));
            WHERE("cmr.deleted_status = 0");

            SELECT("cmr.company_mobile_role_id");
            SELECT("cmr.company_mobile_role_code");
            SELECT("cmr.role_title");

            SELECT("cmr.company_id");

            SELECT("cmr.active_at as active_at");
            SELECT("cmr.expire_at as expire_at");

            SELECT("(" +
                    "   case " +
                    "       when cmr.active_at <= now() and (cmr.expire_at > now() or cmr.expire_at is null) " +
                    "           then 1 " +
                    "       else 0" +
                    "   end" +
                    ") as active_status");;
            SELECT("cmr.enable_status as enable_status");

            SELECT("cmr.created_by");
            SELECT("cmr.created_at");
            SELECT("cmr.updated_by");
            SELECT("cmr.updated_at");

        }}.toString();


        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("companyMobileRoleId", appUtil.hasColumn(rs, "company_mobile_role_id"));
            objMap.put("companyMobileRoleCode", appUtil.hasColumn(rs, "company_mobile_role_code"));
            objMap.put("roleTitle", appUtil.hasColumn(rs, "role_title"));

            objMap.put("company", companyUtil.getSelectionByCompanyId(headers, (UUID) appUtil.hasColumn(rs, "company_id"), false));
            objMap.put("companyMobileRoleSections", companyMobileRoleSectionUtil.getSelectionListByCompanyMobileRoleId(headers, companyMobileRoleId));

            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));

            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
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
            return jdbcTemplate.queryForObject(sql, mapper);
        } catch (Exception e) {
            return null;
        }
    }
}

