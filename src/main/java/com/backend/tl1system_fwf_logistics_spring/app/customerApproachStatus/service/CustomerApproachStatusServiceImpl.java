
package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.service;

import com.backend.tl1system_fwf_logistics_spring.app.approachStatus.model.ApproachStatus;
import com.backend.tl1system_fwf_logistics_spring.app.approachStatus.repository.ApproachStatusRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customer.model.Customer;
import com.backend.tl1system_fwf_logistics_spring.app.customer.repository.CustomerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.repository.CustomerApproachStatusDao;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.repository.CustomerApproachStatusRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model.CustomerApproachStatusFileManager;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.service.CustomerApproachStatusFileManagerService;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CustomerApproachStatusServiceImpl implements CustomerApproachStatusService {

    private final CustomerApproachStatusDao customerApproachStatusDao;
    private final CustomerApproachStatusRepository customerApproachStatusRepository;
    private final CustomerRepository customerRepository;
    private final CustomerApproachStatusFileManagerService customerApproachStatusFileManagerService;
    private final ApproachStatusRepository approachStatusRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? customerApproachStatusDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> customerApproachStatus = customerApproachStatusDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : customerApproachStatus.size()), customerApproachStatus);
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
    public Map<String, Object> getDetailByCustomerApproachStatusId(Headers headers, UUID customerApproachStatusId) {
        return customerApproachStatusDao.getDetailByCustomerApproachStatusId(headers, customerApproachStatusId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CustomerApproachStatus customerApproachStatus) {

        List<CustomerApproachStatusFileManager> customerApproachStatusFileManagers = new ArrayList<>(customerApproachStatus.getCustomerApproachStatusFileManagers());

        customerApproachStatusRepository.save(customerApproachStatus);

        // CUSTOMER APPROACH STATUS FILE MANAGER
        for (CustomerApproachStatusFileManager customerApproachStatusFileManager : customerApproachStatusFileManagers) {
            customerApproachStatusFileManager.setCustomerApproachStatus(customerApproachStatus);
        }
        customerApproachStatusFileManagerService.saveAll(headers, customerApproachStatusFileManagers, new ArrayList<>());

        // CUSTOMER
        Customer customer = customerRepository.findByCustomerId(customerApproachStatus.getCustomer().getCustomerId());
        customer.setCustomerApproachStatus(customerApproachStatus);

        ApproachStatus approachStatus = approachStatusRepository.findByApproachStatusId(customerApproachStatus.getApproachStatus().getApproachStatusId());
        if (approachStatus != null && Objects.equals(approachStatus.getApproachStatusCode(), "AWD")) {

            // Update status to awarded
            customer.setCustomerStatus(2);

        }
        customer.setCustomerApproachStatus(customerApproachStatus);
        customerRepository.save(customer);

        return customerApproachStatus.getCustomerApproachStatusId();

    }

}

