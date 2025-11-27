package com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.util;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository.CompanySystemAuthorityDao;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.model.CompanySystemModuleFilterDto;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Component
@RequiredArgsConstructor
public class CompanySystemModuleUtil {

    private final AppUtil appUtil;
    private final JdbcTemplate jdbcTemplate;
    private final CompanySystemAuthorityDao companySystemAuthorityDao;

    //    <<<<<< LISTING_DEFAULT_FIELDS >>>>>>
    private List<String> listingDefaultFields(Headers headers) {

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("csm.company_system_module_id");
        fields.add("sm.system_module_code");
        fields.add("COALESCE(csmt.module_title, csm.module_title) as module_title_lang");

        return fields;
    }

    //    <<<<<< LISTING_ALL_FIELDS >>>>>>
    private List<String> listingAllFields(Headers headers) {

        List<String> fields = listingDefaultFields(headers);
        fields.add("cpn.company_id");
        fields.add("(" +
                "   case " +
                "       when csm.active_at <= now() and (csm.expire_at > now() or csm.expire_at is null) " +
                "           then 1 " +
                "       else 0" +
                "   end" +
                ") as active_status");

        fields.add("csm.enable_status");
        fields.add("csm.active_at");
        fields.add("csm.expire_at");

        fields.add("(csm.created_by) as csm_created_by");
        fields.add("(csm.created_at) as csm_created_at");

        fields.add("(csm.updated_by) as csm_updated_by");
        fields.add("(csm.updated_at) as csm_updated_at");

        return fields;
    }

