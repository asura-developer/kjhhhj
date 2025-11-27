package com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.util;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.model.UserAuthDevice;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.repository.UserAuthDeviceRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Component
public class UserAuthDeviceUtil {
    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private UserAuthDeviceRepository userAuthDeviceRepository;
    private MsgLocaleUtil msgLocaleUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Autowired
    public void setUserAuthDeviceRepository(UserAuthDeviceRepository userAuthDeviceRepository) {
        this.userAuthDeviceRepository = userAuthDeviceRepository;
    }

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    public Map<String, Object> selectUserAuthDeviceByUserAuthDeviceId(Headers headers, UUID userAuthDeviceId, Boolean isCheckedExist){

        String sql = new SQL(){{
            SELECT("uad.user_auth_device_id");
            SELECT("dvi.device_id");
            SELECT("dvi.device_title");
            SELECT("dvi.device_os_title");
            SELECT("dvi.device_os_version");
            SELECT("dvi.notification_platform");
            SELECT("dvi.notification_device_token");
            FROM("user_auth_device as uad");
            JOIN("device as dvi on dvi.device_id = uad.device_id");
            WHERE("uad.user_auth_device_id" + appUtil.uuidToStringWithQuote(userAuthDeviceId));
            WHERE("uad.enable_status = 1", "uad.deleted_status = 0");
        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("userAuthDeviceId", appUtil.hasColumn(rs, "user_auth_device_id"));

            Map<String, Object> objDeviceMap = new LinkedHashMap<>();
            objDeviceMap.put("deviceId", appUtil.hasColumn(rs, "device_id"));
            objDeviceMap.put("deviceTitle", appUtil.hasColumn(rs, "device_title"));
            objDeviceMap.put("deviceOsTitle", appUtil.hasColumn(rs, "device_os_title"));
            objDeviceMap.put("deviceOsVersion", appUtil.hasColumn(rs, "device_os_version"));
            objDeviceMap.put("notificationPlatform", appUtil.hasColumn(rs, "notification_platform"));
            objDeviceMap.put("notificationDeviceToken", appUtil.hasColumn(rs, "notification_device_token"));

            objMap.put("userAuthDeviceId", appUtil.hasColumn(rs, "user_auth_device_id"));
            objMap.put("device", objDeviceMap);
            return objMap;
        };
        try {
            return jdbcTemplate.queryForObject(sql, mapper);
        } catch (Exception e) {
            if(isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "USER_AUTH_DEVICE_ID_NOT_FOUND");
            }
            return null;
        }
    }

    public void checkUserAuthDeviceIdsValid(Headers headers, List<UUID> userAuthDeviceIds){

        for (UUID userAuthDeviceId : userAuthDeviceIds){

            UserAuthDevice userAuthDevice = userAuthDeviceRepository.findByUserAuthDeviceId(userAuthDeviceId);

            if (userAuthDevice == null){

                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, msgLocaleUtil.setMessage(headers.getRequest(),"USER_AUTH_DEVICE_ID_NOT_FOUND") + " (" + userAuthDeviceId + ")");

            }
        }

    }

}
