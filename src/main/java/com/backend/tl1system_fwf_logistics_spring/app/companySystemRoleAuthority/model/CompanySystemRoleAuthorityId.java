package com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.model;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model.CompanySystemRole;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
public class CompanySystemRoleAuthorityId implements Serializable {
    private CompanySystemRole companySystemRole;
    private CompanySystemAuthority companySystemAuthority;
}
