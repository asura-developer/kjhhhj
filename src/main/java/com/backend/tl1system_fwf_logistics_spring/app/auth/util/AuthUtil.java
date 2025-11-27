package com.backend.tl1system_fwf_logistics_spring.app.auth.util;

import com.backend.tl1system_fwf_logistics_spring.app.auth.model.ChangePasswordDto;
import com.backend.tl1system_fwf_logistics_spring.app.auth.model.LoginDto;
import com.backend.tl1system_fwf_logistics_spring.app.auth.model.UnlockScreenDto;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.RequestBodyEncryption;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.JsonUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.PasswordUtil;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.util.Strings;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component("auUtil")
public class AuthUtil {

    private PasswordUtil passwordUtil;
    private MsgLocaleUtil msgLocaleUtil;
    private UserAuthRepository userAuthRepository;
    private AppUtil appUtil;
    private JsonUtil jsonUtil;

    @Autowired
    public void setPasswordUtil(PasswordUtil passwordUtil) {
        this.passwordUtil = passwordUtil;
    }

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setUserAuthRepository(UserAuthRepository userAuthRepository) {
        this.userAuthRepository = userAuthRepository;
    }
    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJsonUtil(JsonUtil jsonUtil) {
        this.jsonUtil = jsonUtil;
    }

    public void unlockScreenValidation(Headers headers, UnlockScreenDto unlockScreenDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        UserAuth userAuth = userAuthRepository.findByUserAuthIdActive(headers.getOperatedBy().getUserAuthId());
        String userPassword = userAuth != null && userAuth.getPassword() != null ? userAuth.getPassword() : null;
        int enableStatus = userAuth != null && userAuth.getEnableStatus() != null ? userAuth.getEnableStatus() : 0;
        int deletedStatus = userAuth != null && userAuth.getDeletedStatus() != null ? userAuth.getDeletedStatus() : 1;

        if(!(enableStatus == 1 && deletedStatus == 0 && Strings.isNotBlank(userPassword) && Strings.isNotBlank(unlockScreenDto.password()) && BCrypt.checkpw(unlockScreenDto.password(), userPassword))){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage =  msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_INVALID");
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);

        }

    }

    public void changePasswordValidation(Headers headers, ChangePasswordDto changePasswordDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        UserAuth userAuth = userAuthRepository.findUserAuthByUserAuthId(headers.getOperatedBy().getUserAuthId());
        String password = userAuth != null && userAuth.getPassword() != null ? userAuth.getPassword() : null;
        int enableStatus = userAuth != null && userAuth.getEnableStatus() != null ? userAuth.getEnableStatus() : 0;
        int deletedStatus = userAuth != null && userAuth.getDeletedStatus() != null ? userAuth.getDeletedStatus() : 1;
        int allowChangePassword = userAuth != null && userAuth.getAllowChangePassword() != null ? userAuth.getAllowChangePassword() : 0;

        // 1. Check new password valid password format (6, a-z, A-Z, number, special character )
        if(!passwordUtil.isValidPassword(changePasswordDto.newPassword())){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage =  msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_POLICY");
        }

        // 2. Check new password and current password and new password must be different
        if(!errStatus && Strings.isNotBlank(changePasswordDto.currentPassword()) && Strings.isNotBlank(changePasswordDto.newPassword()) && changePasswordDto.newPassword().trim().equals(changePasswordDto.currentPassword().trim())){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage =  msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_MUST_BE_DEFERENCE");
        }

        if(!errStatus) {
            assert userAuth != null;
            if (userAuth.getForceChangePassword() == 0 && allowChangePassword != 1) {

                errStatus = true;
                errCode = HttpStatus.FORBIDDEN;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "NO_PERMISSION_CHANGE_PASSWORD");
            }
        }

        if(!errStatus && !(enableStatus == 1 && deletedStatus == 0 && Strings.isNotBlank(password) && Strings.isNotBlank(changePasswordDto.currentPassword()) && BCrypt.checkpw(changePasswordDto.currentPassword(), password))){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage =  msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_INVALID");
        }

        if(errStatus){
            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public void loginValidation(Headers headers, LoginDto loginDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if(Strings.isBlank(loginDto.username())){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage =  msgLocaleUtil.setMessage(headers.getRequest(), "USERNAME_REQUIRED");
        }
        if(!errStatus && Strings.isBlank(loginDto.password())){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage =  msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_REQUIRED");
        }

        if(errStatus){
            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public LoginDto decryptLoginData(Headers headers, RequestBodyEncryption bodyEncryption){

        String dataEncryption = bodyEncryption.data();
        JSONObject jsonObj = new JSONObject(appUtil.aesDecrypt(dataEncryption));

        return LoginDto.builder()
                .username(jsonObj.has("username") ? jsonObj.getString("username") : null)
                .password(jsonObj.has("password") ? jsonObj.getString("password") : null)
                .sysCode(jsonObj.has("sysCode") ? jsonObj.getString("sysCode") : null)
                .roleCode(jsonObj.has("roleCode") ? jsonObj.getString("roleCode") : null)
                .onlyExtend(jsonObj.has("onlyExtend") ? jsonObj.getBoolean("onlyExtend") : null)
                .latitude(jsonObj.has("latitude") ? jsonObj.getDouble("latitude") : null)
                .longitude(jsonObj.has("longitude") ? jsonObj.getDouble("longitude") : null)
                .build();

    }
}
