package com.backend.tl1system_fwf_logistics_spring.app.customer.util;

import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemRole.model.CompanyCustomerSystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemRole.repository.CompanyCustomerSystemRoleRepository;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customer.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.customer.repository.CustomerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.repository.CustomerApproachStatusRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model.CustomerFileManagerSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.customerSystemRole.model.CustomerSystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.model.Salesman;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.repository.SalesmanRepository;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.repository.SalesmanTeamRepository;
import com.backend.tl1system_fwf_logistics_spring.app.village.util.VillageUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.*;

import lombok.experimental.ExtensionMethod;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Component
@ExtensionMethod(Extension.class)
public class CustomerUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CustomerRepository customerRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CustomerMapStruct customerMapStruct;
    private PasswordUtil passwordUtil;
    private PasswordEncoder passwordEncoder;
    private CompanyCustomerSystemRoleRepository companyCustomerSystemRoleRepository;
    private AuthorityUtil authorityUtil;
    private SalesmanRepository salesmanRepository;
    private SalesmanTeamRepository salesmanTeamRepository;
    private CustomerApproachStatusRepository customerApproachStatusRepository;
    private CountryUtil countryUtil;
    private ProvinceUtil provinceUtil;
    private DistrictUtil districtUtil;
    private CommuneUtil communeUtil;
    private VillageUtil villageUtil;


    public CustomerUtil(CustomerMapStruct customerMapStruct) {
        this.customerMapStruct = customerMapStruct;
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
    public void setSqlUtil(SqlUtil sqlUtil) {
        this.sqlUtil = sqlUtil;
    }
    @Autowired
    public void setCustomerRepository(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    @Autowired
    public void setCompanyCustomerSystemRoleRepository(CompanyCustomerSystemRoleRepository companyCustomerSystemRoleRepository) {
        this.companyCustomerSystemRoleRepository = companyCustomerSystemRoleRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setPasswordUtil(PasswordUtil passwordUtil) {
        this.passwordUtil = passwordUtil;
    }
    @Autowired
    public void setPasswordEncoder(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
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
    @Autowired
    public void setCustomerApproachStatusRepository(CustomerApproachStatusRepository customerApproachStatusRepository) {
        this.customerApproachStatusRepository = customerApproachStatusRepository;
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
    public void setVillageUtil(VillageUtil villageUtil) {
        this.villageUtil = villageUtil;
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

    private String generateAccountNumber() {

        int accountNumber;

        do {

            accountNumber = new Random().nextInt(100001, 999999);

        } while (sqlUtil.findRecordExistString("customer", "account_number", Integer.toString(accountNumber)));

        return String.valueOf(accountNumber);
    }

    private List<String> listingDefaultFields(Headers headers) {

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("csm.customer_id");
        fields.add("csm.account_number");
        fields.add("csm.username");
        fields.add("csm.customer_name");
        fields.add("csm.full_name");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CustomerFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();

        filter.put("search", filterDto != null ? filterDto.search() : null);

        filter.put("excludeCustomerIds", filterDto != null && filterDto.excludeCustomerIds() != null ? filterDto.excludeCustomerIds() : new ArrayList<>());
        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("subCompanyIds", filterDto != null && filterDto.subCompanyIds() != null ? filterDto.subCompanyIds() : new ArrayList<>());

        filter.put("branchIds", filterDto != null && filterDto.branchIds() != null ? filterDto.branchIds() : new ArrayList<>());
        filter.put("operationBranchIds", filterDto != null && filterDto.operationBranchIds() != null ? filterDto.operationBranchIds() : new ArrayList<>());

        filter.put("companyCustomerPlatformIds", filterDto != null && filterDto.companyCustomerPlatformIds() != null ? filterDto.companyCustomerPlatformIds() : new ArrayList<>());
        filter.put("companyCustomerTypeIds", filterDto != null && filterDto.companyCustomerTypeIds() != null ? filterDto.companyCustomerTypeIds() : new ArrayList<>());
        filter.put("customerSectorIds", filterDto != null && filterDto.customerSectorIds() != null ? filterDto.customerSectorIds() : new ArrayList<>());
        filter.put("salesReferenceIds", filterDto != null && filterDto.salesReferenceIds() != null ? filterDto.salesReferenceIds() : new ArrayList<>());

        filter.put("accountNumbers", filterDto != null && filterDto.accountNumbers() != null ? filterDto.accountNumbers() : new ArrayList<>());
        filter.put("usernames", filterDto != null && filterDto.usernames() != null ? filterDto.usernames() : new ArrayList<>());
        filter.put("customerName", filter != null && filterDto.customerName() != null ? filterDto.customerName() : null);
        filter.put("fullName", filter != null && filterDto.fullName() != null ? filterDto.fullName() : null);
        filter.put("phoneNumber", filter != null && filterDto.phoneNumber() != null ? filterDto.phoneNumber() : null);
        filter.put("email", filter != null && filterDto.email() != null ? filterDto.email() : null);

        filter.put("parentCustomerStatus", filter != null && filterDto.parentCustomerStatus() != null ? filterDto.parentCustomerStatus() : null);

        filter.put("createdFromAt", filterDto != null && filterDto.createdFromAt() != null ? filterDto.createdFromAt() : null);
        filter.put("createdToAt", filterDto != null && filterDto.createdToAt() != null ? filterDto.createdToAt() : null);

        filter.put("activeStatus", filterDto != null && filterDto.activeStatus() != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null && filterDto.enableStatus() != null ? filterDto.enableStatus() : null);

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

                        case "firstName":
                            fields.add("csm.first_name");
                            break;

                        case "lastName":
                            fields.add("csm.last_name");
                            break;

                        case "gender":
                            fields.add("csm.gender");
                            break;

                        case "phoneNumber":
                            fields.add("csm.phone_number");
                            break;

                        case "email":
                            fields.add("csm.email");
                            break;

                        case "faxNumber":
                            fields.add("csm.fax_number");
                            break;

                        case "location":
                            fields.add("ctr.country_id");
                            fields.add("ctr.country_code");
                            fields.add("COALESCE(ctrt.country_title, ctr.country_title) as country_title_lang");

                            fields.add("prv.province_id");
                            fields.add("prv.province_code");
                            fields.add("COALESCE(prvt.province_title, prv.province_title) as province_title_lang");

                            fields.add("dst.district_id");
                            fields.add("dst.district_code");
                            fields.add("COALESCE(dstt.district_title, dst.district_title) as district_title_lang");

                            fields.add("com.commune_id");
                            fields.add("com.commune_code");
                            fields.add("COALESCE(comt.commune_title, com.commune_title) as commune_title_lang");

                            fields.add("vlg.village_id");
                            fields.add("vlg.village_code");
                            fields.add("COALESCE(vlgt.village_title, vlg.village_title) as village_title_lang");

                            fields.add("csm.address");
                            break;

                        case "address":
                            fields.add("csm.address");
                            break;

                        case "company":
                        case "companyTitle":
                            fields.add("cpn.company_id");
                            fields.add("cpn.company_code");
                            fields.add("COALESCE(cpnt.company_title, cpn.company_title) as company_title_lang");

                            break;

                        case "subCompany":
                        case "subCompanyTitle":
                            fields.add("scpn.sub_company_id");
                            fields.add("scpn.sub_company_code");
                            fields.add("COALESCE(scpnt.sub_company_title, scpn.sub_company_title) as sub_company_title_lang");
                            break;

                        case "branch":
                            fields.add("(brn.branch_id) as brn_branch_id");
                            fields.add("(brn.branch_code) as brn_branch_code");
                            fields.add("COALESCE(brnt.branch_title, brn.branch_title) as brn_branch_title");
                            break;

                        case "operationBranch":
                            fields.add("(opsbrn.branch_id) as opsbrn_branch_id");
                            fields.add("(opsbrn.branch_code) as opsbrn_branch_code");
                            fields.add("COALESCE(opsbrnt.branch_title, opsbrn.branch_title) as opsbrn_branch_title");
                            break;

                        case "companyCustomerPlatform":
                        case "customerPlatformTitle":
                            fields.add("ccp.company_customer_platform_id");
                            fields.add("ccp.company_customer_platform_code");
                            fields.add("COALESCE(ccpt.customer_platform_title, ccp.customer_platform_title) as customer_platform_title_lang");
                            break;

                        case "customerSector":
                        case "customerSectorTitle":
                            fields.add("cse.customer_sector_id");
                            fields.add("cse.customer_sector_code");
                            fields.add("COALESCE(cset.customer_sector_title, cse.customer_sector_title) as customer_sector_title_lang");
                            break;

                        case "companyCustomerType":
                        case "customerTypeTitle":
                            fields.add("cct.company_customer_type_id");
                            fields.add("cct.company_customer_type_code");
                            fields.add("COALESCE(cctt.customer_type_title, cct.customer_type_title) as customer_type_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when csm.active_at <= now() and (csm.expire_at > now() or csm.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("csm.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(csm.created_by) as csm_created_by");
                            fields.add("(csmcrb.username) as csm_created_by_username");
                            fields.add("(csmcrb.full_name) as csm_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((csm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as csm_created_at");
                            } else {
                                fields.add("(csm.created_at) as csm_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(csm.created_by) as csm_created_by");
                            fields.add("(csmcrb.username) as csm_created_by_username");
                            fields.add("(csmcrb.full_name) as csm_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((csm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as csm_created_at");
                            } else {
                                fields.add("(csm.created_at) as csm_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(csm.updated_by) as csm_updated_by");
                            fields.add("(csmupb.username) as csm_updated_by_username");
                            fields.add("(csmupb.full_name) as csm_updated_by_full_name");
                            fields.add("(csm.updated_at) as csm_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(csm.updated_by) as csm_updated_by");
                            fields.add("(csmupb.username) as csm_updated_by_username");
                            fields.add("(csmupb.full_name) as csm_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(csm.updated_at) as csm_updated_at");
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

                    case "accountNumber":
                        sort.put("field", "csm.account_number");
                        sortFields.add(sort);
                        break;

                    case "username":
                        sort.put("field", "csm.username");
                        sortFields.add(sort);
                        break;

                    case "customerName":
                        sort.put("field", "csm.customer_name");
                        sortFields.add(sort);
                        break;

                    case "firstName":
                        sort.put("field", "csm.first_name");
                        sortFields.add(sort);
                        break;

                    case "lastName":
                        sort.put("field", "csm.last_name");
                        sortFields.add(sort);
                        break;

                    case "fullName":
                        sort.put("field", "csm.full_name");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "csm.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "csm.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "csm.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "csm.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }

    public Map<String, Object> getSelectionByCustomerId(Headers headers, UUID customerId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("customer as csm");

        sql.WHERE("csm.customer_id" + appUtil.uuidToStringWithQuote(customerId));

        sql.SELECT("csm.customer_id");
        sql.SELECT("csm.account_number");
        sql.SELECT("csm.username");
        sql.SELECT("csm.full_name");
        sql.SELECT("csm.customer_name");
        sql.SELECT("csm.phone_number");
        sql.SELECT("csm.fax_number");
        sql.SELECT("csm.email");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("customerId", appUtil.hasColumn(rs, "customer_id"));
            objMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
            objMap.put("username", appUtil.hasColumn(rs, "username"));
            objMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
            objMap.put("customerName", appUtil.hasColumn(rs, "customer_name"));
            objMap.put("phoneNumber", appUtil.hasColumn(rs, "phone_number"));
            objMap.put("faxNumber", appUtil.hasColumn(rs, "fax_number"));
            objMap.put("email", appUtil.hasColumn(rs, "email"));
            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CUSTOMER_ID_NOT_FOUND");
            }
        }

        return null;
    }
    public Map<String, Object> getByCustomerId(Headers headers, UUID customerId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("customer as csm");

        sql.WHERE("csm.customer_id" + appUtil.uuidToStringWithQuote(customerId));

        sql.SELECT("csm.customer_id");
        sql.SELECT("csm.account_number");
        sql.SELECT("csm.username");
        sql.SELECT("csm.full_name");
        sql.SELECT("csm.customer_name");
        sql.SELECT("csm.phone_number");
        sql.SELECT("csm.fax_number");
        sql.SELECT("csm.email");
        sql.SELECT("csm.country_id");
        sql.SELECT("csm.province_id");
        sql.SELECT("csm.district_id");
        sql.SELECT("csm.commune_id");
        sql.SELECT("csm.village_id");
        sql.SELECT("csm.address");


        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("customerId", appUtil.hasColumn(rs, "customer_id"));
            objMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
            objMap.put("username", appUtil.hasColumn(rs, "username"));
            objMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
            objMap.put("customerName", appUtil.hasColumn(rs, "customer_name"));
            objMap.put("phoneNumber", appUtil.hasColumn(rs, "phone_number"));
            objMap.put("faxNumber", appUtil.hasColumn(rs, "fax_number"));
            objMap.put("email", appUtil.hasColumn(rs, "email"));
            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "province_id"), false));
            objMap.put("district", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "district_id"), false));
            objMap.put("commune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "commune_id"), false));
            objMap.put("village", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "village_id"), false));
            objMap.put("address", appUtil.hasColumn(rs, "address"));
            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CUSTOMER_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public Customer customerCreateDtoTocustomer(CustomerCreateDto createDto){

        Customer customer = customerMapStruct.customerCreateDtoToCustomer(createDto);

        Integer expireInSeconds = createDto.passwordExpireInSecond() != null && createDto.passwordExpireInSecond() > 0 ? createDto.passwordExpireInSecond() : null;

        int passwordNeverExpire = createDto.passwordNeverExpire() != null ? createDto.passwordNeverExpire() : 0;

        if ((expireInSeconds != null) && passwordNeverExpire != 1) {

            // Convert minutes to Duration
            Duration duration = Duration.ofSeconds(expireInSeconds);

            // Add the duration to the current LocalDateTime
            LocalDateTime passwordExpiryTime = LocalDateTime.now().plus(duration);

            // Set the expiry time on the userAuth object
            customer.setPasswordExpireAt(passwordExpiryTime);
        } else {

            customer.setPasswordExpireAt(null);
            customer.setPasswordExpireInSecond(null);
        }

        if (createDto.parentCustomerId() == null){
            customer.setParentCustomer(null);
        }

        if (createDto.salesmanTeamId() == null) {
            customer.setSalesmanTeam(null);
        }

        if(createDto.branchId() == null) {
            customer.setBranch(null);
        }

        if (createDto.operationBranchId() == null) {
            customer.setOperationBranch(null);
        }

        if (createDto.companyCustomerPlatformId() == null) {
            customer.setCompanyCustomerPlatform(null);
        }

        if (createDto.customerCategoryId() == null) {
            customer.setCustomerCategory(null);
        }

        if (createDto.companyCustomerTypeId() == null) {
            customer.setCompanyCustomerType(null);
        }

        if (createDto.customerSectorId() == null) {
            customer.setCustomerSector(null);
        }

        if (createDto.countryId() == null) {
            customer.setCountry(null);
        }

        if (createDto.provinceId() == null) {
            customer.setProvince(null);
        }

        if (createDto.districtId() == null) {
            customer.setDistrict(null);
        }

        if (createDto.communeId() == null) {
            customer.setCommune(null);
        }

        if (createDto.villageId() == null) {
            customer.setVillage(null);
        }

        return customer;
    }

    public Customer customerUpdateDtoTocustomer(CustomerUpdateDto updateDto) {

        Customer customer = customerMapStruct.customerUpdateDtoToCustomer(updateDto);

        Integer expireInSeconds = updateDto.passwordExpireInSecond() != null && updateDto.passwordExpireInSecond() > 0 ? updateDto.passwordExpireInSecond() : null;

        int passwordNeverExpire = updateDto.passwordNeverExpire() != null ? updateDto.passwordNeverExpire() : 0;

        if ((expireInSeconds != null) && passwordNeverExpire != 1) {

            // Convert minutes to Duration
            Duration duration = Duration.ofSeconds(expireInSeconds);

            // Add the duration to the current LocalDateTime
            LocalDateTime passwordExpiryTime = LocalDateTime.now().plus(duration);

            // Set the expiry time on the userAuth object
            customer.setPasswordExpireAt(passwordExpiryTime);

        } else {

            customer.setPasswordExpireAt(null);
            customer.setPasswordExpireInSecond(null);
        }

        if (updateDto.parentCustomerId() == null){
            customer.setParentCustomer(null);
        }

        if (updateDto.salesmanTeamId() == null) {
            customer.setSalesmanTeam(null);
        }

        if(updateDto.branchId() == null) {
            customer.setBranch(null);
        }

        if (updateDto.operationBranchId() == null) {
            customer.setOperationBranch(null);
        }

        if (updateDto.companyCustomerPlatformId() == null) {
            customer.setCompanyCustomerPlatform(null);
        }

        if (updateDto.customerCategoryId() == null) {
            customer.setCustomerCategory(null);
        }

        if (updateDto.companyCustomerTypeId() == null) {
            customer.setCompanyCustomerType(null);
        }

        if (updateDto.customerSectorId() == null) {
            customer.setCustomerSector(null);
        }

        if (updateDto.countryId() == null) {
            customer.setCountry(null);
        }

        if (updateDto.provinceId() == null) {
            customer.setProvince(null);
        }

        if (updateDto.districtId() == null) {
            customer.setDistrict(null);
        }

        if (updateDto.communeId() == null) {
            customer.setCommune(null);
        }

        if (updateDto.villageId() == null) {
            customer.setVillage(null);
        }

        return customer;
    }

    public void createValidation(Headers headers, CustomerCreateDto createDto) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (Strings.isNotBlank(createDto.accountNumber())){

            if (createDto.accountNumber().trim().replace(" ", "").length() != 6){

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ACCOUNT_NUMBER_MUSE_BE_6_CHARACTERS") + " :(" + createDto.accountNumber() + ").";
            }
            else {

                Customer customer = customerRepository.findByAccountNumber(createDto.accountNumber());

                if (customer != null){

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ACCOUNT_NUMBER_ALREADY_EXIST") + " :(" + createDto.accountNumber() + ").";

                }

            }
        }

        if (!errStatus && (createDto.awardedRequiredStatus() == 1 || createDto.customerStatus() == 2)){

            // CHECK FIELDS REQUIRED
            if (createDto.companyCustomerTypeId() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_TYPE_ID_REQUIRED");
            }
            if (!errStatus && createDto.activeAt() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ACTIVE_AT_REQUIRED");
            }
            if (!errStatus && Strings.isBlank(createDto.firstName())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "FIRST_NAME_REQUIRED");
            }
            if (!errStatus && Strings.isBlank(createDto.lastName())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "LAST_NAME_REQUIRED");
            }
            if (!errStatus && Strings.isBlank(createDto.fullName())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "FULL_NAME_REQUIRED");
            }
            if (!errStatus && Strings.isBlank(createDto.gender())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "GENDER_REQUIRED");
            }
            if (!errStatus && Strings.isBlank(createDto.phoneNumber())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PHONE_NUMBER_REQUIRED");
            }
            if (!errStatus && createDto.countryId() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COUNTRY_ID_REQUIRED");
            }
            if (!errStatus && createDto.provinceId() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PROVINCE_ID_REQUIRED");
            }
            if (!errStatus && createDto.districtId() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DISTRICT_ID_REQUIRED");
            }
            if (!errStatus && createDto.operationBranchId() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "OPERATION_BRANCH_ID_REQUIRED");
            }
            if (!errStatus && Strings.isBlank(createDto.address())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ADDRESS_REQUIRED");
            }
        }

        // CHECK USERNAME EXIST
        if (!errStatus && Strings.isNotBlank(createDto.username())) {
            Customer customerExist = customerRepository.findByUsername(createDto.username().trim());
            if (customerExist != null) {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USERNAME_ALREADY_EXIST") + " :(" + createDto.username() + ").";
            }
        }

        // PASSWORD POLICY
        if (!errStatus && Strings.isNotBlank(createDto.password())) {

            if (!passwordUtil.isValidLength(createDto.password())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_LENGTH_REQUIRED");
            }

            //CHECK PASSWORD NEVER EXPIRE
            if (!errStatus) {

                int passwordNeverExpire = createDto.passwordNeverExpire() != null ? createDto.passwordNeverExpire() : 0;

                if (passwordNeverExpire == 0) {

                    Integer expireInMinutes = createDto.passwordExpireInSecond() != null ? createDto.passwordExpireInSecond() : null;
                    if (expireInMinutes == null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_EXPIRE_IN_REQUIRED");
                    } else if (createDto.passwordExpireInSecond() <= 0) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRE_PASSWORD_EXPIRE_IN_GREATER_THAN_0");
                    }
                }
            }
        }

        if (!errStatus && Strings.isBlank(createDto.username()) && Strings.isNotBlank(createDto.password())) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USERNAME_REQUIRED");
        }

        if (!errStatus && Strings.isNotBlank(createDto.verifyPhoneNumber())) {
            Customer verifyPhoneNumber = customerRepository.findByVerifyPhoneNumber(createDto.verifyPhoneNumber().trim().replace(" ", ""));
            if (verifyPhoneNumber != null) {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "VERIFY_PHONE_NUMBER_ALREADY_EXIST") + " :(" + createDto.verifyPhoneNumber() + ").";
            }
        }

        if (!errStatus && Strings.isNotBlank(createDto.verifyEmail())) {
            Customer verifyEmail = customerRepository.findByVerifyEmail(createDto.verifyEmail().trim().replace(" ", ""));
            if (verifyEmail != null) {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "VERIFY_EMAIL_ALREADY_EXIST") + " :(" + createDto.verifyEmail() + ").";
            }
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public void updateValidation(Headers headers, CustomerUpdateDto updateDto) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Customer customer = customerRepository.findByCustomerId(updateDto.customerId());

        // CHECK USER AUTH ID VALID
        if (customer == null) {

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_NOT_FOUND") + " :(" + updateDto.customerId() + ").";
        }

        if (!errStatus){

            checkCustomerOperationPermission(headers, customer.getCustomerId(), "UPD");

        }

        if (!errStatus && updateDto.awardedRequiredStatus() == 1){

            // CHECK FIELDS REQUIRED
            if (updateDto.companyCustomerTypeId() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_TYPE_ID_REQUIRED");
            }
            if (!errStatus && updateDto.activeAt() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ACTIVE_AT_REQUIRED");
            }
            if (!errStatus && Strings.isBlank(updateDto.firstName())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "FIRST_NAME_REQUIRED");
            }
            if (!errStatus && Strings.isBlank(updateDto.lastName())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "LAST_NAME_REQUIRED");
            }
            if (!errStatus && Strings.isBlank(updateDto.fullName())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "FULL_NAME_REQUIRED");
            }
            if (!errStatus && Strings.isBlank(updateDto.gender())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "GENDER_REQUIRED");
            }
            if (!errStatus && Strings.isBlank(updateDto.phoneNumber())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PHONE_NUMBER_REQUIRED");
            }
            if (!errStatus && updateDto.countryId() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COUNTRY_ID_REQUIRED");
            }
            if (!errStatus && updateDto.provinceId() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PROVINCE_ID_REQUIRED");
            }
            if (!errStatus && updateDto.districtId() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DISTRICT_ID_REQUIRED");
            }
            if (!errStatus && updateDto.operationBranchId() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "OPERATION_BRANCH_ID_REQUIRED");
            }
            if (!errStatus && Strings.isBlank(updateDto.address())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ADDRESS_REQUIRED");
            }
        }

        // CHECK PARENT CUSTOMER ID IS VALID
        if (!errStatus && updateDto.customerId().equals(updateDto.parentCustomerId())) {

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PARENT_CUSTOMER_ID_INVALID") + " :(" + updateDto.customerId() + ").";
        }

        // CHECK USERNAME EXIST
        if (!errStatus && Strings.isNotBlank(updateDto.username())) {
            Customer customerExist = customerRepository.findByUsername(updateDto.username().trim(), updateDto.customerId());
            if (customerExist != null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USERNAME_ALREADY_EXIST") + " :(" + updateDto.username() + ").";
            }
        }

        // PASSWORD POLICY
        if (!errStatus && Strings.isNotBlank(updateDto.password())) {

            if (!passwordUtil.isValidLength(updateDto.password())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_LENGTH_REQUIRED");
            }

            //CHECK PASSWORD NEVER EXPIRE
            if(!errStatus) {

                int passwordNeverExpire = updateDto.passwordNeverExpire() != null ? updateDto.passwordNeverExpire() : 0;

                if (passwordNeverExpire == 0) {

                    Integer expireInMinutes = updateDto.passwordExpireInSecond() != null ? updateDto.passwordExpireInSecond() : null;
                    if (expireInMinutes == null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_EXPIRE_IN_REQUIRED");
                    } else if (updateDto.passwordExpireInSecond() <= 0) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRE_PASSWORD_EXPIRE_IN_GREATER_THAN_0");
                    }
                }
            }
        }

        if (!errStatus && Strings.isNotBlank(updateDto.verifyPhoneNumber())) {
            Customer verifyPhoneNumber = customerRepository.findByVerifyPhoneNumber(updateDto.verifyPhoneNumber().trim().replace(" ", ""), updateDto.customerId());
            if (verifyPhoneNumber != null) {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "VERIFY_PHONE_NUMBER_ALREADY_EXIST") + " :(" + updateDto.verifyPhoneNumber() + ").";
            }
        }

        if (!errStatus && Strings.isNotBlank(updateDto.verifyEmail())) {
            Customer verifyEmail = customerRepository.findByVerifyEmail(updateDto.verifyEmail().trim().replace(" ", ""), updateDto.customerId());
            if (verifyEmail != null) {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "VERIFY_EMAIL_ALREADY_EXIST") + " :(" + updateDto.verifyEmail() + ").";
            }
        }

        if (!errStatus && updateDto.customerFileManagers() != null && !updateDto.customerFileManagers().isEmpty()){

            for (CustomerFileManagerSaveDto customerFileManagerSaveDto : updateDto.customerFileManagers()){

                if (customerFileManagerSaveDto.fileManagerId() == null){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "FILE_MANAGER_ID_REQUIRED");
                }

            }
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public void detailValidation(Headers headers, UUID customerId) {

        checkCustomerOperationPermission(headers, customerId, "DTL");

    }

    public Customer data(Headers headers, Customer customer, Integer updateStatus){

        Customer data = null;

        if (updateStatus == 0) {

            data = new Customer();

            data.setCompany(headers.getCompany());
            data.setSubCompany(headers.getSubCompany());

            data.setCustomerStatus(customer.getCustomerStatus());
            data.setCreatedApproachStatus(customer.getCustomerStatus() == 1 ? 1 : 0);

            data.setAccountNumber(Strings.isNotBlank(customer.getAccountNumber()) ? customer.getAccountNumber().trim().replace(" ", "") : generateAccountNumber());

            // SET DEFAULT ROLE
            List<CustomerSystemRole> customerSystemRoles = new ArrayList<>();
            CompanyCustomerSystemRole companyCustomerSystemRole = companyCustomerSystemRoleRepository.findByCompanyCustomerSystemRoleCodeActive("GENERAL");
            if (companyCustomerSystemRole != null) {

                CustomerSystemRole customerSystemRole = new CustomerSystemRole();
                customerSystemRole.setCustomer(null);
                customerSystemRole.setCompanyCustomerSystemRole(companyCustomerSystemRole);

                customerSystemRoles.add(customerSystemRole);
            }
            data.setCustomerSystemRoles(customerSystemRoles);

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());

        } else {

            data = customerRepository.findByCustomerId(customer.getCustomerId());

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        if (Strings.isNotBlank(customer.getPassword()) && !customer.getPassword().equals(customer.getAuthPassword())) {

            data.setPassword(Strings.isNotBlank(customer.getPassword()) ? passwordEncoder.encode(customer.getPassword()) : null);
            data.setSecretPassword(Strings.isNotBlank(customer.getPassword()) ? customer.getPassword().strAccept(250) : null);

            if (updateStatus == 1) {
                data.setLastChangePasswordAt(headers.getOperatedAt());
            }
        }

        if (data.getCustomerId() == null || Strings.isBlank(data.getUsername())) {
            data.setUsername(Strings.isNotBlank(customer.getUsername()) ? customer.getUsername().replace(" ", "").strAccept(36).trim().toLowerCase() : null);
        }

        data.setCustomerCategory(customer.getCustomerCategory());
        data.setCompanyCustomerType(customer.getCompanyCustomerType());
        data.setCustomerSector(customer.getCustomerSector());
        data.setCustomerName(customer.getCustomerName());
        data.setFirstName(customer.getFirstName().strAccept(36));
        data.setLastName(customer.getLastName().strAccept(36));
        data.setFullName(customer.getFullName().strAccept(120));
        data.setGender(customer.getGender());
        data.setPhoneNumber(Strings.isNotBlank(customer.getPhoneNumber()) ? customer.getPhoneNumber().replace(" ", "").strAccept(50) : null);
        data.setEmail(Strings.isNotBlank(customer.getEmail()) ? customer.getEmail().replace(" ", "").strAccept(100) : null);
        data.setFaxNumber(Strings.isNotBlank(customer.getFaxNumber()) ? customer.getFaxNumber().replace(" ", "").strAccept(50) : null);
        data.setAddress(customer.getAddress().strAccept(250));
        data.setCountry(customer.getCountry());
        data.setProvince(customer.getProvince());
        data.setDistrict(customer.getDistrict());
        data.setCommune(customer.getCommune());
        data.setVillage(customer.getVillage());

        data.setMapLatitude(customer.getMapLatitude());
        data.setMapLongitude(customer.getMapLongitude());
        data.setPostalCode(customer.getPostalCode());

        data.setInvoicingVatTin(customer.getInvoicingVatTin().strAccept(30));
        data.setInvoicingCustomerNameNative(customer.getInvoicingCustomerNameNative().strAccept(100));
        data.setInvoicingCustomerNameEn(customer.getInvoicingCustomerNameEn().strAccept(100));
        data.setInvoicingTelephone(customer.getInvoicingTelephone().strAccept(100));
        data.setPhoneNumber(customer.getPhoneNumber().strAccept(100));
        data.setEmail(customer.getEmail().strAccept(100));
        data.setInvoicingAddressNative(customer.getInvoicingAddressNative().strAccept(250));
        data.setInvoicingAddressEn(customer.getInvoicingAddressEn().strAccept(250));


        data.setForceChangePassword(customer.getForceChangePassword() != null ? customer.getForceChangePassword() : 0);
        data.setAllowChangePassword(customer.getAllowChangePassword() != null ? customer.getAllowChangePassword() : 0 );
        data.setPasswordExpireAt(customer.getPasswordExpireAt());
        data.setPasswordExpireInSecond(customer.getPasswordExpireInSecond());

        if (updateStatus == 0){
            if (Strings.isNotBlank(customer.getVerifyEmail())) {
                data.setVerifyEmail(customer.getVerifyEmail().replace(" ", "").strAccept(100));
                data.setVerifyEmailAt(headers.getOperatedAt());
            }
            if (Strings.isNotBlank(customer.getVerifyPhoneNumber())) {
                data.setVerifyPhoneNumber(customer.getVerifyPhoneNumber().replace(" ", "").strAccept(50));
                data.setVerifyPhoneNumberAt(headers.getOperatedAt());
            }

        }
        else {
            if (Strings.isNotBlank(customer.getVerifyEmail())) {
                if (Strings.isBlank(data.getVerifyEmail())) {
                    data.setVerifyEmail(customer.getVerifyEmail().trim().replace(" ", "").strAccept(100));
                    data.setVerifyEmailAt(headers.getOperatedAt());
                }
                else {
                    if (!data.getVerifyEmail().equals(customer.getVerifyEmail())){
                        data.setVerifyEmail(customer.getVerifyEmail().trim().replace(" ", "").strAccept(100));
                        data.setVerifyEmailAt(headers.getOperatedAt());
                    }
                }
            }
            else {
                data.setVerifyEmail(null);
            }

            if (Strings.isNotBlank(customer.getVerifyPhoneNumber())) {
                if (Strings.isBlank(data.getVerifyPhoneNumber())) {
                    data.setVerifyPhoneNumber(customer.getVerifyPhoneNumber().trim().replace(" ", "").strAccept(50));
                    data.setVerifyPhoneNumberAt(headers.getOperatedAt());
                }
                else {
                    if (!data.getVerifyPhoneNumber().equals(customer.getVerifyPhoneNumber())){
                        data.setVerifyPhoneNumber(customer.getVerifyPhoneNumber().trim().replace(" ", "").strAccept(50));
                        data.setVerifyPhoneNumberAt(headers.getOperatedAt());
                    }
                }
            }
            else {
                data.setVerifyPhoneNumber(null);
            }
        }

        data.setPodAtBranchStatus(customer.getPodAtBranchStatus() != null ? customer.getPodAtBranchStatus() : 0);

        data.setBranch(customer.getBranch());
        data.setOperationBranch(customer.getOperationBranch());

        if (authorityUtil.verify(headers, List.of("APCCSM"), 0)) {
            data.setParentCustomer(customer.getParentCustomer());
            data.setCompanyCustomerPlatform(customer.getCompanyCustomerPlatform());
        }

        data.setSalesmanTeam(customer.getSalesmanTeam());

        // END DOCUMENT
        data.setRemarkDescription(customer.getRemarkDescription().strAccept(1000));

        data.setActiveAt(customer.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), customer.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(customer.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), customer.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(customer.getEnableStatus() != null ? customer.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


