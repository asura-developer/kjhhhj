
package com.backend.tl1system_fwf_logistics_spring.app.site.repository;

import com.backend.tl1system_fwf_logistics_spring.app.branch.util.BranchUtil;
import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.company.util.CompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companySiteType.util.CompanySiteTypeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.gmtTimezone.util.GmtTimezoneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.site.util.SiteUtil;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.util.SubCompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.app.village.model.Village;
import com.backend.tl1system_fwf_logistics_spring.app.village.util.VillageUtil;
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
public class SiteDaoImpl implements SiteDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final SiteUtil siteUtil;
    private final JdbcTemplate jdbcTemplate;
    private final CompanyUtil companyUtil;
    private final SubCompanyUtil subCompanyUtil;
    private final CompanySiteTypeUtil companySiteTypeUtil;
    private final UserAuthUtil userAuthUtil;
    private final CountryUtil countryUtil;
    private final ProvinceUtil provinceUtil;
    private final DistrictUtil districtUtil;
    private final CommuneUtil communeUtil;
    private final VillageUtil villageUtil;
    private final GmtTimezoneUtil gmtTimezoneUtil;
    private final BranchUtil branchUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("siteId", appUtil.hasColumn(rs, "site_id"));
            objMap.put("siteCode", appUtil.hasColumn(rs, "site_code"));
            objMap.put("siteTitle", appUtil.hasColumn(rs, "site_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "contactPerson":
                            objMap.put("contactPerson", appUtil.hasColumn(rs, "contact_person"));
                            break;

                        case "contactPhone":
                            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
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

                        case "branch":
                            Map<String, Object> branchMap = new LinkedHashMap<>();
                            branchMap.put("branchId", appUtil.hasColumn(rs, "branch_id"));
                            branchMap.put("branchCode", appUtil.hasColumn(rs, "branch_code"));
                            branchMap.put("branchTitle", appUtil.hasColumn(rs, "branch_title_lang"));

                            objMap.put("branch", (branchMap.get("branchId") != null && branchMap.get("branchCode") != null && branchMap.get("branchTitle") != null) ? branchMap : branchUtil.getSelectionByBranchId(headers, (UUID) branchMap.get("branchId"), false));
                            break;

                        case "companySiteType":
                            Map<String, Object> siteTypeMap = new LinkedHashMap<>();
                            siteTypeMap.put("companySiteTypeId", appUtil.hasColumn(rs, "company_site_type_id"));
                            siteTypeMap.put("companySiteTypeCode", appUtil.hasColumn(rs, "company_site_type_code"));
                            siteTypeMap.put("siteTypeTitle", appUtil.hasColumn(rs, "site_type_title_lang"));

                            objMap.put("companySiteType", (siteTypeMap.get("companySiteTypeId") != null && siteTypeMap.get("companySiteTypeCode") != null && siteTypeMap.get("siteTypeTitle") != null) ? siteTypeMap : companySiteTypeUtil.getSelectionByCompanySiteTypeId(headers, (UUID) siteTypeMap.get("companySiteTypeId"), false));
                            break;

                        case "location":
                            Map<String, Object> countryMap = new LinkedHashMap<>();
                            countryMap.put("countryId", appUtil.hasColumn(rs, "country_id"));
                            countryMap.put("countryCode", appUtil.hasColumn(rs, "country_code"));
                            countryMap.put("countryTitle", appUtil.hasColumn(rs, "country_title_lang"));
                            objMap.put("country", (countryMap.get("countryId") != null && countryMap.get("countryCode") != null && countryMap.get("countryTitle") != null) ? countryMap : countryUtil.getSelectionByCountryId(headers, (UUID) countryMap.get("countryId"), false));

                            Map<String, Object> provinceMap = new LinkedHashMap<>();
                            provinceMap.put("provinceId", appUtil.hasColumn(rs, "province_id"));
                            provinceMap.put("provinceCode", appUtil.hasColumn(rs, "province_code"));
                            provinceMap.put("provinceTitle", appUtil.hasColumn(rs, "province_title_lang"));
                            objMap.put("province", (provinceMap.get("provinceId") != null && provinceMap.get("provinceCode") != null && provinceMap.get("provinceTitle") != null) ? provinceMap : provinceUtil.getSelectionByProvinceId(headers, (UUID) provinceMap.get("provinceId"), false));

                            Map<String, Object> districtMap = new LinkedHashMap<>();
                            districtMap.put("districtId", appUtil.hasColumn(rs, "district_id"));
                            districtMap.put("districtCode", appUtil.hasColumn(rs, "district_code"));
                            districtMap.put("districtTitle", appUtil.hasColumn(rs, "district_title_lang"));
                            objMap.put("district", (districtMap.get("districtId") != null && districtMap.get("districtCode") != null && districtMap.get("districtTitle") != null) ? districtMap : districtUtil.getSelectionByDistrictId(headers, (UUID) districtMap.get("districtId"), false));

                            Map<String, Object> communeMap = new LinkedHashMap<>();
                            communeMap.put("communeId", appUtil.hasColumn(rs, "commune_id"));
                            communeMap.put("communeCode", appUtil.hasColumn(rs, "commune_code"));
                            communeMap.put("communeTitle", appUtil.hasColumn(rs, "commune_title_lang"));
                            objMap.put("commune", (communeMap.get("communeId") != null && communeMap.get("communeCode") != null && communeMap.get("communeTitle") != null) ? communeMap : communeUtil.getSelectionByCommuneId(headers, (UUID) communeMap.get("communeId"), false));

                            Map<String, Object> villageMap = new LinkedHashMap<>();
                            villageMap.put("villageId", appUtil.hasColumn(rs, "village_id"));
                            villageMap.put("villageCode", appUtil.hasColumn(rs, "village_code"));
                            villageMap.put("villageTitle", appUtil.hasColumn(rs, "village_title_lang"));
                            objMap.put("village", (villageMap.get("villageId") != null && villageMap.get("villageCode") != null && villageMap.get("villageTitle") != null) ? villageMap : villageUtil.getSelectionByVillageId(headers, (UUID) villageMap.get("villageId"), false));

                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "sit_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "sit_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "sit_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "sit_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "sit_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "sit_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "sit_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "sit_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "sit_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "sit_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "sit_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "sit_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "sit_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "sit_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "sit_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "sit_updated_at")));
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
        List<UUID> companySiteTypeIds = (List<UUID>) filter.get("companySiteTypeIds");
        List<String> siteCodes = (List<String>) filter.get("siteCodes");

        String siteTitle = (String) filter.get("siteTitle");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL();

        sql.FROM("site as sit");

        sql.LEFT_OUTER_JOIN("site_title as sitt on sitt.site_id = sit.site_id and sitt.lang = '"+ headers.getLanguage() +"' and sitt.enable_status = 1 and sitt.deleted_status = 0");

        if (aliasTables.contains("sitcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as sitcrb on sitcrb.user_auth_id = sit.created_by");

        }

        if (aliasTables.contains("situpb")){

            sql.LEFT_OUTER_JOIN("user_auth as situpb on situpb.user_auth_id = sit.updated_by");

        }

        if(aliasTables.contains("scpn")){

            sql.LEFT_OUTER_JOIN("sub_company as scpn on scpn.sub_company_id = sit.sub_company_id");
            sql.LEFT_OUTER_JOIN("sub_company_title as scpnt on scpnt.sub_company_id = scpn.sub_company_id and scpnt.lang = '"+ headers.getLanguage() +"' and scpnt.enable_status = 1 and scpnt.deleted_status = 0");
        }

        if(aliasTables.contains("cpn") || !companyIds.isEmpty()){

            if(!aliasTables.contains("scpn")) {

                sql.LEFT_OUTER_JOIN("sub_company as scpn on scpn.sub_company_id = sit.sub_company_id");
                sql.LEFT_OUTER_JOIN("sub_company_title as scpnt on scpnt.sub_company_id = scpn.sub_company_id and scpnt.lang = '"+ headers.getLanguage() +"' and scpnt.enable_status = 1 and scpnt.deleted_status = 0");
            }

            sql.LEFT_OUTER_JOIN("company as cpn on cpn.company_id = scpn.company_id");
            sql.LEFT_OUTER_JOIN("company_title as cpnt on cpnt.company_id = cpn.company_id and cpnt.lang = '"+ headers.getLanguage() +"' and cpnt.enable_status = 1 and cpnt.deleted_status = 0");

            if (companyIds != null && !companyIds.isEmpty()) {

                String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyIds, 1);
                sql.WHERE("cpn.company_id" + strCondition);
            }
        }
        if(aliasTables.contains("brn")){

            sql.LEFT_OUTER_JOIN("branch as brn on brn.branch_id = sit.branch_id");
            sql.LEFT_OUTER_JOIN("branch_title as brnt on brnt.branch_id = brn.branch_id and brnt.lang = '"+ headers.getLanguage() +"' and brnt.enable_status = 1 and brnt.deleted_status = 0");
        }

        if(aliasTables.contains("cst")){

            sql.LEFT_OUTER_JOIN("company_site_type as cst on cst.company_site_type_id = sit.company_site_type_id");
            sql.LEFT_OUTER_JOIN("company_site_type_title as cstt on cstt.company_site_type_id = cst.company_site_type_id and cstt.lang = '"+ headers.getLanguage() +"' and cstt.enable_status = 1 and cstt.deleted_status = 0");
        }

        if(aliasTables.contains("ctr")){

            sql.LEFT_OUTER_JOIN("country as ctr on ctr.country_id = sit.country_id");
            sql.LEFT_OUTER_JOIN("country_title as ctrt on ctrt.country_id = ctr.country_id and ctrt.lang = '"+ headers.getLanguage() +"' and ctrt.enable_status = 1 and ctrt.deleted_status = 0");
        }
        if(aliasTables.contains("prv")){

            sql.LEFT_OUTER_JOIN("province as prv on prv.province_id = sit.province_id");
            sql.LEFT_OUTER_JOIN("province_title as prvt on prvt.province_id = prv.province_id and prvt.lang = '"+ headers.getLanguage() +"' and prvt.enable_status = 1 and prvt.deleted_status = 0");
        }
        if(aliasTables.contains("dst")){

            sql.LEFT_OUTER_JOIN("district as dst on dst.district_id = sit.district_id");
            sql.LEFT_OUTER_JOIN("district_title as dstt on dstt.district_id = dst.district_id and dstt.lang = '"+ headers.getLanguage() +"' and dstt.enable_status = 1 and dstt.deleted_status = 0");
        }
        if(aliasTables.contains("com")){

            sql.LEFT_OUTER_JOIN("commune as com on com.commune_id = sit.commune_id");
            sql.LEFT_OUTER_JOIN("commune_title as comt on comt.commune_id = com.commune_id and comt.lang = '"+ headers.getLanguage() +"' and comt.enable_status = 1 and comt.deleted_status = 0");
        }
        if(aliasTables.contains("vlg")){

            sql.LEFT_OUTER_JOIN("village as vlg on vlg.village_id = sit.village_id");
            sql.LEFT_OUTER_JOIN("village_title as vlgt on vlgt.village_id = vlg.village_id and vlgt.lang = '"+ headers.getLanguage() +"' and vlgt.enable_status = 1 and vlgt.deleted_status = 0");
        }

        // WHERE

        sql.WHERE("sit.visible_status = 1", "sit.deleted_status = 0");

        if (subCompanyIds != null && !subCompanyIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, subCompanyIds, 1);
            sql.AND();
            sql.WHERE("sit.sub_company_id" + strCondition);
        }

        if (companySiteTypeIds != null && !companySiteTypeIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companySiteTypeIds, 1);
            sql.AND();
            sql.WHERE("sit.company_site_type_id"  + strCondition);
        }

        if (siteCodes != null && !siteCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, siteCodes);
            sql.AND();
            sql.WHERE("lower(sit.site_code)" + strCondition);
        }

        if (Strings.isNotBlank(siteTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, siteTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(sit.site_title)" + strCondition +
                    "or lower(sitt.site_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (sit.active_at <= now() and (sit.expire_at > now( ) or sit.expire_at is null)) and sit.enable_status = 1 and sit.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("sit.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(sit.site_code)" + strCondition +
                    "or lower(sit.site_title)" + strCondition +
                    "or lower(sitt.site_title)" + strCondition +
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
    public Map<String, Object> getDetailBySiteId(Headers headers, UUID siteId) {

        SQL sql = new SQL();

        sql.FROM("site as sit");

        sql.WHERE("sit.site_id" + appUtil.uuidToStringWithQuote(siteId));
        sql.WHERE("sit.deleted_status = 0");

        sql.SELECT("sit.site_id");
        sql.SELECT("sit.site_code");
        sql.SELECT("sit.site_title");

        sql.SELECT("sit.postal_code");
        sql.SELECT("sit.contact_person");
        sql.SELECT("sit.contact_phone");
        sql.SELECT("sit.site_address");
        sql.SELECT("sit.country_id");
        sql.SELECT("sit.province_id");
        sql.SELECT("sit.district_id");
        sql.SELECT("sit.commune_id");
        sql.SELECT("sit.latitude");
        sql.SELECT("sit.longitude");
        sql.SELECT("sit.timezone");

        sql.SELECT("sit.company_id");
        sql.SELECT("sit.sub_company_id");
        sql.SELECT("sit.branch_id");
        sql.SELECT("sit.company_site_type_id");

        sql.SELECT("sit.active_at as active_at");
        sql.SELECT("sit.expire_at as expire_at");
        sql.SELECT("sit.visible_status as visible_status");
        sql.SELECT("sit.enable_status as enable_status");

        sql.SELECT("sit.created_by");
        sql.SELECT("sit.created_at");
        sql.SELECT("sit.updated_by");
        sql.SELECT("sit.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("siteId", appUtil.hasColumn(rs,"site_id"));
            objMap.put("siteCode", appUtil.hasColumn(rs,"site_code"));

            objMap.put("company", companyUtil.getSelectionByCompanyId(headers, (UUID) appUtil.hasColumn(rs,"company_id"), false));
            objMap.put("subCompany", subCompanyUtil.getSelectionBySubCompanyId(headers, (UUID) appUtil.hasColumn(rs,"sub_company_id"), false));
            objMap.put("branch", branchUtil.getSelectionByBranchId(headers, (UUID) appUtil.hasColumn(rs,"branch_id"), false));
            objMap.put("companySiteType", companySiteTypeUtil.getSelectionByCompanySiteTypeId(headers, (UUID) appUtil.hasColumn(rs,"company_site_type_id"), false));

            objMap.put("siteTitle", appUtil.hasColumn(rs,"site_title"));
            objMap.put("postalCode", appUtil.hasColumn(rs,"postal_code"));
            objMap.put("contactPerson", appUtil.hasColumn(rs,"contact_person"));
            objMap.put("contactPhone", appUtil.hasColumn(rs,"contact_phone"));

            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "province_id"), false));
            objMap.put("district", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "district_id"), false));
            objMap.put("commune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "commune_id"), false));
            objMap.put("siteAddress", appUtil.hasColumn(rs,"site_address"));

            objMap.put("latitude", appUtil.hasColumn(rs, "latitude"));
            objMap.put("longitude", appUtil.hasColumn(rs, "longitude"));
            objMap.put("gmtTimezone", gmtTimezoneUtil.getSelectionByTimezone(headers, (String) appUtil.hasColumn(rs, "timezone"), false));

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

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            return null;

        }
    }
}

