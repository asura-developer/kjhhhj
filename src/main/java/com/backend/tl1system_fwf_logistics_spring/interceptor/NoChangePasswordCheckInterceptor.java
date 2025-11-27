package com.backend.tl1system_fwf_logistics_spring.interceptor;

import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.HeaderUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.codehaus.jettison.json.JSONException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Component
public class NoChangePasswordCheckInterceptor implements HandlerInterceptor {

    private HeaderUtil headerUtil;
    private MsgLocaleUtil msgLocaleUtil;
    private UserAuthRepository userAuthRepository;

    @Autowired
    public void setHeaderUtil(HeaderUtil headerUtil) {
        this.headerUtil = headerUtil;
    }

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setUserAuthRepository(UserAuthRepository userAuthRepository) {
        this.userAuthRepository = userAuthRepository;
    }


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException, JSONException {

        Headers headers = headerUtil.initHeader(request);

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        String username = null;
        username = headers.getOperatedBy() != null ? headers.getOperatedBy().getUsername() : null;

        UserAuth userAuth = userAuthRepository.findByUsername(username);

        if (userAuth != null) {

            UserAuth userActive = userAuthRepository.findUserAuthActive(username);

            if (userActive == null) {

                errStatus = true;
                errCode = HttpStatus.UNAUTHORIZED;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ACCOUNT_IS_DISABLED");

            }

            if (!errStatus && userActive.getForceChangePassword() == 0 && userActive.getAllowChangePassword() != 1) {

                errStatus = true;
                errCode = HttpStatus.FORBIDDEN;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "NO_PERMISSION_CHANGE_PASSWORD");

            }
        }
        else {

            errStatus = true;
            errCode = HttpStatus.UNAUTHORIZED;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "UNAUTHORIZED");
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }

        return true;
    }

}


