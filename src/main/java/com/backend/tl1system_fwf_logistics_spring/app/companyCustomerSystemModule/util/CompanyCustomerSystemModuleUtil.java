package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemModule.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.repository.CompanyCustomerSystemAuthorityDao;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemModule.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemModule.repository.CompanyCustomerSystemModuleRepository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Component
public class CompanyCustomerSystemModuleUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CompanyCustomerSystemModuleMapStruct companyCustomerSystemModuleMapStruct;
    private CompanyCustomerSystemAuthorityDao companyCustomerSystemAuthorityDao;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Autowired
    public void setCompanyCustomerSystemModuleMapStruct(CompanyCustomerSystemModuleMapStruct companyCustomerSystemModuleMapStruct) {
        this.companyCustomerSystemModuleMapStruct = companyCustomerSystemModuleMapStruct;
    }

    @Autowired
    public void setCompanyCustomerSystemAuthorityDao(CompanyCustomerSystemAuthorityDao companyCustomerSystemAuthorityDao) {
        this.companyCustomerSystemAuthorityDao = companyCustomerSystemAuthorityDao;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("ccsm.company_customer_system_module_id");
        fields.add("sm.system_module_code");
        fields.add("COALESCE(ccsmt.module_title, ccsm.module_title) as module_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanyCustomerSystemModuleFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("systemModuleCodes", filterDto != null && filterDto.systemModuleCodes() != null ? filterDto.systemModuleCodes() : new ArrayList<>());
        filter.put("moduleTitle", filterDto != null ? filterDto.moduleTitle() : null);
        filter.put("excludeCompanyCustomerSystemModuleIds", filterDto != null && filterDto.excludeCompanyCustomerSystemModuleIds() != null ? filterDto.excludeCompanyCustomerSystemModuleIds() : new ArrayList<>());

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

                        case "company":
                        case "companyTitle":
                            fields.add("cpn.company_id");
                            fields.add("cpn.company_code");
                            fields.add("cpn.company_title");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when ccsm.active_at <= now() and (ccsm.expire_at > now() or ccsm.expire_at is null) "
                                    +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("ccsm.enable_status");
                            break;

                        case "activeAt":
                            fields.add("ccsm.active_at");
                            break;

                        case "expireAt":
                            fields.add("ccsm.expire_at");
                            break;

                        case "createdInfo":
                            fields.add("(ccsm.created_by) as ccsm_created_by");
                            fields.add("(ccsm.created_at) as ccsm_created_at");

                        case "createdBy":
                            fields.add("(ccsm.created_by) as ccsm_created_by");
                            break;

                        case "createdAt":
                            fields.add("(ccsm.created_at)  as ccsm_created_at");
                            break;

                        case "updatedInfo":
                            fields.add("(ccsm.updated_by) as ccsm_updated_by");
                            fields.add("(ccsm.updated_at) as ccsm_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(ccsm.updated_by) as ccsm_updated_by");
                            break;

                        case "updatedAt":
                            fields.add("(ccsm.updated_at) as ccsm_updated_at");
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

                    case "systemModuleCode":
                        sort.put("field", "sm.system_module_code");
                        sortFields.add(sort);
                        break;

                    case "moduleTitle":
                        sort.put("field", "ccsm.module_title");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "ccsm.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "ccsm.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "ccsm.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "ccsm.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public List<Map<String, Object>> getSelectionWithAuthorityByCompanyCustomerSystemRoleId(Headers headers, UUID companyCustomerSystemRoleId, Boolean isCheckedExist) {

        String sql = new SQL() {{

            FROM("company_customer_system_module as ccsm");

            LEFT_OUTER_JOIN("company_customer_system_module_title as ccsmt on ccsmt.company_customer_system_module_id = ccsm.company_customer_system_module_id and ccsmt.lang = '"+ headers.getLanguage() +"' and ccsmt.enable_status = 1 and ccsmt.deleted_status = 0");
            JOIN("system_module sm on sm.system_module_id = ccsm.system_module_id");
            JOIN("company_customer_system_authority ccsa on ccsm.company_customer_system_module_id = ccsa.company_customer_system_module_id");
            JOIN("company_customer_system_role_authority ccsrau on ccsrau.company_customer_system_authority_id = ccsa.company_customer_system_authority_id");

            WHERE("ccsrau.company_customer_system_role_id" + appUtil.uuidToStringWithQuote(companyCustomerSystemRoleId));

            AND();
            WHERE("sm.enable_status = 1", "sm.deleted_status = 0");

            AND();
            WHERE("ccsm.enable_status = 1", "ccsm.deleted_status = 0");

            AND();
            WHERE("ccsa.enable_status = 1", "ccsa.deleted_status = 0");

            AND();
            WHERE("ccsrau.enable_status = 1", "ccsrau.deleted_status = 0");

            GROUP_BY(
                    "ccsm.company_customer_system_module_id",
                    "sm.system_module_code",
                    "module_title_lang"
            );

            SELECT("ccsm.company_customer_system_module_id");
            SELECT("sm.system_module_code");
            SELECT("COALESCE(ccsmt.module_title, ccsm.module_title) as module_title_lang");

            ORDER_BY("module_title_lang");

        }}.toString();

        var mapper = new RowMapper<Map<String, Object>>() {
            @Override
            public Map<String, Object> mapRow(ResultSet rs, int rowNum) throws SQLException {

                Map<String, Object> objMap = new LinkedHashMap<>();
                objMap.put("companyCustomerSystemModuleId", appUtil.hasColumn(rs,"company_customer_system_module_id"));
                objMap.put("systemModuleCode", appUtil.hasColumn(rs,"system_module_code"));
                objMap.put("moduleTitle", appUtil.hasColumn(rs,"module_title_lang"));
                objMap.put("companyCustomerSystemRoleAuthorities", companyCustomerSystemAuthorityDao.getSelectionByCompanyCustomerSystemRoleIdAndCompanyCustomerSystemModuleId(headers, companyCustomerSystemRoleId, (UUID) appUtil.hasColumn(rs, "company_customer_system_module_id"), false));

                return objMap;
            }
        };

        try {

            return jdbcTemplate.query(sql, mapper);

        } catch (Exception e) {

            if (isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMPANY_CUSTOMER_SYSTEM_ROLE_ID_NOT_FOUND");
            }

            return null;
        }
    }

    public List<Map<String, Object>> getSelectionByCompanyCustomerSystemRoleId(Headers headers, UUID companyCustomerSystemRoleId, Boolean isCheckedExist) {

        String sql = new SQL() {{

            FROM("company_customer_system_module as ccsm");

            LEFT_OUTER_JOIN("company_customer_system_module_title as ccsmt on ccsmt.company_customer_system_module_id = ccsm.company_customer_system_module_id and ccsmt.lang = '"+ headers.getLanguage() +"' and ccsmt.enable_status = 1 and ccsmt.deleted_status = 0");

            JOIN("system_module sm on sm.system_module_id = ccsm.system_module_id");
            JOIN("company_customer_system_authority ccsa on ccsm.company_customer_system_module_id = ccsa.company_customer_system_module_id");
            JOIN("company_customer_system_role_authority ccsrau on ccsrau.company_customer_system_authority_id = ccsa.company_customer_system_authority_id");

            WHERE("ccsrau.company_customer_system_role_id" + appUtil.uuidToStringWithQuote(companyCustomerSystemRoleId));

            AND();
            WHERE("sm.enable_status = 1", "sm.deleted_status = 0");

            AND();
            WHERE("ccsm.enable_status = 1", "ccsm.deleted_status = 0");

            AND();
            WHERE("ccsa.enable_status = 1", "ccsa.deleted_status = 0");

            AND();
            WHERE("ccsrau.enable_status = 1", "ccsrau.deleted_status = 0");

            SELECT_DISTINCT("ccsm.company_customer_system_module_id");
            SELECT("sm.system_module_code");
            SELECT("COALESCE(ccsmt.module_title, ccsm.module_title) as module_title_lang");

        }}.toString();

        var mapper = new RowMapper<Map<String, Object>>() {
            @Override
            public Map<String, Object> mapRow(ResultSet rs, int rowNum) throws SQLException {

                Map<String, Object> objMap = new LinkedHashMap<>();
                objMap.put("companyCustomerSystemModuleId", appUtil.hasColumn(rs,"company_customer_system_module_id"));
                objMap.put("systemModuleCode", appUtil.hasColumn(rs,"system_module_code"));
                objMap.put("moduleTitle", appUtil.hasColumn(rs,"module_title_lang"));

                return objMap;
            }
        };

        try {

            return jdbcTemplate.query(sql, mapper);

        } catch (Exception e) {

            if (isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMPANY_CUSTOMER_SYSTEM_ROLE_ID_NOT_FOUND");
            }

            return null;
        }
    }

    public Map<String, Object> getSelectionByCompanyCustomerSystemModuleId(Headers headers, UUID companyCustomerSystemModuleId, Boolean isCheckedExist) {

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

    public CompanyCustomerSystemModule companyCustomerSystemModuleCreateDtoToCompanyCustomerSystemModule(CompanyCustomerSystemModuleCreateDto createDto){

        return companyCustomerSystemModuleMapStruct.companyCustomerSystemModuleCreateDtoToCompanyCustomerSystemModule(createDto);
    }

    public CompanyCustomerSystemModule companyCustomerSystemModuleUpdateDtoToCompanyCustomerSystemModule(CompanyCustomerSystemModuleUpdateDto updateDto){

        return companyCustomerSystemModuleMapStruct.companyCustomerSystemModuleUpdateDtoToCompanyCustomerSystemModule(updateDto);
    }

    public void createValidation(Headers headers, CompanyCustomerSystemModuleCreateDto companyCustomerSystemModuleCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanyCustomerSystemModuleUpdateDto companyCustomerSystemModuleUpdateDto){
        //LOGIC HERE
    }
    public CompanyCustomerSystemModule data(Headers headers, CompanyCustomerSystemModule companyCustomerSystemModule, Integer updateStatus){

        CompanyCustomerSystemModule data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


