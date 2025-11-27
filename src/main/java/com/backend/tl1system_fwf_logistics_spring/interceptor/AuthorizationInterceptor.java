package com.backend.tl1system_fwf_logistics_spring.interceptor;

import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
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

import java.time.LocalDateTime;

//@RequiredArgsConstructor
@Component
public class AuthorizationInterceptor implements HandlerInterceptor {
    private HeaderUtil headerUtil;
    private UserAuthRepository userAuthRepository;
    private MsgLocaleUtil msgLocaleUtil;


    @Autowired
    public void setHeaderUtil(HeaderUtil headerUtil) {
        this.headerUtil = headerUtil;
    }

    @Autowired
    public void setUserAuthRepository(UserAuthRepository userAuthRepository) {
        this.userAuthRepository = userAuthRepository;
    }

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        Headers headers = headerUtil.initHeader(request);

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        String username = null;
        LocalDateTime now = LocalDateTime.now();

        username = headers.getOperatedBy() != null ? headers.getOperatedBy().getUsername() : null;

        if (username == null) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USERNAME_REQUIRED");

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

                // CHECK OPERATION ACTIVE
                if (!errStatus && userActive.getOperationActiveAt().isAfter(now)) {

                    errStatus = true;
                    errCode = HttpStatus.FORBIDDEN;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "OPERATION_IS_NOT_ACTIVE");

                }

                // CHECK FORCE CHANGE PASSWORD
                if (!errStatus && userActive.getForceChangePassword() == 1) {

                    errStatus = true;
                    errCode = HttpStatus.FORBIDDEN;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRED_CHANGE_PASSWORD");

                }

                // CHECK PASSWORD EXPIRE
                if (!errStatus && userActive.getPasswordExpireAt() != null) {

                    LocalDateTime passwordExpireAt = userActive.getPasswordExpireAt();

                    if (passwordExpireAt.isBefore(now)) {

                        errStatus = true;
                        errCode = HttpStatus.FORBIDDEN;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_EXPIRED");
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
