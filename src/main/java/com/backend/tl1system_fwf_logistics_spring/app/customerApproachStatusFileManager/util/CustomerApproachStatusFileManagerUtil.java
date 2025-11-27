package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.util;

import com.backend.tl1system_fwf_logistics_spring.app.customer.model.Customer;
import com.backend.tl1system_fwf_logistics_spring.app.customer.repository.CustomerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.model.CustomerApproachStatus;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.repository.CustomerApproachStatusRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.repository.CustomerApproachStatusFileManagerRepository;

import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model.CustomerFileManager;
import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model.CustomerFileManagerDeleteDto;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.model.Salesman;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.repository.SalesmanRepository;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.repository.SalesmanTeamRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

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

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Component
@ExtensionMethod(Extension.class)
public class CustomerApproachStatusFileManagerUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CustomerApproachStatusFileManagerRepository customerApproachStatusFileManagerRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CustomerApproachStatusFileManagerMapStruct customerApproachStatusFileManagerMapStruct;
    private CustomerRepository customerRepository;
    private SalesmanRepository salesmanRepository;
    private AuthorityUtil authorityUtil;
    private SalesmanTeamRepository salesmanTeamRepository;
    private CustomerApproachStatusRepository customerApproachStatusRepository;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setCustomerApproachStatusFileManagerRepository(CustomerApproachStatusFileManagerRepository customerApproachStatusFileManagerRepository) {
        this.customerApproachStatusFileManagerRepository = customerApproachStatusFileManagerRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCustomerApproachStatusFileManagerMapStruct(CustomerApproachStatusFileManagerMapStruct customerApproachStatusFileManagerMapStruct) {
        this.customerApproachStatusFileManagerMapStruct = customerApproachStatusFileManagerMapStruct;
    }
    @Autowired
    public void setCustomerRepository(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    @Autowired
    public void setSalesmanRepository(SalesmanRepository salesmanRepository) {
        this.salesmanRepository = salesmanRepository;
    }
    @Autowired
    public void setAuthorityUtil(AuthorityUtil authorityUtil) {
        this.authorityUtil = authorityUtil;
    }
    @Autowired
    public void setSalesmanTeamRepository(SalesmanTeamRepository salesmanTeamRepository) {
        this.salesmanTeamRepository = salesmanTeamRepository;
    }
    @Autowired
    public void setCustomerApproachStatusRepository(CustomerApproachStatusRepository customerApproachStatusRepository) {
        this.customerApproachStatusRepository = customerApproachStatusRepository;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("casfm.customer_approach_status_file_manager_id");
        fields.add("COALESCE(casfmt.file_title, casfm.file_title) as file_title_lang");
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

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CustomerApproachStatusFileManagerFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("customerApproachStatusId", filterDto != null ? filterDto.customerApproachStatusId() : null);
        filter.put("fileTitle", filterDto != null ? filterDto.fileTitle() : null);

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

                        case "fileDescription":
                            fields.add("casfm.file_description");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when casfm.active_at <= now() and (casfm.expire_at > now() or casfm.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("casfm.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(casfm.created_by) as casfm_created_by");
                            fields.add("(casfmcrb.username) as casfm_created_by_username");
                            fields.add("(casfmcrb.full_name) as casfm_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((casfm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as casfm_created_at");
                            } else {
                                fields.add("(casfm.created_at) as casfm_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(casfm.created_by) as casfm_created_by");
                            fields.add("(casfmcrb.username) as casfm_created_by_username");
                            fields.add("(casfmcrb.full_name) as casfm_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((casfm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as casfm_created_at");
                            } else {
                                fields.add("(casfm.created_at) as casfm_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(casfm.updated_by) as casfm_updated_by");
                            fields.add("(casfmupb.username) as casfm_updated_by_username");
                            fields.add("(casfmupb.full_name) as casfm_updated_by_full_name");
                            fields.add("(casfm.updated_at) as casfm_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(casfm.updated_by) as casfm_updated_by");
                            fields.add("(casfmupb.username) as casfm_updated_by_username");
                            fields.add("(casfmupb.full_name) as casfm_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(casfm.updated_at) as casfm_updated_at");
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
                        sort.put("field", "casfm.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "casfm.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "casfm.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "casfm.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCustomerApproachStatusFileManagerId(Headers headers, UUID customerApproachStatusFileManagerId, Boolean isCheckedExist) {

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

    public CustomerApproachStatusFileManager customerApproachStatusFileManagerCreateDtoToCustomerApproachStatusFileManager(CustomerApproachStatusFileManagerCreateDto createDto){

        return customerApproachStatusFileManagerMapStruct.customerApproachStatusFileManagerCreateDtoToCustomerApproachStatusFileManager(createDto);
    }

    public CustomerApproachStatusFileManager customerApproachStatusFileManagerUpdateDtoToCustomerApproachStatusFileManager(CustomerApproachStatusFileManagerUpdateDto updateDto){

        return customerApproachStatusFileManagerMapStruct.customerApproachStatusFileManagerUpdateDtoToCustomerApproachStatusFileManager(updateDto);
    }

    public void listingValidation(Headers headers, UUID customerApproachStatusId) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        CustomerApproachStatus customerApproachStatus = customerApproachStatusRepository.findByCustomerApproachStatusId(customerApproachStatusId);

        if (customerApproachStatus == null) {
            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_APPROACH_STATUS_ID_NOT_FOUND");
        }

        if (!errStatus) {

            checkCustomerOperationPermission(headers, customerApproachStatus.getCustomer().getCustomerId(), "DTL");

        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public void createValidation(Headers headers, CustomerApproachStatusFileManagerCreateDto customerApproachStatusFileManagerCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CustomerApproachStatusFileManagerUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        CustomerApproachStatusFileManager customerApproachStatusFileManager = customerApproachStatusFileManagerRepository.findByCustomerApproachStatusFileManagerId(updateDto.customerApproachStatusFileManagerId());

        if (customerApproachStatusFileManager == null){
            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_APPROACH_STATUS_FILE_MANAGER_ID_NOT_FOUND") + " :(" + updateDto.customerApproachStatusFileManagerId() + ").";
        }

        if (!errStatus) {

            CustomerApproachStatus customerApproachStatus = customerApproachStatusRepository.findByCustomerApproachStatusId(customerApproachStatusFileManager.getCustomerApproachStatus().getCustomerApproachStatusId());

            checkCustomerOperationPermission(headers, customerApproachStatus.getCustomer().getCustomerId(), "UPD");

        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }

    }

    public void deleteValidation(Headers headers, CustomerApproachStatusFileManagerDeleteDto deleteDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        for (UUID customerApproachStatusFileManagerId : deleteDto.customerApproachStatusFileManagerIds()) {

            if (customerApproachStatusFileManagerId == null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_APPROACH_STATUS_FILE_MANAGER_ID_REQUIRED");
            }

            if (!errStatus) {

                CustomerApproachStatusFileManager customerApproachStatusFileManager = customerApproachStatusFileManagerRepository.findByCustomerApproachStatusFileManagerId(customerApproachStatusFileManagerId);

                if (customerApproachStatusFileManager == null) {
                    errStatus = true;
                    errCode = HttpStatus.NOT_FOUND;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_APPROACH_STATUS_FILE_MANAGER_ID_NOT_FOUND") + " :(" + customerApproachStatusFileManagerId + ").";
                }
            }
        }


        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public CustomerApproachStatusFileManager data(Headers headers, CustomerApproachStatusFileManager customerApproachStatusFileManager, Integer updateStatus){

        CustomerApproachStatusFileManager data = null;

        if (updateStatus == 0){

            data = new CustomerApproachStatusFileManager();

            data.setCustomerApproachStatus(customerApproachStatusFileManager.getCustomerApproachStatus());
            data.setFileManager(customerApproachStatusFileManager.getFileManager());

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {
            data = customerApproachStatusFileManagerRepository.findByCustomerApproachStatusFileManagerId(customerApproachStatusFileManager.getCustomerApproachStatusFileManagerId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setFileTitle(customerApproachStatusFileManager.getFileTitle().strAccept(150));
        data.setFileDescription(customerApproachStatusFileManager.getFileDescription().strAccept(200));

        data.setActiveAt(headers.getOperatedAt());
        data.setExpireAt(null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(1);
        data.setDeletedStatus(0);

        return data;
    }
}


