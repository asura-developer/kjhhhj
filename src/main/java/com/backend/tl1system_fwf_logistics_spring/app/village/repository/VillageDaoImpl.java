
package com.backend.tl1system_fwf_logistics_spring.app.village.repository;

import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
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
public class VillageDaoImpl implements VillageDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final VillageUtil villageUtil;
    private final JdbcTemplate jdbcTemplate;
    private final MsgLocaleUtil msgLocaleUtil;
    private final DistrictUtil districtUtil;
    private final CommuneUtil communeUtil;
    private final ProvinceUtil provinceUtil;
    private final CountryUtil countryUtil;
    private final UserAuthUtil userAuthUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("villageId", appUtil.hasColumn(rs, "village_id"));
            objMap.put("villageCode", appUtil.hasColumn(rs, "village_code"));
            objMap.put("villageShortCode", appUtil.hasColumn(rs, "village_short_code"));
            objMap.put("villageTitle", appUtil.hasColumn(rs, "village_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;


            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "showNextLocationStatus":
                            objMap.put("nextLocationStatus", 0);
                            break;
                        case "country":
                        case "countryTitle":
                            Map<String, Object> countryMap = new LinkedHashMap<>();
                            countryMap.put("countryId", appUtil.hasColumn(rs, "country_id"));
                            countryMap.put("countryCode", appUtil.hasColumn(rs, "country_code"));
                            countryMap.put("countryShortCode", appUtil.hasColumn(rs, "country_short_code"));
                            countryMap.put("countryTitle", appUtil.hasColumn(rs, "country_title_lang"));
                            objMap.put("country", (countryMap.get("countryId") != null && countryMap.get("countryCode") != null && countryMap.get("countryShortCode") != null && countryMap.get("countryTitle") != null)
                                    ? countryMap : countryUtil.getSelectionByCountryId(headers, (UUID) countryMap.get("countryId"), false));
                            break;

                        case "province":
                        case "provinceTitle":
                            Map<String, Object> provinceMap = new LinkedHashMap<>();
                            provinceMap.put("provinceId", appUtil.hasColumn(rs, "province_id"));
                            provinceMap.put("provinceCode", appUtil.hasColumn(rs, "province_code"));
                            provinceMap.put("provinceShortCode", appUtil.hasColumn(rs, "province_short_code"));
                            provinceMap.put("provinceTitle", appUtil.hasColumn(rs, "province_title_lang"));

                            objMap.put("province", (provinceMap.get("provinceId") != null && provinceMap.get("provinceCode") != null && provinceMap.get("provinceShortCode") != null && provinceMap.get("provinceTitle") != null)
                                    ? provinceMap : provinceUtil.getSelectionByProvinceId(headers, (UUID) provinceMap.get("provinceId"), false));
                            break;

                        case "district":
                        case "districtTitle":
                            Map<String, Object> districtMap = new LinkedHashMap<>();
                            districtMap.put("districtId", appUtil.hasColumn(rs, "district_id"));
                            districtMap.put("districtCode", appUtil.hasColumn(rs, "district_code"));
                            districtMap.put("districtShortCode", appUtil.hasColumn(rs, "district_short_code"));
                            districtMap.put("districtTitle", appUtil.hasColumn(rs, "district_title_lang"));

                            objMap.put("district", (districtMap.get("districtId") != null && districtMap.get("districtCode") != null && districtMap.get("districtShortCode") != null && districtMap.get("districtTitle") != null)
                                    ? districtMap : districtUtil.getSelectionByDistrictId(headers, (UUID) districtMap.get("districtId"), false));
                            break;

                        case "commune":
                        case "communeTitle":
                            Map<String, Object> communeMap = new LinkedHashMap<>();
                            communeMap.put("communeId", appUtil.hasColumn(rs, "commune_id"));
                            communeMap.put("communeCode", appUtil.hasColumn(rs, "commune_code"));
                            communeMap.put("communeShortCode", appUtil.hasColumn(rs, "commune_short_code"));
                            communeMap.put("communeTitle", appUtil.hasColumn(rs, "commune_title_lang"));

                            objMap.put("commune", (communeMap.get("communeId") != null && communeMap.get("communeCode") != null && communeMap.get("communeShortCode") != null && communeMap.get("communeTitle") != null)
                                    ? communeMap : communeUtil.getSelectionByCommuneId(headers, (UUID) communeMap.get("communeId"), false));
                            break;

                        case "villageTitleNative":
                            objMap.put("villageTitleNative", appUtil.hasColumn(rs, "village_title_native"));
                            break;

                        case "villageTitleGoogle":
                            objMap.put("villageTitleGoogle", appUtil.hasColumn(rs, "village_title_google"));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "vlg_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "vlg_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "vlg_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "vlg_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "vlg_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "vlg_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "vlg_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "vlg_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "vlg_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "vlg_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "vlg_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "vlg_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "vlg_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "vlg_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "vlg_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "vlg_updated_at")));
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
        String villageTitle = (String) filter.get("villageTitle");

        List<String> villageCodes = (List<String>) filter.get("villageCodes");
        List<String> villageShortCodes = (List<String>) filter.get("villageShortCodes");

        List<UUID> countryIds = (List<UUID>) filter.get("countryIds");
        List<UUID> provinceIds = (List<UUID>) filter.get("provinceIds");
        List<UUID> districtIds = (List<UUID>) filter.get("districtIds");
        List<UUID> communeIds = (List<UUID>) filter.get("communeIds");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL();

        sql.FROM("village as vlg");

        sql.LEFT_OUTER_JOIN("village_title as vlgt on vlgt.village_id = vlg.village_id and vlgt.lang = '"+ headers.getLanguage() +"' and vlgt.enable_status = 1 and vlgt.deleted_status = 0");

        if (aliasTables.contains("vlgcrb")) {

            sql.LEFT_OUTER_JOIN("user_auth as vlgcrb on vlgcrb.user_auth_id = vlg.created_by");
        }

        if (aliasTables.contains("vlgupb")) {

            sql.LEFT_OUTER_JOIN("user_auth as vlgupb on vlgupb.user_auth_id = vlg.updated_by");
        }

        if (aliasTables.contains("com")) {

            sql.LEFT_OUTER_JOIN("commune as com on com.commune_id = vlg.commune_id");
        }

        if(aliasTables.contains("dst")){

            sql.LEFT_OUTER_JOIN("district as dst on dst.district_id = com.district_id");
        }

        if (aliasTables.contains("prv")) {

            sql.LEFT_OUTER_JOIN("province as prv on prv.province_id = dst.province_id");
        }

        // WHERE
        sql.WHERE("vlg.visible_status = 1", "vlg.deleted_status = 0");

        if (countryIds != null && !countryIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, countryIds, 1);
            sql.AND();
            sql.WHERE("prv.country_id" + strCondition);
        }

        if (provinceIds != null && !provinceIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, provinceIds, 1);
            sql.AND();
            sql.WHERE("dst.province_id" + strCondition);
        }

        if (districtIds != null && !districtIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, districtIds, 1);
            sql.AND();
            sql.WHERE("com.district_id"  + strCondition);
        }

        if (communeIds !=null && !communeIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, communeIds, 1);
            sql.AND();
            sql.WHERE("vlg.commune_id"  + strCondition);
        }

        if (!villageCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, villageCodes);
            sql.AND();
            sql.WHERE("lower(vlg.village_code)" + strCondition);

        }

        if (!villageShortCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, villageShortCodes);
            sql.AND();
            sql.WHERE("lower(vlg.village_short_code)" + strCondition);

        }

        if (Strings.isNotBlank(villageTitle)) {

            String strCondition = sqlUtil.setQueryCondition(headers, villageTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(vlg.village_title)" + strCondition +
                    "or lower(vlgt.village_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null) {
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (vlg.active_at <= now() and (vlg.expire_at > now( ) or vlg.expire_at is null)) and vlg.enable_status = 1 and vlg.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("vlg.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(vlg.village_code)" + strCondition +
                    "or lower(vlg.village_short_code)" + strCondition +
                    "or lower(vlg.village_title)" + strCondition +
                    "or lower(vlgt.village_title)" + strCondition +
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
    public Map<String, Object> getDetailByVillageId(Headers headers, UUID villageId) {

        String language = appUtil.getLanguage(headers);
        SQL sql = new SQL();
        sql.FROM("village as vlg");
        sql.LEFT_OUTER_JOIN("commune as com on com.commune_id = vlg.commune_id");
        sql.LEFT_OUTER_JOIN("district as dst on dst.district_id = com.district_id");
        sql.LEFT_OUTER_JOIN("province as prv on prv.province_id = dst.province_id");


        sql.WHERE("vlg.village_id" + appUtil.uuidToStringWithQuote(villageId));
        sql.WHERE("vlg.deleted_status = 0");

        sql.SELECT("vlg.village_id");
        sql.SELECT("vlg.commune_id");
        sql.SELECT("com.district_id");
        sql.SELECT("dst.province_id");
        sql.SELECT("prv.country_id");
        sql.SELECT("vlg.village_code");
        sql.SELECT("vlg.village_short_code");
        sql.SELECT("vlg.village_title");
        sql.SELECT("vlg.village_title_native");
        sql.SELECT("vlg.village_title_google");

        sql.SELECT("vlg.active_at");
        sql.SELECT("vlg.expire_at");
        sql.SELECT("vlg.visible_status");
        sql.SELECT("vlg.enable_status");

        sql.SELECT("vlg.created_by");
        sql.SELECT("vlg.created_at");
        sql.SELECT("vlg.updated_by");
        sql.SELECT("vlg.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("villageId", appUtil.hasColumn(rs,"village_id"));
            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs,"country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs,"province_id"), false));
            objMap.put("district", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs,"district_id"), false));
            objMap.put("commune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "commune_id"), false));
            objMap.put("villageCode", appUtil.hasColumn(rs,"village_code"));
            objMap.put("villageShortCode", appUtil.hasColumn(rs,"village_short_code"));
            objMap.put("villageTitle", appUtil.hasColumn(rs,"village_title"));
            objMap.put("villageTitleNative", appUtil.hasColumn(rs,"village_title_native"));
            objMap.put("villageTitleGoogle", appUtil.hasColumn(rs,"village_title_google"));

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

