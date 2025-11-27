package com.backend.tl1system_fwf_logistics_spring.app.userAuthLogin.repository;

import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.util.UserAuthDeviceUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class UserAuthLoginDaoImpl implements UserAuthLoginDao{

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;
    private final UserAuthDeviceUtil userAuthDeviceUtil;

    private RowMapper<Map<String, Object>> mapper(Headers headers){

        return (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            Map<String, Object> objDeviceMap = new LinkedHashMap<>();
            objDeviceMap.put("deviceId", appUtil.hasColumn(rs, "device_id"));
            objDeviceMap.put("deviceTitle", appUtil.hasColumn(rs, "device_title"));
            objDeviceMap.put("deviceOsTitle", appUtil.hasColumn(rs, "device_os_title"));
            objDeviceMap.put("deviceOsVersion", appUtil.hasColumn(rs, "device_os_version"));
            objDeviceMap.put("notificationDeviceToken", appUtil.hasColumn(rs, "notification_device_token"));
            objDeviceMap.put("notificationPlatform", appUtil.hasColumn(rs, "notification_platform"));

            objMap.put("userAuthLoginId", appUtil.hasColumn(rs, "user_auth_login_id"));
            objMap.put("userAuthDeviceId", appUtil.hasColumn(rs, "user_auth_device_id"));
            objMap.put("device", objDeviceMap);
            objMap.put("authActiveAt", appUtil.hasColumn(rs, "auth_active_at"));
            objMap.put("logInAt", appUtil.hasColumn(rs, "log_in_at"));
            return objMap;
        };
    }
    private String selectDeviceActiveListSql(Headers headers, Map<String, Object> filter, List<String> fields,List<Map<String, String>> sorting, boolean isCount){

        UUID userAuthId = (UUID) filter.get("userAuthId");
        return new SQL(){{
            SELECT("ual.user_auth_login_id");
            SELECT("ual.user_auth_device_id");
            SELECT("dvi.device_id");
            SELECT("dvi.device_title");
            SELECT("dvi.device_os_title");
            SELECT("dvi.device_os_version");
            SELECT("dvi.notification_platform");
            SELECT("dvi.notification_device_token");
            SELECT("ual.auth_active_at at time zone 'utc' at time zone '"+ headers.getTimezone() +"' as auth_active_at");
            SELECT("ual.log_in_at at time zone 'utc' at time zone '"+ headers.getTimezone() +"' as log_in_at");
            FROM("user_auth_login as ual");
            JOIN("user_auth_device as uad on uad.user_auth_device_id = ual.user_auth_device_id");
            JOIN("device as dvi on dvi.device_id = uad.device_id");
            if (userAuthId != null) {
                WHERE("ual.user_auth_id" + appUtil.uuidToStringWithQuote(userAuthId));
            }
            WHERE("ual.enable_status = 1", "ual.deleted_status = 0");
            WHERE("uad.enable_status = 1", "uad.deleted_status = 0");

            if (!isCount) {
                ORDER_BY("auth_active_at desc");

                int pageNum = (int) filter.get("pageNum");
                int pageSize = (int) filter.get("pageSize");

                if (pageSize > 0) {
                    LIMIT(pageSize);
                    OFFSET((long) (pageNum - 1) * pageSize);
                }
            }
        }}.toString();
    }
    @Override
    public List<Map<String, Object>> selectDeviceActiveList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {
        String sql = selectDeviceActiveListSql(headers, filter, fields, sorting, false);
        return jdbcTemplate.query(sql, mapper(headers));
    }

    @Override
    public Integer recordCountDeviceActiveList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {
        return sqlUtil.recordCountAble(selectDeviceActiveListSql(headers, filter, fields, sorting,true));
    }
}
