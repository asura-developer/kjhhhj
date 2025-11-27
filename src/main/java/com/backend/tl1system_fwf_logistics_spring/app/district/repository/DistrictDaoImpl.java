
package com.backend.tl1system_fwf_logistics_spring.app.district.repository;

import com.backend.tl1system_fwf_logistics_spring.app.commune.repository.CommuneRepository;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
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
public class DistrictDaoImpl implements DistrictDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final ProvinceUtil provinceUtil;
    private final JdbcTemplate jdbcTemplate;
    private final MsgLocaleUtil msgLocaleUtil;
    private final UserAuthUtil userAuthUtil;
    private final CommuneRepository communeRepository;
    private final CountryUtil countryUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? (List<String>) headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("districtId", appUtil.hasColumn(rs, "district_id"));
            objMap.put("districtCode", appUtil.hasColumn(rs, "district_code"));
            objMap.put("districtShortCode", appUtil.hasColumn(rs, "district_short_code"));
            objMap.put("districtTitle", appUtil.hasColumn(rs, "district_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "showNextLocationStatus":
                            objMap.put("nextLocationStatus", communeRepository.countByDistrictId((UUID) objMap.get("districtId") ) > 0 ? 1 : 0);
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

                        case "districtTitleNative":
                            objMap.put("districtTitleNative", appUtil.hasColumn(rs, "district_title_native"));
                            break;

                        case "districtTitleGoogle":
                            objMap.put("districtTitleGoogle", appUtil.hasColumn(rs, "district_title_google"));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "dst_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "dst_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "dst_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "dst_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "dst_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "dst_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "dst_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "dst_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "dst_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "dst_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "dst_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "dst_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "dst_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "dst_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "dst_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "dst_updated_at")));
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
        String districtTitle = (String) filter.get("districtTitle");

        List<String> districtCodes = (List<String>) filter.get("districtCodes");
        List<String> districtShortCodes = (List<String>) filter.get("districtShortCodes");
        List<UUID> countryIds = (List<UUID>) filter.get("countryIds");
        List<UUID> provinceIds = (List<UUID>) filter.get("provinceIds");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");



        SQL sql = new SQL(){};

        sql.FROM("district as dst");

        sql.LEFT_OUTER_JOIN("district_title as dstt on dstt.district_id = dst.district_id and dstt.lang = '"+ headers.getLanguage() +"' and dstt.enable_status = 1 and dstt.deleted_status = 0");

        if (aliasTables.contains("dstcrb")) {

            sql.LEFT_OUTER_JOIN("user_auth as dstcrb on dstcrb.user_auth_id = dst.created_by");
        }

        if (aliasTables.contains("dstupb")) {

            sql.LEFT_OUTER_JOIN("user_auth as dstupb on dstupb.user_auth_id = dst.updated_by");
        }

        if(aliasTables.contains("prv")){

            sql.LEFT_OUTER_JOIN("province as prv on prv.province_id = dst.province_id");
        }

        if(aliasTables.contains("ctr")){

            sql.LEFT_OUTER_JOIN("country as ctr on ctr.country_id = prv.country_id");
        }

        // WHERE
        sql.WHERE("dst.visible_status = 1", "dst.deleted_status = 0");

        if (countryIds != null && !countryIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, countryIds, 1);
            sql.AND();
            sql.WHERE("prv.country_id" + strCondition);
        }

        if (provinceIds != null && !provinceIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, provinceIds, 1);
            sql.AND();
            sql.WHERE("dst.province_id"  + strCondition);
        }

        if (districtCodes != null && !districtCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, districtCodes);
            sql.AND();
            sql.WHERE("lower(dst.district_code)" + strCondition);
        }

        if (districtShortCodes != null && !districtShortCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, districtShortCodes);
            sql.AND();
            sql.WHERE("lower(dst.district_short_code)" + strCondition);
        }

        if (Strings.isNotBlank(districtTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, districtTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(dst.district_title)" + strCondition +
                    "or lower(dstt.district_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (dst.active_at <= now() and (dst.expire_at > now( ) or dst.expire_at is null)) and dst.enable_status = 1 and dst.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("dst.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(dst.district_code)" + strCondition +
                    "or lower(dst.district_short_code)" + strCondition +
                    "or lower(dst.district_title)" + strCondition +
                    "or lower(dstt.district_title)" + strCondition +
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
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "dst.district_id") : sql;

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
    public List<Map<String, Object>> listing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, false).toString();
        return jdbcTemplate.query(sql, listMapper(headers, fields));
    }

    @Override
    public List<Map<String, Object>> exporting(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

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
    public Map<String, Object> selectDistrictDetailByDistrictId(Headers headers, UUID districtId) {

        SQL sql = new SQL();
        sql.FROM("district as dst");
        sql.LEFT_OUTER_JOIN("province as prv on prv.province_id = dst.province_id");

        sql.WHERE("dst.district_id" + appUtil.uuidToStringWithQuote(districtId));
        sql.WHERE("dst.deleted_status = 0");

        sql.SELECT("dst.district_id");
        sql.SELECT("dst.province_id");
        sql.SELECT("prv.country_id");
        sql.SELECT("dst.district_code");
        sql.SELECT("dst.district_short_code");
        sql.SELECT("dst.district_title");
        sql.SELECT("dst.district_title_native");
        sql.SELECT("dst.district_title_google");

        sql.SELECT("dst.active_at");
        sql.SELECT("dst.expire_at");
        sql.SELECT("dst.visible_status");
        sql.SELECT("dst.enable_status");

        sql.SELECT("dst.created_by");
        sql.SELECT("dst.created_at");
        sql.SELECT("dst.updated_by");
        sql.SELECT("dst.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("districtId", appUtil.hasColumn(rs,"district_id"));
            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs,"country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "province_id"), false));
            objMap.put("districtCode", appUtil.hasColumn(rs,"district_code"));
            objMap.put("districtShortCode", appUtil.hasColumn(rs,"district_short_code"));
            objMap.put("districtTitle", appUtil.hasColumn(rs,"district_title"));
            objMap.put("districtTitleNative", appUtil.hasColumn(rs,"district_title_native"));
            objMap.put("districtTitleGoogle", appUtil.hasColumn(rs,"district_title_google"));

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

