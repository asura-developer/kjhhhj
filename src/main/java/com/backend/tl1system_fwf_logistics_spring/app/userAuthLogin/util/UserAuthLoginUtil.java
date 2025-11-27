package com.backend.tl1system_fwf_logistics_spring.app.userAuthLogin.util;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class UserAuthLoginUtil {
    public Map<String, Object> generateDeviceActiveListFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord){

        Map<String , Object> filter = new LinkedHashMap<>();
        filter.put("userAuthId", headers.getOperatedBy().getUserAuthId());
        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 251) ? pageSize : 25));
        return filter;

    }
}
