package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.util;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.repository.UserAuthMobileRoleRepository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class UserAuthMobileRoleUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private UserAuthMobileRoleRepository userAuthMobileRoleRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final UserAuthMobileRoleMapStruct userAuthMobileRoleMapStruct;

    public UserAuthMobileRoleUtil(UserAuthMobileRoleMapStruct userAuthMobileRoleMapStruct) {
        this.userAuthMobileRoleMapStruct = userAuthMobileRoleMapStruct;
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
    public void setUserAuthMobileRoleRepository(UserAuthMobileRoleRepository userAuthMobileRoleRepository) {
        this.userAuthMobileRoleRepository = userAuthMobileRoleRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }



    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, UserAuthMobileRoleFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
    //    filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());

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

                    case "":
                        sort.put("field", "");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }

    public List<Map<String, Object>> getSelectionListByUserAuthId(Headers headers, UUID userAuthId){

        SQL sql = new SQL();

        sql.FROM("user_auth_mobile_role as uamr");
        sql.JOIN("company_mobile_role as cmr on cmr.company_mobile_role_id = uamr.company_mobile_role_id");
        sql.LEFT_OUTER_JOIN("company_mobile_role_title as cmrt on cmrt.company_mobile_role_id = cmr.company_mobile_role_id and cmrt.lang = '"+ headers.getLanguage() +"' and cmrt.enable_status = 1 and cmrt.deleted_status = 0");

        sql.WHERE("uamr.user_auth_id" + appUtil.uuidToStringWithQuote(userAuthId));

        sql.WHERE("uamr.enable_status = 1", "uamr.deleted_status = 0");
        sql.WHERE("cmr.enable_status = 1", "cmr.deleted_status = 0");

        sql.SELECT("uamr.user_auth_mobile_role_id");
        sql.SELECT("uamr.company_mobile_role_id");
        sql.SELECT("cmr.company_mobile_role_code");
        sql.SELECT("COALESCE(cmrt.role_title, cmr.role_title) as role_title_lang");
        sql.SELECT("uamr.primary_status");

        sql.ORDER_BY("role_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("userAuthMobileRoleId", appUtil.hasColumn(rs, "user_auth_mobile_role_id"));
            objMap.put("companyMobileRoleId", appUtil.hasColumn(rs, "company_mobile_role_id"));
            objMap.put("companyMobileRoleCode", appUtil.hasColumn(rs, "company_mobile_role_code"));
            objMap.put("roleTitle", appUtil.hasColumn(rs, "role_title_lang"));
            objMap.put("primaryStatus", appUtil.hasColumn(rs, "primary_status") != null && (Integer) appUtil.hasColumn(rs, "primary_status") == 1 ? 1 : 0);

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);

    }


//    public Map<String, Object> getSelectionByUserAuthMobileRoleId(Headers headers, UUID userAuthMobileRoleId, Boolean isCheckedExist) {
//
//        SQL sql = new SQL();
//
//        sql.FROM("");
//
//        sql.WHERE("");
//
//        sql.SELECT("");
//
//        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {
//
//            Map<String, Object> objMap = new LinkedHashMap<>();
//
//
//            return objMap;
//        };
//
//        try {
//
//            return jdbcTemplate.queryForObject(sql, mapper);
//
//        } catch (Exception e) {
//
//            if (isCheckedExist) {
//
//                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
//            }
//        }
//
//        return null;
//    }

    public UserAuthMobileRole userAuthMobileRoleCreateDtoToUserAuthMobileRole(UserAuthMobileRoleCreateDto createDto){

        return userAuthMobileRoleMapStruct.userAuthMobileRoleCreateDtoToUserAuthMobileRole(createDto);
    }

    public UserAuthMobileRole userAuthMobileRoleUpdateDtoToUserAuthMobileRole(UserAuthMobileRoleUpdateDto updateDto){

        return userAuthMobileRoleMapStruct.userAuthMobileRoleUpdateDtoToUserAuthMobileRole(updateDto);
    }

    public void createValidation(Headers headers, UserAuthMobileRoleCreateDto userAuthMobileRoleCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, UserAuthMobileRoleUpdateDto userAuthMobileRoleUpdateDto){
        //LOGIC HERE
    }
    public UserAuthMobileRole data(Headers headers, UserAuthMobileRole userAuthMobileRole, Integer updateStatus){

        UserAuthMobileRole data = null;


        //LOGIC HERE

        return data;
    }
}


