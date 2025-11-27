package com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.util;

import com.backend.tl1system_fwf_logistics_spring.app.customer.model.Customer;
import com.backend.tl1system_fwf_logistics_spring.app.customer.repository.CustomerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.CustomerAddress;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.CustomerAddressDeleteDto;
import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model.*;

import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.repository.CustomerFileManagerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.util.FileManagerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.model.Salesman;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.repository.SalesmanRepository;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.repository.SalesmanTeamRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;

import com.backend.tl1system_fwf_logistics_spring.util.AuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import lombok.experimental.ExtensionMethod;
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
@ExtensionMethod(Extension.class)
public class CustomerFileManagerUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CustomerFileManagerRepository customerFileManagerRepository;
    private CustomerRepository customerRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CustomerFileManagerMapStruct customerFileManagerMapStruct;
    private FileManagerUtil fileManagerUtil;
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
    public void setCustomerFileManagerRepository(CustomerFileManagerRepository customerFileManagerRepository) {
        this.customerFileManagerRepository = customerFileManagerRepository;
    }
    @Autowired
    public void setCustomerRepository(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setCustomerFileManagerMapStruct(CustomerFileManagerMapStruct customerFileManagerMapStruct) {
        this.customerFileManagerMapStruct = customerFileManagerMapStruct;
    }
    @Autowired
    public void setFileManagerUtil(FileManagerUtil fileManagerUtil) {
        this.fileManagerUtil = fileManagerUtil;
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

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cfm.customer_file_manager_id");
        fields.add("COALESCE(cfmft.file_title, cfm.file_title) as file_title_lang");
        fields.add("fmg.file_manager_id");
        fields.add("fmg.file_title");
        fields.add("fmg.file_url");
        fields.add("fmg.thumbnail_url");
        fields.add("fmg.file_type");
        fields.add("fmg.file_extension");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CustomerFileManagerFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("customerId", filterDto != null ? filterDto.customerId() : null);
        filter.put("fileTitle", filterDto != null ? filterDto.fileTitle() : null);

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 251) ? pageSize : 25));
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

                        case "fileDescription":
                            fields.add("cfm.file_description");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when cfm.active_at <= now() and (cfm.expire_at > now() or cfm.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cfm.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(cfm.created_by) as cfm_created_by");
                            fields.add("(cfmcrb.username) as cfm_created_by_username");
                            fields.add("(cfmcrb.full_name) as cfm_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cfm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cfm_created_at");
                            } else {
                                fields.add("(cfm.created_at) as cfm_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cfm.created_by) as cfm_created_by");
                            fields.add("(cfmcrb.username) as cfm_created_by_username");
                            fields.add("(cfmcrb.full_name) as cfm_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cfm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cfm_created_at");
                            } else {
                                fields.add("(cfm.created_at) as cfm_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cfm.updated_by) as cfm_updated_by");
                            fields.add("(cfmupb.username) as cfm_updated_by_username");
                            fields.add("(cfmupb.full_name) as cfm_updated_by_full_name");
                            fields.add("(cfm.updated_at) as cfm_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cfm.updated_by) as cfm_updated_by");
                            fields.add("(cfmupb.username) as cfm_updated_by_username");
                            fields.add("(cfmupb.full_name) as cfm_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cfm.updated_at) as cfm_updated_at");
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

                    case "fileTitle":
                        sort.put("field", "file_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "cfm.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cfm.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cfm.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cfm.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCustomerFileManagerId(Headers headers, UUID customerFileManagerId, Boolean isCheckedExist) {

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
    public List<Map<String, Object>> getSelectionByCustomerId(Headers headers, UUID customerId) {

        SQL sql = new SQL();

        sql.FROM("customer_file_manager as csd");

        sql.WHERE("csd.customer_id" + appUtil.uuidToStringWithQuote(customerId));

        sql.AND();
        sql.WHERE("csd.enable_status = 1", "csd.deleted_status = 0");

        sql.SELECT("csd.customer_file_manager_id");
        sql.SELECT("csd.file_manager_id");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("customerFileManagerId", appUtil.hasColumn(rs, "customer_file_manager_id"));
            objMap.put("fileManager", fileManagerUtil.getSelectionByFileManagerId(headers, (UUID) appUtil.hasColumn(rs, "file_manager_id"), false));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);

    }

    public Customer customerFileManagerCreateDtoToCustomerFileManager(CustomerFileManagerCreateDto createDto){

        return customerFileManagerMapStruct.customerFileManagerCreateDtoToCustomer(createDto);
    }

    public CustomerFileManager customerFileManagerUpdateDtoToCustomerFileManager(CustomerFileManagerUpdateDto updateDto){

        return customerFileManagerMapStruct.customerFileManagerUpdateDtoToCustomerFileManager(updateDto);
    }

    public void listingValidation(Headers headers, CustomerFileManagerFilterDto filterDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (filterDto != null) {

            checkCustomerOperationPermission(headers, filterDto.customerId(), "DTL");

        }
        else {
            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_REQUIRED");
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public void createValidation(Headers headers, CustomerFileManagerCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Customer customer = customerRepository.findByCustomerId(createDto.customerId());

        if (customer == null){
            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_NOT_FOUND") + " :(" + createDto.customerId() + ").";
        }

        if (!errStatus) {
            checkCustomerOperationPermission(headers, createDto.customerId(), "UPD");
        }

        if (!errStatus) {

            for (CustomerFileManagerSaveDto customerFileManagerSaveDto : createDto.customerFileManagers()) {

                if (customerFileManagerSaveDto.fileManagerId() == null){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "FILE_MANAGER_ID_REQUIRED");
                }
                if (!errStatus && customerFileManagerSaveDto.fileTitle() == null){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "FILE_TITLE_REQUIRED");
                }

            }
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public void updateValidation(Headers headers, CustomerFileManagerUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        CustomerFileManager customerFileManager = customerFileManagerRepository.findByCustomerFileManagerId(updateDto.customerFileManagerId());

        if (customerFileManager == null){
            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_FILE_MANAGER_ID_NOT_FOUND") + " :(" + updateDto.customerFileManagerId() + ").";
        }

        Customer customer = customerRepository.findByCustomerId(updateDto.customerId());

        if (!errStatus && customer == null){
            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_NOT_FOUND") + " :(" + updateDto.customerId() + ").";
        }

        if (!errStatus) {
            checkCustomerOperationPermission(headers, updateDto.customerId(), "UPD");
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public void deleteValidation(Headers headers, CustomerFileManagerDeleteDto deleteDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        for (UUID customerFileManagerId : deleteDto.customerFileManagerIds()) {

            if (customerFileManagerId == null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_FILE_MANAGER_ID_REQUIRED");
            }

            if (!errStatus) {

                CustomerFileManager customerFileManager = customerFileManagerRepository.findByCustomerFileManagerId(customerFileManagerId);

                if (customerFileManager == null) {
                    errStatus = true;
                    errCode = HttpStatus.NOT_FOUND;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_FILE_MANAGER_ID_NOT_FOUND") + " :(" + customerFileManagerId + ").";
                }
            }
        }


        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public CustomerFileManager data(Headers headers, CustomerFileManager customerFileManager, Integer updateStatus){

        CustomerFileManager data = null;

        if (updateStatus == 0){

            data = new CustomerFileManager();

            data.setCustomer(customerFileManager.getCustomer());
            data.setFileManager(customerFileManager.getFileManager());

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {
            data = customerFileManagerRepository.findByCustomerFileManagerId(customerFileManager.getCustomerFileManagerId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setFileTitle(customerFileManager.getFileTitle().strAccept(150));
        data.setFileDescription(customerFileManager.getFileDescription().strAccept(200));

        data.setActiveAt(headers.getOperatedAt());
        data.setExpireAt(null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(1);
        data.setDeletedStatus(0);

        return data;
    }
    public List<CustomerFileManager> createMultiData(Headers headers, Customer customer){

        List<CustomerFileManager> customerFileManagers = customer.getCustomerFileManagers();

        for (CustomerFileManager customerFileManager : customerFileManagers){

            customerFileManager.setCustomerFileManagerId(null);
            customerFileManager.setCustomer(customer);
            customerFileManager.setFileTitle(customerFileManager.getFileTitle().strAccept(150));
            customerFileManager.setFileDescription(customerFileManager.getFileDescription().strAccept(200));

            customerFileManager.setActiveAt(headers.getOperatedAt());
            customerFileManager.setExpireAt(null);

            customerFileManager.setOperationStatus(1);
            customerFileManager.setVisibleStatus(1);
            customerFileManager.setEnableStatus(1);
            customerFileManager.setDeletedStatus(0);
        }

        return customerFileManagers;
    }
}


