package com.backend.tl1system_fwf_logistics_spring.app.companyUserDepartment.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyUserDepartment.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyUserDepartment.repository.CompanyUserDepartmentRepository;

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

import java.util.*;

@Component
public class CompanyUserDepartmentUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CompanyUserDepartmentRepository companyUserDepartmentRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CompanyUserDepartmentMapStruct companyUserDepartmentMapStruct;

    public CompanyUserDepartmentUtil(CompanyUserDepartmentMapStruct companyUserDepartmentMapStruct) {
        this.companyUserDepartmentMapStruct = companyUserDepartmentMapStruct;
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
    public void setCompanyUserDepartmentRepository(CompanyUserDepartmentRepository companyUserDepartmentRepository) {
        this.companyUserDepartmentRepository = companyUserDepartmentRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }



    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cud.company_user_department_id");
        fields.add("cud.company_user_department_code");
        fields.add("COALESCE(cudt.user_department_title, cud.user_department_title) as user_department_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanyUserDepartmentFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        filter.put("companyIds", headers.getCompany() != null && headers.getCompany().getCompanyId() != null ? List.of(headers.getCompany().getCompanyId()) : new ArrayList<>());
        filter.put("companyUserDepartmentCodes", filterDto != null && filterDto.companyUserDepartmentCodes() != null ? filterDto.companyUserDepartmentCodes() : new ArrayList<>());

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

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when cud.active_at <= now() and (cud.expire_at > now() or cud.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cud.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(cud.created_by) as cud_created_by");
                            fields.add("(cudcrb.username) as cud_created_by_username");
                            fields.add("(cudcrb.full_name) as cud_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cud.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cud_created_at");
                            }
                            else {
                                fields.add("(cud.created_at) as cud_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cud.created_by) as cud_created_by");
                            fields.add("(cudcrb.username) as cud_created_by_username");
                            fields.add("(cudcrb.full_name) as cud_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cud.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cud_created_at");
                            }
                            else {
                                fields.add("(cud.created_at) as cud_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cud.updated_by) as cud_updated_by");
                            fields.add("(cudupb.username) as cud_updated_by_username");
                            fields.add("(cudupb.full_name) as cud_updated_by_full_name");
                            fields.add("(cud.updated_at) as cud_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cud.updated_by) as cud_updated_by");
                            fields.add("(cudupb.username) as cud_updated_by_username");
                            fields.add("(cudupb.full_name) as cud_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cud.updated_at) as cud_updated_at");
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

                    case "companyUserDepartmentCode":
                        sort.put("field", "cud.company_user_department_code");
                        sortFields.add(sort);
                        break;

                    case "userDepartmentTitle":
                        sort.put("field", "user_department_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cud.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cud.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCompanyUserDepartmentId(Headers headers, UUID companyUserDepartmentId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("company_user_department as cud");
        sql.LEFT_OUTER_JOIN("company_user_department_title as cudt on cudt.company_user_department_id = cud.company_user_department_id and cudt.lang = '"+ headers.getLanguage() +"' and cudt.enable_status = 1 and cudt.deleted_status = 0");

        sql.WHERE("cud.company_user_department_id" + appUtil.uuidToStringWithQuote(companyUserDepartmentId));

        sql.WHERE("cud.enable_status = 1", "cud.deleted_status = 0");

        sql.SELECT("cud.company_user_department_id");
        sql.SELECT("cud.company_user_department_code");
        sql.SELECT("COALESCE(cudt.user_department_title, cud.user_department_title) as user_department_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("companyUserDepartmentId", appUtil.hasColumn(rs, "company_user_department_id"));
            objMap.put("companyUserDepartmentCode", appUtil.hasColumn(rs, "company_user_department_code"));
            objMap.put("userDepartmentTitle", appUtil.hasColumn(rs, "user_department_title_lang"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMPANY_USER_DEPARTMENT_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public CompanyUserDepartment companyUserDepartmentCreateDtoToCompanyUserDepartment(CompanyUserDepartmentCreateDto createDto){

        return companyUserDepartmentMapStruct.companyUserDepartmentCreateDtoToCompanyUserDepartment(createDto);
    }

    public CompanyUserDepartment companyUserDepartmentUpdateDtoToCompanyUserDepartment(CompanyUserDepartmentUpdateDto updateDto){

        return companyUserDepartmentMapStruct.companyUserDepartmentUpdateDtoToCompanyUserDepartment(updateDto);
    }

    public void createValidation(Headers headers, CompanyUserDepartmentCreateDto companyUserDepartmentCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanyUserDepartmentUpdateDto companyUserDepartmentUpdateDto){
        //LOGIC HERE
    }
    public CompanyUserDepartment data(Headers headers, CompanyUserDepartment companyUserDepartment, Integer updateStatus){

        CompanyUserDepartment data = null;


        //LOGIC HERE

        return data;
    }
}


