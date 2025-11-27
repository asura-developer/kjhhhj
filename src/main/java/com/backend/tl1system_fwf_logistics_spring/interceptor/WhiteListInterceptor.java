package com.backend.tl1system_fwf_logistics_spring.interceptor;

import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.List;

@Component
public class WhiteListInterceptor implements HandlerInterceptor {

    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    private JdbcTemplate jdbcTemplate;
    private MsgLocaleUtil msgLocaleUtil;
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        String clientIP = request.getRemoteAddr();

        List<String> authorizedIpList = Arrays.asList(
                "0:0:0:0:0:0:0:1",
                "27.109.114.41",
                "103.216.50.7",
                "172.20.10.3"
        );

        if (!authorizedIpList.contains(clientIP)){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(request, "YOUR_IP_NOT_ALLOW");

        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }

        return true;
    }
}