    //    <<<<<< GENERATE_LISTING_FILTER >>>>>>
    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize,
                                                     boolean isAllRecord, CompanySystemModuleFilterDto filterDto) {

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("systemModuleCodes", filterDto != null && filterDto.systemModuleCodes() != null ? filterDto.systemModuleCodes() : new ArrayList<>());
        filter.put("moduleTitle", filterDto != null ? filterDto.moduleTitle() : null);
        filter.put("excludeCompanySystemModuleIds", filterDto != null && filterDto.excludeCompanySystemModuleIds() != null ? filterDto.excludeCompanySystemModuleIds() : new ArrayList<>());

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 251) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    //    <<<<<< GENERATE_LISTING_FIELDS >>>>>>
    public List<String> generateListingFields(Headers headers, List<String> requestFields,
                                              List<Map<String, String>> sorting) {

//        <<<<<< DEFAULT_FIELDS >>>>>>
        List<String> fields = listingDefaultFields(headers);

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

                        case "company":
                        case "companyTitle":
                            fields.add("cpn.company_id");
                            fields.add("cpn.company_code");
                            fields.add("cpn.company_title");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when csm.active_at <= now() and (csm.expire_at > now() or csm.expire_at is null) "
                                    +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("csm.enable_status");
                            break;

                        case "activeAt":
                            fields.add("csm.active_at");
                            break;

                        case "expireAt":
                            fields.add("csm.expire_at");
                            break;

                        case "createdInfo":
                            fields.add("(csm.created_by) as csm_created_by");
                            fields.add("(csm.created_at) as csm_created_at");

                        case "createdBy":
                            fields.add("(csm.created_by) as csm_created_by");
                            break;

                        case "createdAt":
                            fields.add("(csm.created_at)  as csm_created_at");
                            break;

                        case "updatedInfo":
                            fields.add("(csm.updated_by) as csm_updated_by");
                            fields.add("(csm.updated_at) as csm_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(csm.updated_by) as csm_updated_by");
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

//        <<<<<< UNIQUE_FIELDS >>>>>>
        return new ArrayList<>(new HashSet<>(fields));
    }

    //    <<<<<< GENERATE_SORTING_FIELDS >>>>>>
    public List<Map<String, String>> generateListingSorting(List<Map<String, String>> sorting) {

        List<Map<String, String>> sortFields = new ArrayList<>();

        if (sorting != null) {

            for (Map<String, String> sort : sorting) {

                switch (sort.get("field")) {

                    case "systemModuleCode":
                        sort.put("field", "sm.system_module_code");
                        sortFields.add(sort);
                        break;

                    case "moduleTitle":
                        sort.put("field", "csm.module_title");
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

    public List<Map<String, Object>> getSelectionWithAuthorityByCompanySystemRoleId(Headers headers, UUID companySystemRoleId, Boolean isCheckedExist) {

        String sql = new SQL() {{

            FROM("company_system_module as csm");

            LEFT_OUTER_JOIN("company_system_module_title as csmt on csmt.company_system_module_id = csm.company_system_module_id and csmt.lang = '"+ headers.getLanguage() +"' and csmt.enable_status = 1 and csmt.deleted_status = 0");
            JOIN("system_module sm on sm.system_module_id = csm.system_module_id");
            JOIN("company_system_authority csa on csm.company_system_module_id = csa.company_system_module_id");
            JOIN("company_system_role_authority csrau on csrau.company_system_authority_id = csa.company_system_authority_id");

            WHERE("csrau.company_system_role_id" + appUtil.uuidToStringWithQuote(companySystemRoleId));

            AND();
            WHERE("sm.enable_status = 1", "sm.deleted_status = 0");

            AND();
            WHERE("csm.enable_status = 1", "csm.deleted_status = 0");

            AND();
            WHERE("csa.enable_status = 1", "csa.deleted_status = 0");

            AND();
            WHERE("csrau.enable_status = 1", "csrau.deleted_status = 0");

            GROUP_BY(
                    "csm.company_system_module_id",
                    "sm.system_module_code",
                    "module_title_lang"
            );

            SELECT("csm.company_system_module_id");
            SELECT("sm.system_module_code");
            SELECT("COALESCE(csmt.module_title, csm.module_title) as module_title_lang");

            ORDER_BY("module_title_lang");

        }}.toString();

        var mapper = new RowMapper<Map<String, Object>>() {
            @Override
            public Map<String, Object> mapRow(ResultSet rs, int rowNum) throws SQLException {

                Map<String, Object> objMap = new LinkedHashMap<>();
                objMap.put("companySystemModuleId", appUtil.hasColumn(rs,"company_system_module_id"));
                objMap.put("systemModuleCode", appUtil.hasColumn(rs,"system_module_code"));
                objMap.put("moduleTitle", appUtil.hasColumn(rs,"module_title_lang"));
                objMap.put("companySystemRoleAuthorities", companySystemAuthorityDao.getSelectionByCompanySystemRoleIdAndCompanySystemModuleId(headers, companySystemRoleId, (UUID) appUtil.hasColumn(rs, "company_system_module_id"), false));

                return objMap;
            }
        };

        try {

            return jdbcTemplate.query(sql, mapper);

        } catch (Exception e) {

            if (isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMPANY_SYSTEM_MODULE_NOT_FOUND");
            }

            return null;
        }
    }

    public List<Map<String, Object>> getSelectionByCompanySystemRoleId(Headers headers, UUID companySystemRoleId, Boolean isCheckedExist) {

        String sql = new SQL() {{

            FROM("company_system_module as csm");

            LEFT_OUTER_JOIN("company_system_module_title as csmt on csmt.company_system_module_id = csm.company_system_module_id and csmt.lang = '"+ headers.getLanguage() +"' and csmt.enable_status = 1 and csmt.deleted_status = 0");

            JOIN("system_module sm on sm.system_module_id = csm.system_module_id");
            JOIN("company_system_authority csa on csm.company_system_module_id = csa.company_system_module_id");
            JOIN("company_system_role_authority csrau on csrau.company_system_authority_id = csa.company_system_authority_id");

            WHERE("csrau.company_system_role_id" + appUtil.uuidToStringWithQuote(companySystemRoleId));

            AND();
            WHERE("sm.enable_status = 1", "sm.deleted_status = 0");

            AND();
            WHERE("csm.enable_status = 1", "csm.deleted_status = 0");

            AND();
            WHERE("csa.enable_status = 1", "csa.deleted_status = 0");

            AND();
            WHERE("csrau.enable_status = 1", "csrau.deleted_status = 0");

            SELECT_DISTINCT("csm.company_system_module_id");
            SELECT("sm.system_module_code");
            SELECT("COALESCE(csmt.module_title, csm.module_title) as module_title_lang");

        }}.toString();

        var mapper = new RowMapper<Map<String, Object>>() {
            @Override
            public Map<String, Object> mapRow(ResultSet rs, int rowNum) throws SQLException {

                Map<String, Object> objMap = new LinkedHashMap<>();
                objMap.put("companySystemModuleId", appUtil.hasColumn(rs,"company_system_module_id"));
                objMap.put("systemModuleCode", appUtil.hasColumn(rs,"system_module_code"));
                objMap.put("moduleTitle", appUtil.hasColumn(rs,"module_title_lang"));

                return objMap;
            }
        };

        try {

            return jdbcTemplate.query(sql, mapper);

        } catch (Exception e) {

            if (isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMPANY_SYSTEM_MODULE_NOT_FOUND");
            }

            return null;
        }
    }
}
