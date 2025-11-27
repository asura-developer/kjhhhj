package com.backend.tl1system_fwf_logistics_spring.interceptor;

import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.HeaderUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.io.IOUtils;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private HeaderUtil headerUtil;
    private UserAuthRepository userAuthRepository;
    private JdbcTemplate jdbcTemplate;
    private MsgLocaleUtil msgLocaleUtil;
    private AppUtil appUtil;

    @Autowired
    public void setHeaderUtil(HeaderUtil headerUtil) {
        this.headerUtil = headerUtil;
    }
    @Autowired
    public void setUserAuthRepository(UserAuthRepository userAuthRepository) {
        this.userAuthRepository = userAuthRepository;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    private List<Map<String, Object>> getDeviceLogin(UUID userAuthId){

        SQL sql = new SQL();
        sql.FROM("user_auth_login as ual");
        sql.JOIN("user_auth_device as uad on uad.user_auth_device_id = ual.user_auth_device_id");
        sql.JOIN("device dvi on dvi.device_id = uad.device_id ");

        sql.WHERE("ual.user_auth_id" + appUtil.uuidToStringWithQuote(userAuthId));

        sql.AND();
        sql.WHERE("dvi.device_platform in ('ANDROID', 'IOS')");

        sql.SELECT("ual.user_auth_login_id");
        sql.SELECT("uad.user_auth_device_id");
        sql.SELECT("dvi.device_id");
        sql.SELECT("dvi.device_platform");
        sql.SELECT("dvi.notification_device_token");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("userAuthLoginId", appUtil.hasColumn(rs,"user_auth_login_id"));
            objMap.put("userAuthDeviceId", appUtil.hasColumn(rs,"user_auth_device_id"));
            objMap.put("deviceId", appUtil.hasColumn(rs,"device_id"));
            objMap.put("devicePlatform", appUtil.hasColumn(rs,"device_platform"));
            objMap.put("notificationDeviceToken", appUtil.hasColumn(rs,"notification_device_token"));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);

    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        Headers headers = headerUtil.initHeader(request);

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        String username = null;

        String body;

        body = IOUtils.toString(request.getInputStream(), StandardCharsets.UTF_8);

        JSONObject jsonObj = new JSONObject(body);
        String strData = jsonObj.has("data") ? appUtil.aesDecrypt(jsonObj.getString("data")) : null;

        if (Strings.isNotBlank(strData)) {

            JSONObject jsonData = new JSONObject(strData);

            if (jsonData.has("username") && Strings.isNotBlank(jsonData.getString("username"))) {

                username = jsonData.getString("username");

            } else {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USERNAME_REQUIRED");

            }
        }
        else {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DECODE_ERROR");
        }

        if (!errStatus) {

            UserAuth userAuth = userAuthRepository.findByUsername(username);

            if (userAuth != null) {

                // USER AUTH ACTIVE
                UserAuth userActive = userAuthRepository.findUserAuthActive(username);

                if (userActive == null) {

                    errStatus = true;
                    errCode = HttpStatus.UNAUTHORIZED;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ACCOUNT_IS_DISABLED");

                }

                // CHECK MULTI MOBILE DEVICE LOGIN
                if (!errStatus && Strings.isNotBlank(headers.getDevicePlatform()) && !Objects.equals(headers.getDevicePlatform(), "WEB")) {
                    List<Map<String, Object>> devices = getDeviceLogin(userActive.getUserAuthId());
                    if (!devices.isEmpty()) {

                        boolean isNewDevice = true;

                        for (Map<String, Object> device : devices) {

                            if (device.get("notificationDeviceToken") != null && device.get("notificationDeviceToken").toString().equals(headers.getDeviceToken())) {
                                isNewDevice = false;
                                break;
                            }
                        }

                        if (isNewDevice && Strings.isNotBlank(headers.getDeviceToken())) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CURRENT_USER_IS_LOGGED_IN_ON_ANOTHER_DEVICE");
                        }
                    }
                }

            } else {
                errStatus = true;
                errCode = HttpStatus.UNAUTHORIZED;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "UNAUTHORIZED");
            }

        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

        return true;

    }
}
