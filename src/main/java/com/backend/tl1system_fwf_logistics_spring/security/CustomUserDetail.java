package com.backend.tl1system_fwf_logistics_spring.security;

import com.backend.tl1system_fwf_logistics_spring.app.systemAuthority.model.SystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRole;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Setter
@Getter
public class CustomUserDetail implements UserDetails {

    private UserAuth userAuth;
    private List<SystemAuthority> authorities;
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> grantedAuthorities = new ArrayList<>();


        for (UserAuthSystemRole userAuthSystemRole : userAuth.getUserAuthSystemRoles()){
            grantedAuthorities.add(new SimpleGrantedAuthority(userAuthSystemRole.getCompanySystemRole().getCompanySystemRoleCode()));
            for(SystemAuthority authority : authorities){
                grantedAuthorities.add(new SimpleGrantedAuthority(authority.getSystemAuthorityCode()));
            }
        }

        return grantedAuthorities;
    }

    @Override
    public String getPassword() {
        return userAuth.getPassword();
    }

    @Override
    public String getUsername() {
        return userAuth.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
//        if(user.getBranch() != null){
//            return user.getBranch().getEnableStatus() == 1 && user.getEnableStatus() == 1;
//        }
//        else {
//            return false;
//        }
        return true;

    }
}
