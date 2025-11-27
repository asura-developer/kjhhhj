package com.backend.tl1system_fwf_logistics_spring.interceptor;

import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.codehaus.jettison.json.JSONException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;

@Component
public class HashCheckInterceptor implements HandlerInterceptor {

    private MsgLocaleUtil msgLocaleUtil;

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException, JSONException {

//        AppUtil appUtil = new AppUtil();
//        String body;
//
//        body= IOUtils.toString(request.getInputStream(), StandardCharsets.UTF_8);
//
//        JSONObject jsonObj = new JSONObject(body);
//
//        String hash = null;
//        if (jsonObj.has("hash") && Strings.isNotBlank(jsonObj.get("hash").toString())){
//
//            hash = jsonObj.get("hash").toString();
//        }
//        else {
//            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, msgLocaleUtil.getMessage(request,"HASH_KEY_REQUIRED"));
//        }
//
//        if(appUtil.hashVerify(hash)) {
//            return true;
//        }
//
//        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, msgLocaleUtil.getMessage(request, "HASH_KEY_IS_INVALID"));
        return true;

    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {

    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
    }
}
