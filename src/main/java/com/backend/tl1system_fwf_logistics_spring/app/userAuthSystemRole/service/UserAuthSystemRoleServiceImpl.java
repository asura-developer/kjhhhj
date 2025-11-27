package com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.service;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.repository.UserAuthSystemRoleRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserAuthSystemRoleServiceImpl implements UserAuthSystemRoleService{

    private final UserAuthSystemRoleRepository userAuthSystemRoleRepository;
    @Override
    @Transactional
    public void saveAll(Headers headers, List<UserAuthSystemRole> userAuthSystemRoles, List<UUID> deletedUserAuthSystemRoleIds) {

        //DELETE RECORD
        if (deletedUserAuthSystemRoleIds != null && !deletedUserAuthSystemRoleIds.isEmpty()) {
            userAuthSystemRoleRepository.deleteByUserAuthSystemRoleIds(deletedUserAuthSystemRoleIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!userAuthSystemRoles.isEmpty()){

            for (UserAuthSystemRole userAuthSystemRole : userAuthSystemRoles){

                UserAuthSystemRole data = null;

                if (userAuthSystemRole.getUserAuthSystemRoleId() == null){

                    data = new UserAuthSystemRole();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);
                }
                else {

                    data = userAuthSystemRoleRepository.findByUserAuthSystemRoleId(userAuthSystemRole.getUserAuthSystemRoleId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new UserAuthSystemRole();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setUserAuth(userAuthSystemRole.getUserAuth());
                data.setCompanySystemRole(userAuthSystemRole.getCompanySystemRole());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                userAuthSystemRoleRepository.save(data);
            }
        }
    }
}
