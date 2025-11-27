
package com.backend.tl1system_fwf_logistics_spring.app.salesman.repository;

import com.backend.tl1system_fwf_logistics_spring.app.company.util.CompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesGroup.util.SalesGroupUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesTeam.util.SalesTeamUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanType.util.SalesmanTypeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.util.SubCompanyUtil;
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

import java.util.*;

@Repository
@RequiredArgsConstructor
public class SalesmanDaoImpl implements SalesmanDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final SalesTeamUtil salesTeamUtil;
    private final SalesGroupUtil salesGroupUtil;
    private final CompanyUtil companyUtil;
    private final SubCompanyUtil subCompanyUtil;
    private final AuthorityUtil authorityUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;
    private final SalesmanTypeUtil salesmanTypeUtil;


    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("salesmanId", appUtil.hasColumn(rs, "salesman_id"));
            objMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));

            Map<String, Object> createdByMap;
            Map<String, Object> updatedByMap;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "userAuth":
                            Map<String, Object> userAuthMap = new LinkedHashMap<>();
                            userAuthMap.put("userAuthId", appUtil.hasColumn(rs, "user_auth_id"));
                            userAuthMap.put("username", appUtil.hasColumn(rs, "username"));
                            userAuthMap.put("firstName", appUtil.hasColumn(rs, "first_name"));
                            userAuthMap.put("lastName", appUtil.hasColumn(rs, "last_name"));
                            userAuthMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
                            userAuthMap.put("gender", appUtil.hasColumn(rs, "gender"));
                            userAuthMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));

                            objMap.put("userAuth", userAuthMap);
                            break;

                        case "company":
                            Map<String, Object> companyMap = new LinkedHashMap<>();
                            companyMap.put("companyId", appUtil.hasColumn(rs, "company_id"));
                            companyMap.put("companyCode", appUtil.hasColumn(rs, "company_code"));
                            companyMap.put("companyTitle", appUtil.hasColumn(rs, "company_title_lang"));

                            objMap.put("company", (companyMap.get("companyId") != null && companyMap.get("companyCode") != null && companyMap.get("companyTitle") != null) ? companyMap : companyUtil.getSelectionByCompanyId(headers, (UUID) companyMap.get("companyId"), false));

                            break;

                        case "subCompany":
                            Map<String, Object> subCompanyMap = new LinkedHashMap<>();
                            subCompanyMap.put("subCompanyId", appUtil.hasColumn(rs, "sub_company_id"));
                            subCompanyMap.put("subCompanyCode", appUtil.hasColumn(rs, "sub_company_code"));
                            subCompanyMap.put("subCompanyTitle", appUtil.hasColumn(rs, "sub_company_title_lang"));

                            objMap.put("subCompany", (subCompanyMap.get("subCompanyId") != null && subCompanyMap.get("subCompanyCode") != null && subCompanyMap.get("subCompanyTitle") != null) ? subCompanyMap : subCompanyUtil.getSelectionBySubCompanyId(headers, (UUID) subCompanyMap.get("subCompanyId"), false));
                            break;

                        case "salesmanType":
                            Map<String, Object> salesmanTypeMap = new LinkedHashMap<>();
                            salesmanTypeMap.put("salesmanTypeId", appUtil.hasColumn(rs, "salesman_type_id"));
                            salesmanTypeMap.put("salesmanTypeCode", appUtil.hasColumn(rs, "salesman_type_code"));
                            salesmanTypeMap.put("salesmanTypeTitle", appUtil.hasColumn(rs, "salesman_type_title_lang"));

                            objMap.put("salesmanType", (salesmanTypeMap.get("salesmanTypeId") != null && salesmanTypeMap.get("salesmanTypeCode") != null && salesmanTypeMap.get("salesmanTypeTitle") != null) ? salesmanTypeMap : salesmanTypeUtil.getSelectionBySalesmanTypeId(headers, (UUID) salesmanTypeMap.get("salesmanTypeId"), false));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "slm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "slm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "slm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "slm_created_at")));
                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "slm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "slm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "slm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "slm_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "slm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "slm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "slm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "slm_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "slm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "slm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "slm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "slm_updated_at")));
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
        List<UUID> subCompanyIds = (List<UUID>) filter.get("subCompanyIds");
        List<UUID> salesTeamIds = (List<UUID>) filter.get("salesTeamIds");
        List<UUID> salesmanTypeIds = (List<UUID>) filter.get("salesmanTypeIds");
        List<String> accountNumbers = (List<String>) filter.get("accountNumbers");
        List<UUID> userAuthIds = (List<UUID>) filter.get("userAuthIds");

        Integer inAuthStatus = (Integer) filter.get("inAuthStatus");
        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");
        List<UUID> excludeSalesmanIds = (List<UUID>) filter.get("excludeSalesmanIds");


        SQL sql = new SQL();

        sql.FROM("salesman as slm");

        if (aliasTables.contains("uau")){

            sql.JOIN("user_auth as uau on uau.user_auth_id = slm.user_auth_id");
        }

        if (aliasTables.contains("slmcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as slmcrb on slmcrb.user_auth_id = slm.created_by");
        }

        if (aliasTables.contains("slmupb")){

            sql.LEFT_OUTER_JOIN("user_auth as slmupb on slmupb.user_auth_id = slm.updated_by");
        }

        if (aliasTables.contains("scpn")) {

            sql.LEFT_OUTER_JOIN("sub_company as scpn on scpn.sub_company_id = slm.sub_company_id");
            sql.LEFT_OUTER_JOIN("sub_company_title as scpnt on scpnt.sub_company_id = scpn.sub_company_id and scpnt.lang = '"+ headers.getLanguage() +"' and scpnt.enable_status = 1 and scpnt.deleted_status = 0");
        }

        if (aliasTables.contains("cpn") || !companyIds.isEmpty()) {

            if (!aliasTables.contains("scpn")) {

                sql.LEFT_OUTER_JOIN("sub_company as scpn on scpn.sub_company_id = slm.sub_company_id");
                sql.LEFT_OUTER_JOIN("sub_company_title as scpnt on scpnt.sub_company_id = scpn.sub_company_id and scpnt.lang = '"+ headers.getLanguage() +"' and scpnt.enable_status = 1 and scpnt.deleted_status = 0");
            }

            sql.LEFT_OUTER_JOIN("company as cpn on cpn.company_id = slm.company_id");
            sql.LEFT_OUTER_JOIN("company_title as cpnt on cpnt.company_id = cpn.company_id and cpnt.lang = '"+ headers.getLanguage() +"' and cpnt.enable_status = 1 and cpnt.deleted_status = 0");

        }

        if (aliasTables.contains("slmt")) {

            sql.JOIN("salesman_type as slmt on slmt.salesman_type_id = slm.salesman_type_id");
            sql.LEFT_OUTER_JOIN("salesman_type_title as slmtt on slmtt.salesman_type_id = slmt.salesman_type_id and slmtt.lang = '"+ headers.getLanguage() +"' and slmtt.enable_status = 1 and slmtt.deleted_status = 0");
        }

        // WHERE
        sql.WHERE("slm.company_id" + appUtil.uuidToStringWithQuote(headers.getCompany().getCompanyId()));

        sql.AND();
        sql.WHERE("slm.visible_status = 1", "slm.deleted_status = 0");

        if (inAuthStatus != null && inAuthStatus == 1){

            sql.AND();
            sql.WHERE("slm.user_auth_id" + appUtil.uuidToStringWithQuote(headers.getOperatedBy().getUserAuthId()));
        }

        if (userAuthIds != null && !userAuthIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, userAuthIds, 1);
            sql.AND();
            sql.WHERE("slm.user_auth_id" + strCondition);
        }

        if (subCompanyIds != null && !subCompanyIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, subCompanyIds,1);
            sql.AND();
            sql.WHERE("slm.sub_company_id" + strCondition);
        }
        if (salesTeamIds != null && !salesTeamIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, salesTeamIds, 1);
            sql.AND();
            sql.WHERE("slm.sales_team_id" + strCondition);
        }
        if (salesmanTypeIds != null && !salesmanTypeIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, salesmanTypeIds, 1);
            sql.AND();
            sql.WHERE("slm.salesman_type_id" + strCondition);
        }
        if (accountNumbers != null && !accountNumbers.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, accountNumbers);
            sql.AND();
            sql.WHERE("lower(slm.account_number)" + strCondition);
        }

        if ((excludeSalesmanIds != null) && !excludeSalesmanIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, excludeSalesmanIds, 0);
            sql.AND();
            sql.WHERE("slm.salesman_id" + strCondition);
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (slm.active_at <= now() and (slm.expire_at > now( ) or slm.expire_at is null)) and slm.enable_status = 1 and slm.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {

            sql.AND();
            sql.WHERE("slm.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {
            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(slm.account_number)" + strCondition +
                    (aliasTables.contains("uau") ? "or lower(uau.full_name)" + strCondition + "or lower(uau.first_name)" + strCondition + "or lower(uau.last_name)" + strCondition  : "") +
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
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "slm.salesman_id") : sql;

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

    //    sql.LEFT_OUTER_JOIN("user_auth as cslm on brn.created_by = cslm.user_auth_id");
    //    queryFields.add("(cslm.username) as branch_created_by");
    //    queryFields.add("(cslm.full_name) as branch_created_by_full_name");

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

    private List<Map<String, Object>> getSalesTeamsBySalesmanId(Headers headers, UUID salesmanId){

        SQL sql = new SQL();

        sql.FROM("salesman_team as smt");

        sql.WHERE("smt.salesman_id" + appUtil.uuidToStringWithQuote(salesmanId));

        sql.WHERE("smt.enable_status = 1", "smt.deleted_status = 0");

        sql.SELECT("*");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("salesmanTeamId", appUtil.hasColumn(rs, "salesman_team_id"));
            objMap.put("salesTeam", salesTeamUtil.getSelectionWithGroupBySalesTeamId(headers, (UUID) appUtil.hasColumn(rs, "sales_team_id"), false));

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
    public Map<String, Object> getDetailBySalesmanId(Headers headers, UUID salesmanId) {

        SQL sql = new SQL();

        sql.FROM("salesman as slm");
        sql.JOIN("user_auth as uau on uau.user_auth_id = slm.user_auth_id");
        sql.WHERE("slm.salesman_id" + appUtil.uuidToStringWithQuote(salesmanId));

        sql.WHERE("slm.deleted_status = 0");

        sql.SELECT("slm.salesman_id");
        sql.SELECT("slm.account_number");
        sql.SELECT("uau.first_name");
        sql.SELECT("uau.last_name");
        sql.SELECT("uau.full_name");
        sql.SELECT("uau.gender");
        sql.SELECT("uau.contact_phone");
        sql.SELECT("slm.active_at");
        sql.SELECT("slm.expire_at");
        sql.SELECT("slm.enable_status");
        sql.SELECT("slm.sub_company_id");
        sql.SELECT("slm.salesman_type_id");
        sql.SELECT("slm.user_auth_id");
        sql.SELECT("slm.created_by");
        sql.SELECT("slm.created_at");
        sql.SELECT("slm.updated_by");
        sql.SELECT("slm.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("salesmanId", appUtil.hasColumn(rs, "salesman_id"));
            objMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
            objMap.put("firstName", appUtil.hasColumn(rs, "first_name"));
            objMap.put("lastName", appUtil.hasColumn(rs, "last_name"));
            objMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
            objMap.put("gender", appUtil.hasColumn(rs, "gender"));
            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));
            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));

            objMap.put("subCompany", subCompanyUtil.getSelectionBySubCompanyId(headers, (UUID) appUtil.hasColumn(rs, "sub_company_id"), false));
            objMap.put("salesmanType", salesmanTypeUtil.getSelectionBySalesmanTypeId(headers, (UUID) appUtil.hasColumn(rs, "salesman_type_id"), false));

            objMap.put("userAuth", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "user_auth_id"), false));

            if (authorityUtil.verify(headers, List.of("LSTSLT"), 0)) {
                objMap.put("salesTeams", getSalesTeamsBySalesmanId(headers, salesmanId));
            }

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
}

