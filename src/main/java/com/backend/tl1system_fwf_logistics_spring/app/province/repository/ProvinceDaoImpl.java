
package com.backend.tl1system_fwf_logistics_spring.app.province.repository;

import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.repository.DistrictRepository;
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
public class ProvinceDaoImpl implements ProvinceDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final JdbcTemplate jdbcTemplate;
    private final MsgLocaleUtil msgLocaleUtil;
    private final UserAuthUtil userAuthUtil;
    private final CountryUtil countryUtil;
    private final DistrictRepository districtRepository;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? (List<String>) headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("provinceId", appUtil.hasColumn(rs, "province_id"));
            objMap.put("provinceCode", appUtil.hasColumn(rs, "province_code"));
            objMap.put("provinceShortCode", appUtil.hasColumn(rs, "province_short_code"));
            objMap.put("provinceTitle", appUtil.hasColumn(rs, "province_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "showNextLocationStatus":
                            objMap.put("nextLocationStatus", districtRepository.countByProvinceId((UUID) objMap.get("provinceId") ) > 0 ? 1 : 0);
                            break;

                        case "country":
                        case "countryTitle":
                            Map<String, Object> countryMap = new LinkedHashMap<>();
                            countryMap.put("countryId", appUtil.hasColumn(rs, "country_id"));
                            countryMap.put("countryCode", appUtil.hasColumn(rs, "country_code"));
                            countryMap.put("countryShortCode", appUtil.hasColumn(rs, "country_short_code"));
                            countryMap.put("countryTitle", appUtil.hasColumn(rs, "country_title_lang"));

                            objMap.put("country", (countryMap.get("countryId") != null && countryMap.get("countryCode") != null && countryMap.get("countryShortCode") != null && countryMap.get("companyTitle") != null)
                                    ? countryMap : countryUtil.getSelectionByCountryId(headers, (UUID) countryMap.get("countryId"), false));
                            break;

                        case "provinceTitleNative":
                            objMap.put("provinceTitleNative", appUtil.hasColumn(rs, "province_title_native"));
                            break;

                        case "provinceTitleGoogle":
                            objMap.put("provinceTitleGoogle", appUtil.hasColumn(rs, "province_title_google"));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "prv_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "prv_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "prv_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "prv_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "prv_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "prv_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "prv_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "prv_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "prv_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "prv_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "prv_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "prv_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "prv_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "prv_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "prv_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "prv_updated_at")));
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
        String provinceTitle = (String) filter.get("provinceTitle");

        List<String> provinceCodes = (List<String>) filter.get("provinceCodes");
        List<String> provinceShortCodes = (List<String>) filter.get("provinceShortCodes");
        List<UUID> countryIds = (List<UUID>) filter.get("countryIds");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");

        SQL sql = new SQL(){};

        sql.FROM("province as prv");

        sql.LEFT_OUTER_JOIN("province_title as prvt on prvt.province_id = prv.province_id and prvt.lang = '"+ headers.getLanguage() +"' and prvt.enable_status = 1 and prvt.deleted_status = 0");

        if (aliasTables.contains("prvcrb")) {

            sql.LEFT_OUTER_JOIN("user_auth as prvcrb on prvcrb.user_auth_id = prv.created_by");
        }

        if (aliasTables.contains("prvupb")) {

            sql.LEFT_OUTER_JOIN("user_auth as prvupb on prvupb.user_auth_id = prv.updated_by");
        }

        if(aliasTables.contains("ctr")){

            sql.LEFT_OUTER_JOIN("country as ctr on ctr.country_id = prv.country_id");
        }

        // WHERE
        sql.WHERE("prv.visible_status = 1", "prv.deleted_status = 0");

        if (countryIds != null && !countryIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, countryIds, 1);
            sql.AND();
            sql.WHERE("prv.country_id"  + strCondition);
        }

        if (provinceCodes != null && !provinceCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, provinceCodes);
            sql.AND();
            sql.WHERE("lower(prv.province_code)" + strCondition);
        }

        if (provinceShortCodes != null && !provinceShortCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, provinceShortCodes);
            sql.AND();
            sql.WHERE("lower(prv.province_short_code)" + strCondition);
        }

        if (Strings.isNotBlank(provinceTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, provinceTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(prv.province_title)" + strCondition +
                    "or lower(prvt.province_title)" + strCondition +
                    ")"
            );
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (prv.active_at <= now() and (prv.expire_at > now( ) or prv.expire_at is null)) and prv.enable_status = 1 and prv.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("prv.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(prv.province_code)" + strCondition +
                    "or lower(prv.province_short_code)" + strCondition +
                    "or lower(prv.province_title)" + strCondition +
                    "or lower(prvt.province_title)" + strCondition +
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
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "prv.province_id") : sql;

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
    public Map<String, Object> getDetailByProvinceId(Headers headers, UUID provinceId) {

        SQL sql = new SQL();
        sql.FROM("province as prv");

        sql.WHERE("prv.province_id" + appUtil.uuidToStringWithQuote(provinceId));
        sql.WHERE("prv.deleted_status = 0");

        sql.SELECT("prv.province_id");
        sql.SELECT("prv.country_id");
        sql.SELECT("prv.province_code");
        sql.SELECT("prv.province_short_code");
        sql.SELECT("prv.province_title");
        sql.SELECT("prv.province_title_native");
        sql.SELECT("prv.province_title_google");

        sql.SELECT("prv.active_at");
        sql.SELECT("prv.expire_at");
        sql.SELECT("prv.visible_status");
        sql.SELECT("prv.enable_status");

        sql.SELECT("prv.created_by");
        sql.SELECT("prv.created_at");
        sql.SELECT("prv.updated_by");
        sql.SELECT("prv.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("provinceId", appUtil.hasColumn(rs,"province_id"));
            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "country_id"), false));
            objMap.put("provinceCode", appUtil.hasColumn(rs,"province_code"));
            objMap.put("provinceShortCode", appUtil.hasColumn(rs,"province_short_code"));
            objMap.put("provinceTitle", appUtil.hasColumn(rs,"province_title"));
            objMap.put("provinceTitleNative", appUtil.hasColumn(rs,"province_title_native"));
            objMap.put("provinceTitleGoogle", appUtil.hasColumn(rs,"province_title_google"));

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

