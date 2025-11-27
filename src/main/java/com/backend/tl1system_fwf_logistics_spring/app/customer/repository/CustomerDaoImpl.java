package com.backend.tl1system_fwf_logistics_spring.app.customer.repository;

import com.backend.tl1system_fwf_logistics_spring.app.branch.util.BranchUtil;
import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.company.util.CompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerPlatform.util.CompanyCustomerPlatformUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerType.util.CompanyCustomerTypeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customer.util.CustomerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customerCategory.util.CustomerCategoryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.util.CustomerFileManagerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customerSector.util.CustomerSectorUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.util.SalesmanTeamUtil;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.util.SubCompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.app.village.util.VillageUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class CustomerDaoImpl implements CustomerDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final JdbcTemplate jdbcTemplate;
    private final CustomerUtil customerUtil;
    private final CompanyUtil companyUtil;
    private final SubCompanyUtil subCompanyUtil;
    private final BranchUtil branchUtil;
    private final CompanyCustomerPlatformUtil companyCustomerPlatformUtil;
    private final CompanyCustomerTypeUtil companyCustomerTypeUtil;
    private final CustomerFileManagerUtil customerFileManagerUtil;
    private final UserAuthUtil userAuthUtil;
    private final CountryUtil countryUtil;
    private final ProvinceUtil provinceUtil;
    private final DistrictUtil districtUtil;
    private final CommuneUtil communeUtil;
    private final VillageUtil villageUtil;
    private final SalesmanTeamUtil salesmanTeamUtil;
    private final CustomerCategoryUtil customerCategoryUtil;
    private final CustomerSectorUtil customerSectorUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("customerId", appUtil.hasColumn(rs, "customer_id"));
            objMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
            objMap.put("username", appUtil.hasColumn(rs, "username"));
            objMap.put("customerName", appUtil.hasColumn(rs, "customer_name"));
            objMap.put("fullName", appUtil.hasColumn(rs, "full_name"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "firstName":
                            objMap.put("firstName", appUtil.hasColumn(rs, "first_name"));
                            break;

                        case "lastName":
                            objMap.put("lastName", appUtil.hasColumn(rs, "last_name"));
                            break;

                        case "gender":
                            objMap.put("gender", appUtil.hasColumn(rs, "gender"));
                            break;

                        case "phoneNumber":
                            objMap.put("phoneNumber", appUtil.hasColumn(rs, "phone_number"));
                            break;

                        case "email":
                            objMap.put("email", appUtil.hasColumn(rs, "email"));
                            break;

                        case "faxNumber":
                            objMap.put("faxNumber", appUtil.hasColumn(rs, "fax_number"));
                            break;

                        case "location":
                            Map<String, Object> countryMap = new LinkedHashMap<>();
                            countryMap.put("countryId", appUtil.hasColumn(rs, "country_id"));
                            countryMap.put("countryCode", appUtil.hasColumn(rs, "country_code"));
                            countryMap.put("countryTitle", appUtil.hasColumn(rs, "country_title_lang"));
                            objMap.put("country", (countryMap.get("countryId") != null && countryMap.get("countryCode") != null && countryMap.get("countryTitle") != null) ? countryMap : countryUtil.getSelectionByCountryId(headers, (UUID) countryMap.get("countryId"), false));

                            Map<String, Object> provinceMap = new LinkedHashMap<>();
                            provinceMap.put("provinceId", appUtil.hasColumn(rs, "province_id"));
                            provinceMap.put("provinceCode", appUtil.hasColumn(rs, "province_code"));
                            provinceMap.put("provinceTitle", appUtil.hasColumn(rs, "province_title_lang"));
                            objMap.put("province", (provinceMap.get("provinceId") != null && provinceMap.get("provinceCode") != null && provinceMap.get("provinceTitle") != null) ? provinceMap : provinceUtil.getSelectionByProvinceId(headers, (UUID) provinceMap.get("provinceId"), false));

                            Map<String, Object> districtMap = new LinkedHashMap<>();
                            districtMap.put("districtId", appUtil.hasColumn(rs, "district_id"));
                            districtMap.put("districtCode", appUtil.hasColumn(rs, "district_code"));
                            districtMap.put("districtTitle", appUtil.hasColumn(rs, "district_title_lang"));
                            objMap.put("district", (districtMap.get("districtId") != null && districtMap.get("districtCode") != null && districtMap.get("districtTitle") != null) ? districtMap : districtUtil.getSelectionByDistrictId(headers, (UUID) districtMap.get("districtId"), false));

                            Map<String, Object> communeMap = new LinkedHashMap<>();
                            communeMap.put("communeId", appUtil.hasColumn(rs, "commune_id"));
                            communeMap.put("communeCode", appUtil.hasColumn(rs, "commune_code"));
                            communeMap.put("communeTitle", appUtil.hasColumn(rs, "commune_title_lang"));
                            objMap.put("commune", (communeMap.get("communeId") != null && communeMap.get("communeCode") != null && communeMap.get("communeTitle") != null) ? communeMap : communeUtil.getSelectionByCommuneId(headers, (UUID) communeMap.get("communeId"), false));

                            Map<String, Object> villageMap = new LinkedHashMap<>();
                            villageMap.put("villageId", appUtil.hasColumn(rs, "village_id"));
                            villageMap.put("villageCode", appUtil.hasColumn(rs, "village_code"));
                            villageMap.put("villageTitle", appUtil.hasColumn(rs, "village_title_lang"));
                            objMap.put("village", (villageMap.get("villageId") != null && villageMap.get("villageCode") != null && villageMap.get("villageTitle") != null) ? villageMap : villageUtil.getSelectionByVillageId(headers, (UUID) villageMap.get("villageId"), false));

                            objMap.put("address", appUtil.hasColumn(rs, "address"));

                            break;

                        case "address":
                            objMap.put("address", appUtil.hasColumn(rs, "address"));
                            break;


                        case "company":
                            Map<String, Object> companyMap = new LinkedHashMap<>();
                            companyMap.put("companyId", appUtil.hasColumn(rs, "company_id"));
                            companyMap.put("companyCode", appUtil.hasColumn(rs, "company_code"));
                            companyMap.put("companyTitle", appUtil.hasColumn(rs, "company_title_lang"));

                            objMap.put("company", (companyMap.get("companyId") != null && companyMap.get("companyCode") != null && companyMap.get("companyTitle") != null) ? companyMap : companyUtil.getSelectionByCompanyId(headers, (UUID) companyMap.get("companyId"), false));
                            break;

                        case "subCompany":
                            Map<String, Object> subCompanyMap = new LinkedHashMap<>();
                            subCompanyMap.put("subCompanyId", appUtil.hasColumn(rs, "sub_company_id"));
                            subCompanyMap.put("subCompanyCode", appUtil.hasColumn(rs, "sub_company_code"));
                            subCompanyMap.put("subCompanyTitle", appUtil.hasColumn(rs, "sub_company_title_lang"));

                            objMap.put("subCompany", (subCompanyMap.get("subCompanyId") != null && subCompanyMap.get("subCompanyCode") != null && subCompanyMap.get("subCompanyTitle") != null) ? subCompanyMap : subCompanyUtil.getSelectionBySubCompanyId(headers, (UUID) subCompanyMap.get("subCompanyId"), false));
                            break;

                        case "branch":
                            Map<String, Object> branchMap = new LinkedHashMap<>();
                            branchMap.put("branchId", appUtil.hasColumn(rs, "brn_branch_id"));
                            branchMap.put("branchCode", appUtil.hasColumn(rs, "brn_branch_code"));
                            branchMap.put("branchTitle", appUtil.hasColumn(rs, "brn_branch_title"));

                            objMap.put("branch", (branchMap.get("branchId") != null && branchMap.get("branchCode") != null && branchMap.get("branchTitle") != null) ? branchMap : branchUtil.getSelectionByBranchId(headers, (UUID) branchMap.get("branchId"), false));
                            break;

                        case "operationBranch":
                            Map<String, Object> operationBranchMap = new LinkedHashMap<>();
                            operationBranchMap.put("branchId", appUtil.hasColumn(rs, "opsbrn_branch_id"));
                            operationBranchMap.put("branchCode", appUtil.hasColumn(rs, "opsbrn_branch_code"));
                            operationBranchMap.put("branchTitle", appUtil.hasColumn(rs, "opsbrn_branch_title"));

                            objMap.put("operationBranch", (operationBranchMap.get("branchId") != null && operationBranchMap.get("branchCode") != null && operationBranchMap.get("branchTitle") != null) ? operationBranchMap : branchUtil.getSelectionByBranchId(headers, (UUID) operationBranchMap.get("branchId"), false));
                            break;

                        case "companyCustomerPlatform":
                        case "customerPlatformTitle":
                            Map<String, Object> companyCustomerPlatformMap = new LinkedHashMap<>();
                            companyCustomerPlatformMap.put("companyCustomerPlatformId", appUtil.hasColumn(rs, "company_customer_platform_id"));
                            companyCustomerPlatformMap.put("companyCustomerPlatformCode", appUtil.hasColumn(rs, "company_customer_platform_code"));
                            companyCustomerPlatformMap.put("customerPlatformTitle", appUtil.hasColumn(rs, "customer_platform_title_lang"));

                            objMap.put("companyCustomerPlatform", (companyCustomerPlatformMap.get("companyCustomerPlatformId") != null && companyCustomerPlatformMap.get("companyCustomerPlatformCode") != null && companyCustomerPlatformMap.get("customerPlatformTitle") != null) ? companyCustomerPlatformMap : companyCustomerPlatformUtil.getSelectionByCompanyCustomerPlatformId(headers, (UUID) appUtil.hasColumn(rs, "company_customer_platform_id"), false));
                            break;

                        case "companyCustomerType":
                        case "customerTypeTitle":
                            Map<String, Object> companyCustomerTypeMap = new LinkedHashMap<>();
                            companyCustomerTypeMap.put("companyCustomerTypeId", appUtil.hasColumn(rs, "company_customer_type_id"));
                            companyCustomerTypeMap.put("companyCustomerTypeCode", appUtil.hasColumn(rs, "company_customer_type_code"));
                            companyCustomerTypeMap.put("customerTypeTitle", appUtil.hasColumn(rs, "customer_type_title_lang"));

                            objMap.put("companyCustomerType", (companyCustomerTypeMap.get("companyCustomerTypeId") != null && companyCustomerTypeMap.get("companyCustomerTypeCode") != null && companyCustomerTypeMap.get("customerTypeTitle") != null) ? companyCustomerTypeMap : companyCustomerTypeUtil.getSelectionByCompanyCustomerTypeId(headers, (UUID) appUtil.hasColumn(rs, "company_customer_type_id"), false));
                            break;

                        case "customerSector":
                        case "customerSectorTitle":
                            Map<String, Object> customerSectorMap = new LinkedHashMap<>();
                            customerSectorMap.put("customerSectorId", appUtil.hasColumn(rs, "customer_sector_id"));
                            customerSectorMap.put("customerSectorCode", appUtil.hasColumn(rs, "customer_sector_code"));
                            customerSectorMap.put("customerSectorTitle", appUtil.hasColumn(rs, "customer_sector_title_lang"));

                            objMap.put("customerSector", (customerSectorMap.get("customerSectorId") != null && customerSectorMap.get("customerSectorCode") != null && customerSectorMap.get("customerSectorTitle") != null) ? customerSectorMap : customerSectorUtil.getSelectionByCustomerSectorId(headers, (UUID) appUtil.hasColumn(rs, "customerSectorId"), false));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "csm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "csm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "csm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csm_created_at")));
                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "csm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "csm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "csm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csm_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "csm_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "csm_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "csm_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csm_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "csm_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "csm_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "csm_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csm_updated_at")));
                            break;

                        default:
                            break;

                    }
                }
            }

            return objMap;
        };
    }

    private SQL listingSqlBuilder(Headers headers, Map<String, Object> filter, List<String> fields){

        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

        String search = (String) filter.get("search");

        List<UUID> excludeCustomerIds = (List<UUID>) filter.get("excludeCustomerIds");
        List<UUID> companyIds = (List<UUID>) filter.get("companyIds");
        List<UUID> subCompanyIds = (List<UUID>) filter.get("subCompanyIds");

        List<UUID> branchIds = (List<UUID>) filter.get("branchIds");
        List<UUID> operationBranchIds = (List<UUID>) filter.get("operationBranchIds");

        List<UUID> companyCustomerPlatformIds = (List<UUID>) filter.get("companyCustomerPlatformIds");
        List<UUID> companyCustomerTypeIds = (List<UUID>) filter.get("companyCustomerTypeIds");
        List<UUID> customerSectorIds = (List<UUID>) filter.get("customerSectorIds");
        List<String> salesReferenceIds = (List<String>) filter.get("salesReferenceIds");
        List<String> accountNumbers = (List<String>) filter.get("accountNumbers");
        List<String> usernames = (List<String>) filter.get("usernames");
        String customerName = (String) filter.get("customerName");
        String fullName = (String) filter.get("fullName");
        String phoneNumber = (String) filter.get("phoneNumber");
        String email = (String) filter.get("email");

        Integer parentCustomerStatus = (Integer) filter.get("parentCustomerStatus");

        LocalDateTime createdFromAt = (LocalDateTime) filter.get("createdFromAt");
        LocalDateTime createdToAt = (LocalDateTime) filter.get("createdToAt");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL();

        sql.FROM("customer as csm");

        sql.LEFT_OUTER_JOIN("company_customer_type as cct on cct.company_customer_type_id = csm.company_customer_type_id");
        sql.LEFT_OUTER_JOIN("system_customer_type as sct on sct.system_customer_type_id = cct.system_customer_type_id");
        sql.LEFT_OUTER_JOIN("company_customer_type_title as cctt on cctt.company_customer_type_id = cct.company_customer_type_id and cctt.lang = '"+ headers.getLanguage() +"' and cctt.enable_status = 1 and cctt.deleted_status = 0");

        sql.LEFT_OUTER_JOIN("customer_sector as cse on cse.customer_sector_id = csm.customer_sector_id");
        sql.LEFT_OUTER_JOIN("customer_sector_title as cset on cset.customer_sector_id = cse.customer_sector_id and cset.lang = '"+ headers.getLanguage() +"' and cset.enable_status = 1 and cset.deleted_status = 0");

        if(aliasTables.contains("scpn")){

            sql.LEFT_OUTER_JOIN("sub_company as scpn on scpn.sub_company_id = csm.sub_company_id");
            sql.LEFT_OUTER_JOIN("sub_company_title as scpnt on scpnt.sub_company_id = scpn.sub_company_id and scpnt.lang = '"+ headers.getLanguage() +"' and scpnt.enable_status = 1 and scpnt.deleted_status = 0");
        }

        if(aliasTables.contains("cpn") || !companyIds.isEmpty()){

            if(!aliasTables.contains("scpn")) {

                sql.LEFT_OUTER_JOIN("sub_company as scpn on scpn.sub_company_id = csm.sub_company_id");
                sql.LEFT_OUTER_JOIN("sub_company_title as scpnt on scpnt.sub_company_id = scpn.sub_company_id and scpnt.lang = '"+ headers.getLanguage() +"' and scpnt.enable_status = 1 and scpnt.deleted_status = 0");
            }

            sql.LEFT_OUTER_JOIN("company as cpn on cpn.company_id = csm.company_id");
            sql.LEFT_OUTER_JOIN("company_title as cpnt on cpnt.company_id = cpn.company_id and cpnt.lang = '"+ headers.getLanguage() +"' and cpnt.enable_status = 1 and cpnt.deleted_status = 0");

            if (companyIds != null && !companyIds.isEmpty()) {

                String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyIds, 1);
                sql.WHERE("cpn.company_id" + strCondition);
            }
        }

        if(aliasTables.contains("brn")){

            sql.LEFT_OUTER_JOIN("branch as brn on brn.branch_id = csm.branch_id");
            sql.LEFT_OUTER_JOIN("branch_title as brnt on brnt.branch_id = brn.branch_id and brnt.lang = '"+ headers.getLanguage() +"' and brnt.enable_status = 1 and brnt.deleted_status = 0");
        }

        if(aliasTables.contains("opsbrn")){

            sql.LEFT_OUTER_JOIN("branch as opsbrn on opsbrn.branch_id = csm.operation_branch_id");
            sql.LEFT_OUTER_JOIN("branch_title as opsbrnt on opsbrnt.branch_id = opsbrn.branch_id and opsbrnt.lang = '"+ headers.getLanguage() +"' and opsbrnt.enable_status = 1 and opsbrnt.deleted_status = 0");
        }

        if(aliasTables.contains("ccp")){
            sql.LEFT_OUTER_JOIN("company_customer_platform as ccp on ccp.company_customer_platform_id = csm.company_customer_platform_id");
            sql.LEFT_OUTER_JOIN("company_customer_platform_title as ccpt on ccpt.company_customer_platform_id = ccp.company_customer_platform_id and ccpt.lang = '"+ headers.getLanguage() +"' and ccpt.enable_status = 1 and ccpt.deleted_status = 0");
        }


        if (aliasTables.contains("csmcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as csmcrb on csmcrb.user_auth_id = csm.created_by");
        }

        if (aliasTables.contains("csmupb")) {

            sql.LEFT_OUTER_JOIN("user_auth as csmupb on csmupb.user_auth_id = csm.updated_by");
        }

        if(aliasTables.contains("ctr")){

            sql.LEFT_OUTER_JOIN("country as ctr on ctr.country_id = csm.country_id");
            sql.LEFT_OUTER_JOIN("country_title as ctrt on ctrt.country_id = ctr.country_id and ctrt.lang = '"+ headers.getLanguage() +"' and ctrt.enable_status = 1 and ctrt.deleted_status = 0");
        }
        if(aliasTables.contains("prv")){

            sql.LEFT_OUTER_JOIN("province as prv on prv.province_id = csm.province_id");
            sql.LEFT_OUTER_JOIN("province_title as prvt on prvt.province_id = prv.province_id and prvt.lang = '"+ headers.getLanguage() +"' and prvt.enable_status = 1 and prvt.deleted_status = 0");
        }
        if(aliasTables.contains("dst")){

            sql.LEFT_OUTER_JOIN("district as dst on dst.district_id = csm.district_id");
            sql.LEFT_OUTER_JOIN("district_title as dstt on dstt.district_id = dst.district_id and dstt.lang = '"+ headers.getLanguage() +"' and dstt.enable_status = 1 and dstt.deleted_status = 0");
        }
        if(aliasTables.contains("com")){

            sql.LEFT_OUTER_JOIN("commune as com on com.commune_id = csm.commune_id");
            sql.LEFT_OUTER_JOIN("commune_title as comt on comt.commune_id = com.commune_id and comt.lang = '"+ headers.getLanguage() +"' and comt.enable_status = 1 and comt.deleted_status = 0");
        }
        if(aliasTables.contains("vlg")){

            sql.LEFT_OUTER_JOIN("village as vlg on vlg.village_id = csm.village_id");
            sql.LEFT_OUTER_JOIN("village_title as vlgt on vlgt.village_id = vlg.village_id and vlgt.lang = '"+ headers.getLanguage() +"' and vlgt.enable_status = 1 and vlgt.deleted_status = 0");
        }

        // WHERE
        sql.WHERE("csm.company_id" + appUtil.uuidToStringWithQuote(headers.getCompany().getCompanyId()));

        sql.AND();
        sql.WHERE("csm.visible_status = 1", "csm.deleted_status = 0");

        if ((excludeCustomerIds != null) && !excludeCustomerIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, excludeCustomerIds, 0);
            sql.WHERE("csm.customer_id" + strCondition);
        }

        if (subCompanyIds != null && !subCompanyIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, subCompanyIds,1);
            sql.AND();
            sql.WHERE("csm.sub_company_id" + strCondition);
        }

        if (branchIds != null && !branchIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, branchIds, 1);
            sql.AND();
            sql.WHERE("csm.branch_id"  + strCondition);
        }

        if (operationBranchIds != null && !operationBranchIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, operationBranchIds, 1);
            sql.AND();
            sql.WHERE("csm.operation_branch_id"  + strCondition);
        }

        if (companyCustomerPlatformIds != null && !companyCustomerPlatformIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyCustomerPlatformIds, 1);
            sql.AND();
            sql.WHERE("csm.company_customer_platform_id"  + strCondition);
        }

        if (companyCustomerTypeIds != null && !companyCustomerTypeIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyCustomerTypeIds, 1);
            sql.AND();
            sql.WHERE("csm.company_customer_type_id"  + strCondition);
        }
        else {

            sql.AND();
            sql.WHERE("sct.system_customer_type_code != 'WLK' or csm.company_customer_type_id is null");
        }

        if (customerSectorIds != null && !customerSectorIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, customerSectorIds, 1);
            sql.AND();
            sql.WHERE("csm.customer_sector_id"  + strCondition);
        }

        if (salesReferenceIds != null && !salesReferenceIds.isEmpty()){

            sql.LEFT_OUTER_JOIN("salesman_team as smt on smt.salesman_team_id = csm.salesman_team_id");

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, salesReferenceIds);
            sql.AND();
            sql.WHERE("lower(smt.sales_reference_id)"  + strCondition);
        }

        if (accountNumbers != null && !accountNumbers.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, accountNumbers);
            sql.AND();
            sql.WHERE("lower(csm.account_number)" + strCondition);
        }

        if (usernames != null && !usernames.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, usernames);
            sql.AND();
            sql.WHERE("lower(csm.username)" + strCondition);
        }

        if (Strings.isNotBlank(customerName)){

            String strCondition = sqlUtil.setQueryCondition(headers, customerName.trim().toLowerCase());
            sql.AND();
            sql.WHERE("lower(csm.customer_name)" + strCondition);
        }

        if (Strings.isNotBlank(fullName)){

            String strCondition = sqlUtil.setQueryCondition(headers, fullName.trim().toLowerCase());
            sql.AND();
            sql.WHERE("lower(csm.full_name)" + strCondition);
        }

        if (Strings.isNotBlank(phoneNumber)){

            String strCondition = sqlUtil.setQueryCondition(headers, phoneNumber.trim().toLowerCase());
            sql.AND();
            sql.WHERE("lower(csm.phone_number)" + strCondition);
        }
        if (Strings.isNotBlank(email)){

            String strCondition = sqlUtil.setQueryCondition(headers, email.trim().toLowerCase());
            sql.AND();
            sql.WHERE("lower(csm.email)" + strCondition);
        }

        if (createdFromAt != null) {

            sql.AND();
            sql.WHERE("csm.created_at >= '" + appUtil.localDateTimeToUTC(headers.getTimezone(), createdFromAt) + "'");

        }

        if (createdToAt != null) {

            sql.AND();
            sql.WHERE("csm.created_at <= '" + appUtil.localDateTimeToUTC(headers.getTimezone(), createdToAt)  + "'");

        }

        if (activeStatus != null){

            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (csm.active_at <= now() and (csm.expire_at > now( ) or csm.expire_at is null)) and csm.enable_status = 1 and csm.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (parentCustomerStatus != null) {

            if (parentCustomerStatus == 0) {
                sql.AND();
                sql.WHERE("csm.parent_customer_id is not null");
            }
            else if (parentCustomerStatus == 1) {
                sql.AND();
                sql.WHERE("csm.parent_customer_id is null");
            }
        }

        if (enableStatus != null) {

            sql.AND();
            sql.WHERE("csm.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(csm.username)" + strCondition +
                    "or lower(csm.account_number)" + strCondition +
                    "or lower(csm.customer_name)" + strCondition +
                    "or lower(csm.first_name)" + strCondition +
                    "or lower(csm.last_name)" + strCondition +
                    "or lower(csm.full_name)" + strCondition +
                    "or lower(csm.phone_number)" + strCondition +
                    ")"
            );
        }

        return sql;
    }

    private SQL listingSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount) {

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "csm.customer_id") : sql;

        // PAGINATE
        if(!isCount) {

            int pageNum = (int) filter.get("pageNum");
            int pageSize = (int) filter.get("pageSize");

            if (pageSize > 0) {

                sql.LIMIT(pageSize);
                sql.OFFSET((long) (pageNum - 1) * pageSize);
            }
        }

        return sql;
    }

    private SQL listingExportSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting){

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = sqlUtil.groupBy(sql);

        // SORTING (SAMPLE)
        sql = sqlUtil.orderBy(sql, sorting, "csm.customer_id");


        return sql;
    }

    private SQL listingExportSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount){

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
        //    sql = !isCount ? sqlUtil.orderBy(sql, sorting, "brn.branch_id") : sql;


        return sql;
    }

    @Override
    public Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, true).toString();
        return sqlUtil.recordCountAble(sql);
    }

    @Override
    public List<Map<String, Object>> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, false).toString();
        return jdbcTemplate.query(sql, listMapper(headers, fields));
    }

    @Override
    public List<Map<String, Object>> export(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingExportSqlStatement(headers, filter, fields, sorting).toString();
        return jdbcTemplate.queryForList(sql);
    }

    public List<Map<String, Object>> listingExporting(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, Integer exportFileStatus){

        String sql = listingExportSqlStatement(headers, filter, fields, sorting, false).toString();
        List<Map<String, Object>> dataSet = jdbcTemplate.query(sql, listMapper(headers, fields));

        switch (exportFileStatus){

            case 1: // CSV File

                break;
            case 2: // Excel (2017)

                break;
            case 3: // PDF

                break;
            default: // NOTHING

                break;
        }

        return dataSet;
    }

    @Override
    public Map<String, Object> getDetailByCustomerId(Headers headers, UUID customerId) {

        SQL sql = new SQL();

        sql.FROM("customer as csm");

        sql.WHERE("csm.customer_id" + appUtil.uuidToStringWithQuote(customerId));

        sql.AND();
        sql.WHERE("csm.deleted_status = 0");

        sql.SELECT("*");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("customerId", appUtil.hasColumn(rs, "customer_id"));
            objMap.put("customerCode", appUtil.hasColumn(rs, "customer_code"));
            objMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
            objMap.put("customerCategory", customerCategoryUtil.getSelectionByCustomerCategoryId(headers, (UUID) appUtil.hasColumn(rs, "customer_category_id"), false));
            objMap.put("companyCustomerType", companyCustomerTypeUtil.getSelectionByCompanyCustomerTypeId(headers, (UUID) appUtil.hasColumn(rs, "company_customer_type_id"), false));
            objMap.put("customerSector", customerSectorUtil.getSelectionByCustomerSectorId(headers, (UUID) appUtil.hasColumn(rs, "customer_sector_id"), false));
            objMap.put("customerStatus", appUtil.hasColumn(rs, "customer_status"));
            objMap.put("customerName", appUtil.hasColumn(rs, "customer_name"));
            objMap.put("firstName", appUtil.hasColumn(rs, "first_name"));
            objMap.put("lastName", appUtil.hasColumn(rs, "last_name"));
            objMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
            objMap.put("gender", appUtil.hasColumn(rs, "gender"));
            objMap.put("phoneNumber", appUtil.hasColumn(rs, "phone_number"));
            objMap.put("faxNumber", appUtil.hasColumn(rs, "fax_number"));
            objMap.put("email", appUtil.hasColumn(rs, "email"));
            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "province_id"), false));
            objMap.put("district", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "district_id"), false));
            objMap.put("commune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "commune_id"), false));
            objMap.put("village", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "village_id"), false));
            objMap.put("address", appUtil.hasColumn(rs, "address"));

            objMap.put("username", appUtil.hasColumn(rs, "username"));
            objMap.put("forceChangePassword", appUtil.hasColumn(rs, "force_change_password") != null ? appUtil.hasColumn(rs, "force_change_password") : 0);
            objMap.put("passwordNeverExpire", (appUtil.hasColumn(rs, "password_expire_at") == null && appUtil.hasColumn(rs, "username") != null ) ? 1 : 0);
            objMap.put("passwordExpireInSecond", appUtil.hasColumn(rs, "password_expire_in_second"));
            objMap.put("passwordExpireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "password_expire_at")));
            objMap.put("allowChangePassword", appUtil.hasColumn(rs, "allow_change_password") != null ? appUtil.hasColumn(rs, "allow_change_password") : 0);
            objMap.put("lastChangePasswordAt", appUtil.hasColumn(rs, "last_change_password_at"));
            objMap.put("verifyEmail", appUtil.hasColumn(rs, "verify_email"));
            objMap.put("verifyEmailAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "verify_email_at")));
            objMap.put("verifyPhoneNumber", appUtil.hasColumn(rs, "verify_phone_number"));
            objMap.put("verifyPhoneNumberAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "verify_phone_number_at")));

            objMap.put("subCompany", subCompanyUtil.getSelectionBySubCompanyId(headers, (UUID) appUtil.hasColumn(rs, "sub_company_id"), false));
            objMap.put("branch", branchUtil.getSelectionByBranchId(headers, (UUID) appUtil.hasColumn(rs, "branch_id"), false));
            objMap.put("operationBranch", branchUtil.getSelectionByBranchId(headers, (UUID) appUtil.hasColumn(rs, "operation_branch_id"), false));

            objMap.put("mapLatitude", appUtil.hasColumn(rs, "map_latitude"));
            objMap.put("mapLongitude", appUtil.hasColumn(rs, "map_longitude"));
            objMap.put("postalCode", appUtil.hasColumn(rs, "postal_code"));
            objMap.put("podAtBranchStatus", appUtil.hasColumn(rs, "pod_at_branch_status"));

            objMap.put("invoicingVatTin", appUtil.hasColumn(rs, "invoicing_vat_tin"));
            objMap.put("invoicingCustomerNameNative", appUtil.hasColumn(rs, "invoicing_customer_name_native"));
            objMap.put("invoicingCustomerNameEn", appUtil.hasColumn(rs, "invoicing_customer_name_en"));
            objMap.put("invoicingTelephone", appUtil.hasColumn(rs, "invoicing_telephone"));
            objMap.put("invoicingPhoneNumber", appUtil.hasColumn(rs, "invoicing_phone_number"));
            objMap.put("invoicingEmail", appUtil.hasColumn(rs, "invoicing_email"));
            objMap.put("invoicingAddressNative", appUtil.hasColumn(rs, "invoicing_address_native"));
            objMap.put("invoicingAddressEn", appUtil.hasColumn(rs, "invoicing_address_en"));

            objMap.put("parentCustomer", customerUtil.getSelectionByCustomerId(headers, (UUID) appUtil.hasColumn(rs, "parent_customer_id"), false));
            objMap.put("companyCustomerPlatform", companyCustomerPlatformUtil.getSelectionByCompanyCustomerPlatformId(headers, (UUID) appUtil.hasColumn(rs, "company_customer_platform_id"), false));
            objMap.put("salesmanTeam", salesmanTeamUtil.getSelectionBySalesmanTeamId(headers, (UUID) appUtil.hasColumn(rs, "salesman_team_id"), false));

            objMap.put("remarkDescription", appUtil.hasColumn(rs, "remark_description"));

            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));

            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));

            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "created_at")));

            objMap.put("updatedBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "updated_by"), false));
            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "updated_at")));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            return null;
        }
    }
}

