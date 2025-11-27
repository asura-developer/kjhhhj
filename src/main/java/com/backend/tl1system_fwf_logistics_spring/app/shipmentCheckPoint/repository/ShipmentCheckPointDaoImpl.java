
package com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.repository;

import com.backend.tl1system_fwf_logistics_spring.app.branch.util.BranchUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.util.ShipmentCheckPointUtil;
import com.backend.tl1system_fwf_logistics_spring.app.checkPoint.util.CheckPointUtil;
import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.site.util.SiteUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.app.village.util.VillageUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@RequiredArgsConstructor
public class ShipmentCheckPointDaoImpl implements ShipmentCheckPointDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final ShipmentCheckPointUtil shipmentCheckPointUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;
    private final CheckPointUtil checkPointUtil;
    private final BranchUtil branchUtil;
    private final SiteUtil siteUtil;
    private final CountryUtil countryUtil;
    private final ProvinceUtil provinceUtil;
    private final DistrictUtil districtUtil;
    private final CommuneUtil communeUtil;
    private final VillageUtil villageUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("shipmentCheckPointId", appUtil.hasColumn(rs, "shipment_check_point_id"));
            objMap.put("contactPerson", appUtil.hasColumn(rs, "contact_person"));
            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            Map<String, Object> siteMap;
            Map<String, Object> countryMap;
            Map<String, Object> provinceMap;
            Map<String, Object> districtMap;
            Map<String, Object> communeMap;
            Map<String, Object> villageMap;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "remarkDescription":
                            objMap.put("remarkDescription", appUtil.hasColumn(rs, "remark_description"));
                        break;

                        case "checkPoint":
                            Map<String, Object> checkPointMap = new LinkedHashMap<>();
                            checkPointMap.put("checkPointId", appUtil.hasColumn(rs, "check_point_id"));
                            checkPointMap.put("checkPointCode", appUtil.hasColumn(rs, "check_point_code"));
                            checkPointMap.put("checkPointTitle", appUtil.hasColumn(rs, "check_point_title_lang"));

                            objMap.put("checkPoint", (checkPointMap.get("checkPointId") != null && checkPointMap.get("checkPointCode") != null && checkPointMap.get("checkPointTitle") != null) ? checkPointMap : checkPointUtil.getSelectionByCheckPointId(headers, (UUID) checkPointMap.get("checkPointId"), false));
                            break;

                        case "branch":
                            Map<String, Object> branchMap = new LinkedHashMap<>();
                            branchMap.put("branchId", appUtil.hasColumn(rs, "branch_id"));
                            branchMap.put("branchCode", appUtil.hasColumn(rs, "branch_code"));
                            branchMap.put("branchTitle", appUtil.hasColumn(rs, "branch_title_lang"));
                            branchMap.put("timezone", appUtil.hasColumn(rs, "timezone"));

                            objMap.put("branch", (branchMap.get("branchId") != null && branchMap.get("branchCode") != null && branchMap.get("branchTitle") != null) ? branchMap : branchUtil.getSelectionByBranchId(headers, (UUID) branchMap.get("branchId"), false));
                            break;

                        case "site":
                            siteMap = new LinkedHashMap<>();
                            siteMap.put("siteId", appUtil.hasColumn(rs, "site_id"));
                            siteMap.put("siteCode", appUtil.hasColumn(rs, "site_code"));
                            siteMap.put("siteTitle", appUtil.hasColumn(rs, "site_title_lang"));

                            objMap.put("site", (siteMap.get("siteId") != null && siteMap.get("siteCode") != null && siteMap.get("siteTitle") != null) ? siteMap : siteUtil.getSelectionBySiteId(headers, (UUID) siteMap.get("siteId"), false));
                            break;

                        case "location":
                            countryMap = new LinkedHashMap<>();
                            countryMap.put("countryId", appUtil.hasColumn(rs, "country_id"));
                            countryMap.put("countryCode", appUtil.hasColumn(rs, "country_code"));
                            countryMap.put("countryTitle", appUtil.hasColumn(rs, "country_title_lang"));
                            objMap.put("country", (countryMap.get("countryId") != null && countryMap.get("countryCode") != null && countryMap.get("countryTitle") != null) ? countryMap : countryUtil.getSelectionByCountryId(headers, (UUID) countryMap.get("countryId"), false));

                            provinceMap = new LinkedHashMap<>();
                            provinceMap.put("provinceId", appUtil.hasColumn(rs, "province_id"));
                            provinceMap.put("provinceCode", appUtil.hasColumn(rs, "province_code"));
                            provinceMap.put("provinceTitle", appUtil.hasColumn(rs, "province_title_lang"));
                            objMap.put("province", (provinceMap.get("provinceId") != null && provinceMap.get("provinceCode") != null && provinceMap.get("provinceTitle") != null) ? provinceMap : provinceUtil.getSelectionByProvinceId(headers, (UUID) provinceMap.get("provinceId"), false));

                            districtMap = new LinkedHashMap<>();
                            districtMap.put("districtId", appUtil.hasColumn(rs, "district_id"));
                            districtMap.put("districtCode", appUtil.hasColumn(rs, "district_code"));
                            districtMap.put("districtTitle", appUtil.hasColumn(rs, "district_title_lang"));
                            objMap.put("district", (districtMap.get("districtId") != null && districtMap.get("districtCode") != null && districtMap.get("districtTitle") != null) ? districtMap : districtUtil.getSelectionByDistrictId(headers, (UUID) districtMap.get("districtId"), false));

                            communeMap = new LinkedHashMap<>();
                            communeMap.put("communeId", appUtil.hasColumn(rs, "commune_id"));
                            communeMap.put("communeCode", appUtil.hasColumn(rs, "commune_code"));
                            communeMap.put("communeTitle", appUtil.hasColumn(rs, "commune_title_lang"));
                            objMap.put("commune", (communeMap.get("communeId") != null && communeMap.get("communeCode") != null && communeMap.get("communeTitle") != null) ? communeMap : communeUtil.getSelectionByCommuneId(headers, (UUID) communeMap.get("communeId"), false));

                            villageMap = new LinkedHashMap<>();
                            villageMap.put("villageId", appUtil.hasColumn(rs, "village_id"));
                            villageMap.put("villageCode", appUtil.hasColumn(rs, "village_code"));
                            villageMap.put("villageTitle", appUtil.hasColumn(rs, "village_title_lang"));
                            objMap.put("village", (villageMap.get("villageId") != null && villageMap.get("villageCode") != null && villageMap.get("villageTitle") != null) ? villageMap : villageUtil.getSelectionByVillageId(headers, (UUID) villageMap.get("villageId"), false));

                            break;

                        case "destinationSite":
                            siteMap = new LinkedHashMap<>();
                            siteMap.put("siteId", appUtil.hasColumn(rs, "dsit_site_id"));
                            siteMap.put("siteCode", appUtil.hasColumn(rs, "dsit_site_code"));
                            siteMap.put("siteTitle", appUtil.hasColumn(rs, "dsit_site_title_lang"));

                            objMap.put("destinationSite", (siteMap.get("siteId") != null && siteMap.get("siteCode") != null && siteMap.get("siteTitle") != null) ? siteMap : siteUtil.getSelectionBySiteId(headers, (UUID) siteMap.get("siteId"), false));
                            break;

                        case "destinationLocation":
                            countryMap = new LinkedHashMap<>();
                            countryMap.put("countryId", appUtil.hasColumn(rs, "dctr_country_id"));
                            countryMap.put("countryCode", appUtil.hasColumn(rs, "dctr_country_code"));
                            countryMap.put("countryTitle", appUtil.hasColumn(rs, "dctr_country_title_lang"));
                            objMap.put("destinationCountry", (countryMap.get("countryId") != null && countryMap.get("countryCode") != null && countryMap.get("countryTitle") != null) ? countryMap : countryUtil.getSelectionByCountryId(headers, (UUID) countryMap.get("countryId"), false));

                            provinceMap = new LinkedHashMap<>();
                            provinceMap.put("provinceId", appUtil.hasColumn(rs, "dprv_province_id"));
                            provinceMap.put("provinceCode", appUtil.hasColumn(rs, "dprv_province_code"));
                            provinceMap.put("provinceTitle", appUtil.hasColumn(rs, "dprv_province_title_lang"));
                            objMap.put("destinationProvince", (provinceMap.get("provinceId") != null && provinceMap.get("provinceCode") != null && provinceMap.get("provinceTitle") != null) ? provinceMap : provinceUtil.getSelectionByProvinceId(headers, (UUID) provinceMap.get("provinceId"), false));

                            districtMap = new LinkedHashMap<>();
                            districtMap.put("districtId", appUtil.hasColumn(rs, "ddst_district_id"));
                            districtMap.put("districtCode", appUtil.hasColumn(rs, "ddst_district_code"));
                            districtMap.put("districtTitle", appUtil.hasColumn(rs, "ddst_district_title_lang"));
                            objMap.put("destinationDistrict", (districtMap.get("districtId") != null && districtMap.get("districtCode") != null && districtMap.get("districtTitle") != null) ? districtMap : districtUtil.getSelectionByDistrictId(headers, (UUID) districtMap.get("districtId"), false));

                            communeMap = new LinkedHashMap<>();
                            communeMap.put("communeId", appUtil.hasColumn(rs, "dcom_commune_id"));
                            communeMap.put("communeCode", appUtil.hasColumn(rs, "dcom_commune_code"));
                            communeMap.put("communeTitle", appUtil.hasColumn(rs, "dcom_commune_title_lang"));
                            objMap.put("destinationCommune", (communeMap.get("communeId") != null && communeMap.get("communeCode") != null && communeMap.get("communeTitle") != null) ? communeMap : communeUtil.getSelectionByCommuneId(headers, (UUID) communeMap.get("communeId"), false));

                            villageMap = new LinkedHashMap<>();
                            villageMap.put("villageId", appUtil.hasColumn(rs, "dvlg_village_id"));
                            villageMap.put("villageCode", appUtil.hasColumn(rs, "dvlg_village_code"));
                            villageMap.put("villageTitle", appUtil.hasColumn(rs, "dvlg_village_title_lang"));
                            objMap.put("destinationVillage", (villageMap.get("villageId") != null && villageMap.get("villageCode") != null && villageMap.get("villageTitle") != null) ? villageMap : villageUtil.getSelectionByVillageId(headers, (UUID) villageMap.get("villageId"), false));

                            break;

                        case "checkPointBy":
                            Map<String, Object> checkPointByMap = new LinkedHashMap<>();
                            checkPointByMap.put("userAuthId", appUtil.hasColumn(rs, "scp_check_point_by"));
                            checkPointByMap.put("username", appUtil.hasColumn(rs, "scp_check_point_username"));
                            checkPointByMap.put("fullName", appUtil.hasColumn(rs, "scp_check_point_full_name"));

                            objMap.put("checkPointBy", (checkPointByMap.get("userAuthId") != null && checkPointByMap.get("username") != null && checkPointByMap.get("fullName") != null) ? checkPointByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) checkPointByMap.get("userAuthId"), false));
                            break;

                        case "checkPointAt":
                            objMap.put("checkPointAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "check_point_at")));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "scp_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "scp_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "scp_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "scp_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "scp_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "scp_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "scp_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "scp_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "scp_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "scp_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "scp_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "scp_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "scp_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "scp_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "scp_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "scp_updated_at")));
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

        List<UUID> shipmentIds = (List<UUID>) filter.get("shipmentIds");

        SQL sql = new SQL();

        sql.FROM("shipment_check_point as scp");

        if (aliasTables.contains("scpcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as scpcrb on scpcrb.user_auth_id = scp.created_by");

        }

        if (aliasTables.contains("scpupb")){

            sql.LEFT_OUTER_JOIN("user_auth as scpupb on scpupb.user_auth_id = scp.updated_by");

        }

        if (aliasTables.contains("scpcpb")){

            sql.LEFT_OUTER_JOIN("user_auth as scpcpb on scpcpb.user_auth_id = scp.check_point_by");

        }

        if (aliasTables.contains("chp")){
            sql.LEFT_OUTER_JOIN("check_point as chp on chp.check_point_id = scp.check_point_id");
            sql.LEFT_OUTER_JOIN("check_point_title as chpt on chpt.check_point_id = chp.check_point_id and chpt.lang = '"+ headers.getLanguage() +"' and chpt.enable_status = 1 and chpt.deleted_status = 0");
        }

        if (aliasTables.contains("brn")){
            sql.LEFT_OUTER_JOIN("branch as brn on brn.branch_id = scp.branch_id");
            sql.LEFT_OUTER_JOIN("branch_title as brnt on brnt.branch_id = brn.branch_id and brnt.lang = '"+ headers.getLanguage() +"' and brnt.enable_status = 1 and brnt.deleted_status = 0");
        }

        if (aliasTables.contains("sit")){
            sql.LEFT_OUTER_JOIN("site as sit on sit.site_id = scp.site_id");
            sql.LEFT_OUTER_JOIN("site_title as sitt on sitt.site_id = sit.site_id and sitt.lang = '"+ headers.getLanguage() +"' and sitt.enable_status = 1 and sitt.deleted_status = 0");
        }

        if(aliasTables.contains("ctr")){

            sql.LEFT_OUTER_JOIN("country as ctr on ctr.country_id = scp.country_id");
            sql.LEFT_OUTER_JOIN("country_title as ctrt on ctrt.country_id = ctr.country_id and ctrt.lang = '"+ headers.getLanguage() +"' and ctrt.enable_status = 1 and ctrt.deleted_status = 0");
        }
        if(aliasTables.contains("prv")){

            sql.LEFT_OUTER_JOIN("province as prv on prv.province_id = scp.province_id");
            sql.LEFT_OUTER_JOIN("province_title as prvt on prvt.province_id = prv.province_id and prvt.lang = '"+ headers.getLanguage() +"' and prvt.enable_status = 1 and prvt.deleted_status = 0");
        }
        if(aliasTables.contains("dst")){

            sql.LEFT_OUTER_JOIN("district as dst on dst.district_id = scp.district_id");
            sql.LEFT_OUTER_JOIN("district_title as dstt on dstt.district_id = dst.district_id and dstt.lang = '"+ headers.getLanguage() +"' and dstt.enable_status = 1 and dstt.deleted_status = 0");
        }
        if(aliasTables.contains("com")){

            sql.LEFT_OUTER_JOIN("commune as com on com.commune_id = scp.commune_id");
            sql.LEFT_OUTER_JOIN("commune_title as comt on comt.commune_id = com.commune_id and comt.lang = '"+ headers.getLanguage() +"' and comt.enable_status = 1 and comt.deleted_status = 0");
        }
        if(aliasTables.contains("vlg")){

            sql.LEFT_OUTER_JOIN("village as vlg on vlg.village_id = scp.village_id");
            sql.LEFT_OUTER_JOIN("village_title as vlgt on vlgt.village_id = vlg.village_id and vlgt.lang = '"+ headers.getLanguage() +"' and vlgt.enable_status = 1 and vlgt.deleted_status = 0");
        }


        if (aliasTables.contains("dsit")){
            sql.LEFT_OUTER_JOIN("site as dsit on dsit.site_id = scp.destination_site_id");
            sql.LEFT_OUTER_JOIN("site_title as dsitt on dsitt.site_id = dsit.site_id and dsitt.lang = '"+ headers.getLanguage() +"' and dsitt.enable_status = 1 and dsitt.deleted_status = 0");
        }

        if(aliasTables.contains("dctr")){
            sql.LEFT_OUTER_JOIN("country as dctr on dctr.country_id = scp.destination_country_id");
            sql.LEFT_OUTER_JOIN("country_title as dctrt on dctrt.country_id = dctr.country_id and dctrt.lang = '"+ headers.getLanguage() +"' and dctrt.enable_status = 1 and dctrt.deleted_status = 0");
        }
        if(aliasTables.contains("dprv")){

            sql.LEFT_OUTER_JOIN("province as dprv on dprv.province_id = scp.destination_province_id");
            sql.LEFT_OUTER_JOIN("province_title as dprvt on dprvt.province_id = dprv.province_id and dprvt.lang = '"+ headers.getLanguage() +"' and dprvt.enable_status = 1 and dprvt.deleted_status = 0");
        }
        if(aliasTables.contains("ddst")){

            sql.LEFT_OUTER_JOIN("district as ddst on ddst.district_id = scp.destination_district_id");
            sql.LEFT_OUTER_JOIN("district_title as ddstt on ddstt.district_id = ddst.district_id and ddstt.lang = '"+ headers.getLanguage() +"' and ddstt.enable_status = 1 and ddstt.deleted_status = 0");
        }
        if(aliasTables.contains("dcom")){

            sql.LEFT_OUTER_JOIN("commune as dcom on dcom.commune_id = scp.destination_commune_id");
            sql.LEFT_OUTER_JOIN("commune_title as dcomt on dcomt.commune_id = dcom.commune_id and dcomt.lang = '"+ headers.getLanguage() +"' and dcomt.enable_status = 1 and dcomt.deleted_status = 0");
        }
        if(aliasTables.contains("dvlg")){

            sql.LEFT_OUTER_JOIN("village as dvlg on dvlg.village_id = scp.destination_village_id");
            sql.LEFT_OUTER_JOIN("village_title as dvlgt on dvlgt.village_id = dvlg.village_id and dvlgt.lang = '"+ headers.getLanguage() +"' and dvlgt.enable_status = 1 and dvlgt.deleted_status = 0");
        }

        // WHERE
        sql.WHERE("scp.enable_status = 1", "scp.deleted_status = 0");

        if (shipmentIds != null && !shipmentIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, shipmentIds, 1);
            sql.AND();
            sql.WHERE("scp.shipment_id" + strCondition);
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
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "scp.id") : sql;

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
    public Map<String, Object> getDetailByShipmentCheckPointId(Headers headers, UUID shipmentCheckPointId) {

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

