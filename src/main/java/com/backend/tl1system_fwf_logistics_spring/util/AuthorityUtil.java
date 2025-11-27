package com.backend.tl1system_fwf_logistics_spring.util;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository.CompanySystemAuthorityDao;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Component
public class AuthorityUtil {

    private MsgLocaleUtil msgLocaleUtil;
    private CompanySystemAuthorityDao companySystemAuthorityDao;

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCompanySystemAuthorityDao(CompanySystemAuthorityDao companySystemAuthorityDao) {

        this.companySystemAuthorityDao = companySystemAuthorityDao;
    }

    public Boolean verify(Headers headers, List<String> authorityCodes, Integer showMsgStatus){

        List<Map<String, Object>> authorities = companySystemAuthorityDao.getCompanySystemAuthorities(
                headers,
                headers.getOperatedBy().getUserAuthId(),
                "SYS",
                authorityCodes,
                null,
                false,
                false,
                null,
                false
        );

        if (authorities == null || authorities.isEmpty()){

            if (showMsgStatus == 1) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED"));
            }
            else {
                return false;
            }
        }

        return true;
    }
}
