package com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model.CompanySystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Setter
@Getter
@NoArgsConstructor
public class UserAuthSystemRoleId implements Serializable {
    private UserAuth userAuth;
    private CompanySystemRole companySystemRole;
}
