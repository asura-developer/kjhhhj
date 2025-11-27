package com.backend.tl1system_fwf_logistics_spring.app.branch.repository;

import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.util.BranchCurrencyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.util.BranchPaymentGatewayUtil;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.util.BranchPaymentMethodUtil;
import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.company.util.CompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.util.CompanyBranchTypeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.util.FileManagerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.gmtTimezone.util.GmtTimezoneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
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
public class BranchDaoImpl implements BranchDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final AuthorityUtil authorityUtil;
    private final UserAuthUtil userAuthUtil;
    private final CompanyUtil companyUtil;
    private final SubCompanyUtil subCompanyUtil;
    private final CompanyBranchTypeUtil companyBranchTypeUtil;
    private final BranchCurrencyUtil branchCurrencyUtil;
    private final JdbcTemplate jdbcTemplate;
    private final FileManagerUtil fileManagerUtil;
    private final BranchPaymentMethodUtil branchPaymentMethodUtil;
    private final BranchPaymentGatewayUtil branchPaymentGatewayUtil;
    private final CountryUtil countryUtil;
    private final ProvinceUtil provinceUtil;
    private final DistrictUtil districtUtil;
    private final CommuneUtil communeUtil;
    private final GmtTimezoneUtil gmtTimezoneUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("branchId", appUtil.hasColumn(rs, "branch_id"));
            objMap.put("branchCode", appUtil.hasColumn(rs, "branch_code"));
            objMap.put("branchTitle", appUtil.hasColumn(rs, "branch_title_lang"));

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

                        case "subCompany":
                            Map<String, Object> subCompanyMap = new LinkedHashMap<>();
                            subCompanyMap.put("subCompanyId", appUtil.hasColumn(rs, "sub_company_id"));
                            subCompanyMap.put("subCompanyCode", appUtil.hasColumn(rs, "sub_company_code"));
                            subCompanyMap.put("subCompanyTitle", appUtil.hasColumn(rs, "sub_company_title_lang"));

                            objMap.put("subCompany", (subCompanyMap.get("subCompanyId") != null && subCompanyMap.get("subCompanyCode") != null && subCompanyMap.get("subCompanyTitle") != null) ? subCompanyMap : subCompanyUtil.getSelectionBySubCompanyId(headers, (UUID) subCompanyMap.get("subCompanyId"), false));
                            break;

                        case "companyBranchType":
                            Map<String, Object> branchTypeMap = new LinkedHashMap<>();
                            branchTypeMap.put("companyBranchTypeId", appUtil.hasColumn(rs, "company_branch_type_id"));
                            branchTypeMap.put("companyBranchTypeCode", appUtil.hasColumn(rs, "company_branch_type_code"));
                            branchTypeMap.put("branchTypeTitle", appUtil.hasColumn(rs, "branch_type_title_lang"));

                            objMap.put("companyBranchType", (branchTypeMap.get("companyBranchTypeId") != null && branchTypeMap.get("companyBranchTypeCode") != null && branchTypeMap.get("branchTypeTitle") != null) ? branchTypeMap : companyBranchTypeUtil.getSelectionByCompanyBranchTypeId(headers, (UUID) branchTypeMap.get("companyBranchTypeId"), false));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "brn_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "brn_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "brn_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "brn_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "brn_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "brn_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "brn_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "brn_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "brn_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "brn_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "brn_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "brn_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "brn_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "brn_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "brn_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "brn_updated_at")));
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
        List<UUID> companyBranchTypeIds = (List<UUID>) filter.get("companyBranchTypeIds");
        List<String> branchCodes = (List<String>) filter.get("branchCodes");

        String branchTitle = (String) filter.get("branchTitle");
        Integer activeStatus = (Integer) filter.get("activeStatus");

        Integer enableStatus = (Integer) filter.get("enableStatus");
        String search = (String) filter.get("search");

        SQL sql = new SQL(){};

        sql.FROM("branch as brn");

        sql.LEFT_OUTER_JOIN("branch_title as brnt on brnt.branch_id = brn.branch_id and brnt.lang = '"+ headers.getLanguage() +"' and brnt.enable_status = 1 and brnt.deleted_status = 0");

        if (aliasTables.contains("brncrb")){

            sql.LEFT_OUTER_JOIN("user_auth as brncrb on brncrb.user_auth_id = brn.created_by");

        }

        if (aliasTables.contains("brnupb")){

            sql.LEFT_OUTER_JOIN("user_auth as brnupb on brnupb.user_auth_id = brn.updated_by");

        }

        if(aliasTables.contains("scpn")){

            sql.LEFT_OUTER_JOIN("sub_company as scpn on scpn.sub_company_id = brn.sub_company_id");
            sql.LEFT_OUTER_JOIN("sub_company_title as scpnt on scpnt.sub_company_id = scpn.sub_company_id and scpnt.lang = '"+ headers.getLanguage() +"' and scpnt.enable_status = 1 and scpnt.deleted_status = 0");
        }

        if(aliasTables.contains("cpn") || !companyIds.isEmpty()){

            if(!aliasTables.contains("scpn")) {

                sql.LEFT_OUTER_JOIN("sub_company as scpn on scpn.sub_company_id = brn.sub_company_id");
                sql.LEFT_OUTER_JOIN("sub_company_title as scpnt on scpnt.sub_company_id = scpn.sub_company_id and scpnt.lang = '"+ headers.getLanguage() +"' and scpnt.enable_status = 1 and scpnt.deleted_status = 0");
            }

            sql.LEFT_OUTER_JOIN("company as cpn on cpn.company_id = scpn.company_id");
            sql.LEFT_OUTER_JOIN("company_title as cpnt on cpnt.company_id = cpn.company_id and cpnt.lang = '"+ headers.getLanguage() +"' and cpnt.enable_status = 1 and cpnt.deleted_status = 0");

            if (companyIds != null && !companyIds.isEmpty()) {

                String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyIds, 1);
                sql.WHERE("cpn.company_id" + strCondition);
            }
        }

        if(aliasTables.contains("cbt")){

            sql.LEFT_OUTER_JOIN("company_branch_type as cbt on cbt.company_branch_type_id = brn.company_branch_type_id");
            sql.LEFT_OUTER_JOIN("company_branch_type_title as cbtt on cbtt.company_branch_type_id = cbt.company_branch_type_id and cbtt.lang = '"+ headers.getLanguage() +"' and cbtt.enable_status = 1 and cbtt.deleted_status = 0");
        }

        // WHERE
        sql.WHERE("brn.visible_status = 1", "brn.deleted_status = 0");

        if (subCompanyIds != null && !subCompanyIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, subCompanyIds, 1);
            sql.AND();
            sql.WHERE("brn.sub_company_id" + strCondition);
        }

        if (companyBranchTypeIds != null && !companyBranchTypeIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyBranchTypeIds, 1);
            sql.AND();
            sql.WHERE("brn.company_branch_type_id"  + strCondition);
        }

        if (branchCodes != null && !branchCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, branchCodes);
            sql.AND();
            sql.WHERE("lower(brn.branch_code)" + strCondition);
        }

        if (Strings.isNotBlank(branchTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, branchTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(brn.branch_title)" + strCondition +
                    "or lower(brnt.branch_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (brn.active_at <= now() and (brn.expire_at > now( ) or brn.expire_at is null)) and brn.enable_status = 1 and brn.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("brn.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(brn.branch_code)" + strCondition +
                    "or lower(brn.branch_title)" + strCondition +
                    "or lower(brnt.branch_title)" + strCondition +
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
        SQL sql = listingSqlBuilder(headers, filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "brn.branch_id") : sql;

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

        sql.LEFT_OUTER_JOIN("user_auth as cuau on brn.created_by = cuau.user_auth_id");
        queryFields.add("(cuau.username) as brn_created_by_username");
        queryFields.add("(cuau.full_name) as brn_created_by_full_name");

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = sqlUtil.groupBy(sql);

        // SORTING
        sql = sqlUtil.orderBy(sql, sorting, "brn.branch_id");

        // LIMIT
        int pageSize = (int) filter.get("pageSize");
        if (pageSize > 0) {
            sql.LIMIT(pageSize);
        }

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

        // SORTING
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "brn.branch_id") : sql;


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
    public Map<String, Object> getDetailByBranchId(Headers headers, UUID branchId) {

        String sql = new SQL() {{

            FROM("branch as brn");

            WHERE("brn.branch_id" + appUtil.uuidToStringWithQuote(branchId));
            WHERE("brn.deleted_status = 0");

            SELECT("brn.branch_id");
            SELECT("brn.branch_code");
            SELECT("brn.branch_title");

            SELECT("brn.postal_code");
            SELECT("brn.check_point_contact_person");
            SELECT("brn.check_point_contact_phone");
            SELECT("brn.branch_address");
            SELECT("brn.country_id");
            SELECT("brn.province_id");
            SELECT("brn.district_id");
            SELECT("brn.commune_id");
            SELECT("brn.branch_image_id");
            SELECT("brn.latitude");
            SELECT("brn.longitude");
            SELECT("brn.timezone");

            SELECT("brn.company_id");
            SELECT("brn.sub_company_id");
            SELECT("brn.company_branch_type_id");

            SELECT("brn.active_at as active_at");
            SELECT("brn.expire_at as expire_at");
            SELECT("brn.visible_status as visible_status");
            SELECT("brn.enable_status as enable_status");

            SELECT("brn.created_by");
            SELECT("brn.created_at");
            SELECT("brn.updated_by");
            SELECT("brn.updated_at");
        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("branchId", appUtil.hasColumn(rs,"branch_id"));
            objMap.put("branchCode", appUtil.hasColumn(rs,"branch_code"));
            objMap.put("branchTitle", appUtil.hasColumn(rs,"branch_title"));

            objMap.put("postalCode", appUtil.hasColumn(rs,"postal_code"));
            objMap.put("checkPointContactPerson", appUtil.hasColumn(rs,"check_point_contact_person"));
            objMap.put("checkPointContactPhone", appUtil.hasColumn(rs,"check_point_contact_phone"));

            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "province_id"), false));
            objMap.put("district", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "district_id"), false));
            objMap.put("commune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "commune_id"), false));
            objMap.put("branchAddress", appUtil.hasColumn(rs,"branch_address"));

            objMap.put("branchImage", fileManagerUtil.getSelectionByFileManagerId(headers, (UUID) appUtil.hasColumn(rs, "branch_image_id"), false));
            objMap.put("latitude", appUtil.hasColumn(rs, "latitude"));
            objMap.put("longitude", appUtil.hasColumn(rs, "longitude"));
            objMap.put("gmtTimezone", gmtTimezoneUtil.getSelectionByTimezone(headers, (String) appUtil.hasColumn(rs, "timezone"), false));

            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"expire_at")));
            objMap.put("visibleStatus", appUtil.hasColumn(rs,"visible_status"));
            objMap.put("enableStatus", appUtil.hasColumn(rs,"enable_status"));

            objMap.put("company", companyUtil.getSelectionByCompanyId(headers, (UUID) appUtil.hasColumn(rs,"company_id"), false));
            objMap.put("subCompany", subCompanyUtil.getSelectionBySubCompanyId(headers, (UUID) appUtil.hasColumn(rs,"sub_company_id"), false));
            objMap.put("companyBranchType", companyBranchTypeUtil.getSelectionByCompanyBranchTypeId(headers, (UUID) appUtil.hasColumn(rs,"company_branch_type_id"), false));

            // created info
            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"created_at")));

            // updated info
            objMap.put("updatedBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"updated_by"), false));
            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"updated_at")));

            if (authorityUtil.verify(headers, List.of("DTLBRN"), 0)) {
                objMap.put("branchCurrencies", branchCurrencyUtil.getSelectionListByBranchId(headers, branchId));
                objMap.put("branchPaymentMethods", branchPaymentMethodUtil.getSelectionListByBranchId(headers, branchId));
                objMap.put("branchPaymentGateways", branchPaymentGatewayUtil.getSelectionListByBranchId(headers, branchId));
            }

            return objMap;
        };
        try {
            return jdbcTemplate.queryForObject(sql, mapper);
        } catch (Exception e) {
            return null;
        }
    }
}
