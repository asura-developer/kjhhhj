
package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.repository;

import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.util.CustomerApproachStatusFileManagerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.util.FileManagerUtil;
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
public class CustomerApproachStatusFileManagerDaoImpl implements CustomerApproachStatusFileManagerDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final UserAuthUtil userAuthUtil;
    private final JdbcTemplate jdbcTemplate;
    private final FileManagerUtil fileManagerUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("customerApproachStatusFileManagerId", appUtil.hasColumn(rs, "customer_approach_status_file_manager_id"));
            objMap.put("fileTitle", appUtil.hasColumn(rs, "file_title_lang"));

            Map<String, Object> fileManagerMap = new LinkedHashMap<>();
            fileManagerMap.put("fileManagerId", appUtil.hasColumn(rs, "file_manager_id"));
            fileManagerMap.put("fileTitle", appUtil.hasColumn(rs, "file_title"));
            fileManagerMap.put("fileUrl", appUtil.hasColumn(rs, "file_url"));
            fileManagerMap.put("thumbnailUrl", appUtil.hasColumn(rs, "thumbnail_url"));
            fileManagerMap.put("fileType", appUtil.hasColumn(rs, "file_type"));
            fileManagerMap.put("fileExtension", appUtil.hasColumn(rs, "file_extension"));

            objMap.put("fileManager", (fileManagerMap.get("fileManagerId") != null && fileManagerMap.get("fileTitle") != null && fileManagerMap.get("fileUrl") != null && fileManagerMap.get("fileType") != null && fileManagerMap.get("fileExtension") != null) ? fileManagerMap : fileManagerUtil.getSelectionByFileManagerId(headers, (UUID) fileManagerMap.get("fileManagerId"), false));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "fileDescription":
                            objMap.put("fileDescription", appUtil.hasColumn(rs, "file_description"));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs,"enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "casfm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "casfm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "casfm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "casfm_created_at")));
                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "casfm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "casfm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "casfm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "casfm_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "casfm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "casfm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "casfm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "casfm_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "casfm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "casfm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "casfm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "casfm_updated_at")));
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

        UUID customerApproachStatusId = (UUID) filter.get("customerApproachStatusId");
        String fileTitle = (String) filter.get("fileTitle");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL();

        sql.FROM("customer_approach_status_file_manager as casfm");
        sql.LEFT_OUTER_JOIN("customer_approach_status_file_manager_title as casfmt on casfmt.customer_approach_status_file_manager_id = casfm.customer_approach_status_file_manager_id and casfmt.lang = '"+ headers.getLanguage() +"' and casfmt.enable_status = 1 and casfmt.deleted_status = 0");

        if(aliasTables.contains("fmg")){
            sql.JOIN("file_manager as fmg on fmg.file_manager_id = casfm.file_manager_id");
        }

        if (aliasTables.contains("casfmcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as casfmcrb on casfmcrb.user_auth_id = casfm.created_by");
        }

        if (aliasTables.contains("casfmupb")) {

            sql.LEFT_OUTER_JOIN("user_auth as casfmupb on casfmupb.user_auth_id = casfm.updated_by");
        }

        // WHERE
        sql.WHERE("casfm.enable_status = 1", "casfm.deleted_status = 0");

        if (customerApproachStatusId != null){

            sql.AND();
            sql.WHERE("casfm.customer_approach_status_id" + appUtil.uuidToStringWithQuote(customerApproachStatusId));
        }

        if (Strings.isNotBlank(fileTitle)) {

            String strCondition = sqlUtil.setQueryCondition(headers, fileTitle);
            sql.AND();
            sql.WHERE("(" +
                    "lower(casfm.file_title)" + strCondition +
                    "or lower(casfmt.file_title)" + strCondition +
                    ")"
            );

        }

        if (activeStatus != null){

            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (casfm.active_at <= now() and (casfm.expire_at > now( ) or casfm.expire_at is null)) and casfm.enable_status = 1 and casfm.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );

        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("casfm.enable_status = " + enableStatus);

        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search);
            sql.AND();
            sql.WHERE("(" +
                    "lower(casfm.file_title)" + strCondition +
                    "or lower(casfmt.file_title)" + strCondition +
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
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "casfm.id") : sql;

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
    public Map<String, Object> getDetailByCustomerApproachStatusFileManagerId(Headers headers, UUID customerApproachStatusFileManagerId) {

        SQL sql = new SQL();

        sql.FROM("customer_approach_status_file_manager as casfm");

        sql.WHERE("casfm.customer_approach_status_file_manager_id" + appUtil.uuidToStringWithQuote(customerApproachStatusFileManagerId));

        sql.AND();
        sql.WHERE("casfm.deleted_status = 0");

        sql.SELECT("*");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("customerApproachStatusFileManagerId", appUtil.hasColumn(rs, "customer_approach_status_file_manager_id"));
            objMap.put("fileTitle", appUtil.hasColumn(rs, "file_title"));
            objMap.put("fileDescription", appUtil.hasColumn(rs, "file_description"));
            objMap.put("fileManager", fileManagerUtil.getSelectionByFileManagerId(headers, (UUID) appUtil.hasColumn(rs, "file_manager_id"), false));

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

