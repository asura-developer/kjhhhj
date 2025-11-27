
package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.service;

import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.repository.CustomerApproachStatusFileManagerDao;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.repository.CustomerApproachStatusFileManagerRepository;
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
public class CustomerApproachStatusFileManagerServiceImpl implements CustomerApproachStatusFileManagerService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CustomerApproachStatusFileManagerDao customerApproachStatusFileManagerDao;
    private final CustomerApproachStatusFileManagerRepository customerApproachStatusFileManagerRepository;
    private final CustomerApproachStatusFileManagerMapStruct customerApproachStatusFileManagerMapStruct;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? customerApproachStatusFileManagerDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> customerApproachStatusFileManager = customerApproachStatusFileManagerDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : customerApproachStatusFileManager.size()), customerApproachStatusFileManager);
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
    public Map<String, Object> getDetailByCustomerApproachStatusFileManagerId(Headers headers, UUID customerApproachStatusFileManagerId) {
        return customerApproachStatusFileManagerDao.getDetailByCustomerApproachStatusFileManagerId(headers, customerApproachStatusFileManagerId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CustomerApproachStatusFileManager customerApproachStatusFileManager) {

        customerApproachStatusFileManagerRepository.save(customerApproachStatusFileManager);

        return customerApproachStatusFileManager.getCustomerApproachStatusFileManagerId();

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<CustomerApproachStatusFileManager> customerApproachStatusFileManagers, List<UUID> deletedCustomerApproachStatusFileManagerIds) {

        // DELETE RECORD
        if (deletedCustomerApproachStatusFileManagerIds != null && !deletedCustomerApproachStatusFileManagerIds.isEmpty()) {

        }

        if (!customerApproachStatusFileManagers.isEmpty()){

            for (CustomerApproachStatusFileManager customerApproachStatusFileManager : customerApproachStatusFileManagers){

                CustomerApproachStatusFileManager data = null;

                if (customerApproachStatusFileManager.getCustomerApproachStatusFileManagerId() == null){

                    data = new CustomerApproachStatusFileManager();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                }
                else {

                    data = customerApproachStatusFileManagerRepository.findByCustomerApproachStatusFileManagerId(customerApproachStatusFileManager.getCustomerApproachStatusFileManagerId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new CustomerApproachStatusFileManager();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }
                data.setCustomerApproachStatus(customerApproachStatusFileManager.getCustomerApproachStatus());
                data.setFileTitle(customerApproachStatusFileManager.getFileTitle());
                data.setFileDescription(customerApproachStatusFileManager.getFileDescription());
                data.setFileManager(customerApproachStatusFileManager.getFileManager());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                customerApproachStatusFileManagerRepository.save(data);
            }
        }
    }

    @Override
    public void delete(Headers headers, List<UUID> customerApproachStatusFileManagerIds) {
        customerApproachStatusFileManagerRepository.deleteByCustomerApproachStatusFileManagerIds(customerApproachStatusFileManagerIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
    }
}

