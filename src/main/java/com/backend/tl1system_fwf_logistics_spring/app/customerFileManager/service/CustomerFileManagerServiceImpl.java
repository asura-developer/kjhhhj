
package com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.service;

import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.repository.CustomerFileManagerDao;
import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.repository.CustomerFileManagerRepository;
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
public class CustomerFileManagerServiceImpl implements CustomerFileManagerService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CustomerFileManagerDao customerFileManagerDao;
    private final CustomerFileManagerRepository customerFileManagerRepository;
    private final CustomerFileManagerMapStruct customerFileManagerMapStruct;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? customerFileManagerDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> customerFileManager = customerFileManagerDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : customerFileManager.size()), customerFileManager);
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
    public Map<String, Object> getDetailByCustomerFileManagerId(Headers headers, UUID customerFileManagerId) {
        return customerFileManagerDao.getDetailByCustomerFileManagerId(headers, customerFileManagerId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CustomerFileManager customerFileManager) {

        customerFileManagerRepository.save(customerFileManager);
        return customerFileManager.getCustomerFileManagerId();

    }

    @Override
    @Transactional
    public void delete(Headers headers, List<UUID> customerFileManagerIds) {

        customerFileManagerRepository.deleteByCustomerFileManagerIds(customerFileManagerIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<CustomerFileManager> customerFileManagers) {

        if (!customerFileManagers.isEmpty()){

            for (CustomerFileManager customerFileManager : customerFileManagers){

                CustomerFileManager data = null;

                if (customerFileManager.getCustomerFileManagerId() == null){

                    data = new CustomerFileManager();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);
                }

                data.setCustomer(customerFileManager.getCustomer());
                data.setFileManager(customerFileManager.getFileManager());
                data.setFileTitle(customerFileManager.getFileTitle());
                data.setFileDescription(customerFileManager.getFileDescription());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                customerFileManagerRepository.save(data);
            }
        }
    }
}

