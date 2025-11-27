package com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository;

import com.backend.tl1system_fwf_logistics_spring.app.branch.util.BranchUtil;
import com.backend.tl1system_fwf_logistics_spring.app.company.util.CompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.util.CompanySystemAuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyUserDepartment.util.CompanyUserDepartmentUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyUserPosition.util.CompanyUserPositionUtil;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.util.FileManagerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.util.SubCompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.util.UserAuthMobileRoleUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.util.UserAuthMobileRoleAuthorityExtendUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.util.UserAuthSystemRoleUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.util.UserAuthSystemRoleAuthorityExtendUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userType.repository.UserTypeDao;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class UserAuthDaoImpl implements UserAuthDao {

    private final JdbcTemplate jdbcTemplate;
    private final BranchUtil branchUtil;
    private final AuthorityUtil authorityUtil;
    private final UserAuthUtil userAuthUtil;
    private final CompanyUtil companyUtil;
    private final SubCompanyUtil subCompanyUtil;
    private final CompanyUserPositionUtil companyUserPositionUtil;
    private final CompanyUserDepartmentUtil companyUserDepartmentUtil;
    private final UserAuthSystemRoleUtil userAuthSystemRoleUtil;
    private final UserAuthMobileRoleUtil userAuthMobileRoleUtil;
    private final UserAuthMobileRoleAuthorityExtendUtil userAuthMobileRoleAuthorityExtendUtil;
    private final UserAuthSystemRoleAuthorityExtendUtil userAuthSystemRoleAuthorityExtendUtil;
    private final CompanySystemAuthorityUtil companySystemAuthorityUtil;
    private final SqlUtil sqlUtil;
    private final JsonUtil jsonUtil;
    private final AppUtil appUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final FileManagerUtil fileManagerUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? (List<String>) headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("userAuthId", appUtil.hasColumn(rs, "user_auth_id"));
            objMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
            objMap.put("username", appUtil.hasColumn(rs, "username"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {

                    switch (field) {

                        case "staffId":
                            objMap.put("staffId", appUtil.hasColumn(rs, "staff_id"));
                            break;

                        case "firstName":
                            objMap.put("firstName", appUtil.hasColumn(rs, "first_name"));
                            break;

                        case "lastName":
                            objMap.put("lastName", appUtil.hasColumn(rs, "last_name"));
                            break;

                        case "fullName":
                            objMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
                            break;

                        case "gender":
                            objMap.put("gender", appUtil.hasColumn(rs, "gender"));
                            break;

                        case "contactPhone":
                            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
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
                            branchMap.put("branchTitle", appUtil.hasColumn(rs, "brn_branch_title_lang"));

                            objMap.put("branch", (branchMap.get("branchId") != null && branchMap.get("branchCode") != null && branchMap.get("branchTitle") != null) ? branchMap : branchUtil.getSelectionByBranchId(headers, (UUID) branchMap.get("branchId"), false));
                            break;

                        case "operationBranch":
                            Map<String, Object> operationBranchMap = new LinkedHashMap<>();
                            operationBranchMap.put("branchId", appUtil.hasColumn(rs, "opsbrn_branch_id"));
                            operationBranchMap.put("branchCode", appUtil.hasColumn(rs, "opsbrn_branch_code"));
                            operationBranchMap.put("branchTitle", appUtil.hasColumn(rs, "opsbrn_branch_title_lang"));

                            objMap.put("operationBranch", (operationBranchMap.get("branchId") != null && operationBranchMap.get("branchCode") != null && operationBranchMap.get("branchTitle") != null) ? operationBranchMap : branchUtil.getSelectionByBranchId(headers, (UUID) operationBranchMap.get("branchId"), false));
                            break;

                        case "companyUserPosition":
                            Map<String, Object> companyUserPositionMap = new LinkedHashMap<>();
                            companyUserPositionMap.put("companyUserPositionId", appUtil.hasColumn(rs, "company_user_position_id"));
                            companyUserPositionMap.put("companyUserPositionCode", appUtil.hasColumn(rs, "company_user_position_code"));
                            companyUserPositionMap.put("userPositionTitle", appUtil.hasColumn(rs, "user_position_title_lang"));

                            objMap.put("companyUserPosition", (companyUserPositionMap.get("companyUserPositionId") != null && companyUserPositionMap.get("companyUserPositionCode") != null && companyUserPositionMap.get("userPositionTitle") != null) ? companyUserPositionMap : companyUserPositionUtil.getSelectionByCompanyUserPositionId(headers, (UUID) appUtil.hasColumn(rs, "company_user_position_id"), false));
                            break;

                        case "companyUserDepartment":
                            Map<String, Object> companyUserDepartmentMap = new LinkedHashMap<>();
                            companyUserDepartmentMap.put("companyUserDepartmentId", appUtil.hasColumn(rs, "company_user_department_id"));
                            companyUserDepartmentMap.put("companyUserDepartmentCode", appUtil.hasColumn(rs, "company_user_department_code"));
                            companyUserDepartmentMap.put("userDepartmentTitle", appUtil.hasColumn(rs, "user_department_title_lang"));

                            objMap.put("companyUserDepartment", (companyUserDepartmentMap.get("companyUserDepartmentId") != null && companyUserDepartmentMap.get("companyUserDepartmentCode") != null && companyUserDepartmentMap.get("userDepartmentTitle") != null) ? companyUserDepartmentMap : companyUserDepartmentUtil.getSelectionByCompanyUserDepartmentId(headers, (UUID) appUtil.hasColumn(rs, "company_user_department_id"), false));
                            break;

                        case "operationActiveStatus":
                            objMap.put("operationActiveStatus", appUtil.hasColumn(rs, "operation_active_status"));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "uau_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "uau_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "uau_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "uau_created_at")));
                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "uau_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "uau_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "uau_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "uau_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "uau_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "uau_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "uau_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "uau_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "uau_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "uau_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "uau_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;
                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "uau_updated_at")));
                            break;

                    }
                }
            }

            return objMap;
        };
    }

    private SQL listingMobileFavoriteSqlBuilder(Headers headers, Map<String, Object> filter){

        String platformCode = (String) filter.get("platformCode");

        SQL sql = new SQL();

        sql.FROM("user_auth_mobile_authority_favorite as uamaf");

        sql.JOIN("(" + companySystemAuthorityUtil.userAuthSystemRoleAuthoritySql(headers) + ") as authority on authority.company_system_authority_id = uamaf.company_system_authority_id");

        sql.JOIN("company_system_authority as csa on csa.company_system_authority_id = uamaf.company_system_authority_id");
        sql.JOIN("system_authority as sau on sau.system_authority_id = csa.system_authority_id");
        sql.LEFT_OUTER_JOIN("company_system_authority_platform as csap on csa.company_system_authority_id = csap.company_system_authority_id " +
                "and csap.id = ( " +
                "select MAX(q.id) from company_system_authority_platform as q " +
                "where q.company_system_authority_id = csap.company_system_authority_id " +
                "and q.authority_platform_code = '" + platformCode + "' " +
                "and q.enable_status = 1 and q.deleted_status = 0 " +
                "and (q.active_at <= now() and (q.expire_at > now() or q.expire_at is null)))");

        sql.LEFT_OUTER_JOIN("company_system_authority_platform_title as csapt on csapt.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapt.lang = '"+ headers.getLanguage() +"' and csapt.enable_status = 1 and csapt.deleted_status = 0");
        sql.LEFT_OUTER_JOIN("company_system_authority_platform_subtitle as csapst on csapst.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapst.lang = '"+ headers.getLanguage() +"' and csapst.enable_status = 1 and csapst.deleted_status = 0");

        sql.WHERE("uamaf.user_auth_id" + appUtil.uuidToStringWithQuote(headers.getOperatedBy().getUserAuthId()));

        sql.AND();
        sql.WHERE("uamaf.enable_status = 1", "uamaf.deleted_status = 0");

        sql.AND();
        sql.WHERE("csa.enable_status = 1", "csa.deleted_status = 0");
        sql.AND();
        sql.WHERE("(csa.active_at <= now() and (csa.expire_at > now() or csa.expire_at is null))");

        sql.AND();
        sql.WHERE("sau.enable_status = 1", "sau.deleted_status = 0");
        sql.AND();
        sql.WHERE("(sau.active_at <= now() and (sau.expire_at > now() or sau.expire_at is null))");

        sql.SELECT("uamaf.user_auth_mobile_authority_favorite_id");
        sql.SELECT("uamaf.company_system_authority_id");
        sql.SELECT("sau.system_authority_id");
        sql.SELECT("sau.system_authority_code");
        sql.SELECT("sau.system_authority_status");
        sql.SELECT("uamaf.favorite_order");
        sql.SELECT("csap.icon");
        sql.SELECT("csap.icon_url");
        sql.SELECT("csap.image");
        sql.SELECT("csap.image_url");
        sql.SELECT("COALESCE(csapt.title, csap.title) as title_lang");
        sql.SELECT("COALESCE(csapst.subtitle, csap.subtitle) as subtitle_lang");
        sql.SELECT("csap.function_code");
        sql.SELECT("csap.function_data");

        sql.GROUP_BY("uamaf.user_auth_mobile_authority_favorite_id");
        sql.GROUP_BY("uamaf.company_system_authority_id");
        sql.GROUP_BY("sau.system_authority_id");
        sql.GROUP_BY("sau.system_authority_code");
        sql.GROUP_BY("sau.system_authority_status");
        sql.GROUP_BY("uamaf.favorite_order");
        sql.GROUP_BY("csap.icon");
        sql.GROUP_BY("csap.icon_url");
        sql.GROUP_BY("csap.image");
        sql.GROUP_BY("csap.image_url");
        sql.GROUP_BY("title_lang");
        sql.GROUP_BY("subtitle_lang");
        sql.GROUP_BY("csap.function_code");
        sql.GROUP_BY("csap.function_data");
        sql.GROUP_BY("uamaf.favorite_order");

        sql.ORDER_BY("uamaf.favorite_order");

        return sql;
    }
    private SQL listingMobileRoleSqlBuilder(Headers headers, Map<String, Object> filter){

        SQL sql = new SQL();

        sql.FROM("user_auth_mobile_role as uamr");


        sql.LEFT_OUTER_JOIN("company_mobile_role as cmr on cmr.company_mobile_role_id = uamr.company_mobile_role_id");
        sql.LEFT_OUTER_JOIN("company_mobile_role_title as cmrt on cmrt.company_mobile_role_id = cmr.company_mobile_role_id and cmrt.lang = '"+ headers.getLanguage() +"' and cmrt.enable_status = 1 and cmrt.deleted_status = 0");

        sql.WHERE("uamr.user_auth_id" + appUtil.uuidToStringWithQuote(headers.getOperatedBy().getUserAuthId()));

        sql.AND();
        sql.WHERE("uamr.enable_status = 1", "uamr.deleted_status = 0");
        sql.AND();
        sql.WHERE("(uamr.active_at <= now() and (uamr.expire_at > now() or uamr.expire_at is null))");

        sql.AND();
        sql.WHERE("cmr.enable_status = 1", "cmr.deleted_status = 0");
        sql.AND();
        sql.WHERE("(cmr.active_at <= now() and (cmr.expire_at > now() or cmr.expire_at is null))");

        sql.SELECT("uamr.user_auth_mobile_role_id");
        sql.SELECT("cmr.company_mobile_role_code");
        sql.SELECT("COALESCE(cmrt.role_title, cmr.role_title) as role_title_lang");
        sql.SELECT("uamr.primary_status");

        sql.ORDER_BY("role_title_lang");

        return sql;
    }

    private SQL listingSqlBuilder(Headers headers, Map<String, Object> filter, List<String> fields) {

        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

        String search = (String) filter.get("search");

        List<UUID> companyIds = (List<UUID>) filter.get("companyIds");
        List<UUID> subCompanyIds = (List<UUID>) filter.get("subCompanyIds");
        List<UUID> branchIds = (List<UUID>) filter.get("branchIds");
        List<UUID> operationBranchIds = (List<UUID>) filter.get("operationBranchIds");
        List<UUID> companyUserPositionIds = (List<UUID>) filter.get("companyUserPositionIds");
        List<UUID> companyUserDepartmentIds = (List<UUID>) filter.get("companyUserDepartmentIds");

        List<String> accountNumbers = (List<String>) filter.get("accountNumbers");
        List<String> usernames = (List<String>) filter.get("usernames");

        Integer operationActiveStatus = (Integer) filter.get("operationActiveStatus");
        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");

        SQL sql = new SQL() {};

        sql.FROM("user_auth as uau");

        if (aliasTables.contains("scpn")) {

            sql.LEFT_OUTER_JOIN("sub_company as scpn on scpn.sub_company_id = uau.sub_company_id");
            sql.LEFT_OUTER_JOIN("sub_company_title as scpnt on scpnt.sub_company_id = scpn.sub_company_id and scpnt.lang = '"+ headers.getLanguage() +"' and scpnt.enable_status = 1 and scpnt.deleted_status = 0");
        }

        if (aliasTables.contains("cpn") || !companyIds.isEmpty()) {

            if (!aliasTables.contains("scpn")) {

                sql.LEFT_OUTER_JOIN("sub_company as scpn on scpn.sub_company_id = uau.sub_company_id");
                sql.LEFT_OUTER_JOIN("sub_company_title as scpnt on scpnt.sub_company_id = scpn.sub_company_id and scpnt.lang = '"+ headers.getLanguage() +"' and scpnt.enable_status = 1 and scpnt.deleted_status = 0");
            }

            sql.LEFT_OUTER_JOIN("company as cpn on cpn.company_id = scpn.company_id");
            sql.LEFT_OUTER_JOIN("company_title as cpnt on cpnt.company_id = cpn.company_id and cpnt.lang = '"+ headers.getLanguage() +"' and cpnt.enable_status = 1 and cpnt.deleted_status = 0");

            if (companyIds != null && !companyIds.isEmpty()) {

                String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyIds, 1);
                sql.WHERE("cpn.company_id" + strCondition);
            }
        }

        if (aliasTables.contains("brn")) {

            sql.LEFT_OUTER_JOIN("branch as brn on brn.branch_id = uau.branch_id");
            sql.LEFT_OUTER_JOIN("branch_title as brnt on brnt.branch_id = brn.branch_id and brnt.lang = '"+ headers.getLanguage() +"' and brnt.enable_status = 1 and brnt.deleted_status = 0");
        }

        if (aliasTables.contains("opsbrn")) {

            sql.LEFT_OUTER_JOIN("branch as opsbrn on opsbrn.branch_id = uau.operation_branch_id");
            sql.LEFT_OUTER_JOIN("branch_title as opsbrnt on opsbrnt.branch_id = opsbrn.branch_id and opsbrnt.lang = '"+ headers.getLanguage() +"' and opsbrnt.enable_status = 1 and opsbrnt.deleted_status = 0");
        }

        if (aliasTables.contains("cud")) {

            sql.LEFT_OUTER_JOIN("company_user_department as cud on cud.company_user_department_id = uau.company_user_department_id");
            sql.LEFT_OUTER_JOIN("company_user_department_title as cudt on cudt.company_user_department_id = cud.company_user_department_id and cudt.lang = '"+ headers.getLanguage() +"' and cudt.enable_status = 1 and cudt.deleted_status = 0");
        }

        if (aliasTables.contains("cup")) {

            sql.LEFT_OUTER_JOIN("company_user_position as cup on cup.company_user_position_id = uau.company_user_position_id");
            sql.LEFT_OUTER_JOIN("company_user_position_title as cupt on cupt.company_user_position_id = cup.company_user_position_id and cupt.lang = '"+ headers.getLanguage() +"' and cupt.enable_status = 1 and cupt.deleted_status = 0");
        }

        if (aliasTables.contains("uaucrb")) {

            sql.LEFT_OUTER_JOIN("user_auth as uaucrb on uaucrb.user_auth_id = uau.created_by");

        }

        if (aliasTables.contains("uauupb")) {

            sql.LEFT_OUTER_JOIN("user_auth as uauupb on uauupb.user_auth_id = uau.updated_by");

        }

        // WHERE

        sql.WHERE("uau.visible_status = 1", "uau.deleted_status = 0");

        if (headers.getCompany() != null && headers.getCompany().getCompanyId() != null) {
            sql.AND();
            sql.WHERE("uau.company_id" + appUtil.uuidToStringWithQuote(headers.getCompany().getCompanyId()));
        }

        if (subCompanyIds != null && !subCompanyIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, subCompanyIds,1);
            sql.AND();
            sql.WHERE("uau.sub_company_id" + strCondition);
        }

        if (branchIds != null && !branchIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, branchIds, 1);
            sql.AND();
            sql.WHERE("uau.branch_id" + strCondition);
        }

        if (operationBranchIds != null && !operationBranchIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, operationBranchIds, 1);
            sql.AND();
            sql.WHERE("uau.operation_branch_id" + strCondition);
        }

        if (companyUserPositionIds != null && !companyUserPositionIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyUserPositionIds, 1);
            sql.AND();
            sql.WHERE("uau.company_user_position_id" + strCondition);
        }

        if (companyUserDepartmentIds != null && !companyUserDepartmentIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyUserDepartmentIds, 1);
            sql.AND();
            sql.WHERE("uau.company_user_department_id" + strCondition);
        }

        if (accountNumbers != null && !accountNumbers.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, accountNumbers);
            sql.AND();
            sql.WHERE("lower(uau.account_number)" + strCondition);
        }

        if (usernames != null && !usernames.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, usernames);
            sql.AND();
            sql.WHERE("lower(uau.username)" + strCondition);
        }

        if (operationActiveStatus != null) {
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (uau.operation_active_at <= now() and (uau.operation_expire_at > now( ) or uau.operation_expire_at is null)) " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + operationActiveStatus
            );
        }

        if (activeStatus != null) {
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (uau.active_at <= now() and (uau.expire_at > now( ) or uau.expire_at is null)) and uau.enable_status = 1 and uau.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("uau.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(uau.username)" + strCondition +
                    "or lower(uau.account_number)" + strCondition +
                    "or lower(uau.full_name)" + strCondition +
                    ")"
            );
        }

        return sql;
    }

    private SQL listingSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount) {

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

        // BUILDER
        SQL sql = listingSqlBuilder(headers, filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
//        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "uau.user_auth_id") : sql;

        // PAGINATE
        if (!isCount) {

            int pageNum = (int) filter.get("pageNum");
            int pageSize = (int) filter.get("pageSize");

            if (pageSize > 0) {

                sql.LIMIT(pageSize);
                sql.OFFSET((long) (pageNum - 1) * pageSize);
            }
        }

        return sql;
    }
    private SQL listingMobileFavoriteSqlStatement(Headers headers, Map<String, Object> filter, boolean isCount) {

        // BUILDER
        SQL sql = listingMobileFavoriteSqlBuilder(headers, filter);

        // PAGINATE
        if (!isCount) {

            int pageNum = (int) filter.get("pageNum");
            int pageSize = (int) filter.get("pageSize");

            if (pageSize > 0) {

                sql.LIMIT(pageSize);
                sql.OFFSET((long) (pageNum - 1) * pageSize);
            }
        }

        return sql;
    }
    private SQL listingMobileRoleSqlStatement(Headers headers, Map<String, Object> filter, boolean isCount) {

        // BUILDER
        SQL sql = listingMobileRoleSqlBuilder(headers, filter);

        // PAGINATE
        if (!isCount) {

            int pageNum = (int) filter.get("pageNum");
            int pageSize = (int) filter.get("pageSize");

            if (pageSize > 0) {

                sql.LIMIT(pageSize);
                sql.OFFSET((long) (pageNum - 1) * pageSize);
            }
        }

        return sql;
    }

    private SQL listingExportSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers, filter, fields);

        sql.LEFT_OUTER_JOIN("user_auth as cuau on brn.created_by = cuau.user_auth_id");
        queryFields.add("(cuau.username) as brn_created_by_username");
        queryFields.add("(cuau.full_name) as brn_created_by_full_name");

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = sqlUtil.groupBy(sql);

        // SORTING
        sql = sqlUtil.orderBy(sql, sorting, "brn.branch_id");

        // LIMIT
        int pageSize = (int) filter.get("pageSize");
        if (pageSize > 0) {
            sql.LIMIT(pageSize);
        }

        return sql;
    }

    private SQL listingExportSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount) {

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers, filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "brn.branch_id") : sql;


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
    public Integer countMobileAuthorityFavoriteListing(Headers headers, Map<String, Object> filter) {

        String sql = listingMobileFavoriteSqlStatement(headers, filter, true).toString();
        return sqlUtil.recordCountAble(sql);
    }

    @Override
    public List<Map<String, Object>> mobileAuthorityFavoriteList(Headers headers, Map<String, Object> filter){

        String sql = listingMobileFavoriteSqlStatement(headers, filter, false).toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("userAuthMobileAuthorityFavoriteId", appUtil.hasColumn(rs, "user_auth_mobile_authority_favorite_id"));
            objMap.put("companySystemAuthorityId", appUtil.hasColumn(rs, "company_system_authority_id"));
            objMap.put("systemAuthorityId", appUtil.hasColumn(rs, "system_authority_id"));
            objMap.put("systemAuthorityCode", appUtil.hasColumn(rs, "system_authority_code"));
            objMap.put("systemAuthorityStatus", appUtil.hasColumn(rs, "system_authority_status"));
            objMap.put("favoriteOrder", appUtil.hasColumn(rs, "favorite_order"));
            objMap.put("icon", appUtil.hasColumn(rs, "icon"));
            objMap.put("iconUrl", appUtil.hasColumn(rs, "icon_url"));
            objMap.put("image", appUtil.hasColumn(rs, "image"));
            objMap.put("imageUrl", appUtil.hasColumn(rs, "image_url"));
            objMap.put("title", appUtil.hasColumn(rs, "title_lang"));
            objMap.put("subtitle", appUtil.hasColumn(rs, "subtitle_lang"));

            objMap.put("functionCode", appUtil.hasColumn(rs, "function_code"));

            if (appUtil.hasColumn(rs, "function_data") != null) {

                try {

                    objMap.put("functionData", jsonUtil.toMap(new JSONObject((String) appUtil.hasColumn(rs, "function_data"))));

                } catch (JSONException e) {

                    objMap.put("functionData", null);
                }
            }
            else {
                objMap.put("functionData", null);
            }

            return objMap;
        };

        return jdbcTemplate.query(sql, mapper);

    }

    @Override
    public Integer countMobileRoleListing(Headers headers, Map<String, Object> filter) {

        String sql = listingMobileRoleSqlStatement(headers, filter, true).toString();
        return sqlUtil.recordCountAble(sql);
    }

    @Override
    public List<Map<String, Object>> mobileRoleList(Headers headers, Map<String, Object> filter){

        String sql = listingMobileRoleSqlStatement(headers, filter, false).toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("userAuthMobileRoleId", appUtil.hasColumn(rs, "user_auth_mobile_role_id"));
            objMap.put("companyMobileRoleCode", appUtil.hasColumn(rs, "company_mobile_role_code"));
            objMap.put("roleTitle", appUtil.hasColumn(rs, "role_title_lang"));
            objMap.put("primaryStatus", appUtil.hasColumn(rs, "primary_status"));

            return objMap;
        };

        return jdbcTemplate.query(sql, mapper);

    }

    @Override
    public List<Map<String, Object>> export(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingExportSqlStatement(headers, filter, fields, sorting).toString();
        return jdbcTemplate.queryForList(sql);
    }

    @Override
    public Map<String, Object> getDetailByUserAuthId(Headers headers, UUID userAuthId) {

        SQL sql = new SQL();

        sql.FROM("user_auth as uau");
        sql.WHERE("uau.user_auth_id" + appUtil.uuidToStringWithQuote(userAuthId));
        sql.WHERE("uau.deleted_status = 0");

        sql.SELECT("uau.user_auth_id");
        sql.SELECT("uau.account_number");
        sql.SELECT("uau.staff_id");
        sql.SELECT("uau.username");
        sql.SELECT("uau.first_name");
        sql.SELECT("uau.last_name");
        sql.SELECT("uau.full_name");
        sql.SELECT("uau.gender");
        sql.SELECT("uau.contact_phone");
        sql.SELECT("uau.profile_image_id");
        sql.SELECT("uau.operation_active_at");
        sql.SELECT("uau.operation_expire_at");
        sql.SELECT("uau.active_at");
        sql.SELECT("uau.expire_at");
        sql.SELECT("uau.force_change_password");
        sql.SELECT("uau.password_expire_in_second");
        sql.SELECT("uau.password_expire_at");
        sql.SELECT("uau.allow_change_password");
        sql.SELECT("uau.last_change_password_at");
        sql.SELECT("uau.enable_status");

        sql.SELECT("uau.sub_company_id");
        sql.SELECT("uau.branch_id");
        sql.SELECT("uau.operation_branch_id");
        sql.SELECT("uau.company_user_position_id");
        sql.SELECT("uau.company_user_department_id");

        sql.SELECT("uau.created_by");
        sql.SELECT("uau.created_at");
        sql.SELECT("uau.updated_by");
        sql.SELECT("uau.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("userAuthId", appUtil.hasColumn(rs, "user_auth_id"));
            objMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
            objMap.put("staffId", appUtil.hasColumn(rs, "staff_id"));
            objMap.put("username", appUtil.hasColumn(rs, "username"));
            objMap.put("firstName", appUtil.hasColumn(rs, "first_name"));
            objMap.put("lastName", appUtil.hasColumn(rs, "last_name"));
            objMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
            objMap.put("gender", appUtil.hasColumn(rs, "gender"));
            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
            objMap.put("profileImage", fileManagerUtil.getSelectionByFileManagerId(headers, (UUID) appUtil.hasColumn(rs, "profile_image_id"), false));
            objMap.put("operationActiveAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "operation_active_at")));
            objMap.put("operationExpireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "operation_expire_at")));
            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));
            objMap.put("forceChangePassword", appUtil.hasColumn(rs, "force_change_password") != null ? appUtil.hasColumn(rs, "force_change_password") : 0);
            objMap.put("passwordNeverExpire", appUtil.hasColumn(rs, "password_expire_at") != null ? 0 : 1);

            objMap.put("passwordExpireInSecond", appUtil.hasColumn(rs, "password_expire_in_second"));
            objMap.put("passwordExpireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "password_expire_at")));
            objMap.put("allowChangePassword", appUtil.hasColumn(rs, "allow_change_password") != null ? appUtil.hasColumn(rs, "allow_change_password") : 0);
            objMap.put("lastChangePasswordAt", appUtil.hasColumn(rs, "last_change_password_at"));
            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));

            objMap.put("subCompany", subCompanyUtil.getSelectionBySubCompanyId(headers, (UUID) appUtil.hasColumn(rs, "sub_company_id"), false));
            objMap.put("branch", branchUtil.getSelectionByBranchId(headers, (UUID) appUtil.hasColumn(rs, "branch_id"), false));
            objMap.put("operationBranch", branchUtil.getSelectionByBranchId(headers, (UUID) appUtil.hasColumn(rs, "operation_branch_id"), false));
            objMap.put("companyUserPosition", companyUserPositionUtil.getSelectionByCompanyUserPositionId(headers, (UUID) appUtil.hasColumn(rs, "company_user_position_id"), false));
            objMap.put("companyUserDepartment", companyUserDepartmentUtil.getSelectionByCompanyUserDepartmentId(headers, (UUID) appUtil.hasColumn(rs, "company_user_department_id"), false));

            // created info
            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "created_at")));

            // updated info
            objMap.put("updatedBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "updated_by"), false));
            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "updated_at")));

            if (authorityUtil.verify(headers, List.of("DTLUAU"), 0)) {
                objMap.put("userAuthSystemRoles", userAuthSystemRoleUtil.getSelectionListByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "user_auth_id")));
                objMap.put("userAuthSystemRoleAuthorityExtends", userAuthSystemRoleAuthorityExtendUtil.getSelectionListByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "user_auth_id")));
                objMap.put("userAuthMobileRoles", userAuthMobileRoleUtil.getSelectionListByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "user_auth_id")));
                objMap.put("userAuthMobileRoleAuthorityExtends", userAuthMobileRoleAuthorityExtendUtil.getSelectionListByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "user_auth_id")));
            }

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            return null;
        }
    }

    @Override
    public Map<String, Object> getProfileByUsername(Headers headers, String username, Boolean isCheckedExist) {

        String sql = new SQL() {{
            SELECT("*");
            FROM("user_auth as uau");
            WHERE("uau.username = '" + username + "'");
        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> authBranch = branchUtil.getSelectionByBranchId(headers, (UUID) appUtil.hasColumn(rs, "branch_id"), false);
            Map<String, Object> authOperationBranch = branchUtil.getSelectionByBranchId(headers, (UUID) appUtil.hasColumn(rs, "operation_branch_id"), false);

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("userAuthId", appUtil.hasColumn(rs,"user_auth_id"));
            objMap.put("accountNumber", appUtil.hasColumn(rs,"account_number"));
            objMap.put("staffId", appUtil.hasColumn(rs,"staff_id"));
            objMap.put("username", appUtil.hasColumn(rs,"username"));
            objMap.put("fullName", appUtil.hasColumn(rs,"full_name"));
            objMap.put("firstName", appUtil.hasColumn(rs,"first_name"));
            objMap.put("lastName", appUtil.hasColumn(rs,"last_name"));
            objMap.put("gender", appUtil.hasColumn(rs,"gender"));
            objMap.put("contactPhone", appUtil.hasColumn(rs,"contact_phone"));
            objMap.put("forceChangePassword", appUtil.hasColumn(rs,"force_change_password"));

            objMap.put("branch", authBranch);
            objMap.put("operationBranch", authOperationBranch.isEmpty() ? authOperationBranch : authBranch);

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql, mapper);

        } catch (Exception e) {

            if (isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, msgLocaleUtil.setMessage(headers.getRequest(), "USERNAME_NOT_FOUND"));
            }

            return null;
        }
    }

    @Override
    public Map<String, Object> getAuthProfileByUsername(Headers headers, String username, Boolean isCheckedExist) {

        String sql = new SQL() {{

            SELECT("*");

            FROM("user_auth as uau");

            WHERE("uau.username = '" + username + "'");

            AND();
            WHERE("uau.enable_status = 1",
                    "uau.deleted_status = 0"
            );
        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> authBranch = branchUtil.getSelectionWithCompanyByBranchId(headers, (UUID) appUtil.hasColumn(rs, "branch_id"), false);
            Map<String, Object> authOperationBranch = branchUtil.getSelectionWithCompanyByBranchId(headers, (UUID) appUtil.hasColumn(rs, "operation_branch_id"), false);

            LocalDateTime now = LocalDateTime.now();

            Integer passwordExpireIn = appUtil.hasColumn(rs, "password_expire_in_second") != null ? (Integer) appUtil.hasColumn(rs, "password_expire_in_second") : null;
            LocalDateTime passwordExpireAt = appUtil.hasColumn(rs, "password_expire_at") != null ? appUtil.localDateTimePassValue(appUtil.hasColumn(rs, "password_expire_at")) : null;

            boolean isNeverExpire = passwordExpireAt == null && passwordExpireIn == null;
            int passwordExpired = (!isNeverExpire && (passwordExpireAt != null && passwordExpireAt.isBefore(now))) ? 1 : 0;

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("authId", appUtil.hasColumn(rs, "user_auth_id"));
            objMap.put("forceChangePassword", appUtil.hasColumn(rs, "force_change_password"));
            objMap.put("passwordExpired", passwordExpired);

            if ((Integer) objMap.get("forceChangePassword") == 0 && passwordExpired == 0) {

                objMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
                objMap.put("staffId", appUtil.hasColumn(rs, "staff_id"));
                objMap.put("username", appUtil.hasColumn(rs, "username"));
                objMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
                objMap.put("firstName", appUtil.hasColumn(rs, "first_name"));
                objMap.put("lastName", appUtil.hasColumn(rs, "last_name"));
                objMap.put("gender", appUtil.hasColumn(rs, "gender"));
                objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
                objMap.put("branch", authBranch);
                objMap.put("homeBranch", authOperationBranch.isEmpty() ? authOperationBranch : authBranch);
            }

            return objMap;
        };

        try {
            return jdbcTemplate.queryForObject(sql, mapper);
        } catch (Exception e) {
            if (isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, msgLocaleUtil.setMessage(headers.getRequest(), "USERNAME_NOT_FOUND"));
            }
            return null;
        }
    }
}
