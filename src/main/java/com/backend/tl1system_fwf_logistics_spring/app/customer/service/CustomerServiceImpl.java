
package com.backend.tl1system_fwf_logistics_spring.app.customer.service;

import com.backend.tl1system_fwf_logistics_spring.app.approachStatus.model.ApproachStatus;
import com.backend.tl1system_fwf_logistics_spring.app.approachStatus.repository.ApproachStatusRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customer.model.Customer;
import com.backend.tl1system_fwf_logistics_spring.app.customer.repository.CustomerDao;
import com.backend.tl1system_fwf_logistics_spring.app.customer.repository.CustomerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.model.CustomerApproachStatus;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.repository.CustomerApproachStatusRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customerSystemRole.model.CustomerSystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.customerSystemRole.service.CustomerSystemRoleService;
import com.backend.tl1system_fwf_logistics_spring.app.quote.service.QuoteService;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerDao customerDao;
    private final CustomerRepository customerRepository;
    private final CustomerSystemRoleService customerSystemRoleService;
    private final CustomerApproachStatusRepository customerApproachStatusRepository;
    private final ApproachStatusRepository approachStatusRepository;
    private final QuoteService quoteService;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? customerDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> customer = customerDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : customer.size()), customer);
    }

    @Override
    public Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, List<ColumnUtil> columnData){

        // Data
        List<Map<String, Object>> customers = customerDao.export(headers, filter, fields, sorting);

        // Match Data & Columns
        List<Map<String, Object>> rowData = new ArrayList<>();

        for (Map<String, Object> customer : customers) {

            Map<String, Object> row = new LinkedHashMap<>();

            for(ColumnUtil column : columnData){

                if(column.getField() != null) { row.put(column.getField(), customer.get(column.getField()));}
            }

            rowData.add(row);
        }

        Map<String, Object> exportData = new LinkedHashMap<>();
        exportData.put("columnData", columnData);
        exportData.put("rowData", rowData);

        return exportData;
    }

    @Override
    public Map<String, Object> getDetailByCustomerId(Headers headers, UUID customerId) {
        return customerDao.getDetailByCustomerId(headers, customerId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, Customer customer) {

        boolean isNewCustomer = customer.getCustomerId() == null;

        List<CustomerSystemRole> customerSystemRoles = new ArrayList<>(customer.getCustomerSystemRoles());

        customerRepository.save(customer);

        if (isNewCustomer) {

            if (customer.getCustomerStatus() == 1) { // Approach

                ApproachStatus approachStatus = approachStatusRepository.findByApproachStatusCode("APR");

                CustomerApproachStatus customerApproachStatus = new CustomerApproachStatus();
                customerApproachStatus.setCustomer(customer);
                customerApproachStatus.setApproachStatus(approachStatus);

                customerApproachStatus.setCreatedBy(headers.getOperatedBy());
                customerApproachStatus.setCreatedAt(headers.getOperatedAt());

                customerApproachStatus.setActiveAt(headers.getOperatedAt());
                customerApproachStatus.setOperationStatus(1);
                customerApproachStatus.setVisibleStatus(1);
                customerApproachStatus.setEnableStatus(1);
                customerApproachStatus.setDeletedStatus(0);

                customerApproachStatusRepository.save(customerApproachStatus);

                Customer customerUpdate = customerRepository.findByCustomerId(customer.getCustomerId());
                customerUpdate.setCustomerApproachStatus(customerApproachStatus);
                customerRepository.save(customerUpdate);

            }
        }

        if (!customerSystemRoles.isEmpty()){
            for (CustomerSystemRole customerSystemRole : customerSystemRoles){
                customerSystemRole.setCustomer(customer);
            }
            customerSystemRoleService.saveAll(headers, customerSystemRoles, new ArrayList<>());
        }

        return customer.getCustomerId();
    }
}

