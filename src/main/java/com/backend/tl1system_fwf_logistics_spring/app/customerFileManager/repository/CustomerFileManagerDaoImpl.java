
package com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.repository;

import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.util.CustomerFileManagerUtil;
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

import java.util.*;

@Repository
@RequiredArgsConstructor
public class CustomerFileManagerDaoImpl implements CustomerFileManagerDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final CustomerFileManagerUtil customerFileManagerUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;
    private final FileManagerUtil fileManagerUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("customerFileManagerId", appUtil.hasColumn(rs, "customer_file_manager_id"));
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
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cfm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cfm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cfm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cfm_created_at")));
                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cfm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cfm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cfm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cfm_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cfm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cfm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cfm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cfm_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cfm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cfm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cfm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cfm_updated_at")));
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

        UUID customerId = (UUID) filter.get("customerId");
        String fileTitle = (String) filter.get("fileTitle");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL();

        sql.FROM("customer_file_manager as cfm");
        sql.LEFT_OUTER_JOIN("customer_file_manager_file_title as cfmft on cfmft.customer_file_manager_id = cfm.customer_file_manager_id and cfmft.lang = '"+ headers.getLanguage() +"' and cfmft.enable_status = 1 and cfmft.deleted_status = 0");

        if(aliasTables.contains("fmg")){
            sql.JOIN("file_manager as fmg on fmg.file_manager_id = cfm.file_manager_id");
        }

        if (aliasTables.contains("cfmcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as cfmcrb on cfmcrb.user_auth_id = cfm.created_by");
        }

        if (aliasTables.contains("cfmupb")) {

            sql.LEFT_OUTER_JOIN("user_auth as cfmupb on cfmupb.user_auth_id = cfm.updated_by");
        }

        // WHERE
        sql.WHERE("cfm.visible_status = 1", "cfm.enable_status = 1", "cfm.deleted_status = 0");

        if (customerId != null){

            sql.AND();
            sql.WHERE("cfm.customer_id" + appUtil.uuidToStringWithQuote(customerId));
        }

        if (Strings.isNotBlank(fileTitle)) {

            String strCondition = sqlUtil.setQueryCondition(headers, fileTitle);
            sql.AND();
            sql.WHERE("(" +
                    "lower(cfm.file_title)" + strCondition +
                    "or lower(cfmft.file_title)" + strCondition +
                    ")"
            );

        }

        if (activeStatus != null){

            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (cfm.active_at <= now() and (cfm.expire_at > now( ) or cfm.expire_at is null)) and cfm.enable_status = 1 and cfm.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );

        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("cfm.enable_status = " + enableStatus);

        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search);
            sql.AND();
            sql.WHERE("(" +
                    "lower(cfm.file_title)" + strCondition +
                    "or lower(cfmft.file_title)" + strCondition +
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
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "cfm.id") : sql;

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
    public Map<String, Object> getDetailByCustomerFileManagerId(Headers headers, UUID customerFileManagerId) {

        SQL sql = new SQL();

        sql.FROM("customer_file_manager as cfm");

        sql.WHERE("cfm.customer_file_manager_id" + appUtil.uuidToStringWithQuote(customerFileManagerId));

        sql.AND();
        sql.WHERE("cfm.deleted_status = 0");

        sql.SELECT("*");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("customerFileManagerId", appUtil.hasColumn(rs, "customer_file_manager_id"));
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

