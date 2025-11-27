
package com.backend.tl1system_fwf_logistics_spring.app.agent.repository;

import com.backend.tl1system_fwf_logistics_spring.app.agent.util.AgentUtil;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.util.AgentContactInfoUtil;
import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.util.FileManagerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.app.village.util.VillageUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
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
public class AgentDaoImpl implements AgentDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final AgentUtil agentUtil;
    private final JdbcTemplate jdbcTemplate;
    private final CountryUtil countryUtil;
    private final ProvinceUtil provinceUtil;
    private final DistrictUtil districtUtil;
    private final CommuneUtil communeUtil;
    private final VillageUtil villageUtil;
    private final UserAuthUtil userAuthUtil;
    private final FileManagerUtil fileManagerUtil;
    private final AgentContactInfoUtil agentContactInfoUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("agentId", appUtil.hasColumn(rs, "agent_id"));
            objMap.put("agentCode", appUtil.hasColumn(rs, "agent_code"));
            objMap.put("agentName", appUtil.hasColumn(rs, "agent_name"));
            objMap.put("vatTin", appUtil.hasColumn(rs, "vat_tin"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "vatTin":
                            objMap.put("vatTin", appUtil.hasColumn(rs, "vat_tin"));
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
                            objMap.put("enableStatus", appUtil.hasColumn(rs,"enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "agn_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "agn_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "agn_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "agn_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "agn_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "agn_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "agn_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "agn_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "agn_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "agn_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "agn_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "agn_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "agn_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "agn_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "agn_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "agn_updated_at")));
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

        List<String> agentCodes = (List<String>) filter.get("agentCodes");
        String agentName = (String) filter.get("agentName");
        String vatTin = (String) filter.get("vatTin");
        List<UUID> countryIds = (List<UUID>) filter.get("countryIds");
        List<UUID> provinceIds = (List<UUID>) filter.get("provinceIds");
        List<UUID> districtIds = (List<UUID>) filter.get("districtIds");
        List<UUID> communeIds = (List<UUID>) filter.get("communeIds");
        List<UUID> villageIds = (List<UUID>) filter.get("villageIds");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");

        SQL sql = new SQL();

        sql.FROM("agent as agn");

        if (aliasTables.contains("agncrb")){

            sql.LEFT_OUTER_JOIN("user_auth as agncrb on agncrb.user_auth_id = agn.created_by");

        }

        if (aliasTables.contains("agnupb")){

            sql.LEFT_OUTER_JOIN("user_auth as agnupb on agnupb.user_auth_id = agn.updated_by");

        }

        if(aliasTables.contains("ctr")){

            sql.LEFT_OUTER_JOIN("country as ctr on ctr.country_id = agn.country_id");
            sql.LEFT_OUTER_JOIN("country_title as ctrt on ctrt.country_id = ctr.country_id and ctrt.lang = '"+ headers.getLanguage() +"' and ctrt.enable_status = 1 and ctrt.deleted_status = 0");
        }
        if(aliasTables.contains("prv")){

            sql.LEFT_OUTER_JOIN("province as prv on prv.province_id = agn.province_id");
            sql.LEFT_OUTER_JOIN("province_title as prvt on prvt.province_id = prv.province_id and prvt.lang = '"+ headers.getLanguage() +"' and prvt.enable_status = 1 and prvt.deleted_status = 0");
        }
        if(aliasTables.contains("dst")){

            sql.LEFT_OUTER_JOIN("district as dst on dst.district_id = agn.district_id");
            sql.LEFT_OUTER_JOIN("district_title as dstt on dstt.district_id = dst.district_id and dstt.lang = '"+ headers.getLanguage() +"' and dstt.enable_status = 1 and dstt.deleted_status = 0");
        }
        if(aliasTables.contains("com")){

            sql.LEFT_OUTER_JOIN("commune as com on com.commune_id = agn.commune_id");
            sql.LEFT_OUTER_JOIN("commune_title as comt on comt.commune_id = com.commune_id and comt.lang = '"+ headers.getLanguage() +"' and comt.enable_status = 1 and comt.deleted_status = 0");
        }
        if(aliasTables.contains("vlg")){

            sql.LEFT_OUTER_JOIN("village as vlg on vlg.village_id = agn.village_id");
            sql.LEFT_OUTER_JOIN("village_title as vlgt on vlgt.village_id = vlg.village_id and vlgt.lang = '"+ headers.getLanguage() +"' and vlgt.enable_status = 1 and vlgt.deleted_status = 0");
        }

        // WHERE
        sql.WHERE("agn.visible_status = 1", "agn.deleted_status = 0");

        if (agentCodes != null && !agentCodes.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, agentCodes);
            sql.AND();
            sql.WHERE("lower(agn.agent_code)"  + strCondition);
        }

        if (Strings.isNotBlank(agentName)){

            String strCondition = sqlUtil.setQueryCondition(headers, agentName);
            sql.AND();
            sql.WHERE("lower(agn.agent_name)" + strCondition);
        }


        if (Strings.isNotBlank(vatTin)){

            String strCondition = sqlUtil.setQueryCondition(headers, vatTin);
            sql.AND();
            sql.WHERE("lower(agn.vat_tin)" + strCondition);
        }

        if (countryIds != null && !countryIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, countryIds, 1);
            sql.AND();
            sql.WHERE("agn.country_id" + strCondition);
        }

        if (provinceIds != null && !provinceIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, provinceIds, 1);
            sql.AND();
            sql.WHERE("agn.province_id" + strCondition);
        }

        if (districtIds != null && !districtIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, districtIds, 1);
            sql.AND();
            sql.WHERE("agn.district_id" + strCondition);
        }

        if (communeIds != null && !communeIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, communeIds, 1);
            sql.AND();
            sql.WHERE("agn.commune_id" + strCondition);
        }

        if (villageIds != null && !villageIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, villageIds, 1);
            sql.AND();
            sql.WHERE("agn.village_id" + strCondition);
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (agn.active_at <= now() and (agn.expire_at > now( ) or agn.expire_at is null)) and agn.enable_status = 1 and agn.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("agn.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim());
            sql.AND();
            sql.WHERE("(" +
                    "lower(agn.agent_code)" + strCondition +
                    "or lower(agn.agent_name)" + strCondition +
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
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "agn.id") : sql;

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
    public Map<String, Object> getDetailByAgentId(Headers headers, UUID agentId) {

        SQL sql = new SQL();

        sql.FROM("agent as agn");

        sql.SELECT("*");

        sql.WHERE("agn.agent_id" + appUtil.uuidToStringWithQuote(agentId));

        sql.AND();
        sql.WHERE("agn.deleted_status = 0");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("agentId", appUtil.hasColumn(rs, "agent_id"));
            objMap.put("agentCode", appUtil.hasColumn(rs, "agent_code"));
            objMap.put("agentName", appUtil.hasColumn(rs, "agent_name"));
            objMap.put("vatTin", appUtil.hasColumn(rs, "vat_tin"));

            objMap.put("companyLogoFile", fileManagerUtil.getSelectionByFileManagerId(headers, (UUID) appUtil.hasColumn(rs, "company_logo_file_id"), false));
            objMap.put("companyTitle", appUtil.hasColumn(rs, "company_title"));
            objMap.put("companySubtitle", appUtil.hasColumn(rs, "company_subtitle"));
            objMap.put("description", appUtil.hasColumn(rs, "description"));

            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "province_id"), false));
            objMap.put("district", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "district_id"), false));
            objMap.put("commune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "commune_id"), false));
            objMap.put("village", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "village_id"), false));

            objMap.put("agentContactInfos", agentContactInfoUtil.getListByAgentId(headers,(UUID) appUtil.hasColumn(rs,"agent_id")));

            objMap.put("address", appUtil.hasColumn(rs, "address"));

            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));

            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));

            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "created_at")));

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

