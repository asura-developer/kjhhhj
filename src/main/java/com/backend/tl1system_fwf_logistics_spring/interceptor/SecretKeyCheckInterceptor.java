package com.backend.tl1system_fwf_logistics_spring.interceptor;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.HeaderUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;


@Component
public class SecretKeyCheckInterceptor implements HandlerInterceptor {

    private MsgLocaleUtil msgLocaleUtil;
    private AppUtil appUtil;
    private HeaderUtil headerUtil;

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    @Autowired
    public void setHeaderUtil(HeaderUtil headerUtil) {
        this.headerUtil = headerUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Headers headers = headerUtil.initHeader(request);

        String secretKey = request.getHeader("Secret-Key") != null ? request.getHeader("Secret-Key") : null;

        if (secretKey == null){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(request, "SECRET_KEY_REQUIRED");
        }

        if (!errStatus) {

            if (headers.getRequestTime() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(request, "REQUEST_TIME_REQUIRED");
            }

            if (!errStatus) {

                String value = headers.getDeviceName() + headers.getDeviceOS() + headers.getDeviceVersion() + headers.getRequestTime();

                if (!appUtil.verifyHmacSHA512Base64(value, secretKey)) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(request, "INVALID_SECRET_KEY");

                }
            }
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }

        return true;

    }
}