package com.backend.tl1system_fwf_logistics_spring.app.salesman.util;

import com.backend.tl1system_fwf_logistics_spring.app.salesTeam.util.SalesTeamUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.repository.SalesmanRepository;

import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanType.model.SalesmanType;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanType.repository.SalesmanTypeRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.*;

import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Component
@ExtensionMethod(Extension.class)
@Slf4j
public class SalesmanUtil {

    private SqlUtil sqlUtil;
    private MsgLocaleUtil msgLocaleUtil;
    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SalesmanRepository salesmanRepository;
    private final SalesmanMapStruct salesmanMapStruct;
    private UserAuthUtil userAuthUtil;

    public SalesmanUtil(SalesmanMapStruct salesmanMapStruct) {
        this.salesmanMapStruct = salesmanMapStruct;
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
    public void setSalesmanRepository(SalesmanRepository salesmanRepository) {
        this.salesmanRepository = salesmanRepository;
    }

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setUserAuthUtil(UserAuthUtil userAuthUtil) {
        this.userAuthUtil = userAuthUtil;
    }

    private String generateAccountNumber() {

        int accountNumber;

        do {

            accountNumber = new Random().nextInt(100001, 999999);

        } while (sqlUtil.findRecordExistString("salesman", "account_number", Integer.toString(accountNumber)));

        return String.valueOf(accountNumber);
    }

    private List<String> listingDefaultFields(Headers headers) {

        List<String> fields = new ArrayList<>();

        fields.add("slm.salesman_id");
        fields.add("slm.account_number");

        return fields;
    }

    private List<String> listingAllFields(Headers headers) {

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }


    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, SalesmanFilterDto filterDto) {

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("subCompanyIds", filterDto != null && filterDto.subCompanyIds() != null ? filterDto.subCompanyIds() : new ArrayList<>());
        filter.put("salesTeamIds", filterDto != null && filterDto.salesTeamIds() != null ? filterDto.salesTeamIds() : new ArrayList<>());
        filter.put("salesmanTypeIds", filterDto != null && filterDto.salesmanTypeIds() != null ? filterDto.salesmanTypeIds() : new ArrayList<>());
        filter.put("accountNumbers", filterDto != null && filterDto.accountNumbers() != null ? filterDto.accountNumbers() : new ArrayList<>());
        filter.put("userAuthIds", filterDto != null && filterDto.userAuthIds() != null ? filterDto.userAuthIds() : new ArrayList<>());
        filter.put("inAuthStatus", filterDto != null ? filterDto.inAuthStatus() : null);
        filter.put("excludeSalesmanIds", filterDto != null && filterDto.excludeSalesmanIds() != null ? filterDto.excludeSalesmanIds() : new ArrayList<>());
        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 251) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    public List<String> generateListingFields(Headers headers, List<String> requestFields, List<Map<String, String>> sorting, Integer convertTimezoneStatus) {

        List<String> fields = new ArrayList<>();
        List<String> fieldGenerated = new ArrayList<>();

        // Default Field
        fields = listingDefaultFields(headers);

        if (requestFields != null) {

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

                        case "userAuth":
                        case "username":
                        case "fullName":
                            fields.add("uau.user_auth_id");
                            fields.add("uau.username");
                            fields.add("uau.first_name");
                            fields.add("uau.last_name");
                            fields.add("uau.full_name");
                            fields.add("uau.gender");
                            fields.add("uau.contact_phone");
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

                        case "salesmanType":
                            fields.add("slmt.salesman_type_id");
                            fields.add("slmt.salesman_type_code");
                            fields.add("COALESCE(slmtt.salesman_type_title, slmt.salesman_type_title) as salesman_type_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when slm.active_at <= now() and (slm.expire_at > now() or slm.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("slm.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(slm.created_by) as slm_created_by");
                            fields.add("(slmcrb.username) as slm_created_by_username");
                            fields.add("(slmcrb.full_name) as slm_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((slm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as slm_created_at");
                            }
                            else {
                                fields.add("(slm.created_at) as slm_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(slm.created_by) as slm_created_by");
                            fields.add("(slmcrb.username) as slm_created_by_username");
                            fields.add("(slmcrb.full_name) as slm_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((slm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as slm_created_at");
                            }
                            else {
                                fields.add("(slm.created_at) as slm_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(slm.updated_by) as slm_updated_by");
                            fields.add("(slmupb.username) as slm_updated_by_username");
                            fields.add("(slmupb.full_name) as slm_updated_by_full_name");
                            fields.add("(slm.updated_at) as slm_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(slm.updated_by) as slm_updated_by");
                            fields.add("(slmupb.username) as slm_updated_by_username");
                            fields.add("(slmupb.full_name) as slm_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(slm.updated_at) as slm_updated_at");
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


    public List<Map<String, String>> generateListingSorting(List<Map<String, String>> sorting) {

        List<Map<String, String>> sortFields = new ArrayList<>();

        if (sorting != null) {

            for (Map<String, String> sort : sorting) {

                switch (sort.get("field")) {

                    case "accountNumber":
                        sort.put("field", "slm.account_number");
                        sortFields.add(sort);
                        break;

                    case "username":
                        sort.put("field", "uau.username");
                        sortFields.add(sort);
                        break;

                    case "fullName":
                        sort.put("field", "uau.full_name");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "slm.created_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }

    public Map<String, Object> getSelectionBySalesmanId(Headers headers, UUID salesmanId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("salesman as slm");

        sql.WHERE("slm.salesman_id" + appUtil.uuidToStringWithQuote(salesmanId));
        sql.WHERE("slm.deleted_status = 0");

        sql.SELECT("slm.salesman_id");
        sql.SELECT("slm.account_number");
        sql.SELECT("slm.user_auth_id");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("salesmanId", appUtil.hasColumn(rs, "salesman_id"));
            objMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
            objMap.put("userAuth", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "user_auth_id"), false));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "SALESMAN_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public Salesman salesmanCreateDtoToSalesman(SalesmanCreateDto createDto) {

        return salesmanMapStruct.salesmanCreateDtoToSalesman(createDto);

    }

    public Salesman salesmanUpdateDtoToSalesman(SalesmanUpdateDto updateDto){

        return salesmanMapStruct.salesmanUpdateDtoToSalesman(updateDto);
    }

    public void createValidation(Headers headers, SalesmanCreateDto salesmanCreateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        // CHECK USER AUTH ID

        if (salesmanCreateDto.userAuthId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USER_AUTH_ID_REQUIRED");
        }

        // CHECK USER AUTH EXIST
        if (!errStatus) {

            Salesman userAuthExist = salesmanRepository.findByUserAuthId(salesmanCreateDto.userAuthId());

            if (userAuthExist != null) {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USER_AUTH_ALREADY_EXIST") + " :(" + userAuthExist.getUserAuth().getUsername() + ").";
            }
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public void updateValidation(Headers headers, SalesmanUpdateDto salesmanUpdateDto) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Salesman salesman = salesmanRepository.findBySalesmanId(salesmanUpdateDto.salesmanId());

        // CHECK SALESMAN ID VALID
        if (salesman == null) {

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SALESMAN_ID_NOT_FOUND") + " :(" + salesmanUpdateDto.salesmanId() + ").";
        }

        // CHECK USER AUTH ID
        if (salesmanUpdateDto.userAuthId() == null) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USER_AUTH_ID_REQUIRED");

        }

        // CHECK USER AUTH EXIST
        if (!errStatus) {

            Salesman userAuthExist = salesmanRepository.findByUserAuthId(salesmanUpdateDto.userAuthId(), salesmanUpdateDto.salesmanId());

            if (userAuthExist != null) {

                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USER_AUTH_ALREADY_EXIST") + " :(" + userAuthExist.getUserAuth().getUsername() + ").";
            }
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);

        }
    }

    public Salesman data(Headers headers, Salesman salesman, Integer updateStatus) {

        Salesman data;

        if (updateStatus == 0) {

            data = new Salesman();

            data.setCompany(headers.getCompany());
            data.setSubCompany(headers.getSubCompany());

            data.setAccountNumber(generateAccountNumber());
            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {

            data = salesmanRepository.findBySalesmanId(salesman.getSalesmanId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setSalesmanType(salesman.getSalesmanType());
        data.setUserAuth(salesman.getUserAuth());

        data.setActiveAt(salesman.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), salesman.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(salesman.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), salesman.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(salesman.getEnableStatus() != null ? salesman.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}
