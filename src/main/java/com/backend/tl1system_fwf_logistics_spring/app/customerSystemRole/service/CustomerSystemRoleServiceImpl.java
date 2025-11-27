
package com.backend.tl1system_fwf_logistics_spring.app.customerSystemRole.service;

import com.backend.tl1system_fwf_logistics_spring.app.customerSystemRole.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.customerSystemRole.repository.CustomerSystemRoleDao;
import com.backend.tl1system_fwf_logistics_spring.app.customerSystemRole.repository.CustomerSystemRoleRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRole;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CustomerSystemRoleServiceImpl implements CustomerSystemRoleService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CustomerSystemRoleDao customerSystemRoleDao;
    private final CustomerSystemRoleRepository customerSystemRoleRepository;
    private final CustomerSystemRoleMapStruct customerSystemRoleMapStruct;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? customerSystemRoleDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> customerSystemRole = customerSystemRoleDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : customerSystemRole.size()), customerSystemRole);
    }

    @Override
    public Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, List<ColumnUtil> columnData){

        // Match Data & Columns
        List<Map<String, Object>> rowData = new ArrayList<>();


        Map<String, Object> exportData = new LinkedHashMap<>();
        exportData.put("columnData", columnData);
        exportData.put("rowData", rowData);

        return exportData;
    }

    @Override
    public Map<String, Object> getDetailByCustomerSystemRoleId(Headers headers, UUID customerSystemRoleId) {
        return customerSystemRoleDao.getDetailByCustomerSystemRoleId(headers, customerSystemRoleId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CustomerSystemRole customerSystemRole) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<CustomerSystemRole> customerSystemRoles, List<UUID> deletedCustomerSystemRoleIds) {

        //DELETE RECORD
        if (deletedCustomerSystemRoleIds != null && !deletedCustomerSystemRoleIds.isEmpty()) {
            customerSystemRoleRepository.deleteByCustomerSystemRoleIds(deletedCustomerSystemRoleIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!customerSystemRoles.isEmpty()){

            for (CustomerSystemRole customerSystemRole : customerSystemRoles){

                CustomerSystemRole data = null;

                if (customerSystemRole.getCompanyCustomerSystemRole() == null){

                    data = new CustomerSystemRole();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);
                }
                else {

                    data = customerSystemRoleRepository.findByCustomerSystemRoleId(customerSystemRole.getCustomerSystemRoleId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new CustomerSystemRole();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setCustomer(customerSystemRole.getCustomer());
                data.setCompanyCustomerSystemRole(customerSystemRole.getCompanyCustomerSystemRole());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                customerSystemRoleRepository.save(data);
            }
        }
    }
}

