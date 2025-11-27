package com.backend.tl1system_fwf_logistics_spring.interceptor;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthLogin.model.UserAuthLogin;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthLogin.repository.UserAuthLoginRepository;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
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

@Component
public class TokenValidInterceptor implements HandlerInterceptor {
    private MsgLocaleUtil msgLocaleUtil;
    private UserAuthLoginRepository userAuthLoginRepository;
    private AppUtil appUtil;

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setUserAuthLoginRepository(UserAuthLoginRepository userAuthLoginRepository) {
        this.userAuthLoginRepository = userAuthLoginRepository;
    }
    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        String bearerToken = request.getHeader("Authorization");
        String token = bearerToken.replace("Bearer ", "");

        UserAuthLogin userAuthLogin = userAuthLoginRepository.findByAuthToken(appUtil.generateHmacSHA256Hex(token));

        if (userAuthLogin != null){

            userAuthLogin.setAuthActiveAt(LocalDateTime.now());
            userAuthLoginRepository.save(userAuthLogin);

        }
        else {

            errStatus = true;
            errCode = HttpStatus.UNAUTHORIZED;
            errMessage = msgLocaleUtil.setMessage(request, "UNAUTHORIZED");

        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }

        return true;
    }
}
