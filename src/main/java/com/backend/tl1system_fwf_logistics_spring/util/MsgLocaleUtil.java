package com.backend.tl1system_fwf_logistics_spring.util;

import com.backend.tl1system_fwf_logistics_spring.configuration.MyLocaleResolverConfig;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MsgLocaleUtil {

    private final MessageSource messageSource;
    private final MyLocaleResolverConfig myLocaleResolverUtil;

    public String setMessage(HttpServletRequest request, String message){
        return messageSource.getMessage(message, null, myLocaleResolverUtil.resolveLocale(request));
    }
}
