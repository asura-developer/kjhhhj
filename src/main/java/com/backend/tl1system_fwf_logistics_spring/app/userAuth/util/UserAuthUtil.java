package com.backend.tl1system_fwf_logistics_spring.app.userAuth.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.model.CompanyMobileRole;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.repository.CompanyMobileRoleRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository.CompanySystemAuthorityDao;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository.CompanySystemAuthorityDaoImpl;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository.CompanySystemAuthorityRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model.CompanySystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.repository.CompanySystemRoleRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companyUserPosition.util.CompanyUserPositionUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.model.UserAuthMobileAuthorityFavorite;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.model.UserAuthMobileAuthorityFavoriteSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileAuthorityFavorite.repository.UserAuthMobileAuthorityFavoriteRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.model.UserAuthMobileRole;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.model.UserAuthMobileRoleSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.repository.UserAuthMobileRoleRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.model.UserAuthMobileRoleAuthorityExtend;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.repository.UserAuthMobileRoleAuthorityExtendRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRoleSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.repository.UserAuthSystemRoleRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.model.UserAuthSystemRoleAuthorityExtend;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.model.UserAuthSystemRoleAuthorityExtendSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.repository.UserAuthSystemRoleAuthorityExtendRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.*;
import lombok.experimental.ExtensionMethod;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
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
public class UserAuthUtil {

    private SqlUtil sqlUtil;
    private MsgLocaleUtil msgLocaleUtil;
    private PasswordUtil passwordUtil;
    private PasswordEncoder passwordEncoder;
    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private UserAuthMapStruct userAuthMapStruct;
    private UserAuthRepository userAuthRepository;
    private CompanySystemRoleRepository companySystemRoleRepository;
    private CompanyMobileRoleRepository companyMobileRoleRepository;
    private UserAuthSystemRoleRepository userAuthSystemRoleRepository;
    private CompanySystemAuthorityRepository companySystemAuthorityRepository;
    private UserAuthSystemRoleAuthorityExtendRepository userAuthSystemRoleAuthorityExtendRepository;
    private UserAuthMobileRoleRepository userAuthMobileRoleRepository;
    private UserAuthMobileRoleAuthorityExtendRepository userAuthMobileRoleAuthorityExtendRepository;
    private UserAuthMobileAuthorityFavoriteRepository userAuthMobileAuthorityFavoriteRepository;
    private AuthorityUtil authorityUtil;
    private CompanyUserPositionUtil companyUserPositionUtil;

    @Autowired
    public void setSqlUtil(SqlUtil sqlUtil) {
        this.sqlUtil = sqlUtil;
    }

