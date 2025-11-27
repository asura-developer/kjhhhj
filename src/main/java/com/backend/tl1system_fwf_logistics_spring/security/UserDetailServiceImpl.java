package com.backend.tl1system_fwf_logistics_spring.security;

import com.backend.tl1system_fwf_logistics_spring.app.auth.repository.AuthDao;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository.CompanySystemAuthorityDao;
import com.backend.tl1system_fwf_logistics_spring.app.systemAuthority.model.SystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserDetailServiceImpl implements UserDetailsService {

    private final AppUtil appUtil;
    private final AuthDao authDao;
    private final CompanySystemAuthorityDao authorityDao;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Headers headers = new Headers();

        UserAuth userAuth =  appUtil.mapToModel(authDao.getByUsername(headers, username, true), UserAuth.class);

        CustomUserDetail customUserDetail = new CustomUserDetail();

        String sysCode = "SYS";
        String roleCode = "";
        Boolean onlyExtend = false;

//         List<Map<String, Object>> accessAuthorities = authorityDao.selectCompanySystemAuthorities(headers, userAuth.getUserAuthId(), sysCode, new ArrayList<>(), roleCode, onlyExtend, false, null, false);

        List<SystemAuthority> authorities = new ArrayList<>();
//        for(Map<String, Object> map : accessAuthorities){
//
//            if(map.get("systemAuthorityCode") != null && map.get("systemAuthorityStatus") != null && map.get("systemAuthorityStatus").toString().equals("OPD")){
//                SystemAuthority authority = new SystemAuthority();
//                authority.setSystemAuthorityCode((String) map.get("systemAuthorityCode"));
//                authorities.add(authority);
//            }
//        }

        customUserDetail.setUserAuth(userAuth);
        customUserDetail.setAuthorities(authorities);

        return customUserDetail;
    }
}