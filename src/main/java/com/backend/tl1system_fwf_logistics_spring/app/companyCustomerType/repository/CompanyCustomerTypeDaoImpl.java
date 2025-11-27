
package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerType.repository;

import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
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
public class CompanyCustomerTypeDaoImpl implements CompanyCustomerTypeDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final UserAuthUtil userAuthUtil;
    private final JdbcTemplate jdbcTemplate;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("companyCustomerTypeId", appUtil.hasColumn(rs, "company_customer_type_id"));
            objMap.put("systemCustomerTypeCode", appUtil.hasColumn(rs, "system_customer_type_code"));
            objMap.put("customerTypeTitle", appUtil.hasColumn(rs, "customer_type_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cct_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cct_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cct_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cct_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cct_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cct_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cct_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cct_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cct_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cct_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cct_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cct_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cct_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cct_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cct_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cct_updated_at")));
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
        String customerTypeTitle = (String) filter.get("customerTypeTitle");

        List<UUID> excludeCompanyCustomerTypeIds = (List<UUID>) filter.get("excludeCompanyCustomerTypeIds");
        List<String> companyCustomerTypeCodes = (List<String>) filter.get("companyCustomerTypeCodes");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL();

        sql.FROM("company_customer_type as cct");
        sql.JOIN("system_customer_type as sct on sct.system_customer_type_id = cct.system_customer_type_id");
        sql.LEFT_OUTER_JOIN("company_customer_type_title as cctt on cctt.company_customer_type_id = cct.company_customer_type_id and cctt.lang = '"+ headers.getLanguage() +"' and cctt.enable_status = 1 and cctt.deleted_status = 0");

        // WHERE
        sql.WHERE("cct.company_id" + appUtil.uuidToStringWithQuote(headers.getCompany().getCompanyId()));

        sql.AND();
        sql.WHERE("cct.visible_status = 1", "cct.deleted_status = 0");

        if ((excludeCompanyCustomerTypeIds != null) && !excludeCompanyCustomerTypeIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, excludeCompanyCustomerTypeIds, 0);
            sql.AND();
            sql.WHERE("cct.company_customer_type_id" + strCondition);
        }

        if (!companyCustomerTypeCodes.isEmpty()) {
            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, companyCustomerTypeCodes);
            sql.AND();
            sql.WHERE("lower(cct.company_customer_type_code)" + strCondition);
        }

        if (Strings.isNotBlank(customerTypeTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, customerTypeTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(cct.customer_type_title)" + strCondition +
                    "or lower(cctt.customer_type_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null) {
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (cct.active_at <= now() and (cct.expire_at > now() or cct.expire_at is null)) and cct.enable_status = 1 and cct.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {

            sql.AND();
            sql.WHERE("cct.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {
            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(cct.company_customer_type_code)" + strCondition +
                    "or lower(cct.customer_type_title)" + strCondition +
                    "or lower(cctt.customer_type_title)" + strCondition +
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

        if (aliasTables.contains("cctcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as cctcrb on cctcrb.user_auth_id = cct.created_by");
        }

        if (aliasTables.contains("cctupb")){

            sql.LEFT_OUTER_JOIN("user_auth as cctupb on cctupb.user_auth_id = cct.updated_by");
        }

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "cct.company_customer_type_id") : sql;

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
    public Map<String, Object> getDetailByCompanyCustomerTypeId(Headers headers, UUID companyCustomerTypeId) {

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

