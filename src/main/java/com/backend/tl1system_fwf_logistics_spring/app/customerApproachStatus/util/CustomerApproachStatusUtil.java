package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.util;

import com.backend.tl1system_fwf_logistics_spring.app.approachStatus.model.ApproachStatus;
import com.backend.tl1system_fwf_logistics_spring.app.approachStatus.repository.ApproachStatusRepository;
import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model.BranchCurrency;
import com.backend.tl1system_fwf_logistics_spring.app.customer.model.Customer;
import com.backend.tl1system_fwf_logistics_spring.app.customer.repository.CustomerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.repository.CustomerApproachStatusRepository;

import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model.CustomerApproachStatusFileManager;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.model.Salesman;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.repository.SalesmanRepository;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.repository.SalesmanTeamRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;

import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
public class CustomerApproachStatusUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CustomerApproachStatusRepository customerApproachStatusRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CustomerApproachStatusMapStruct customerApproachStatusMapStruct;
    private CustomerRepository customerRepository;
    private ApproachStatusRepository approachStatusRepository;
    private AuthorityUtil authorityUtil;
    private SalesmanRepository salesmanRepository;
    private SalesmanTeamRepository salesmanTeamRepository;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setCustomerApproachStatusRepository(CustomerApproachStatusRepository customerApproachStatusRepository) {
        this.customerApproachStatusRepository = customerApproachStatusRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCustomerApproachStatusMapStruct(CustomerApproachStatusMapStruct customerApproachStatusMapStruct) {
        this.customerApproachStatusMapStruct = customerApproachStatusMapStruct;
    }
    @Autowired
    public void setCustomerRepository(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    @Autowired
    public void setApproachStatusRepository(ApproachStatusRepository approachStatusRepository) {
        this.approachStatusRepository = approachStatusRepository;
    }
    @Autowired
    public void setAuthorityUtil(AuthorityUtil authorityUtil) {
        this.authorityUtil = authorityUtil;
    }
    @Autowired
    public void setSalesmanRepository(SalesmanRepository salesmanRepository) {
        this.salesmanRepository = salesmanRepository;
    }
    @Autowired
    public void setSalesmanTeamRepository(SalesmanTeamRepository salesmanTeamRepository) {
        this.salesmanTeamRepository = salesmanTeamRepository;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cas.customer_approach_status_id");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    private void checkCompletedCustomerInfoRequired(Headers headers, UUID customerId) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Customer customer = customerRepository.findByCustomerId(customerId);

        if (
                Strings.isBlank(customer.getAccountNumber()) ||
                customer.getCompanyCustomerType() == null ||
                        Strings.isBlank(customer.getCustomerName()) ||
                        customer.getBranch() == null ||
                        customer.getCustomerCategory() == null ||
                        customer.getCompanyCustomerType() == null ||
                        customer.getCustomerSector() == null ||
                        customer.getCustomerStatus() == null ||
                        customer.getActiveAt() == null ||
                        Strings.isBlank(customer.getFirstName()) ||
                        Strings.isBlank(customer.getLastName()) ||
                        Strings.isBlank(customer.getFullName()) ||
                        Strings.isBlank(customer.getGender()) ||
                        Strings.isBlank(customer.getPhoneNumber()) ||
                        customer.getCountry() == null ||
                        customer.getProvince() == null ||
                        customer.getDistrict() == null ||
                        Strings.isBlank(customer.getAddress()) ||
                        customer.getOperationBranch() == null

        ){
            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "FULL_INFORMATION_REQUIRED");
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }

    }

    private void checkCustomerOperationPermission(Headers headers, UUID customerId, String operationCode){

        // * Operation Codes:
        // - DTL = Detail
        // - UPD = Update

        if (Strings.isNotBlank(operationCode)) {

            boolean errStatus = false;
            HttpStatusCode errCode = null;
            String errMessage = "";

            Customer customer = customerRepository.findByCustomerId(customerId);

            if (customer == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_NOT_FOUND");
            }

            if (!errStatus) {

                // VERIFY SALESMAN PERMISSION
                if (customer.getSalesmanTeam() != null) {

                    Salesman salesman = salesmanRepository.findByUserAuthId(headers.getOperatedBy().getUserAuthId());

                    if (Objects.equals(operationCode, "DTL")) {

                        // 1. View cross customer
                        if (!authorityUtil.verify(headers, List.of("VICCSM"), 0)) {

                            if (salesman == null) {
                                errStatus = true;
                                errCode = HttpStatus.FORBIDDEN;
                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                            }

                            if (!errStatus) {

                                List<SalesmanTeam> salesmanTeams = salesmanTeamRepository.findBySalesmanId(salesman.getSalesmanId());

                                if (salesmanTeams.isEmpty()) {
                                    errStatus = true;
                                    errCode = HttpStatus.FORBIDDEN;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                                }

                                if (!errStatus) {

                                    boolean isAuthorized = false;
                                    boolean isViewUnderTeam = authorityUtil.verify(headers, List.of("VCTCSM"), 0);

                                    for (SalesmanTeam salesmanTeam : salesmanTeams) {

                                        // 2. Must be same salesman
                                        if (salesmanTeam.getSalesmanTeamId().equals(customer.getSalesmanTeam().getSalesmanTeamId())) {
                                            isAuthorized = true;
                                            break;
                                        }

                                        // 3. Check permission for allow view same under team
                                        if (isViewUnderTeam) {
                                            if (salesmanTeam.getSalesTeam().getSalesTeamId().equals(customer.getSalesmanTeam().getSalesTeam().getSalesTeamId())) {
                                                isAuthorized = true;
                                                break;
                                            }
                                        }
                                    }

                                    if (!isAuthorized) {
                                        errStatus = true;
                                        errCode = HttpStatus.FORBIDDEN;
                                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                                    }
                                }
                            }
                        }
                    } else if (Objects.equals(operationCode, "UPD")) {
                        // 1. Update cross customer
                        if (!authorityUtil.verify(headers, List.of("UPCCSM"), 0)) {

                            if (salesman == null) {
                                errStatus = true;
                                errCode = HttpStatus.FORBIDDEN;
                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                            }

                            if (!errStatus) {

                                List<SalesmanTeam> salesmanTeams = salesmanTeamRepository.findBySalesmanId(salesman.getSalesmanId());

                                if (salesmanTeams.isEmpty()) {
                                    errStatus = true;
                                    errCode = HttpStatus.FORBIDDEN;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                                }

                                if (!errStatus) {

                                    boolean isAuthorized = false;
                                    boolean isUpdateUnderTeam = authorityUtil.verify(headers, List.of("UCTCSM"), 0);

                                    for (SalesmanTeam salesmanTeam : salesmanTeams) {

                                        // 2. Must be same salesman
                                        if (salesmanTeam.getSalesmanTeamId().equals(customer.getSalesmanTeam().getSalesmanTeamId())) {
                                            isAuthorized = true;
                                            break;
                                        }

                                        // 3. Check permission for allow view same under team
                                        if (isUpdateUnderTeam) {
                                            if (salesmanTeam.getSalesTeam().getSalesTeamId().equals(customer.getSalesmanTeam().getSalesTeam().getSalesTeamId())) {
                                                isAuthorized = true;
                                                break;
                                            }
                                        }
                                    }

                                    if (!isAuthorized) {
                                        errStatus = true;
                                        errCode = HttpStatus.FORBIDDEN;
                                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (errStatus) {

                throw new ResponseStatusException(errCode, errMessage);
            }
        }
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CustomerApproachStatusFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("customerId", filterDto != null && filterDto.customerId() != null ? filterDto.customerId() : new ArrayList<>());

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 501) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    public List<String> generateListingFields(Headers headers, List<String> requestFields, List<Map<String, String>> sorting, Integer convertTimezoneStatus){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();
        List<String> fieldGenerated = new ArrayList<>();

        // Default Field
        fields = listingDefaultFields(headers);

        if(requestFields != null) {

            if (requestFields.size() == 1 && requestFields.get(0).equals("*")) {

                fields = listingAllFields(headers);

            } else {

                if(sorting != null) {

                    // Merge requestFields + sortingField
                    for (Map<String, String> stringStringMap : sorting) {

                        requestFields.add(stringStringMap.get("field"));
                    }
                }

                // Add required fields
                for (String requestField : requestFields) {

                    switch (requestField) {

                        case "customer":
                            fields.add("csm.customer_id");
                            fields.add("csm.account_number");
                            fields.add("csm.username");
                            fields.add("csm.full_name");
                            fields.add("csm.customer_name");
                            break;

                        case "approachStatus":
                            fields.add("apr.approach_status_id");
                            fields.add("apr.approach_status_code");
                            fields.add("COALESCE(aprt.approach_status_title, apr.approach_status_title) as approach_status_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when cas.active_at <= now() and (cas.expire_at > now() or cas.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cas.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(cas.created_by) as cas_created_by");
                            fields.add("(cascrb.username) as cas_created_by_username");
                            fields.add("(cascrb.full_name) as cas_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cas.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cas_created_at");
                            } else {
                                fields.add("(cas.created_at) as cas_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cas.created_by) as cas_created_by");
                            fields.add("(cascrb.username) as cas_created_by_username");
                            fields.add("(cascrb.full_name) as cas_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cas.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cas_created_at");
                            } else {
                                fields.add("(cas.created_at) as cas_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cas.updated_by) as cas_updated_by");
                            fields.add("(casupb.username) as cas_updated_by_username");
                            fields.add("(casupb.full_name) as cas_updated_by_full_name");
                            fields.add("(cas.updated_at) as cas_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cas.updated_by) as cas_updated_by");
                            fields.add("(casupb.username) as cas_updated_by_username");
                            fields.add("(casupb.full_name) as cas_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cas.updated_at) as cas_updated_at");
                            break;

                        default:
                            break;
                    }
                }
            }
        }

        // Unique fields
        HashSet<String> tableFields = new HashSet<>(fields);
        fieldGenerated = new ArrayList<>(new HashSet<>(tableFields));

        return fieldGenerated;
    }


    public List<Map<String, String>> generateListingSorting(List<Map<String, String>> sorting){

        List<Map<String, String>> sortFields = new ArrayList<>();

        if(sorting != null) {

            for (Map<String, String> sort : sorting) {

                switch (sort.get("field")) {

                    case "createdBy":
                        sort.put("field", "cas.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cas.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cas.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cas.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCustomerApproachStatusId(Headers headers, UUID customerApproachStatusId, Boolean isCheckedExist) {

        String language = appUtil.getLanguage(headers);

        SQL sql = new SQL();

        sql.FROM("");

        sql.WHERE("");

        sql.SELECT("");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();


            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ID_NOT_FOUND");
            }
        }

        return null;
    }

    public CustomerApproachStatus customerApproachStatusCreateDtoToCustomerApproachStatus(CustomerApproachStatusCreateDto createDto){

        return customerApproachStatusMapStruct.customerApproachStatusCreateDtoToCustomerApproachStatus(createDto);
    }

    public CustomerApproachStatus customerApproachStatusUpdateDtoToCustomerApproachStatus(CustomerApproachStatusUpdateDto updateDto){

        return customerApproachStatusMapStruct.customerApproachStatusUpdateDtoToCustomerApproachStatus(updateDto);
    }

    public void listingValidation(Headers headers, CustomerApproachStatusFilterDto filterDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (filterDto == null || filterDto.customerId() == null){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_REQUIRED");
        }

        if (!errStatus) {
            checkCustomerOperationPermission(headers, filterDto.customerId(), "DTL");
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public void createValidation(Headers headers, CustomerApproachStatusCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (createDto.customerId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_REQUIRED");
        }

        if (!errStatus && createDto.approachStatusId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "APPROACH_STATUS_ID_REQUIRED");
        }

        if (!errStatus) {

            Customer customer = customerRepository.findByCustomerId(createDto.customerId());
            if (customer == null) {
                errStatus = true;
                errCode = HttpStatus.NOT_FOUND;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_NOT_FOUND");
            }
            if (!errStatus) {
                checkCustomerOperationPermission(headers, createDto.customerId(), "UPD");
            }
            if (!errStatus && customer.getCustomerStatus() == 2) { // Awarded
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "OPERATION_CLOSED");
            }

        }

        if (!errStatus) {

            ApproachStatus approachStatus = approachStatusRepository.findByApproachStatusId(createDto.approachStatusId());
            if (approachStatus == null) {
                errStatus = true;
                errCode = HttpStatus.NOT_FOUND;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "APPROACH_STATUS_ID_NOT_FOUND");
            }
            else {

                // NOT ALLOWED DUPLICATE OPERATION FOR APPROACH AND AWARDED
                if (approachStatus.getApproachStatusCode().equals("APR") || approachStatus.getApproachStatusCode().equals("AWD")) {

                    CustomerApproachStatus customerApproachStatus = customerApproachStatusRepository.checkOperationExist(createDto.customerId(), approachStatus.getApproachStatusId());

                    if (customerApproachStatus != null){
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "OPERATION_EXIST");
                    }

                    if (!errStatus && approachStatus.getApproachStatusCode().equals("AWD")){
                        checkCompletedCustomerInfoRequired(headers, createDto.customerId());
                    }
                }
            }

        }


        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }

    }

    public void updateValidation(Headers headers, CustomerApproachStatusUpdateDto updateDto){
        //LOGIC HERE
    }
    public CustomerApproachStatus data(Headers headers, CustomerApproachStatus customerApproachStatus, Integer updateStatus){

        CustomerApproachStatus data = new CustomerApproachStatus();

        data.setCustomer(customerApproachStatus.getCustomer());
        data.setApproachStatus(customerApproachStatus.getApproachStatus());

        data.setActiveAt(headers.getOperatedAt());
        data.setExpireAt(null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(1);
        data.setDeletedStatus(0);

        data.setCreatedBy(headers.getOperatedBy());
        data.setCreatedAt(headers.getOperatedAt());

        List<UUID> deletedCustomerApproachStatusFileManagerIds = customerApproachStatus.getDeletedCustomerApproachStatusFileManagerIds() != null ? appUtil.excludeUUIDBlank(customerApproachStatus.getDeletedCustomerApproachStatusFileManagerIds()) : new ArrayList<>();
        List<CustomerApproachStatusFileManager> customerApproachStatusFileManagers = customerApproachStatus.getCustomerApproachStatusFileManagers() != null ? customerApproachStatus.getCustomerApproachStatusFileManagers() : new ArrayList<>();

        data.setDeletedCustomerApproachStatusFileManagerIds(deletedCustomerApproachStatusFileManagerIds);
        data.setCustomerApproachStatusFileManagers(customerApproachStatusFileManagers);

        return data;
    }
}


