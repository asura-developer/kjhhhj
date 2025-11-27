package com.backend.tl1system_fwf_logistics_spring.app.branch.util;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.branch.repository.BranchRepository;
import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model.BranchCurrency;
import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model.BranchCurrencySaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.repository.BranchCurrencyRepository;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.model.BranchPaymentGateway;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.model.BranchPaymentGatewaySaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.repository.BranchPaymentGatewayRepository;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.model.BranchPaymentMethod;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.model.BranchPaymentMethodSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.repository.BranchPaymentMethodRepository;
import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentGateway.model.CompanyPaymentGateway;
import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentGateway.repository.CompanyPaymentGatewayRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.model.CompanyPaymentMethod;
import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.repository.CompanyPaymentMethodRepository;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.currency.model.Currency;
import com.backend.tl1system_fwf_logistics_spring.app.currency.repository.CurrencyRepository;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.util.SubCompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.village.util.VillageUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import lombok.experimental.ExtensionMethod;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
@ExtensionMethod({Extension.class})
public class BranchUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private BranchRepository branchRepository;
    private BranchCurrencyRepository branchCurrencyRepository;
    private CurrencyRepository currencyRepository;
    private BranchPaymentMethodRepository branchPaymentMethodRepository;
    private CompanyPaymentMethodRepository companyPaymentMethodRepository;
    private BranchPaymentGatewayRepository branchPaymentGatewayRepository;
    private CompanyPaymentGatewayRepository companyPaymentGatewayRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private BranchMapStruct branchMapStruct;
    private SubCompanyUtil subCompanyUtil;
    private CountryUtil countryUtil;
    private ProvinceUtil provinceUtil;
    private DistrictUtil districtUtil;
    private CommuneUtil communeUtil;
    private VillageUtil villageUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Autowired
    public void setBranchRepository(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    @Autowired
    public void setBranchCurrencyRepository(BranchCurrencyRepository branchCurrencyRepository) {
        this.branchCurrencyRepository = branchCurrencyRepository;
    }
    @Autowired
    public void setCurrencyRepository(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    @Autowired
    public void setBranchPaymentMethodRepository(BranchPaymentMethodRepository branchPaymentMethodRepository) {
        this.branchPaymentMethodRepository = branchPaymentMethodRepository;
    }

    @Autowired
    public void setBranchPaymentGatewayRepository(BranchPaymentGatewayRepository branchPaymentGatewayRepository) {
        this.branchPaymentGatewayRepository = branchPaymentGatewayRepository;
    }

    @Autowired
    public void setCompanyPaymentMethodRepository(CompanyPaymentMethodRepository companyPaymentMethodRepository) {
        this.companyPaymentMethodRepository = companyPaymentMethodRepository;
    }

    @Autowired
    public void setCompanyPaymentGatewayRepository(CompanyPaymentGatewayRepository companyPaymentGatewayRepository) {
        this.companyPaymentGatewayRepository = companyPaymentGatewayRepository;
    }

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setBranchMapStruct(BranchMapStruct branchMapStruct) {
        this.branchMapStruct = branchMapStruct;
    }
    @Autowired
    public void setSubCompanyUtil(SubCompanyUtil subCompanyUtil) {
        this.subCompanyUtil = subCompanyUtil;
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

    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("brn.branch_id");
        fields.add("brn.branch_code");
        fields.add("COALESCE(brnt.branch_title, brn.branch_title) as branch_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, BranchFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("subCompanyIds", filterDto != null && filterDto.subCompanyIds() != null ? filterDto.subCompanyIds() : new ArrayList<>());
        filter.put("companyBranchTypeIds", filterDto != null && filterDto.companyBranchTypeIds() != null ? filterDto.companyBranchTypeIds() : new ArrayList<>());
        filter.put("branchCodes", filterDto != null && filterDto.branchCodes() != null ? filterDto.branchCodes() : new ArrayList<>());
        filter.put("branchTitle", filterDto != null ? filterDto.branchTitle(): null);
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

                        case "companyBranchType":
                        case "branchTypeTitle":
                            fields.add("cbt.company_branch_type_id");
                            fields.add("cbt.company_branch_type_code");
                            fields.add("COALESCE(cbtt.branch_type_title, cbt.branch_type_title) as branch_type_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when brn.active_at <= now() and (brn.expire_at > now() or brn.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("brn.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(brn.created_by) as brn_created_by");
                            fields.add("(brncrb.username) as brn_created_by_username");
                            fields.add("(brncrb.full_name) as brn_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((brn.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as brn_created_at");
                            }
                            else {
                                fields.add("(brn.created_at) as brn_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(brn.created_by) as brn_created_by");
                            fields.add("(brncrb.username) as brn_created_by_username");
                            fields.add("(brncrb.full_name) as brn_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((brn.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as brn_created_at");
                            }
                            else {
                                fields.add("(brn.created_at) as brn_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(brn.updated_by) as brn_updated_by");
                            fields.add("(brnupb.username) as brn_updated_by_username");
                            fields.add("(brnupb.full_name) as brn_updated_by_full_name");
                            fields.add("(brn.updated_at) as brn_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(brn.updated_by) as brn_updated_by");
                            fields.add("(brnupb.username) as brn_updated_by_username");
                            fields.add("(brnupb.full_name) as brn_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(brn.updated_at) as brn_updated_at");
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

                    case "branchCode":
                        sort.put("field", "brn.branch_code");
                        sortFields.add(sort);
                        break;

                    case "branchTitle":
                        sort.put("field", "branch_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "brn.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "brn.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "brn.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "brn.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }

    public Map<String, Object> getSelectionByBranchId(Headers headers, UUID branchId, Boolean isCheckedExist) {

        String sql = new SQL() {{

            FROM("branch as brn");

            LEFT_OUTER_JOIN("branch_title as brnt on brnt.branch_id = brn.branch_id and brnt.lang = '"+ headers.getLanguage() +"' and brnt.enable_status = 1 and brnt.deleted_status = 0");

            WHERE("brn.branch_id" + appUtil.uuidToStringWithQuote(branchId));

            AND();
            WHERE("brn.deleted_status = 0");

            SELECT("brn.branch_id");
            SELECT("brn.branch_code");
            SELECT("COALESCE(brnt.branch_title, brn.branch_title) as branch_title_lang");
            SELECT("brn.timezone");

        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {
            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("branchId", appUtil.hasColumn(rs, "branch_id"));
            objMap.put("branchCode", appUtil.hasColumn(rs, "branch_code"));
            objMap.put("branchTitle", appUtil.hasColumn(rs, "branch_title_lang"));
            objMap.put("timezone", appUtil.hasColumn(rs, "timezone"));
            return objMap;
        };
        try {

            return jdbcTemplate.queryForObject(sql, mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public Map<String, Object> getSelectionWithLocationByBranchId(Headers headers, UUID branchId, Boolean isCheckedExist) {

        String sql = new SQL() {{

            FROM("branch as brn");

            LEFT_OUTER_JOIN("branch_title as brnt on brnt.branch_id = brn.branch_id and brnt.lang = '"+ headers.getLanguage() +"' and brnt.enable_status = 1 and brnt.deleted_status = 0");

            WHERE("brn.branch_id" + appUtil.uuidToStringWithQuote(branchId));

            AND();
            WHERE("brn.deleted_status = 0");

            SELECT("brn.branch_id");
            SELECT("brn.branch_code");
            SELECT("COALESCE(brnt.branch_title, brn.branch_title) as branch_title_lang");
            SELECT("brn.timezone");
            SELECT("brn.country_id");
            SELECT("brn.province_id");
            SELECT("brn.district_id");
            SELECT("brn.commune_id");
            SELECT("brn.village_id");

        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {
            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("branchId", appUtil.hasColumn(rs, "branch_id"));
            objMap.put("branchCode", appUtil.hasColumn(rs, "branch_code"));
            objMap.put("branchTitle", appUtil.hasColumn(rs, "branch_title_lang"));
            objMap.put("timezone", appUtil.hasColumn(rs, "timezone"));
            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "province_id"), false));
            objMap.put("district", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "district_id"), false));
            objMap.put("commune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "commune_id"), false));
            objMap.put("village", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "village_id"), false));
            return objMap;
        };
        try {

            return jdbcTemplate.queryForObject(sql, mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public Map<String, Object> getSelectionWithCompanyByBranchId(Headers headers, UUID branchId, Boolean isCheckedExist) {
        String sql = new SQL() {{

            FROM("branch as brn");

            LEFT_OUTER_JOIN("branch_title as brnt on brnt.branch_id = brn.branch_id and brnt.lang = '"+ headers.getLanguage() +"' and brnt.enable_status = 1 and brnt.deleted_status = 0");

            WHERE("brn.branch_id" + appUtil.uuidToStringWithQuote(branchId));

            AND();
            WHERE("brn.deleted_status = 0");

            SELECT("brn.branch_id");
            SELECT("brn.branch_code");
            SELECT("COALESCE(brnt.branch_title, brn.branch_title) as branch_title_lang");
            SELECT("brn.timezone");
            SELECT("brn.sub_company_id");

        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {
            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("branchId", appUtil.hasColumn(rs, "branch_id"));
            objMap.put("branchCode", appUtil.hasColumn(rs, "branch_code"));
            objMap.put("branchTitle", appUtil.hasColumn(rs, "branch_title_lang"));
            objMap.put("timezone", appUtil.hasColumn(rs, "timezone"));
            objMap.put("subCompany", subCompanyUtil.getSelectionBySubCompanyId(headers, (UUID) appUtil.hasColumn(rs, "sub_company_id"), false));
            return objMap;
        };
        try {

            return jdbcTemplate.queryForObject(sql, mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public Branch branchCreateDtoToBranch(BranchCreateDto createDto){

        Branch branch = branchMapStruct.branchCreateDtoToBranch(createDto);

        if (createDto.subCompanyId() == null) {
            branch.setSubCompany(null);
        }

        if (createDto.companyBranchTypeId() == null) {
            branch.setCompanyBranchType(null);
        }

        if (createDto.branchImageId() == null) {
            branch.setBranchImage(null);
        }

        if (createDto.countryId() == null) {
            branch.setCountry(null);
        }

        if (createDto.provinceId() == null) {
            branch.setProvince(null);
        }

        if (createDto.districtId() == null) {
            branch.setDistrict(null);
        }

        if (createDto.communeId() == null) {
            branch.setCommune(null);
        }
        if (createDto.villageId() == null) {
            branch.setVillage(null);
        }

        branch.setBranchCurrencies(branch.getBranchCurrencies() != null ? branch.getBranchCurrencies() : new ArrayList<>());
        branch.setDeletedBranchCurrencyIds(new ArrayList<>());

        branch.setBranchPaymentMethods(branch.getBranchPaymentMethods() != null ? branch.getBranchPaymentMethods() : new ArrayList<>());
        branch.setDeletedBranchPaymentMethodIds(new ArrayList<>());

        branch.setBranchPaymentGateways(branch.getBranchPaymentGateways() != null ? branch.getBranchPaymentGateways() : new ArrayList<>());
        branch.setDeletedBranchPaymentGatewayIds(new ArrayList<>());

        return branch;
    }

    public Branch branchUpdateDtoToBranch(BranchUpdateDto updateDto){

        Branch branch = branchMapStruct.branchUpdateDtoToBranch(updateDto);

        if (updateDto.subCompanyId() == null) {
            branch.setSubCompany(null);
        }

        if (updateDto.companyBranchTypeId() == null) {
            branch.setCompanyBranchType(null);
        }

        if (updateDto.branchImageId() == null) {
            branch.setBranchImage(null);
        }

        if (updateDto.countryId() == null) {
            branch.setCountry(null);
        }

        if (updateDto.provinceId() == null) {
            branch.setProvince(null);
        }

        if (updateDto.districtId() == null) {
            branch.setDistrict(null);
        }

        if (updateDto.communeId() == null) {
            branch.setCommune(null);
        }
        if (updateDto.villageId() == null) {
            branch.setVillage(null);
        }

        branch.setBranchCurrencies(branch.getBranchCurrencies() != null ? branch.getBranchCurrencies() : new ArrayList<>());
        branch.setDeletedBranchCurrencyIds(branch.getDeletedBranchCurrencyIds() != null ? branch.getDeletedBranchCurrencyIds() : new ArrayList<>());

        branch.setBranchPaymentMethods(branch.getBranchPaymentMethods() != null ? branch.getBranchPaymentMethods() : new ArrayList<>());
        branch.setDeletedBranchPaymentMethodIds(branch.getDeletedBranchPaymentMethodIds() != null ? branch.getDeletedBranchPaymentMethodIds() : new ArrayList<>());

        branch.setBranchPaymentGateways(branch.getBranchPaymentGateways() != null ? branch.getBranchPaymentGateways() : new ArrayList<>());
        branch.setDeletedBranchPaymentGatewayIds(branch.getDeletedBranchPaymentGatewayIds() != null ? branch.getDeletedBranchPaymentGatewayIds() : new ArrayList<>());

        return branch;
    }

    public void createValidation(Headers headers, BranchCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        int countBranchCurrencyPrimaryStatus = 0;
        int countBranchPaymentMethodPrimaryStatus = 0;
        int countBranchPaymentGatewayPrimaryStatus = 0;

        // BRANCH CODE FORMAT

        // BRANCH CODE
        Branch branch = branchRepository.findByBranchCode(createDto.branchCode().trim());
        if(!errStatus && branch != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "BRANCH_CODE_ALREADY_EXIST") + " :(" + createDto.branchCode() + ").";
        }

        // CHECK COMPANY CURRENCY ID VALID
        if (createDto.branchCurrencies() != null && !createDto.branchCurrencies().isEmpty()) {
            for (BranchCurrencySaveDto branchCurrencyDto : createDto.branchCurrencies()) {

                countBranchCurrencyPrimaryStatus = branchCurrencyDto.primaryStatus() == 1 ? countBranchCurrencyPrimaryStatus + 1 : countBranchCurrencyPrimaryStatus;

                if (!errStatus && branchCurrencyDto.currencyId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_CURRENCY_ID_REQUIRED");
                }

                Currency currency = currencyRepository.findByCurrencyIdActive(branchCurrencyDto.currencyId());

                if (!errStatus && currency == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_CURRENCY_ID_NOT_FOUND") + " :(" + branchCurrencyDto.currencyId() + ").";
                }
            }
        }

        // CHECK COMPANY PAYMENT METHOD ID VALID
        if (createDto.branchPaymentMethods() != null && !createDto.branchPaymentMethods().isEmpty()) {
            for (BranchPaymentMethodSaveDto branchPaymentMethodDto : createDto.branchPaymentMethods()) {

                countBranchPaymentMethodPrimaryStatus = branchPaymentMethodDto.primaryStatus() == 1 ? countBranchPaymentMethodPrimaryStatus + 1 : countBranchPaymentMethodPrimaryStatus;

                if (!errStatus && branchPaymentMethodDto.companyPaymentMethodId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_PAYMENT_METHOD_ID_REQUIRED");
                }

                CompanyPaymentMethod companyPaymentMethod = companyPaymentMethodRepository.findByCompanyPaymentMethodIdActive(branchPaymentMethodDto.companyPaymentMethodId());

                if (!errStatus && companyPaymentMethod == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_PAYMENT_METHOD_ID_NOT_FOUND") + " :(" + branchPaymentMethodDto.companyPaymentMethodId() + ").";
                }
            }
        }

        // CHECK COMPANY PAYMENT GATEWAY ID VALID
        if (createDto.branchPaymentGateways() != null && !createDto.branchPaymentGateways().isEmpty()) {
            for (BranchPaymentGatewaySaveDto branchPaymentGatewayDto : createDto.branchPaymentGateways()) {

                countBranchPaymentGatewayPrimaryStatus = branchPaymentGatewayDto.primaryStatus() == 1 ? countBranchPaymentGatewayPrimaryStatus + 1 : countBranchPaymentGatewayPrimaryStatus;

                if (!errStatus && branchPaymentGatewayDto.companyPaymentGatewayId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_PAYMENT_GATEWAY_ID_REQUIRED");
                }

                CompanyPaymentGateway companyPaymentGateway = companyPaymentGatewayRepository.findByCompanyPaymentGatewayIdActive(branchPaymentGatewayDto.companyPaymentGatewayId());

                if (!errStatus && companyPaymentGateway == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_PAYMENT_GATEWAY_ID_NOT_FOUND") + " :(" + branchPaymentGatewayDto.companyPaymentGatewayId() + ").";
                }
            }
        }

        if (!errStatus && (countBranchCurrencyPrimaryStatus > 1 || countBranchPaymentMethodPrimaryStatus > 1 || countBranchPaymentGatewayPrimaryStatus > 1)){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PRIMARY_ALLOW_ONLY_1");
        }

        if (!errStatus && (countBranchCurrencyPrimaryStatus == 0 || countBranchPaymentMethodPrimaryStatus == 0 || countBranchPaymentGatewayPrimaryStatus == 0)){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PRIMARY_REQUIRED");
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public void updateValidation(Headers headers, BranchUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        int countBranchCurrencyPrimaryStatus = 0;
        int countBranchPaymentMethodPrimaryStatus = 0;
        int countBranchPaymentGatewayPrimaryStatus = 0;

        Branch branch = branchRepository.findByBranchId(updateDto.branchId());

        // CHECK BRANCH ID VALID
        if(!errStatus && branch == null){

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "BRANCH_ID_NOT_FOUND") + " :(" + updateDto.branchId() + ").";
        }

        // CHECK BRANCH CODE EXIST
        Branch branchCodeExist = branchRepository.findByBranchCode(updateDto.branchCode().trim(), updateDto.branchId());

        if(!errStatus && branchCodeExist != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "BRANCH_CODE_ALREADY_EXIST") + " :(" + updateDto.branchCode() + ").";
        }

        // CHECK COMPANY CURRENCY ID VALID
        if (updateDto.branchCurrencies() != null && !updateDto.branchCurrencies().isEmpty()) {

            for (BranchCurrencySaveDto branchCurrencyDto : updateDto.branchCurrencies()) {

                countBranchCurrencyPrimaryStatus = branchCurrencyDto.primaryStatus() == 1 ? countBranchCurrencyPrimaryStatus + 1 : countBranchCurrencyPrimaryStatus;

                if (!errStatus && branchCurrencyDto.currencyId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_CURRENCY_ID_REQUIRED");
                }

                Currency currency = currencyRepository.findByCurrencyIdActive(branchCurrencyDto.currencyId());

                if (!errStatus && currency == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_CURRENCY_ID_NOT_FOUND") + " :(" + branchCurrencyDto.currencyId() + ").";
                }

                // VERIFY BRANCH AND BRANCH CURRENCY
                if (branchCurrencyDto.branchCurrencyId() != null) {

                    BranchCurrency branchCurrency = branchCurrencyRepository.findByBranchCurrencyId(branchCurrencyDto.branchCurrencyId());

                    if (branchCurrency != null) {

                        if (!errStatus && branch.getBranchId() != branchCurrency.getBranch().getBranchId()) {

                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "BRANCH_CURRENCY_ID_IS_NOT_UNDER_THIS_BRANCH") + " :(" + branchCurrencyDto.branchCurrencyId() + ").";

                        }
                    }
                }
            }
        }

        // CHECK COMPANY PAYMENT METHOD ID VALID
        if (updateDto.branchPaymentMethods() != null && !updateDto.branchPaymentMethods().isEmpty()) {

            for (BranchPaymentMethodSaveDto branchPaymentMethodDto : updateDto.branchPaymentMethods()) {

                countBranchPaymentMethodPrimaryStatus = branchPaymentMethodDto.primaryStatus() == 1 ? countBranchPaymentMethodPrimaryStatus + 1 : countBranchPaymentMethodPrimaryStatus;

                if (!errStatus && branchPaymentMethodDto.companyPaymentMethodId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_PAYMENT_METHOD_ID_REQUIRED");
                }

                CompanyPaymentMethod companyPaymentMethod = companyPaymentMethodRepository.findByCompanyPaymentMethodIdActive(branchPaymentMethodDto.companyPaymentMethodId());

                if (!errStatus && companyPaymentMethod == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_PAYMENT_METHOD_ID_NOT_FOUND") + " :(" + branchPaymentMethodDto.companyPaymentMethodId() + ").";
                }

                // VERIFY BRANCH AND BRANCH PAYMENT METHOD
                if (branchPaymentMethodDto.branchPaymentMethodId() != null) {

                    BranchPaymentMethod branchPaymentMethod = branchPaymentMethodRepository.findByBranchPaymentMethodId(branchPaymentMethodDto.branchPaymentMethodId());

                    if (branchPaymentMethod != null) {

                        if (!errStatus && branch.getBranchId() != branchPaymentMethod.getBranch().getBranchId()) {

                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "BRANCH_PAYMENT_METHOD_ID_IS_NOT_UNDER_THIS_BRANCH") + " :(" + branchPaymentMethodDto.branchPaymentMethodId() + ").";

                        }
                    }
                }
            }
        }

        // CHECK COMPANY PAYMENT GATEWAY ID VALID
        if (updateDto.branchPaymentGateways() != null && !updateDto.branchPaymentGateways().isEmpty()) {

            for (BranchPaymentGatewaySaveDto branchPaymentGatewayDto : updateDto.branchPaymentGateways()) {

                countBranchPaymentGatewayPrimaryStatus = branchPaymentGatewayDto.primaryStatus() == 1 ? countBranchPaymentGatewayPrimaryStatus + 1 : countBranchPaymentGatewayPrimaryStatus;

                if (!errStatus && branchPaymentGatewayDto.companyPaymentGatewayId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_PAYMENT_GATEWAY_ID_REQUIRED");
                }

                CompanyPaymentGateway companyPaymentGateway = companyPaymentGatewayRepository.findByCompanyPaymentGatewayIdActive(branchPaymentGatewayDto.companyPaymentGatewayId());

                if (!errStatus && companyPaymentGateway == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_PAYMENT_GATEWAY_ID_NOT_FOUND") + " :(" + branchPaymentGatewayDto.companyPaymentGatewayId() + ").";
                }

                // VERIFY BRANCH AND BRANCH PAYMENT METHOD
                if (branchPaymentGatewayDto.branchPaymentGatewayId() != null) {

                    BranchPaymentGateway branchPaymentGateway = branchPaymentGatewayRepository.findByBranchPaymentGatewayId(branchPaymentGatewayDto.branchPaymentGatewayId());

                    if (branchPaymentGateway != null) {

                        if (!errStatus && branch.getBranchId() != branchPaymentGateway.getBranch().getBranchId()) {

                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "BRANCH_PAYMENT_GATEWAY_ID_IS_NOT_UNDER_THIS_BRANCH") + " :(" + branchPaymentGatewayDto.branchPaymentGatewayId() + ").";
                        }
                    }
                }
            }
        }

        // VERIFY BRANCH CURRENCY DELETE
        if (updateDto.deletedBranchCurrencyIds() != null && !updateDto.deletedBranchCurrencyIds().isEmpty()){

            for (UUID deletedBranchCurrencyId : updateDto.deletedBranchCurrencyIds()){

                BranchCurrency branchCurrency = branchCurrencyRepository.findByBranchCurrencyId(deletedBranchCurrencyId);

                if (branchCurrency != null) {

                    if (!errStatus && branch.getBranchId() != branchCurrency.getBranch().getBranchId()) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DELETED_BRANCH_CURRENCY_ID_IS_NOT_UNDER_THIS_BRANCH") + " :(" + deletedBranchCurrencyId + ").";

                    }
                }
            }
        }

        // VERIFY BRANCH PAYMENT METHOD DELETE
        if (updateDto.deletedBranchPaymentMethodIds() != null && !updateDto.deletedBranchPaymentMethodIds().isEmpty()){

            for (UUID deletedBranchPaymentMethodId : updateDto.deletedBranchPaymentMethodIds()){

                BranchPaymentMethod branchPaymentMethod = branchPaymentMethodRepository.findByBranchPaymentMethodId(deletedBranchPaymentMethodId);

                if (branchPaymentMethod != null) {

                    if (!errStatus && branch.getBranchId() != branchPaymentMethod.getBranch().getBranchId()) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DELETED_BRANCH_PAYMENT_METHOD_ID_IS_NOT_UNDER_THIS_BRANCH") + " :(" + deletedBranchPaymentMethodId + ").";

                    }
                }
            }
        }

        // VERIFY BRANCH PAYMENT GATEWAY DELETE
        if (updateDto.deletedBranchPaymentGatewayIds() != null && !updateDto.deletedBranchPaymentGatewayIds().isEmpty()){

            for (UUID deletedBranchPaymentGatewayId : updateDto.deletedBranchPaymentGatewayIds()){

                BranchPaymentGateway branchPaymentGateway = branchPaymentGatewayRepository.findByBranchPaymentGatewayId(deletedBranchPaymentGatewayId);

                if (branchPaymentGateway != null) {

                    if (!errStatus && branch.getBranchId() != branchPaymentGateway.getBranch().getBranchId()) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DELETED_BRANCH_PAYMENT_GATEWAY_ID_IS_NOT_UNDER_THIS_BRANCH") + " :(" + deletedBranchPaymentGatewayId + ").";

                    }
                }
            }
        }

        if (!errStatus && (countBranchCurrencyPrimaryStatus > 1 || countBranchPaymentMethodPrimaryStatus > 1 || countBranchPaymentGatewayPrimaryStatus > 1)){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PRIMARY_ALLOW_ONLY_1");
        }

        if (!errStatus && (countBranchCurrencyPrimaryStatus == 0 || countBranchPaymentMethodPrimaryStatus == 0 || countBranchPaymentGatewayPrimaryStatus == 0)){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PRIMARY_REQUIRED");
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }
    }
    public Branch data(Headers headers, Branch branch, Integer updateStatus){

        Branch data;

        if (updateStatus == 0){

            data = new Branch();
            data.setBranchCode(branch.getBranchCode().strAccept(36));
            data.setCompany(headers.getCompany());
            data.setSubCompany(branch.getSubCompany());

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {

            data = branchRepository.findById(branch.getBranchId()).orElseThrow();
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setCompanyBranchType(branch.getCompanyBranchType());
        data.setBranchTitle(branch.getBranchTitle().strAccept(100));
        data.setPostalCode(branch.getPostalCode().strAccept(50));
        data.setCheckPointContactPerson(branch.getCheckPointContactPerson().strAccept(100));
        data.setCheckPointContactPhone(branch.getCheckPointContactPhone().strAccept(100));
        data.setBranchImage(branch.getBranchImage());

        data.setBranchAddress(branch.getBranchAddress().strAccept(250));
        data.setCountry(branch.getCountry());
        data.setProvince(branch.getProvince());
        data.setDistrict(branch.getDistrict());
        data.setCommune(branch.getCommune());
        data.setVillage(branch.getVillage());
        data.setLatitude(branch.getLatitude());
        data.setLongitude(branch.getLongitude());
        data.setTimezone(branch.getTimezone());

        data.setActiveAt(branch.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), branch.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(branch.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), branch.getExpireAt()) : null);
        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(branch.getEnableStatus() != null ? branch.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        // BRANCH CURRENCY DATA
        List<UUID> deletedBranchCurrencyIds = branch.getDeletedBranchCurrencyIds() != null ? appUtil.excludeUUIDBlank(branch.getDeletedBranchCurrencyIds()) : new ArrayList<>();
        List<BranchCurrency> branchCurrencies = branch.getBranchCurrencies() != null ? branch.getBranchCurrencies() : new ArrayList<>();

        // BRANCH PAYMENT METHOD
        List<UUID> deletedBranchPaymentMethodIds = branch.getDeletedBranchPaymentMethodIds() != null ? appUtil.excludeUUIDBlank(branch.getDeletedBranchPaymentMethodIds()) : new ArrayList<>();
        List<BranchPaymentMethod> branchPaymentMethods = branch.getBranchPaymentMethods() != null ? branch.getBranchPaymentMethods() : new ArrayList<>();

        // BRANCH PAYMENT GATEWAY
        List<UUID> deletedBranchPaymentGatewayIds = branch.getDeletedBranchPaymentGatewayIds() != null ? appUtil.excludeUUIDBlank(branch.getDeletedBranchPaymentGatewayIds()) : new ArrayList<>();
        List<BranchPaymentGateway> branchPaymentGateways = branch.getBranchPaymentGateways() != null ? branch.getBranchPaymentGateways() : new ArrayList<>();

        // REMOVE BRANCH CURRENCY DUPLICATE VALUE
        List<BranchCurrency> newBranchCurrencies = new ArrayList<>();

        for (BranchCurrency branchCurrency : branchCurrencies) {

            boolean isExist = false;

            for (int j = 0; j <= newBranchCurrencies.size() - 1; j++) {

                if (newBranchCurrencies.get(j).getCurrency().getCurrencyId().equals(branchCurrency.getCurrency().getCurrencyId())) {
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {
                newBranchCurrencies.add(branchCurrency);
            }
        }
        branchCurrencies = newBranchCurrencies;

        for (BranchCurrency branchCurrency : branchCurrencies){

            if (branch.getBranchId() != null) {

                BranchCurrency branchCurrencyExist = branchCurrencyRepository.findCurrencyExistInBranch(branch.getBranchId(), branchCurrency.getCurrency().getCurrencyId());

                // REPLACE BRANCH CURRENCY ID IF COMPANY CURRENCY ID ALREADY EXIST
                if (branchCurrencyExist != null){

                    if (branchCurrency.getBranchCurrencyId() == null){

                        branchCurrency.setBranchCurrencyId(branchCurrencyExist.getBranchCurrencyId());
                    }

                    // REMOVE CURRENCY DELETED ARRAY IF IT EXIST IN BRANCH CURRENCY LIST
                    boolean deleteExist = false;
                    for (UUID deletedBranchCurrencyId : deletedBranchCurrencyIds){

                        if (deletedBranchCurrencyId.equals(branchCurrency.getBranchCurrencyId())){

                            deleteExist = true;
                            break;

                        }
                    }

                    if (deleteExist){

                        deletedBranchCurrencyIds = appUtil.removeArrayElement(deletedBranchCurrencyIds, branchCurrency.getBranchCurrencyId());
                    }
                }

            }  else {

                branchCurrency.setBranchCurrencyId(null);
            }
        }

        // REMOVE BRANCH PAYMENT METHOD DUPLICATE VALUE
        List<BranchPaymentMethod> newBranchPaymentMethods = new ArrayList<>();

        for (BranchPaymentMethod branchPaymentMethod : branchPaymentMethods) {

            boolean isExist = false;

            for (int j = 0; j <= newBranchPaymentMethods.size() - 1; j++) {

                if (newBranchPaymentMethods.get(j).getCompanyPaymentMethod().getCompanyPaymentMethodId().equals(branchPaymentMethod.getCompanyPaymentMethod().getCompanyPaymentMethodId())) {
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {
                newBranchPaymentMethods.add(branchPaymentMethod);
            }
        }
        branchPaymentMethods = newBranchPaymentMethods;

        for (BranchPaymentMethod branchPaymentMethod : branchPaymentMethods){

            if (branch.getBranchId() != null) {

                BranchPaymentMethod branchPaymentMethodExist = branchPaymentMethodRepository.findCompanyPaymentMethodExistInBranch(branch.getBranchId(), branchPaymentMethod.getCompanyPaymentMethod().getCompanyPaymentMethodId());

                // REPLACE BRANCH PAYMENT METHOD ID IF COMPANY PAYMENT METHOD ID ALREADY EXIST
                if (branchPaymentMethodExist != null) {

                    if (branchPaymentMethod.getBranchPaymentMethodId() == null){

                        branchPaymentMethod.setBranchPaymentMethodId(branchPaymentMethodExist.getBranchPaymentMethodId());
                    }

                    // REMOVE PAYMENT METHOD DELETED ARRAY IF IT EXIST IN BRANCH PAYMENT METHOD LIST
                    boolean deleteExist = false;
                    for (UUID deletedBranchPaymentMethodId : deletedBranchPaymentMethodIds){

                        if (deletedBranchPaymentMethodId.equals(branchPaymentMethod.getBranchPaymentMethodId())){

                            deleteExist = true;
                            break;

                        }
                    }

                    if (deleteExist) {

                        deletedBranchPaymentMethodIds = appUtil.removeArrayElement(deletedBranchPaymentMethodIds, branchPaymentMethod.getBranchPaymentMethodId());
                    }
                }

            }  else {

                branchPaymentMethod.setBranchPaymentMethodId(null);
            }
        }

        // REMOVE BRANCH PAYMENT GATEWAY DUPLICATE VALUE
        List<BranchPaymentGateway> newBranchPaymentGateways = new ArrayList<>();

        for (BranchPaymentGateway branchPaymentGateway : branchPaymentGateways) {

            boolean isExist = false;

            for (int j = 0; j <= newBranchPaymentGateways.size() - 1; j++) {

                if (newBranchPaymentGateways.get(j).getCompanyPaymentGateway().getCompanyPaymentGatewayId().equals(branchPaymentGateway.getCompanyPaymentGateway().getCompanyPaymentGatewayId())) {
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {
                newBranchPaymentGateways.add(branchPaymentGateway);
            }
        }
        branchPaymentGateways = newBranchPaymentGateways;

        for (BranchPaymentGateway branchPaymentGateway : branchPaymentGateways){

            if (branch.getBranchId() != null) {

                BranchPaymentGateway branchPaymentGatewayExist = branchPaymentGatewayRepository.findCompanyPaymentGatewayExistInBranch(branch.getBranchId(), branchPaymentGateway.getCompanyPaymentGateway().getCompanyPaymentGatewayId());

                // REPLACE BRANCH PAYMENT GATEWAY ID IF COMPANY PAYMENT GATEWAY ID ALREADY EXIST
                if (branchPaymentGatewayExist != null){

                    if (branchPaymentGateway.getBranchPaymentGatewayId() == null){

                        branchPaymentGateway.setBranchPaymentGatewayId(branchPaymentGatewayExist.getBranchPaymentGatewayId());
                    }

                    // REMOVE PAYMENT GATEWAY DELETED ARRAY IF IT EXIST IN BRANCH PAYMENT GATEWAY LIST
                    boolean deleteExist = false;
                    for (UUID deletedBranchPaymentGatewayId : deletedBranchPaymentGatewayIds){

                        if (deletedBranchPaymentGatewayId.equals(branchPaymentGateway.getBranchPaymentGatewayId())){

                            deleteExist = true;
                            break;

                        }
                    }

                    if (deleteExist){

                        deletedBranchPaymentGatewayIds = appUtil.removeArrayElement(deletedBranchPaymentGatewayIds, branchPaymentGateway.getBranchPaymentGatewayId());
                    }
                }

            }  else {

                branchPaymentGateway.setBranchPaymentGatewayId(null);
            }
        }

        data.setBranchCurrencies(branchCurrencies);
        data.setDeletedBranchCurrencyIds(branch.getBranchId() != null ? deletedBranchCurrencyIds : new ArrayList<>());

        data.setBranchPaymentMethods(branchPaymentMethods);
        data.setDeletedBranchPaymentMethodIds(branch.getBranchId() != null ? deletedBranchPaymentMethodIds : new ArrayList<>());

        data.setBranchPaymentGateways(branchPaymentGateways);
        data.setDeletedBranchPaymentGatewayIds(branch.getBranchId() != null ? deletedBranchPaymentGatewayIds : new ArrayList<>());

        return data;
    }
}
