package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.util;

import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customer.model.Customer;
import com.backend.tl1system_fwf_logistics_spring.app.customer.repository.CustomerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.repository.CustomerAddressRepository;

import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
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
public class CustomerAddressUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private MsgLocaleUtil msgLocaleUtil;
    private CustomerAddressRepository customerAddressRepository;
    private CustomerRepository customerRepository;
    private final CustomerAddressMapStruct customerAddressMapStruct;
    private  CountryUtil countryUtil;
    private  ProvinceUtil provinceUtil;
    private  DistrictUtil districtUtil;
    private  CommuneUtil communeUtil;
    private AuthorityUtil authorityUtil;
    private SalesmanRepository salesmanRepository;
    private SalesmanTeamRepository salesmanTeamRepository;

    public CustomerAddressUtil(CustomerAddressMapStruct customerAddressMapStruct) {
        this.customerAddressMapStruct = customerAddressMapStruct;
    }
    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setCustomerAddressRepository(CustomerAddressRepository customerAddressRepository) {
        this.customerAddressRepository = customerAddressRepository;
    }
    @Autowired
    public void setCustomerRepository(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Autowired
    public void setCountryUtil(CountryUtil countryUtil) {
        this.countryUtil = countryUtil;
    }
    @Autowired
    public void setProvinceUtil(ProvinceUtil provinceUtil) {
        this.provinceUtil = provinceUtil;
    }
    @Autowired
    public void setDistrictUtil(DistrictUtil districtUtil) {
        this.districtUtil = districtUtil;
    }
    @Autowired
    public void setCommuneUtil(CommuneUtil communeUtil) {
        this.communeUtil = communeUtil;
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

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cadd.customer_address_id");
        fields.add("cadd.primary_status");
        fields.add("COALESCE(caddt.address_title, cadd.address_title) as address_title_lang");
        fields.add("cadd.contact_name");
        fields.add("cadd.contact_phone");
        fields.add("cadd.contact_email");
        fields.add("cadd.address");

        fields.add("ctr.country_id");
        fields.add("ctr.country_code");
        fields.add("ctr.country_short_code");
        fields.add("COALESCE(ctrt.country_title, ctr.country_title) as country_title_lang");

        fields.add("prv.province_id");
        fields.add("prv.province_code");
        fields.add("prv.province_short_code");
        fields.add("COALESCE(prvt.province_title, prv.province_title) as province_title_lang");

        fields.add("dst.district_id");
        fields.add("dst.district_code");
        fields.add("dst.district_short_code");
        fields.add("COALESCE(dstt.district_title, dst.district_title) as district_title_lang");

        fields.add("com.commune_id");
        fields.add("com.commune_code");
        fields.add("com.commune_short_code");
        fields.add("COALESCE(comt.commune_title, com.commune_title) as commune_title_lang");

        fields.add("vlg.village_id");
        fields.add("vlg.village_code");
        fields.add("vlg.village_short_code");
        fields.add("COALESCE(vlgt.village_title, vlg.village_title) as village_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CustomerAddressFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("customerId", filterDto != null ? filterDto.customerId() : null);
        filter.put("addressTitle", filterDto != null ? filterDto.addressTitle() : null);
        filter.put("contactName", filterDto != null ? filterDto.contactName() : null);
        filter.put("contactPhone", filterDto != null ? filterDto.contactPhone() : null);
        filter.put("contactEmail", filterDto != null ? filterDto.contactEmail() : null);
        filter.put("address", filterDto != null ? filterDto.address() : null);
        filter.put("countryId", filterDto != null ? filterDto.countryId() : null);
        filter.put("provinceId", filterDto != null ? filterDto.provinceId() : null);
        filter.put("districtId", filterDto != null ? filterDto.districtId() : null);
        filter.put("communeId", filterDto != null ? filterDto.communeId() : null);
        filter.put("villageId", filterDto != null ? filterDto.villageId() : null);

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 251) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    public List<String> generateListingFields(Headers headers, List<String> requestFields, List<Map<String, String>> sorting, Integer convertTimezoneStatus){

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

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when cadd.active_at <= now() and (cadd.expire_at > now() or cadd.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cadd.enable_status");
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

                    case "addressTitle":
                        sort.put("field", "address_title_lang");
                        sortFields.add(sort);
                        break;

                    case "country":
                        sort.put("field", "country_title_lang");
                        sortFields.add(sort);
                        break;

                    case "province":
                        sort.put("field", "province_title_lang");
                        sortFields.add(sort);
                        break;

                    case "district":
                        sort.put("field", "district_title_lang");
                        sortFields.add(sort);
                        break;

                    case "commune":
                        sort.put("field", "commune_title_lang");
                        sortFields.add(sort);
                        break;

                    case "village":
                        sort.put("field", "village_title_lang");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }
    public List<Map<String, Object>> getSelectionByCustomerId(Headers headers, UUID customerId) {

        SQL sql = new SQL();

        sql.FROM("customer_address as cadd");

        sql.WHERE("cadd.customer_id" + appUtil.uuidToStringWithQuote(customerId));

        sql.AND();
        sql.WHERE("cadd.enable_status = 1", "cadd.deleted_status = 0");

        sql.SELECT("cadd.customer_address_id");
        sql.SELECT("cadd.customer_address_code");
        sql.SELECT("cadd.primary_status");
        sql.SELECT("cadd.contact_name");
        sql.SELECT("cadd.contact_phone");
        sql.SELECT("cadd.contact_email");
        sql.SELECT("cadd.country_id");
        sql.SELECT("cadd.province_id");
        sql.SELECT("cadd.district_id");
        sql.SELECT("cadd.commune_id");
        sql.SELECT("cadd.address");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("customerAddressId", appUtil.hasColumn(rs, "customer_address_id"));
            objMap.put("customerAddressCode", appUtil.hasColumn(rs,"customer_address_code"));
            objMap.put("primaryStatus", appUtil.hasColumn(rs,"primary_status"));
            objMap.put("contactName", appUtil.hasColumn(rs,"contact_name"));
            objMap.put("contactPhone", appUtil.hasColumn(rs,"contact_phone"));
            objMap.put("contactEmail", appUtil.hasColumn(rs,"contact_email"));
            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "province_id"), false));
            objMap.put("district", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "district_id"), false));
            objMap.put("commune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "commune_id"), false));
            objMap.put("address", appUtil.hasColumn(rs,"address"));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }

    public CustomerAddress customerAddressSaveDtoToCustomerAddress(CustomerAddressSaveDto saveDto){

        return customerAddressMapStruct.customerAddressSaveDtoToCustomerAddress(saveDto);
    }
    public CustomerAddress customerAddressCreateDtoToCustomerAddress(CustomerAddressCreateDto createDto){

        CustomerAddress customerAddress = customerAddressMapStruct.customerAddressCreateDtoToCustomerAddress(createDto);

        if (createDto.customerId() == null){
            customerAddress.setCustomer(null);
        }
        if (createDto.countryId() == null){
            customerAddress.setCountry(null);
        }
        if (createDto.provinceId() == null){
            customerAddress.setProvince(null);
        }
        if (createDto.districtId() == null){
            customerAddress.setDistrict(null);
        }
        if (createDto.communeId() == null){
            customerAddress.setCommune(null);
        }
        if (createDto.villageId() == null){
            customerAddress.setVillage(null);
        }

        return customerAddress;
    }
    public CustomerAddress customerAddressUpdateDtoToCustomerAddress(CustomerAddressUpdateDto updateDto){

        CustomerAddress customerAddress =  customerAddressMapStruct.customerAddressUpdateDtoToCustomerAddress(updateDto);

        if (updateDto.customerId() == null){
            customerAddress.setCustomer(null);
        }
        if (updateDto.countryId() == null){
            customerAddress.setCountry(null);
        }
        if (updateDto.provinceId() == null){
            customerAddress.setProvince(null);
        }
        if (updateDto.districtId() == null){
            customerAddress.setDistrict(null);
        }
        if (updateDto.communeId() == null){
            customerAddress.setCommune(null);
        }
        if (updateDto.villageId() == null){
            customerAddress.setVillage(null);
        }

        return customerAddress;
    }

    public void listingValidation(Headers headers, CustomerAddressFilterDto filterDto){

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

    public void createValidation(Headers headers, CustomerAddressCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Customer customer = customerRepository.findByCustomerId(createDto.customerId());

        if (customer == null){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_NOT_FOUND") + " :(" + createDto.customerId() + ").";
        }

        if (!errStatus) {
            checkCustomerOperationPermission(headers, createDto.customerId(), "UPD");
        }

        if (!errStatus){

            CustomerAddress customerAddress = null;
            if (createDto.countryId() != null && createDto.provinceId() != null && createDto.districtId() != null && createDto.communeId() != null && createDto.villageId() != null){
                customerAddress = customerAddressRepository.findByLocation(customer.getCustomerId(), createDto.countryId(), createDto.provinceId(), createDto.districtId(), createDto.communeId(), createDto.villageId());
            }
            if (createDto.countryId() != null && createDto.provinceId() != null && createDto.districtId() != null && createDto.communeId() != null && createDto.villageId() == null){
                customerAddress = customerAddressRepository.findByLocationAndSubNull(customer.getCustomerId(), createDto.countryId(), createDto.provinceId(), createDto.districtId(), createDto.communeId());
            }
            if (createDto.countryId() != null && createDto.provinceId() != null && createDto.districtId() != null && createDto.communeId() == null && createDto.villageId() == null){
                customerAddress = customerAddressRepository.findByLocationAndSubNull(customer.getCustomerId(), createDto.countryId(), createDto.provinceId(), createDto.districtId());
            }

            if (customerAddress != null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "LOCATION_ALREADY_EXIST");
            }
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public void updateValidation(Headers headers, CustomerAddressUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        CustomerAddress customerAddress = customerAddressRepository.findByCustomerAddressId(updateDto.customerAddressId());

        if (customerAddress == null){
            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ADDRESS_ID_NOT_FOUND") + " :(" + updateDto.customerAddressId() + ").";
        }

        Customer customer = customerRepository.findByCustomerId(updateDto.customerId());

        if (!errStatus && customer == null) {

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_NOT_FOUND") + " :(" + updateDto.customerId() + ").";

        }

        if (!errStatus) {

            checkCustomerOperationPermission(headers, updateDto.customerId(), "UPD");

        }

        if (!errStatus){

            CustomerAddress customerAddressExist = null;
            if (updateDto.countryId() != null && updateDto.provinceId() != null && updateDto.districtId() != null && updateDto.communeId() != null && updateDto.villageId() != null){
                customerAddressExist = customerAddressRepository.findByLocationWithExcludePrimary(customer.getCustomerId(), customerAddress.getCustomerAddressId(), updateDto.countryId(), updateDto.provinceId(), updateDto.districtId(), updateDto.communeId(), updateDto.villageId());
            }
            if (updateDto.countryId() != null && updateDto.provinceId() != null && updateDto.districtId() != null && updateDto.communeId() != null && updateDto.villageId() == null){
                customerAddressExist = customerAddressRepository.findByLocationAndSubNullWithExcludePrimary(customer.getCustomerId(), customerAddress.getCustomerAddressId(), updateDto.countryId(), updateDto.provinceId(), updateDto.districtId(), updateDto.communeId());
            }
            if (updateDto.countryId() != null && updateDto.provinceId() != null && updateDto.districtId() != null && updateDto.communeId() == null && updateDto.villageId() == null){
                customerAddressExist = customerAddressRepository.findByLocationAndSubNullWithExcludePrimary(customer.getCustomerId(), customerAddress.getCustomerAddressId(), updateDto.countryId(), updateDto.provinceId(), updateDto.districtId());
            }

            if (customerAddressExist != null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "LOCATION_ALREADY_EXIST");
            }
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }

    }
    public void deleteValidation(Headers headers, CustomerAddressDeleteDto deleteDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (deleteDto.customerAddressIds() == null){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ADDRESS_ID_REQUIRED");
        }

        Customer customer = customerRepository.findByCustomerIdActive(deleteDto.customerId());

        if (!errStatus && customer == null){
            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_NOT_FOUND");
        }

        if (!errStatus) {

            for (UUID customerAddressId : deleteDto.customerAddressIds()) {

                if (customerAddressId == null){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ADDRESS_ID_REQUIRED");
                }

                if (!errStatus) {

                    CustomerAddress customerAddress = customerAddressRepository.findByCustomerAddressId(customerAddressId);

                    if (customerAddress == null) {
                        errStatus = true;
                        errCode = HttpStatus.NOT_FOUND;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ADDRESS_ID_NOT_FOUND") + " :(" + customerAddressId + ").";
                    }
                    if (!errStatus && !customerAddress.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ADDRESS_ID_MUST_BE_UNDER_ONLY_1_CUSTOMER");
                    }
                }
            }
        }


        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public void setPrimaryValidation(Headers headers, CustomerAddressSetPrimaryDto primaryDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (primaryDto.customerAddressId() == null){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ADDRESS_ID_REQUIRED");
        }

        if (!errStatus) {

            CustomerAddress customerAddress = customerAddressRepository.findByCustomerAddressId(primaryDto.customerAddressId());

            if (customerAddress == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ADDRESS_ID_NOT_FOUND") + " :(" + primaryDto.customerAddressId() + ").";
            }
        }


        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public CustomerAddress data(Headers headers, CustomerAddress customerAddress, Integer updateStatus){

        CustomerAddress data = null;

        if (updateStatus == 0){

            data = new CustomerAddress();

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {
            data = customerAddressRepository.findByCustomerAddressId(customerAddress.getCustomerAddressId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setCustomer(customerAddress.getCustomer());
        data.setPrimaryStatus(customerAddress.getPrimaryStatus());
        data.setAddressTitle(customerAddress.getAddressTitle().strAccept(100));
        data.setContactName(customerAddress.getContactName().strAccept(100));
        data.setContactPhone(customerAddress.getContactPhone().strAccept(100));
        data.setContactEmail(customerAddress.getContactEmail().strAccept(100));
        data.setAddress(customerAddress.getAddress().strAccept(250));
        data.setCountry(customerAddress.getCountry());
        data.setProvince(customerAddress.getProvince());
        data.setDistrict(customerAddress.getDistrict());
        data.setCommune(customerAddress.getCommune());
        data.setVillage(customerAddress.getVillage());

        data.setActiveAt(customerAddress.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), customerAddress.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(customerAddress.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), customerAddress.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(customerAddress.getEnableStatus() != null ? customerAddress.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


