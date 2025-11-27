package com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.model.CompanyBranchType;
import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.model.CompanyBranchTypeCreateDto;
import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.model.CompanyBranchTypeFilterDto;
import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.model.CompanyBranchTypeUpdateDto;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
public class CompanyBranchTypeUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cbt.company_branch_type_id");
        fields.add("cbt.company_branch_type_code");
        fields.add("COALESCE(cbtt.branch_type_title, cbt.branch_type_title) as branch_type_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanyBranchTypeFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("companyBranchTypeIds", filterDto != null && filterDto.companyBranchTypeIds() != null ? filterDto.companyBranchTypeIds() : new ArrayList<>());
        filter.put("companyBranchTypeCodes", filterDto != null && filterDto.companyBranchTypeCodes() != null ? filterDto.companyBranchTypeCodes() : new ArrayList<>());
        filter.put("branchTypeTitle", filterDto != null && filterDto.branchTypeTitle() != null? filterDto.branchTypeTitle():null);
        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);
        filter.put("visibleStatus", filterDto != null ? filterDto.visibleStatus() : null);
        filter.put("operationStatus", filterDto != null ? filterDto.operationStatus() : null);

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
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when cbt.active_at <= now() and (cbt.expire_at > now() or cbt.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cbt.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(cbt.created_by) as cbt_created_by");
                            fields.add("(cbtcrb.username) as cbt_created_by_username");
                            fields.add("(cbtcrb.full_name) as cbt_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cbt.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cbt_created_at");
                            }
                            else {
                                fields.add("(cbt.created_at) as cbt_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cbt.created_by) as cbt_created_by");
                            fields.add("(cbtcrb.username) as cbt_created_by_username");
                            fields.add("(cbtcrb.full_name) as cbt_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cbt.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cbt_created_at");
                            }
                            else {
                                fields.add("(cbt.created_at) as cbt_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cbt.updated_by) as cbt_updated_by");
                            fields.add("(cbtupb.username) as cbt_updated_by_username");
                            fields.add("(cbtupb.full_name) as cbt_updated_by_full_name");
                            fields.add("(cbt.updated_at) as cbt_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cbt.updated_by) as cbt_updated_by");
                            fields.add("(cbtupb.username) as cbt_updated_by_username");
                            fields.add("(cbtupb.full_name) as cbt_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cbt.updated_at) as cbt_updated_at");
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

                    case "companyBranchCode":
                        sort.put("field", "cbt.company_branch_type_code");
                        sortFields.add(sort);
                        break;

                    case "branchTitle":
                        sort.put("field", "cbt.branch_type_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "cbt.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cbt.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cbt.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cbt.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }


    public Map<String, Object> selectCompanyBranchTypeSelectionByCompanyBranchTypeId(Headers headers, UUID companyBranchTypeId, Boolean isCheckedExist) {

        String sql = new SQL() {{


        }}.toString();
        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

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
    public Map<String, Object> getSelectionByCompanyBranchTypeId(Headers headers, UUID companyBranchTypeId, Boolean isCheckedExist){

        String sql = new SQL(){{

            FROM("company_branch_type as cbt");

            LEFT_OUTER_JOIN("company_branch_type_title as cbtt on cbtt.company_branch_type_id = cbt.company_branch_type_id and cbtt.lang = '"+ headers.getLanguage() +"' and cbtt.enable_status = 1 and cbtt.deleted_status = 0");

            WHERE("cbt.company_branch_type_id" + appUtil.uuidToStringWithQuote(companyBranchTypeId));

            SELECT("cbt.company_branch_type_id");
            SELECT("cbt.company_branch_type_code");
            SELECT("COALESCE(cbtt.branch_type_title, cbt.branch_type_title) as branch_type_title_lang");

        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("companyBranchTypeId", appUtil.hasColumn(rs, "company_branch_type_id"));
            objMap.put("companyBranchTypCode", appUtil.hasColumn(rs, "company_branch_type_code"));
            objMap.put("branchTypeTitle", appUtil.hasColumn(rs, "branch_type_title_lang"));

            return objMap;

        };

        try {

            return jdbcTemplate.queryForObject(sql, mapper);

        } catch (Exception e) {

            if(isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMPANY_BRANCH_TYPE_ID_NOT_FOUND");

            }

            return null;
        }
    }
    public void createValidation(Headers headers, CompanyBranchTypeCreateDto companyBranchTypeCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanyBranchTypeUpdateDto companyBranchTypeUpdateDto){
        //LOGIC HERE
    }
    public CompanyBranchType data(Headers headers, CompanyBranchType companyBranchType, Integer updateStatus){

        CompanyBranchType data = null;


        //LOGIC HERE

        return data;
    }
}