    @Autowired
    public void setPasswordUtil(PasswordUtil passwordUtil) {
        this.passwordUtil = passwordUtil;
    }

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setPasswordEncoder(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    @Autowired
    public void setUserAuthMapStruct(UserAuthMapStruct userAuthMapStruct) {
        this.userAuthMapStruct = userAuthMapStruct;
    }

    @Autowired
    public void setUserAuthRepository(UserAuthRepository userAuthRepository) {
        this.userAuthRepository = userAuthRepository;
    }

    @Autowired
    public void setCompanySystemRoleRepository(CompanySystemRoleRepository companySystemRoleRepository) {
        this.companySystemRoleRepository = companySystemRoleRepository;
    }
    @Autowired
    public void setCompanyMobileRoleRepository(CompanyMobileRoleRepository companyMobileRoleRepository) {
        this.companyMobileRoleRepository = companyMobileRoleRepository;
    }

    @Autowired
    public void setUserAuthSystemRoleRepository(UserAuthSystemRoleRepository userAuthSystemRoleRepository) {
        this.userAuthSystemRoleRepository = userAuthSystemRoleRepository;
    }

    @Autowired
    public void setCompanySystemAuthorityRepository(CompanySystemAuthorityRepository companySystemAuthorityRepository) {
        this.companySystemAuthorityRepository = companySystemAuthorityRepository;
    }

    @Autowired
    public void setUserAuthSystemRoleAuthorityExtendRepository(UserAuthSystemRoleAuthorityExtendRepository userAuthSystemRoleAuthorityExtendRepository) {
        this.userAuthSystemRoleAuthorityExtendRepository = userAuthSystemRoleAuthorityExtendRepository;
    }

    @Autowired
    public void setUserAuthMobileRoleAuthorityExtendRepository(UserAuthMobileRoleAuthorityExtendRepository userAuthMobileRoleAuthorityExtendRepository) {
        this.userAuthMobileRoleAuthorityExtendRepository = userAuthMobileRoleAuthorityExtendRepository;
    }

    @Autowired
    public void setUserAuthMobileRoleRepository(UserAuthMobileRoleRepository userAuthMobileRoleRepository) {
        this.userAuthMobileRoleRepository = userAuthMobileRoleRepository;
    }
    @Autowired
    public void setUserAuthMobileAuthorityFavoriteRepository(UserAuthMobileAuthorityFavoriteRepository userAuthMobileAuthorityFavoriteRepository) {
        this.userAuthMobileAuthorityFavoriteRepository = userAuthMobileAuthorityFavoriteRepository;
    }

    @Autowired
    public void setAuthorityUtil(@Lazy AuthorityUtil authorityUtil) {
        this.authorityUtil = authorityUtil;
    }

    @Autowired
    public void setCompanyUserPositionUtil(CompanyUserPositionUtil companyUserPositionUtil) {
        this.companyUserPositionUtil = companyUserPositionUtil;
    }

    private String generateAccountNumber() {

        int accountNumber;

        do {

            accountNumber = new Random().nextInt(100001, 999999);

        } while (sqlUtil.findRecordExistString("user_auth", "account_number", Integer.toString(accountNumber)));

        return String.valueOf(accountNumber);
    }

    private List<String> listingDefaultFields(Headers headers) {

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("uau.user_auth_id");
        fields.add("uau.account_number");
        fields.add("uau.username");

        return fields;
    }

    private List<String> listingAllFields(Headers headers) {

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, UserAuthFilterDto filterDto) {

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("subCompanyIds", filterDto != null && filterDto.subCompanyIds() != null ? filterDto.subCompanyIds() : new ArrayList<>());
        filter.put("branchIds", filterDto != null && filterDto.branchIds() != null ? filterDto.branchIds() : new ArrayList<>());
        filter.put("companyUserPositionIds", filterDto != null && filterDto.companyUserPositionIds() != null ? filterDto.companyUserPositionIds() : new ArrayList<>());
        filter.put("companyUserDepartmentIds", filterDto != null && filterDto.companyUserDepartmentIds() != null ? filterDto.companyUserDepartmentIds() : new ArrayList<>());
        filter.put("accountNumbers", filterDto != null && filterDto.accountNumbers() != null ? filterDto.accountNumbers() : new ArrayList<>());
        filter.put("usernames", filterDto != null && filterDto.usernames() != null ? filterDto.usernames() : new ArrayList<>());
        filter.put("operationBranchIds", filterDto != null && filterDto.operationBranchIds() != null ? filterDto.operationBranchIds() : new ArrayList<>());

        filter.put("operationActiveStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 251) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    public Map<String, Object> generateFavoriteListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, UserAuthMobileAuthorityFavoriteFilterDto filterDto) {

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("platformCode", filterDto != null && filterDto.platformCode() != null ? filterDto.platformCode() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 251) ? pageSize : 25));

        return filter;
    }
    public Map<String, Object> generateMobileRoleListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord) {

        Map<String, Object> filter = new LinkedHashMap<>();

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 251) ? pageSize : 25));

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

                if (sorting != null) {

                    // Merge requestFields + sortingField
                    for (Map<String, String> stringStringMap : sorting) {

                        requestFields.add(stringStringMap.get("field"));
                    }
                }

                // Add required fields
                for (String requestField : requestFields) {

                    switch (requestField) {

                        case "staffId":
                            fields.add("uau.staff_id");
                            break;

                        case "firstName":
                            fields.add("uau.first_name");
                            break;

                        case "lastName":
                            fields.add("uau.last_name");
                            break;

                        case "fullName":
                            fields.add("uau.full_name");
                            break;

                        case "gender":
                            fields.add("uau.gender");
                            break;

                        case "contactPhone":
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

                        case "branch":
                            fields.add("(brn.branch_id) as brn_branch_id");
                            fields.add("(brn.branch_code) as brn_branch_code");
                            fields.add("COALESCE(brnt.branch_title, brn.branch_title) as brn_branch_title_lang");
                            break;

                        case "operationBranch":
                            fields.add("(opsbrn.branch_id) as opsbrn_branch_id");
                            fields.add("(opsbrn.branch_code) as opsbrn_branch_code");
                            fields.add("COALESCE(opsbrnt.branch_title, opsbrn.branch_title) as opsbrn_branch_title_lang");
                            break;

                        case "companyUserPosition":
                            fields.add("cup.company_user_position_id");
                            fields.add("cup.company_user_position_code");
                            fields.add("COALESCE(cupt.user_position_title, cup.user_position_title) as user_position_title_lang");
                            break;

                        case "companyUserDepartment":
                            fields.add("cud.company_user_department_id");
                            fields.add("cud.company_user_department_code");
                            fields.add("COALESCE(cudt.user_department_title, cud.user_department_title) as user_department_title_lang");
                            break;

                        case "operationActiveStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when uau.operation_active_at <= now() and (uau.operation_expire_at > now() or uau.operation_expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as operation_active_status");
                            break;

                            case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when uau.active_at <= now() and (uau.expire_at > now() or uau.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("uau.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(uau.created_by) as uau_created_by");
                            fields.add("(uaucrb.username) as uau_created_by_username");
                            fields.add("(uaucrb.full_name) as uau_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((uau.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as uau_created_at");
                            } else {
                                fields.add("(uau.created_at) as uau_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(uau.created_by) as uau_created_by");
                            fields.add("(uaucrb.username) as uau_created_by_username");
                            fields.add("(uaucrb.full_name) as uau_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((uau.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as uau_created_at");
                            } else {
                                fields.add("(uau.created_at) as uau_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(uau.updated_by) as uau_updated_by");
                            fields.add("(uauupb.username) as uau_updated_by_username");
                            fields.add("(uauupb.full_name) as uau_updated_by_full_name");
                            fields.add("(uau.updated_at) as uau_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(uau.updated_by) as uau_updated_by");
                            fields.add("(uauupb.username) as uau_updated_by_username");
                            fields.add("(uauupb.full_name) as uau_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(uau.updated_at) as uau_updated_at");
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
                        sort.put("field", "uau.account_number");
                        sortFields.add(sort);
                        break;

                    case "username":
                        sort.put("field", "uau.username");
                        sortFields.add(sort);
                        break;

                    case "firstName":
                        sort.put("field", "uau.first_name");
                        sortFields.add(sort);
                        break;

                    case "lastName":
                        sort.put("field", "uau.last_name");
                        sortFields.add(sort);
                        break;

                    case "fullName":
                        sort.put("field", "uau.full_name");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "uau.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "uau.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "uau.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "uau.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }

    public Map<String, Object> getSelectionByUserAuthId(Headers headers, UUID userAuthId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("user_auth as uau");

        sql.WHERE("uau.user_auth_id" + appUtil.uuidToStringWithQuote(userAuthId));
        sql.WHERE("uau.deleted_status = 0");

        sql.SELECT("uau.user_auth_id");
        sql.SELECT("uau.username");
        sql.SELECT("uau.full_name");


        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("userAuthId", appUtil.hasColumn(rs, "user_auth_id"));
            objMap.put("username", appUtil.hasColumn(rs, "username"));
            objMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
            return objMap;
        };
        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "USER_ID_NOT_FOUND");
            }

            return null;
        }
    }

    public Map<String, Object> getByUserAuthId(Headers headers, UUID userAuthId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("user_auth as uau");

        sql.WHERE("uau.user_auth_id" + appUtil.uuidToStringWithQuote(userAuthId));
        sql.WHERE("uau.deleted_status = 0");

        sql.SELECT("uau.user_auth_id");
        sql.SELECT("uau.username");
        sql.SELECT("uau.full_name");
        sql.SELECT("uau.contact_phone");
        sql.SELECT("uau.company_user_position_id");


        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("userAuthId", appUtil.hasColumn(rs, "user_auth_id"));
            objMap.put("username", appUtil.hasColumn(rs, "username"));
            objMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
            objMap.put("companyUserPosition", companyUserPositionUtil.getSelectionByCompanyUserPositionId(headers, (UUID) appUtil.hasColumn(rs, "company_user_position_id"), false));

            return objMap;
        };
        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "USER_ID_NOT_FOUND");
            }

            return null;
        }
    }

    public UserAuth userAuthCreateDtoToUserAuth(UserAuthCreateDto userAuthCreateDto) {

        UserAuth userAuth = userAuthMapStruct.userAuthCreateDtoToUserAuth(userAuthCreateDto);

        Integer expireInSeconds = userAuthCreateDto.passwordExpireInSecond() != null && userAuthCreateDto.passwordExpireInSecond() > 0 ? userAuthCreateDto.passwordExpireInSecond() : null;

        int passwordNeverExpire = userAuthCreateDto.passwordNeverExpire() != null ? userAuthCreateDto.passwordNeverExpire() : 0;

        if ((expireInSeconds != null) && passwordNeverExpire != 1) {

            // Convert minutes to Duration
            Duration duration = Duration.ofSeconds(expireInSeconds);

            // Add the duration to the current LocalDateTime
            LocalDateTime passwordExpiryTime = LocalDateTime.now().plus(duration);

            // Set the expiry time on the userAuth object
            userAuth.setPasswordExpireAt(passwordExpiryTime);
        } else {

            userAuth.setPasswordExpireAt(null);
            userAuth.setPasswordExpireInSecond(null);
        }

        if (userAuthCreateDto.profileImageId() == null) {
            userAuth.setProfileImage(null);
        }

        // SYSTEM
        userAuth.setUserAuthSystemRoles(userAuth.getUserAuthSystemRoles() != null ? userAuth.getUserAuthSystemRoles() : new ArrayList<>());
        userAuth.setDeletedUserAuthSystemRoleIds(new ArrayList<>());

        userAuth.setUserAuthSystemRoleAuthorityExtends(userAuth.getUserAuthSystemRoleAuthorityExtends() != null ? userAuth.getUserAuthSystemRoleAuthorityExtends() : new ArrayList<>());
        userAuth.setDeletedUserAuthSystemRoleExtendIds(new ArrayList<>());

        // MOBILE
        userAuth.setUserAuthMobileRoles(userAuth.getUserAuthMobileRoles() != null ? userAuth.getUserAuthMobileRoles() : new ArrayList<>());
        userAuth.setDeletedUserAuthMobileRoleIds(new ArrayList<>());

        userAuth.setUserAuthMobileRoleAuthorityExtends(userAuth.getUserAuthMobileRoleAuthorityExtends() != null ? userAuth.getUserAuthMobileRoleAuthorityExtends() : new ArrayList<>());
        userAuth.setDeletedUserAuthMobileRoleExtendIds(new ArrayList<>());

        return userAuth;
    }

    public UserAuth userAuthSaveMobileAuthorityFavoriteDtoToUserAuth(UserAuthSaveMobileAuthorityFavoriteDto favoriteDto){

        return userAuthMapStruct.userAuthSaveMobileAuthorityFavoriteDtoToUserAuth(favoriteDto);
    }
    public UserAuth setMobileAuthorityFavoriteDtoToUserAuth(UserAuthSaveMobileAuthorityFavoriteDto favoriteDto){

        UserAuth userAuth = userAuthMapStruct.userAuthSaveMobileAuthorityFavoriteDtoToUserAuth(favoriteDto);

        if (!userAuth.getUserAuthMobileAuthorityFavorites().isEmpty()){

            for (UserAuthMobileAuthorityFavorite saveFavorite : userAuth.getUserAuthMobileAuthorityFavorites()){

                saveFavorite.setCompanySystemAuthority(null);

            }
        }
        return userAuth;
    }

    public UserAuth userAuthUpdateDtoToUserAuth(UserAuthUpdateDto userAuthUpdateDto) {

        UserAuth userAuth = userAuthMapStruct.userAuthUpdateDtoToUserAuth(userAuthUpdateDto);

        Integer expireInSeconds = userAuthUpdateDto.passwordExpireInSecond() != null && userAuthUpdateDto.passwordExpireInSecond() > 0 ? userAuthUpdateDto.passwordExpireInSecond() : null;

        int passwordNeverExpire = userAuthUpdateDto.passwordNeverExpire() != null ? userAuthUpdateDto.passwordNeverExpire() : 0;

        if ((expireInSeconds != null) && passwordNeverExpire != 1) {

            // Convert minutes to Duration
            Duration duration = Duration.ofSeconds(expireInSeconds);

            // Add the duration to the current LocalDateTime
            LocalDateTime passwordExpiryTime = LocalDateTime.now().plus(duration);

            // Set the expiry time on the userAuth object
            userAuth.setPasswordExpireAt(passwordExpiryTime);
        } else {

            userAuth.setPasswordExpireAt(null);
            userAuth.setPasswordExpireInSecond(null);
        }

        if (userAuthUpdateDto.profileImageId() == null) {
            userAuth.setProfileImage(null);
        }

        // SYSTEM
        userAuth.setUserAuthSystemRoles(userAuth.getUserAuthSystemRoles() != null ? userAuth.getUserAuthSystemRoles() : new ArrayList<>());
        userAuth.setDeletedUserAuthSystemRoleIds(userAuth.getDeletedUserAuthSystemRoleIds() != null ? userAuth.getDeletedUserAuthSystemRoleIds() : new ArrayList<>());

        userAuth.setUserAuthSystemRoleAuthorityExtends(userAuth.getUserAuthSystemRoleAuthorityExtends() != null ? userAuth.getUserAuthSystemRoleAuthorityExtends() : new ArrayList<>());
        userAuth.setDeletedUserAuthSystemRoleExtendIds(userAuth.getDeletedUserAuthSystemRoleExtendIds() != null ? userAuth.getDeletedUserAuthSystemRoleExtendIds() : new ArrayList<>());

        // MOBILE
        userAuth.setUserAuthMobileRoles(userAuth.getUserAuthMobileRoles() != null ? userAuth.getUserAuthMobileRoles() : new ArrayList<>());
        userAuth.setDeletedUserAuthMobileRoleIds(userAuth.getDeletedUserAuthMobileRoleIds() != null ? userAuth.getDeletedUserAuthMobileRoleIds() : new ArrayList<>());

        userAuth.setUserAuthMobileRoleAuthorityExtends(userAuth.getUserAuthMobileRoleAuthorityExtends() != null ? userAuth.getUserAuthMobileRoleAuthorityExtends() : new ArrayList<>());
        userAuth.setDeletedUserAuthMobileRoleExtendIds(userAuth.getDeletedUserAuthMobileRoleExtendIds() != null ? userAuth.getDeletedUserAuthMobileRoleExtendIds() : new ArrayList<>());

        return userAuth;
    }

    public void createValidation(Headers headers, UserAuthCreateDto createDto) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        int countMobileRolePrimaryStatus = 0;

        // CHECK USERNAME EXIST
        UserAuth userAuthExist = userAuthRepository.findByUsername(createDto.username().trim());
        if (!errStatus && userAuthExist != null) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USERNAME_ALREADY_EXIST") + " :(" + createDto.username() + ").";
        }

        // PASSWORD POLICY
        if (!errStatus && (createDto.forceChangePassword() == 0 ? !passwordUtil.isValidPassword(createDto.password()) : !passwordUtil.isValidLength(createDto.password())) ) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_INVALID");
        }

        //CHECK PASSWORD NEVER EXPIRE
        int passwordNeverExpire = createDto.passwordNeverExpire() != null ? createDto.passwordNeverExpire() : 0;

        if (passwordNeverExpire == 0) {

            Integer expireInMinutes = createDto.passwordExpireInSecond() != null ? createDto.passwordExpireInSecond() : null;
            if (expireInMinutes == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_EXPIRE_IN_REQUIRED");
            }
            else if (createDto.passwordExpireInSecond() <= 0){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRE_PASSWORD_EXPIRE_IN_GREATER_THAN_0");
            }
        }

        // CHECK COMPANY SYSTEM ROLE ID VALID
        if (createDto.userAuthSystemRoles() != null && !createDto.userAuthSystemRoles().isEmpty()) {
            for (UserAuthSystemRoleSaveDto userAuthSystemRoleSaveDto : createDto.userAuthSystemRoles()) {

                if (!errStatus && userAuthSystemRoleSaveDto.companySystemRoleId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_ROLE_ID_REQUIRED");
                }

                CompanySystemRole companySystemRole = companySystemRoleRepository.findByCompanySystemRoleIdActive(userAuthSystemRoleSaveDto.companySystemRoleId());

                if (!errStatus && companySystemRole == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_ROLE_ID_NOT_FOUND") + " :(" + userAuthSystemRoleSaveDto.companySystemRoleId() + ").";
                }


            }
        }

        // CHECK COMPANY MOBILE ROLE ID VALID
        if (createDto.userAuthMobileRoles() != null && !createDto.userAuthMobileRoles().isEmpty()) {
            for (UserAuthMobileRoleSaveDto userAuthMobileRoleSaveDto : createDto.userAuthMobileRoles()) {

                countMobileRolePrimaryStatus = userAuthMobileRoleSaveDto.primaryStatus() == 1 ? countMobileRolePrimaryStatus + 1 : countMobileRolePrimaryStatus;

                if (!errStatus && userAuthMobileRoleSaveDto.companyMobileRoleId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_ID_REQUIRED");
                }

                CompanyMobileRole companyMobileRole = companyMobileRoleRepository.findByCompanyMobileRoleIdActive(userAuthMobileRoleSaveDto.companyMobileRoleId());

                if (!errStatus && companyMobileRole == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_ID_NOT_FOUND") + " :(" + userAuthMobileRoleSaveDto.companyMobileRoleId() + ").";
                }

            }
        }

        // CHECK COMPANY SYSTEM AUTHORITY ID VALID
        if (createDto.userAuthSystemRoleAuthorityExtends() != null && !createDto.userAuthSystemRoleAuthorityExtends().isEmpty()) {
            for (UserAuthSystemRoleAuthorityExtendSaveDto userAuthSystemRoleAuthorityExtendSaveDto : createDto.userAuthSystemRoleAuthorityExtends()) {

                if (!errStatus && userAuthSystemRoleAuthorityExtendSaveDto.companySystemAuthorityId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_AUTHORITY_ID_REQUIRED");
                }

                CompanySystemAuthority companySystemAuthority = companySystemAuthorityRepository.findByCompanySystemAuthorityIdActive(userAuthSystemRoleAuthorityExtendSaveDto.companySystemAuthorityId());

                if (!errStatus && companySystemAuthority == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_AUTHORITY_ID_NOT_FOUND") + " :(" + userAuthSystemRoleAuthorityExtendSaveDto.companySystemAuthorityId() + ").";

                }

            }
        }

        if (!errStatus && createDto.userAuthMobileRoles() != null && !createDto.userAuthMobileRoles().isEmpty()) {
            if (countMobileRolePrimaryStatus > 1) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PRIMARY_ALLOW_ONLY_1");
            }
        }

        if (!errStatus && createDto.userAuthMobileRoles() != null && !createDto.userAuthMobileRoles().isEmpty()) {
            if (countMobileRolePrimaryStatus == 0) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PRIMARY_REQUIRED");
            }
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public void updateValidation(Headers headers, UserAuthUpdateDto updateDto) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        int countMobileRolePrimaryStatus = 0;

        UserAuth userAuth = userAuthRepository.findByUserAuthId(updateDto.userAuthId());

        // CHECK USER AUTH ID VALID
        if (userAuth == null) {

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USER_AUTH_ID_NOT_FOUND") + " :(" + updateDto.userAuthId() + ").";
        }

        if (!errStatus && Objects.equals(userAuth.getUsername(), "administrator") && !headers.getOperatedBy().getUsername().equals("administrator")) {
            errStatus = true;
            errCode = HttpStatus.FORBIDDEN;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
        }

        if (!errStatus && Objects.equals(userAuth.getUserAuthId(), headers.getOperatedBy().getUserAuthId())){

            if (!authorityUtil.verify(headers, List.of("OMDUAU"), 0)){
                errStatus = true;
                errCode = HttpStatus.FORBIDDEN;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CANNOT_DO_OWN_MODIFY");
            }
        }

        // PASSWORD POLICY
        if (!errStatus && (updateDto.forceChangePassword() == 0 ? !passwordUtil.isValidPassword(updateDto.password()) : !passwordUtil.isValidLength(updateDto.password())) ) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_INVALID");
        }

        //CHECK PASSWORD NEVER EXPIRE
        int passwordNeverExpire = updateDto.passwordNeverExpire() != null ? updateDto.passwordNeverExpire() : 0;

        if (passwordNeverExpire == 0) {

            Integer expireInMinutes = updateDto.passwordExpireInSecond() != null ? updateDto.passwordExpireInSecond() : null;
            if (expireInMinutes == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_EXPIRE_IN_REQUIRED");
            }
            else if (updateDto.passwordExpireInSecond() <= 0){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRE_PASSWORD_EXPIRE_IN_GREATER_THAN_0");
            }
        }

        // CHECK USERNAME EXIST
        UserAuth usernameExist = userAuthRepository.findByUsername(updateDto.username().trim(), updateDto.userAuthId());

        if (!errStatus && usernameExist != null) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USERNAME_ALREADY_EXIST") + " :(" + updateDto.username() + ").";
        }

        // CHECK COMPANY SYSTEM ROLE ID VALID
        if (updateDto.userAuthSystemRoles() != null && !updateDto.userAuthSystemRoles().isEmpty()) {
            for (UserAuthSystemRoleSaveDto userAuthSystemRoleSaveDto : updateDto.userAuthSystemRoles()) {

                if (!errStatus && userAuthSystemRoleSaveDto.companySystemRoleId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_ROLE_ID_REQUIRED");
                }

                CompanySystemRole companySystemRole = companySystemRoleRepository.findByCompanySystemRoleIdActive(userAuthSystemRoleSaveDto.companySystemRoleId());

                if (!errStatus && companySystemRole == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_ROLE_ID_NOT_FOUND") + " :(" + userAuthSystemRoleSaveDto.companySystemRoleId() + ").";
                }

                // VERIFY USER AUTH AND USER AUTH SYSTEM ROLE
                if (userAuthSystemRoleSaveDto.userAuthSystemRoleId() != null) {

                    UserAuthSystemRole userAuthSystemRole = userAuthSystemRoleRepository.findByUserAuthSystemRoleId(userAuthSystemRoleSaveDto.userAuthSystemRoleId());

                    if (userAuthSystemRole != null) {

                        if (!errStatus && userAuth.getUserAuthId() != userAuthSystemRole.getUserAuth().getUserAuthId()) {

                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USER_AUTH_SYSTEM_ROLE_ID_IS_NOT_UNDER_THIS_USER_AUTH") + " :(" + userAuthSystemRoleSaveDto.userAuthSystemRoleId() + ").";

                        }

                    }
                }
            }
        }

        // CHECK COMPANY MOBILE ROLE ID VALID
        if (updateDto.userAuthMobileRoles() != null && !updateDto.userAuthMobileRoles().isEmpty()) {
            for (UserAuthMobileRoleSaveDto userAuthMobileRoleSaveDto : updateDto.userAuthMobileRoles()) {

                countMobileRolePrimaryStatus = userAuthMobileRoleSaveDto.primaryStatus() == 1 ? countMobileRolePrimaryStatus + 1 : countMobileRolePrimaryStatus;

                if (!errStatus && userAuthMobileRoleSaveDto.companyMobileRoleId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_ID_REQUIRED");
                }

                CompanyMobileRole companyMobileRole = companyMobileRoleRepository.findByCompanyMobileRoleIdActive(userAuthMobileRoleSaveDto.companyMobileRoleId());

                if (!errStatus && companyMobileRole == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_MOBILE_ROLE_ID_NOT_FOUND") + " :(" + userAuthMobileRoleSaveDto.companyMobileRoleId() + ").";
                }

            }
        }

        // VERIFY DELETE USER AUTH COMPANY SYSTEM ROLE
        if (updateDto.deletedUserAuthSystemRoleIds() != null && !updateDto.deletedUserAuthSystemRoleIds().isEmpty()) {

            for (UUID deletedUserAuthSystemRoleId : updateDto.deletedUserAuthSystemRoleIds()) {

                UserAuthSystemRole userAuthSystemRole = userAuthSystemRoleRepository.findByUserAuthSystemRoleId(deletedUserAuthSystemRoleId);

                if (userAuthSystemRole != null) {

                    if (!errStatus && userAuth.getUserAuthId() != userAuthSystemRole.getUserAuth().getUserAuthId()) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DELETED_USER_AUTH_SYSTEM_ROLE_ID_IS_NOT_UNDER_THIS_USER_AUTH") + " :(" + deletedUserAuthSystemRoleId + ").";

                    }

                }

            }
        }

        // CHECK COMPANY SYSTEM AUTHORITY ID VALID
        if (updateDto.userAuthSystemRoleAuthorityExtends() != null && !updateDto.userAuthSystemRoleAuthorityExtends().isEmpty()) {
            for (UserAuthSystemRoleAuthorityExtendSaveDto userAuthSystemRoleAuthorityExtendSaveDto : updateDto.userAuthSystemRoleAuthorityExtends()) {

                if (!errStatus && userAuthSystemRoleAuthorityExtendSaveDto.companySystemAuthorityId() == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_AUTHORITY_ID_REQUIRED");
                }

                CompanySystemAuthority companySystemAuthority = companySystemAuthorityRepository.findByCompanySystemAuthorityIdActive(userAuthSystemRoleAuthorityExtendSaveDto.companySystemAuthorityId());

                if (!errStatus && companySystemAuthority == null) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_AUTHORITY_ID_NOT_FOUND") + " :(" + userAuthSystemRoleAuthorityExtendSaveDto.companySystemAuthorityId() + ").";

                }

                // VERIFY USER AUTH AND COMPANY SYSTEM AUTHORITY
                if (userAuthSystemRoleAuthorityExtendSaveDto.companySystemAuthorityId() != null) {

                    UserAuthSystemRoleAuthorityExtend userAuthSystemRoleAuthorityExtend = userAuthSystemRoleAuthorityExtendRepository.findByUserAuthSystemRoleExtendId(userAuthSystemRoleAuthorityExtendSaveDto.userAuthSystemRoleExtendId());

                    if (userAuthSystemRoleAuthorityExtend != null) {

                        if (!errStatus && userAuth.getUserAuthId() != userAuthSystemRoleAuthorityExtend.getUserAuth().getUserAuthId()) {

                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USER_AUTH_SYSTEM_ROLE_AUTHORITY_EXTEND_ID_IS_NOT_UNDER_THIS_USER_AUTH") + " :(" + userAuthSystemRoleAuthorityExtendSaveDto.userAuthSystemRoleExtendId() + ").";

                        }

                    }
                }

            }
        }

        // VERIFY DELETE USER AUTH SYSTEM ROLE EXTEND ID
        if (updateDto.deletedUserAuthSystemRoleExtendIds() != null && !updateDto.deletedUserAuthSystemRoleExtendIds().isEmpty()) {

            for (UUID deletedUserAuthSystemRoleExtendIds : updateDto.deletedUserAuthSystemRoleExtendIds()) {

                UserAuthSystemRoleAuthorityExtend userAuthSystemRoleAuthorityExtend = userAuthSystemRoleAuthorityExtendRepository.findByUserAuthSystemRoleExtendId(deletedUserAuthSystemRoleExtendIds);

                if (userAuthSystemRoleAuthorityExtend != null) {

                    if (!errStatus && userAuth.getUserAuthId() != userAuthSystemRoleAuthorityExtend.getUserAuth().getUserAuthId()) {

                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DELETED_USER_AUTH_SYSTEM_ROLE_AUTHORITY_EXTEND_ID_IS_NOT_UNDER_THIS_USER_AUTH") + " :(" + deletedUserAuthSystemRoleExtendIds + ").";

                    }

                }

            }

        }

        if (!errStatus && updateDto.userAuthMobileRoles() != null && !updateDto.userAuthMobileRoles().isEmpty()) {
            if (countMobileRolePrimaryStatus > 1) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PRIMARY_ALLOW_ONLY_1");
            }
        }

        if (!errStatus && updateDto.userAuthMobileRoles() != null && !updateDto.userAuthMobileRoles().isEmpty()) {
            if (countMobileRolePrimaryStatus == 0) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PRIMARY_REQUIRED");
            }
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);

        }
    }

    public void saveMobileAuthorityFavoriteValidation(Headers headers, UserAuthSaveMobileAuthorityFavoriteDto favoriteDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        for (UserAuthMobileAuthorityFavoriteSaveDto userAuthMobileAuthorityFavoriteSaveDto: favoriteDto.userAuthMobileAuthorityFavorites()){

            if (userAuthMobileAuthorityFavoriteSaveDto.companySystemAuthorityId() == null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_AUTHORITY_ID_REQUIRED");
            }

            if (!errStatus && companySystemAuthorityRepository.findByCompanySystemAuthorityIdActive(userAuthMobileAuthorityFavoriteSaveDto.companySystemAuthorityId()) == null){
                errStatus = true;
                errCode = HttpStatus.NOT_FOUND;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_SYSTEM_AUTHORITY_ID_NOT_FOUND") + " :(" + userAuthMobileAuthorityFavoriteSaveDto.companySystemAuthorityId() + ").";
            }
        }


        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);

        }
    }

    public void setMobileAuthorityFavoriteOrderValidation(Headers headers, UserAuthSaveMobileAuthorityFavoriteDto favoriteDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        for (UserAuthMobileAuthorityFavoriteSaveDto userAuthMobileAuthorityFavoriteSaveDto: favoriteDto.userAuthMobileAuthorityFavorites()){

            if (userAuthMobileAuthorityFavoriteSaveDto.userAuthMobileAuthorityFavoriteId() == null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USER_AUTH_MOBILE_AUTHORITY_FAVORITE_ID_REQUIRED");
            }

            if (!errStatus && userAuthMobileAuthorityFavoriteSaveDto.favoriteOrder() == null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "FAVORITE_ORDER_REQUIRED");
            }

            if (!errStatus && userAuthMobileAuthorityFavoriteRepository.findByUserAuthMobileAuthorityFavoriteId(userAuthMobileAuthorityFavoriteSaveDto.userAuthMobileAuthorityFavoriteId()) == null){
                errStatus = true;
                errCode = HttpStatus.NOT_FOUND;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USER_AUTH_MOBILE_AUTHORITY_FAVORITE_ID_NOT_FOUND") + " :(" + userAuthMobileAuthorityFavoriteSaveDto.userAuthMobileAuthorityFavoriteId() + ").";
            }
        }


        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);

        }
    }

    public UserAuth data(Headers headers, UserAuth userAuth, Integer updateStatus) {

        UserAuth data;

        if (updateStatus == 0) {

            data = new UserAuth();

            data.setCompany(headers.getCompany());
            data.setSubCompany(headers.getSubCompany());

            data.setAccountNumber(generateAccountNumber());
            data.setUsername(userAuth.getUsername().strAccept(36).replace(" ", "").toLowerCase());

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        } else {

            data = userAuthRepository.findByUserAuthId(userAuth.getUserAuthId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }


        if (!userAuth.getPassword().equals(userAuth.getAuthPassword())) {
            data.setPassword(passwordEncoder.encode(userAuth.getPassword().strAccept(250)));
            data.setSecretPassword(userAuth.getPassword().strAccept(250));

            if (updateStatus == 1) {
                data.setLastChangePasswordAt(headers.getOperatedAt());
            }
        }
        data.setForceChangePassword(userAuth.getForceChangePassword() != null ? userAuth.getForceChangePassword() : 0);
        data.setAllowChangePassword(userAuth.getAllowChangePassword() != null ? userAuth.getAllowChangePassword() : 0 );

        if (updateStatus == 0) {
            data.setPasswordExpireInSecond(userAuth.getPasswordExpireInSecond());
            data.setPasswordExpireAt(userAuth.getPasswordExpireAt());
        }
        else {
            if (userAuth.getPasswordExpireInSecond() != null && userAuth.getPasswordExpireInSecond() > 0) {
                if (!userAuth.getPasswordExpireInSecond().equals(data.getPasswordExpireInSecond())) {
                    data.setPasswordExpireInSecond(userAuth.getPasswordExpireInSecond());
                    data.setPasswordExpireAt(LocalDateTime.now().plusSeconds(userAuth.getPasswordExpireInSecond()));
                }

            }
            else {
                data.setPasswordExpireInSecond(null);
                data.setPasswordExpireAt(null);
            }
        }


        data.setStaffId(userAuth.getStaffId().strAccept(36));
        data.setFullName(userAuth.getFullName().strAccept(200));
        data.setFirstName(userAuth.getFirstName().strAccept(100));
        data.setLastName(userAuth.getLastName().strAccept(100));
        data.setGender(userAuth.getGender());
        data.setContactPhone(Strings.isNotBlank(userAuth.getContactPhone()) ? userAuth.getContactPhone().replace(" ", "").strAccept(100) : null);
        data.setProfileImage(userAuth.getProfileImage());

        data.setBranch(userAuth.getBranch());
        data.setOperationBranch(userAuth.getOperationBranch());

        data.setCompanyUserPosition(userAuth.getCompanyUserPosition());
        data.setCompanyUserDepartment(userAuth.getCompanyUserDepartment());

        data.setOperationActiveAt(userAuth.getOperationActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), userAuth.getOperationActiveAt()) : data.getOperationActiveAt());
        data.setOperationExpireAt(userAuth.getOperationExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), userAuth.getOperationExpireAt()) : null);

        data.setActiveAt(userAuth.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), userAuth.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(userAuth.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), userAuth.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(userAuth.getEnableStatus() != null ? userAuth.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        // SYSTEM ROLE
        List<UUID> deletedUserAuthSystemRoleIds = userAuth.getDeletedUserAuthSystemRoleIds() != null ? appUtil.excludeUUIDBlank(userAuth.getDeletedUserAuthSystemRoleIds()) : new ArrayList<>();

        List<UserAuthSystemRole> userAuthSystemRoles = userAuth.getUserAuthSystemRoles() != null ? userAuth.getUserAuthSystemRoles() : new ArrayList<>();

        // REMOVE USER AUTH SYSTEM ROLE DUPLICATE VALUE
        List<UserAuthSystemRole> newUserAuthSystemRoles = new ArrayList<>();

        for (UserAuthSystemRole userAuthSystemRole : userAuthSystemRoles) {

            boolean isExist = false;

            for (int j = 0; j <= newUserAuthSystemRoles.size() - 1; j++) {

                if (newUserAuthSystemRoles.get(j).getCompanySystemRole().getCompanySystemRoleId().equals(userAuthSystemRole.getCompanySystemRole().getCompanySystemRoleId())) {
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {

                newUserAuthSystemRoles.add(userAuthSystemRole);

            }
        }

        userAuthSystemRoles = newUserAuthSystemRoles;


        for (UserAuthSystemRole userAuthSystemRole : userAuthSystemRoles) {

            if (userAuth.getUserAuthId() != null) {

                UserAuthSystemRole companySystemRoleExist = userAuthSystemRoleRepository.findCompanySystemRoleExistInUserAuth(userAuth.getUserAuthId(), userAuthSystemRole.getCompanySystemRole().getCompanySystemRoleId());

                // REPLACE USER AUTH SYSTEM ROLE ID IF COMPANY SYSTEM ROLE ID ALREADY EXIST
                if (companySystemRoleExist != null) {

                    if (userAuthSystemRole.getUserAuthSystemRoleId() == null) {

                        userAuthSystemRole.setUserAuthSystemRoleId(companySystemRoleExist.getUserAuthSystemRoleId());

                    }

                }
                // REMOVE DELETED USER AUTH SYSTEM ROLE ID ARRAY IF IT EXIST IN USER AUTH SYSTEM ROLE LIST
                boolean deleteExist = false;
                for (UUID deletedUserAuthSystemRoleId : deletedUserAuthSystemRoleIds) {

                    if (deletedUserAuthSystemRoleId.equals(userAuthSystemRole.getUserAuthSystemRoleId())) {

                        deleteExist = true;
                        break;

                    }
                }

                if (deleteExist) {

                    deletedUserAuthSystemRoleIds = appUtil.removeArrayElement(deletedUserAuthSystemRoleIds, userAuthSystemRole.getUserAuthSystemRoleId());

                }

            } else {

                userAuthSystemRole.setUserAuthSystemRoleId(null);

            }
        }

        // USER AUTH COMPANY SYSTEM ROLE AUTHORITY EXTEND DATA
        List<UUID> deletedUserAuthSystemRoleExtendIds = userAuth.getDeletedUserAuthSystemRoleExtendIds() != null ? appUtil.excludeUUIDBlank(userAuth.getDeletedUserAuthSystemRoleExtendIds()) : new ArrayList<>();

        List<UserAuthSystemRoleAuthorityExtend> userAuthSystemRoleAuthorityExtends = userAuth.getUserAuthSystemRoleAuthorityExtends() != null ? userAuth.getUserAuthSystemRoleAuthorityExtends() : new ArrayList<>();

        // REMOVE USER AUTH SYSTEM AUTHORITY EXTEND DUPLICATE VALUE
        List<UserAuthSystemRoleAuthorityExtend> newUserAuthSystemRoleAuthorityExtends = new ArrayList<>();

        for (UserAuthSystemRoleAuthorityExtend userAuthSystemRoleAuthorityExtend : userAuthSystemRoleAuthorityExtends) {

            boolean isExist = false;

            for (int j = 0; j <= newUserAuthSystemRoleAuthorityExtends.size() - 1; j++) {

                if (newUserAuthSystemRoleAuthorityExtends.get(j).getCompanySystemAuthority().getCompanySystemAuthorityId().equals(userAuthSystemRoleAuthorityExtend.getCompanySystemAuthority().getCompanySystemAuthorityId())) {
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {

                userAuthSystemRoleAuthorityExtend.setActiveAt(userAuthSystemRoleAuthorityExtend.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), userAuthSystemRoleAuthorityExtend.getActiveAt()) : null);
                userAuthSystemRoleAuthorityExtend.setExpireAt(userAuthSystemRoleAuthorityExtend.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), userAuthSystemRoleAuthorityExtend.getExpireAt()) : null);

                newUserAuthSystemRoleAuthorityExtends.add(userAuthSystemRoleAuthorityExtend);

            }
        }

        userAuthSystemRoleAuthorityExtends = newUserAuthSystemRoleAuthorityExtends;


        for (UserAuthSystemRoleAuthorityExtend userAuthSystemRoleAuthorityExtend : userAuthSystemRoleAuthorityExtends) {

            if (userAuth.getUserAuthId() != null) {

                UserAuthSystemRoleAuthorityExtend userAuthSystemRoleAuthorityExtendExist = userAuthSystemRoleAuthorityExtendRepository.findCompanySystemAuthorityExistInUserAuth(userAuth.getUserAuthId(), userAuthSystemRoleAuthorityExtend.getCompanySystemAuthority().getCompanySystemAuthorityId());

                // REPLACE USER AUTH SYSTEM AUTHORITY EXTEND ID IF COMPANY SYSTEM AUTHORITY ID ALREADY EXIST
                if (userAuthSystemRoleAuthorityExtendExist != null) {

                    if (userAuthSystemRoleAuthorityExtend.getUserAuthSystemRoleExtendId() == null) {

                        userAuthSystemRoleAuthorityExtend.setUserAuthSystemRoleExtendId(userAuthSystemRoleAuthorityExtendExist.getUserAuthSystemRoleExtendId());

                    }

                }

                // REMOVE DELETED USER AUTH SYSTEM AUTHORITY EXTEND ID ARRAY IF IT EXIST IN USER AUTH SYSTEM AUTHORITY LIST
                boolean deleteExist = false;
                for (UUID deletedUserAuthSystemRoleExtendId : deletedUserAuthSystemRoleExtendIds) {

                    if (deletedUserAuthSystemRoleExtendId.equals(userAuthSystemRoleAuthorityExtend.getUserAuthSystemRoleExtendId())) {

                        deleteExist = true;
                        break;

                    }
                }

                if (deleteExist) {

                    deletedUserAuthSystemRoleExtendIds = appUtil.removeArrayElement(deletedUserAuthSystemRoleExtendIds, userAuthSystemRoleAuthorityExtend.getUserAuthSystemRoleExtendId());

                }

            } else {

                userAuthSystemRoleAuthorityExtend.setUserAuthSystemRoleExtendId(null);

            }
        }

        // MOBILE ROLE
        List<UUID> deletedUserAuthMobileRoleIds = userAuth.getDeletedUserAuthMobileRoleIds() != null ? appUtil.excludeUUIDBlank(userAuth.getDeletedUserAuthMobileRoleIds()) : new ArrayList<>();

        List<UserAuthMobileRole> userAuthMobileRoles = userAuth.getUserAuthMobileRoles() != null ? userAuth.getUserAuthMobileRoles() : new ArrayList<>();

        // REMOVE USER AUTH MOBILE ROLE DUPLICATE VALUE
        List<UserAuthMobileRole> newUserAuthMobileRoles = new ArrayList<>();

        for (UserAuthMobileRole userAuthMobileRole : userAuthMobileRoles) {

            boolean isExist = false;

            for (int j = 0; j <= newUserAuthMobileRoles.size() - 1; j++) {

                if (newUserAuthMobileRoles.get(j).getCompanyMobileRole().getCompanyMobileRoleId().equals(userAuthMobileRole.getCompanyMobileRole().getCompanyMobileRoleId())) {
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {

                newUserAuthMobileRoles.add(userAuthMobileRole);

            }
        }

        userAuthMobileRoles = newUserAuthMobileRoles;


        for (UserAuthMobileRole userAuthMobileRole : userAuthMobileRoles) {

            if (userAuth.getUserAuthId() != null) {

                UserAuthMobileRole companyMobileRoleExist = userAuthMobileRoleRepository.findCompanyMobileRoleExistInUserAuth(userAuth.getUserAuthId(), userAuthMobileRole.getCompanyMobileRole().getCompanyMobileRoleId());

                // REPLACE USER AUTH MOBILE ROLE ID IF COMPANY MOBILE ROLE ID ALREADY EXIST
                if (companyMobileRoleExist != null) {

                    if (userAuthMobileRole.getUserAuthMobileRoleId() == null) {

                        userAuthMobileRole.setUserAuthMobileRoleId(companyMobileRoleExist.getUserAuthMobileRoleId());

                    }

                }

                // REMOVE DELETED USER AUTH MOBILE ROLE ID ARRAY IF IT EXIST IN USER AUTH MOBILE ROLE LIST
                boolean deleteExist = false;
                for (UUID deletedUserAuthMobileRoleId : deletedUserAuthMobileRoleIds) {

                    if (deletedUserAuthMobileRoleId.equals(userAuthMobileRole.getUserAuthMobileRoleId())) {

                        deleteExist = true;
                        break;

                    }
                }

                if (deleteExist) {

                    deletedUserAuthMobileRoleIds = appUtil.removeArrayElement(deletedUserAuthMobileRoleIds, userAuthMobileRole.getUserAuthMobileRoleId());

                }

            } else {

                userAuthMobileRole.setUserAuthMobileRoleId(null);

            }
        }

        // USER AUTH COMPANY MOBILE ROLE AUTHORITY EXTEND DATA
        List<UUID> deletedUserAuthMobileRoleExtendIds = userAuth.getDeletedUserAuthMobileRoleExtendIds() != null ? appUtil.excludeUUIDBlank(userAuth.getDeletedUserAuthMobileRoleExtendIds()) : new ArrayList<>();

        List<UserAuthMobileRoleAuthorityExtend> userAuthMobileRoleAuthorityExtends = userAuth.getUserAuthMobileRoleAuthorityExtends() != null ? userAuth.getUserAuthMobileRoleAuthorityExtends() : new ArrayList<>();

        // REMOVE USER AUTH MOBILE AUTHORITY EXTEND DUPLICATE VALUE
        List<UserAuthMobileRoleAuthorityExtend> newUserAuthMobileRoleAuthorityExtends = new ArrayList<>();

        for (UserAuthMobileRoleAuthorityExtend userAuthMobileRoleAuthorityExtend : userAuthMobileRoleAuthorityExtends) {

            boolean isExist = false;

            for (int j = 0; j <= newUserAuthMobileRoleAuthorityExtends.size() - 1; j++) {

                if (newUserAuthMobileRoleAuthorityExtends.get(j).getCompanySystemAuthority().getCompanySystemAuthorityId().equals(userAuthMobileRoleAuthorityExtend.getCompanySystemAuthority().getCompanySystemAuthorityId())) {
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {

                userAuthMobileRoleAuthorityExtend.setActiveAt(userAuthMobileRoleAuthorityExtend.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), userAuthMobileRoleAuthorityExtend.getActiveAt()) : null);
                userAuthMobileRoleAuthorityExtend.setExpireAt(userAuthMobileRoleAuthorityExtend.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), userAuthMobileRoleAuthorityExtend.getExpireAt()) : null);
                newUserAuthMobileRoleAuthorityExtends.add(userAuthMobileRoleAuthorityExtend);

            }
        }

        userAuthMobileRoleAuthorityExtends = newUserAuthMobileRoleAuthorityExtends;


        for (UserAuthMobileRoleAuthorityExtend userAuthMobileRoleAuthorityExtend : userAuthMobileRoleAuthorityExtends) {

            if (userAuth.getUserAuthId() != null) {

                UserAuthMobileRoleAuthorityExtend userAuthMobileRoleAuthorityExtendExist = userAuthMobileRoleAuthorityExtendRepository.findCompanySystemAuthorityExistInUserAuth(userAuth.getUserAuthId(), userAuthMobileRoleAuthorityExtend.getCompanySystemAuthority().getCompanySystemAuthorityId());

                // REPLACE USER AUTH MOBILE AUTHORITY EXTEND ID IF COMPANY MOBILE AUTHORITY ID ALREADY EXIST
                if (userAuthMobileRoleAuthorityExtendExist != null) {

                    if (userAuthMobileRoleAuthorityExtend.getUserAuthMobileRoleExtendId() == null) {

                        userAuthMobileRoleAuthorityExtend.setUserAuthMobileRoleExtendId(userAuthMobileRoleAuthorityExtendExist.getUserAuthMobileRoleExtendId());

                    }

                }

                // REMOVE DELETED USER AUTH MOBILE AUTHORITY EXTEND ID ARRAY IF IT EXIST IN USER AUTH MOBILE AUTHORITY LIST
                boolean deleteExist = false;
                for (UUID deletedUserAuthMobileRoleExtendId : deletedUserAuthMobileRoleExtendIds) {

                    if (deletedUserAuthMobileRoleExtendId.equals(userAuthMobileRoleAuthorityExtend.getUserAuthMobileRoleExtendId())) {

                        deleteExist = true;
                        break;

                    }
                }

                if (deleteExist) {

                    deletedUserAuthMobileRoleExtendIds = appUtil.removeArrayElement(deletedUserAuthMobileRoleExtendIds, userAuthMobileRoleAuthorityExtend.getUserAuthMobileRoleExtendId());

                }

            } else {

                userAuthMobileRoleAuthorityExtend.setUserAuthMobileRoleExtendId(null);

            }
        }


        data.setUserAuthSystemRoles(userAuthSystemRoles);
        data.setDeletedUserAuthSystemRoleIds(userAuth.getUserAuthId() != null ? deletedUserAuthSystemRoleIds : new ArrayList<>());

        data.setUserAuthSystemRoleAuthorityExtends(userAuthSystemRoleAuthorityExtends);
        data.setDeletedUserAuthSystemRoleExtendIds(userAuth.getUserAuthId() != null ? deletedUserAuthSystemRoleExtendIds : new ArrayList<>());

        data.setUserAuthMobileRoles(userAuthMobileRoles);
        data.setDeletedUserAuthMobileRoleIds(userAuth.getUserAuthId() != null ? deletedUserAuthMobileRoleIds : new ArrayList<>());

        data.setUserAuthMobileRoleAuthorityExtends(userAuthMobileRoleAuthorityExtends);
        data.setDeletedUserAuthMobileRoleExtendIds(userAuth.getUserAuthId() != null ? deletedUserAuthMobileRoleExtendIds : new ArrayList<>());

        return data;
    }

    public UserAuth saveMobileAuthorityFavoriteData(Headers headers, UserAuth userAuth){

        UserAuth data = userAuthRepository.findByUserAuthId(headers.getOperatedBy().getUserAuthId());

        List<UUID> deletedUserAuthMobileAuthorityFavoriteIds = userAuth.getDeletedUserAuthMobileAuthorityFavoriteIds() != null ? appUtil.excludeUUIDBlank(userAuth.getDeletedUserAuthMobileAuthorityFavoriteIds()) : new ArrayList<>();

        List<UserAuthMobileAuthorityFavorite> userAuthMobileAuthorityFavorites = userAuth.getUserAuthMobileAuthorityFavorites() != null ? userAuth.getUserAuthMobileAuthorityFavorites() : new ArrayList<>();

        List<UserAuthMobileAuthorityFavorite> newUserAuthMobileAuthorityFavorites = new ArrayList<>();
        for (UserAuthMobileAuthorityFavorite userAuthMobileAuthorityFavorite : userAuthMobileAuthorityFavorites){

            userAuthMobileAuthorityFavorite.setUserAuth(headers.getOperatedBy());

            boolean isExist = false;

            for (int j = 0; j <= newUserAuthMobileAuthorityFavorites.size() - 1; j++) {

                if (newUserAuthMobileAuthorityFavorites.get(j).getCompanySystemAuthority().getCompanySystemAuthorityId().equals(userAuthMobileAuthorityFavorite.getCompanySystemAuthority().getCompanySystemAuthorityId())) {
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {

                newUserAuthMobileAuthorityFavorites.add(userAuthMobileAuthorityFavorite);

            }
        }

        userAuthMobileAuthorityFavorites = newUserAuthMobileAuthorityFavorites;

        for (UserAuthMobileAuthorityFavorite userAuthMobileAuthorityFavorite : userAuthMobileAuthorityFavorites) {

            // REPLACE USER AUTH MOBILE AUTHORITY FAVORITE ID IF ALREADY EXIST
            UserAuthMobileAuthorityFavorite userAuthMobileAuthorityFavoriteExist = userAuthMobileAuthorityFavoriteRepository.findCompanySystemAuthorityIdExistInUserAuth(userAuthMobileAuthorityFavorite.getUserAuth().getUserAuthId(), userAuthMobileAuthorityFavorite.getCompanySystemAuthority().getCompanySystemAuthorityId());

            if (userAuthMobileAuthorityFavoriteExist != null) {

                if (userAuthMobileAuthorityFavorite.getUserAuthMobileAuthorityFavoriteId() == null) {

                    userAuthMobileAuthorityFavorite.setUserAuthMobileAuthorityFavoriteId(userAuthMobileAuthorityFavoriteExist.getUserAuthMobileAuthorityFavoriteId());

                }
            }

            // REMOVE DELETED USER AUTH MOBILE AUTHORITY FAVORITE ID ARRAY IF IT EXIST IN USER AUTH MOBILE AUTHORITY FAVORITE LIST
            boolean deleteExist = false;
            for (UUID deletedUserAuthMobileAuthorityFavoriteId : deletedUserAuthMobileAuthorityFavoriteIds) {

                if (deletedUserAuthMobileAuthorityFavoriteId.equals(userAuthMobileAuthorityFavorite.getUserAuthMobileAuthorityFavoriteId())) {

                    deleteExist = true;
                    break;

                }
            }

            if (deleteExist) {

                deletedUserAuthMobileAuthorityFavoriteIds = appUtil.removeArrayElement(deletedUserAuthMobileAuthorityFavoriteIds, userAuthMobileAuthorityFavorite.getUserAuthMobileAuthorityFavoriteId());

            }

        }

        data.setUserAuthMobileAuthorityFavorites(userAuthMobileAuthorityFavorites);
        data.setDeletedUserAuthMobileAuthorityFavoriteIds(deletedUserAuthMobileAuthorityFavoriteIds);

        return data;

    }

    public UserAuth setMobileAuthorityFavoriteOrderData(Headers headers, UserAuth userAuth){

        UserAuth data = userAuthRepository.findByUserAuthId(headers.getOperatedBy().getUserAuthId());

        List<UserAuthMobileAuthorityFavorite> userAuthMobileAuthorityFavorites = userAuth.getUserAuthMobileAuthorityFavorites() != null ? userAuth.getUserAuthMobileAuthorityFavorites() : new ArrayList<>();

        data.setUserAuthMobileAuthorityFavorites(userAuthMobileAuthorityFavorites);

        return data;

    }
}
