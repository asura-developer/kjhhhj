package com.backend.tl1system_fwf_logistics_spring.app.commune.repository;

import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.app.village.repository.VillageRepository;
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
public class CommuneDaoImpl implements CommuneDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final JdbcTemplate jdbcTemplate;
    private final MsgLocaleUtil msgLocaleUtil;
    private final DistrictUtil districtUtil;
    private final UserAuthUtil userAuthUtil;
    private final VillageRepository villageRepository;
    private final ProvinceUtil provinceUtil;
    private final CountryUtil countryUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("communeId", appUtil.hasColumn(rs, "commune_id"));
            objMap.put("communeCode", appUtil.hasColumn(rs, "commune_code"));
            objMap.put("communeShortCode", appUtil.hasColumn(rs, "commune_short_code"));
            objMap.put("communeTitle", appUtil.hasColumn(rs, "commune_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "showNextLocationStatus":
                            objMap.put("nextLocationStatus", villageRepository.countByCommuneId((UUID) objMap.get("communeId") ) > 0 ? 1 : 0);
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

                        case "communeTitleNative":
                            objMap.put("communeTitleNative", appUtil.hasColumn(rs, "commune_title_native"));
                            break;

                        case "communeTitleGoogle":
                            objMap.put("communeTitleGoogle", appUtil.hasColumn(rs, "commune_title_google"));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "com_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "com_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "com_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "com_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "com_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "com_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "com_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "com_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "com_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "com_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "com_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "com_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "com_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "com_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "com_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "com_updated_at")));
                            break;
                    }
                }
            }

            return objMap;
        };
    }


    private SQL listingSqlBuilder(Headers headers, Map<String, Object> filter, List<String> fields) {

        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

        String search = (String) filter.get("search");
        String communeTitle = (String) filter.get("communeTitle");

        List<String> communeCodes = (List<String>) filter.get("communeCodes");
        List<String> communeShortCodes = (List<String>) filter.get("communeShortCodes");

        List<UUID> countryIds = (List<UUID>) filter.get("countryIds");
        List<UUID> provinceIds = (List<UUID>) filter.get("provinceIds");
        List<UUID> districtIds = (List<UUID>) filter.get("districtIds");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");

        SQL sql = new SQL(){};

        sql.FROM("commune as com");

        sql.LEFT_OUTER_JOIN("commune_title as comt on comt.commune_id = com.commune_id and comt.lang = '"+ headers.getLanguage() +"' and comt.enable_status = 1 and comt.deleted_status = 0");

        if (aliasTables.contains("comcrb")) {

            sql.LEFT_OUTER_JOIN("user_auth as comcrb on comcrb.user_auth_id = com.created_by");
        }

        if (aliasTables.contains("comupb")) {

            sql.LEFT_OUTER_JOIN("user_auth as comupb on comupb.user_auth_id = com.updated_by");
        }

        if(aliasTables.contains("dst")){

            sql.LEFT_OUTER_JOIN("district as dst on dst.district_id = com.district_id");
        }

        if (aliasTables.contains("prv")) {

            sql.LEFT_OUTER_JOIN("province as prv on prv.province_id = dst.province_id");
        }

        // WHERE

        sql.WHERE("com.visible_status = 1", "com.deleted_status = 0");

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

        if (communeCodes != null && !communeCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, communeCodes);
            sql.AND();
            sql.WHERE("lower(com.commune_code)" + strCondition);
        }

        if (communeShortCodes != null && !communeShortCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, communeShortCodes);
            sql.AND();
            sql.WHERE("lower(com.commune_short_code)" + strCondition);
        }

        if (Strings.isNotBlank(communeTitle)) {

            String strCondition = sqlUtil.setQueryCondition(headers, communeTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(com.commune_title)" + strCondition +
                    "or lower(comt.commune_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null) {
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (com.active_at <= now() and (com.expire_at > now( ) or com.expire_at is null)) and com.enable_status = 1 and com.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("com.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(com.commune_code)" + strCondition +
                    "or lower(com.commune_short_code)" + strCondition +
                    "or lower(com.commune_title)" + strCondition +
                    "or lower(comt.commune_title)" + strCondition +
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

        // SORTING (SAMPLE)
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "com.commune_id") : sql;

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
    public Map<String, Object> getDetailByCommuneId(Headers headers, UUID communeId) {

        SQL sql = new SQL();
        sql.FROM("commune as com");
        sql.LEFT_OUTER_JOIN("district as dst on dst.district_id = com.district_id");
        sql.LEFT_OUTER_JOIN("province as prv on prv.province_id = dst.province_id");

        sql.WHERE("com.commune_id" + appUtil.uuidToStringWithQuote(communeId));
        sql.WHERE("com.deleted_status = 0");

        sql.SELECT("com.commune_id");
        sql.SELECT("com.district_id");
        sql.SELECT("prv.province_id");
        sql.SELECT("prv.country_id");
        sql.SELECT("com.commune_code");
        sql.SELECT("com.commune_short_code");
        sql.SELECT("com.commune_title");
        sql.SELECT("com.commune_title_native");
        sql.SELECT("com.commune_title_google");

        sql.SELECT("com.active_at");
        sql.SELECT("com.expire_at");
        sql.SELECT("com.visible_status");
        sql.SELECT("com.enable_status");

        sql.SELECT("com.created_by");
        sql.SELECT("com.created_at");
        sql.SELECT("com.updated_by");
        sql.SELECT("com.updated_at");


        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("communeId", appUtil.hasColumn(rs,"commune_id"));
            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs,"country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs,"province_id"), false));
            objMap.put("district", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs,"district_id"), false));
            objMap.put("communeCode", appUtil.hasColumn(rs,"commune_code"));
            objMap.put("communeShortCode", appUtil.hasColumn(rs,"commune_short_code"));
            objMap.put("communeTitle", appUtil.hasColumn(rs,"commune_title"));
            objMap.put("communeTitleNative", appUtil.hasColumn(rs,"commune_title_native"));
            objMap.put("communeTitleGoogle", appUtil.hasColumn(rs,"commune_title_google"));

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

