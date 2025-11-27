package com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.service;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.model.CompanySystemRoleAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.repository.CompanySystemRoleAuthorityRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompanySystemRoleAuthorityServiceImpl implements CompanySystemRoleAuthorityService {

    private final CompanySystemRoleAuthorityRepository companySystemRoleAuthorityRepository;

    @Override
    @Transactional
    public void saveAll(Headers headers, List<CompanySystemRoleAuthority> companySystemRoleAuthorities, List<UUID> deletedCompanySystemRoleAuthorityIds) {

        // DELETE RECORD
        if (deletedCompanySystemRoleAuthorityIds != null && !deletedCompanySystemRoleAuthorityIds.isEmpty()) {
            companySystemRoleAuthorityRepository.deleteByCompanySystemRoleAuthorityIds(deletedCompanySystemRoleAuthorityIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!companySystemRoleAuthorities.isEmpty()){

            for (CompanySystemRoleAuthority companySystemRoleAuthority : companySystemRoleAuthorities){

                CompanySystemRoleAuthority data = null;

                if (companySystemRoleAuthority.getCompanySystemRoleAuthorityId() == null){

                    data = new CompanySystemRoleAuthority();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                }
                else {

                    data = companySystemRoleAuthorityRepository.findByCompanySystemRoleAuthorityId(companySystemRoleAuthority.getCompanySystemRoleAuthorityId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new CompanySystemRoleAuthority();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());
                    }
                }

                data.setActiveAt(companySystemRoleAuthority.getActiveAt());
                data.setExpireAt(companySystemRoleAuthority.getExpireAt());

                data.setCompanySystemRole(companySystemRoleAuthority.getCompanySystemRole());
                data.setCompanySystemAuthority(companySystemRoleAuthority.getCompanySystemAuthority());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                companySystemRoleAuthorityRepository.save(data);
            }
        }

    }
}
