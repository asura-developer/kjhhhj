package com.backend.tl1system_fwf_logistics_spring.app.companyUserPosition.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyUserPosition.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyUserPosition.repository.CompanyUserPositionRepository;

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
public class CompanyUserPositionUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CompanyUserPositionRepository companyUserPositionRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CompanyUserPositionMapStruct companyUserPositionMapStruct;

    public CompanyUserPositionUtil(CompanyUserPositionMapStruct companyUserPositionMapStruct) {
        this.companyUserPositionMapStruct = companyUserPositionMapStruct;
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
    public void setCompanyUserPositionRepository(CompanyUserPositionRepository companyUserPositionRepository) {
        this.companyUserPositionRepository = companyUserPositionRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }



    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cup.company_user_position_id");
        fields.add("cup.company_user_position_code");
        fields.add("COALESCE(cupt.user_position_title, cup.user_position_title) as user_position_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanyUserPositionFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        filter.put("companyIds", headers.getCompany() != null && headers.getCompany().getCompanyId() != null ? List.of(headers.getCompany().getCompanyId()) : new ArrayList<>());
        filter.put("companyUserPositionCodes", filterDto != null && filterDto.companyUserPositionCodes() != null ? filterDto.companyUserPositionCodes() : new ArrayList<>());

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
                                    "       when cup.active_at <= now() and (cup.expire_at > now() or cup.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cup.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(cup.created_by) as cup_created_by");
                            fields.add("(cupcrb.username) as cup_created_by_username");
                            fields.add("(cupcrb.full_name) as cup_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cup.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cup_created_at");
                            }
                            else {
                                fields.add("(cup.created_at) as cup_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cup.created_by) as cup_created_by");
                            fields.add("(cupcrb.username) as cup_created_by_username");
                            fields.add("(cupcrb.full_name) as cup_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cup.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cup_created_at");
                            }
                            else {
                                fields.add("(cup.created_at) as cup_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cup.updated_by) as cup_updated_by");
                            fields.add("(cupupb.username) as cup_updated_by_username");
                            fields.add("(cupupb.full_name) as cup_updated_by_full_name");
                            fields.add("(cup.updated_at) as cup_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cup.updated_by) as cup_updated_by");
                            fields.add("(cupupb.username) as cup_updated_by_username");
                            fields.add("(cupupb.full_name) as cup_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cup.updated_at) as cup_updated_at");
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

                    case "companyUserPositionCode":
                        sort.put("field", "cup.company_user_position_code");
                        sortFields.add(sort);
                        break;

                    case "userPositionTitle":
                        sort.put("field", "user_position_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cup.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cup.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCompanyUserPositionId(Headers headers, UUID companyUserPositionId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("company_user_position as cup");

        sql.LEFT_OUTER_JOIN("company_user_position_title as cupt on cupt.company_user_position_id = cup.company_user_position_id and cupt.lang = '"+ headers.getLanguage() +"' and cupt.enable_status = 1 and cupt.deleted_status = 0");

        sql.WHERE("cup.company_user_position_id" + appUtil.uuidToStringWithQuote(companyUserPositionId));

        sql.WHERE("cup.company_id" + appUtil.uuidToStringWithQuote(headers.getCompany() != null ? headers.getCompany().getCompanyId() : null));

        sql.WHERE("cup.deleted_status = 0");

        sql.SELECT("cup.company_user_position_id");
        sql.SELECT("cup.company_user_position_code");
        sql.SELECT("COALESCE(cupt.user_position_title, cup.user_position_title) as user_position_title_lang");


        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("companyUserPositionId", appUtil.hasColumn(rs, "company_user_position_id"));
            objMap.put("companyUserPositionCode", appUtil.hasColumn(rs, "company_user_position_code"));
            objMap.put("userPositionTitle", appUtil.hasColumn(rs, "user_position_title_lang"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMPANY_USER_POSITION_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public CompanyUserPosition companyUserPositionCreateDtoToCompanyUserPosition(CompanyUserPositionCreateDto createDto){

        return companyUserPositionMapStruct.companyUserPositionCreateDtoToCompanyUserPosition(createDto);
    }

    public CompanyUserPosition companyUserPositionUpdateDtoToCompanyUserPosition(CompanyUserPositionUpdateDto updateDto){

        return companyUserPositionMapStruct.companyUserPositionUpdateDtoToCompanyUserPosition(updateDto);
    }

    public void createValidation(Headers headers, CompanyUserPositionCreateDto companyUserPositionCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanyUserPositionUpdateDto companyUserPositionUpdateDto){
        //LOGIC HERE
    }
    public CompanyUserPosition data(Headers headers, CompanyUserPosition companyUserPosition, Integer updateStatus){

        CompanyUserPosition data = null;


        //LOGIC HERE

        return data;
    }
}


