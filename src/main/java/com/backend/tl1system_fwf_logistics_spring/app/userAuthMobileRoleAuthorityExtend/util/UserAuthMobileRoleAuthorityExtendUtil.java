package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.util;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.repository.UserAuthMobileRoleAuthorityExtendRepository;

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
public class UserAuthMobileRoleAuthorityExtendUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private UserAuthMobileRoleAuthorityExtendRepository userAuthMobileRoleAuthorityExtendRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final UserAuthMobileRoleAuthorityExtendMapStruct userAuthMobileRoleAuthorityExtendMapStruct;

    public UserAuthMobileRoleAuthorityExtendUtil(UserAuthMobileRoleAuthorityExtendMapStruct userAuthMobileRoleAuthorityExtendMapStruct) {
        this.userAuthMobileRoleAuthorityExtendMapStruct = userAuthMobileRoleAuthorityExtendMapStruct;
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
    public void setUserAuthMobileRoleAuthorityExtendRepository(UserAuthMobileRoleAuthorityExtendRepository userAuthMobileRoleAuthorityExtendRepository) {
        this.userAuthMobileRoleAuthorityExtendRepository = userAuthMobileRoleAuthorityExtendRepository;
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




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, UserAuthMobileRoleAuthorityExtendFilterDto filterDto){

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

        sql.FROM("user_auth_mobile_role_authority_extend as uamrae");
        sql.JOIN("company_system_authority as csa on csa.company_system_authority_id = uamrae.company_system_authority_id");
        sql.LEFT_OUTER_JOIN("company_system_authority_title as csat on csat.company_system_authority_id = csa.company_system_authority_id and csat.lang = '"+ headers.getLanguage() +"' and csat.enable_status = 1 and csat.deleted_status = 0");
        sql.JOIN("system_authority as sau on sau.system_authority_id = csa.system_authority_id");

        sql.WHERE("uamrae.user_auth_id" + appUtil.uuidToStringWithQuote(userAuthId));

        sql.WHERE("uamrae.enable_status = 1", "uamrae.deleted_status = 0");
        sql.WHERE("csa.enable_status = 1", "csa.deleted_status = 0");

        sql.SELECT("uamrae.user_auth_mobile_role_extend_id");
        sql.SELECT("uamrae.company_system_authority_id");
        sql.SELECT("sau.system_authority_code");
        sql.SELECT("COALESCE(csat.authority_title, csa.authority_title) as authority_title_lang");
        sql.SELECT("uamrae.active_at");
        sql.SELECT("uamrae.expire_at");

        sql.ORDER_BY("authority_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("userAuthMobileRoleExtendId", appUtil.hasColumn(rs, "user_auth_mobile_role_extend_id"));
            objMap.put("companySystemAuthorityId", appUtil.hasColumn(rs, "company_system_authority_id"));
            objMap.put("systemAuthorityCode", appUtil.hasColumn(rs, "system_authority_code"));
            objMap.put("authorityTitle", appUtil.hasColumn(rs, "authority_title_lang"));
            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);

    }

//    public Map<String, Object> getSelectionByUserAuthMobileRoleAuthorityExtendId(Headers headers, UUID userAuthMobileRoleAuthorityExtendId, Boolean isCheckedExist) {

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

    public UserAuthMobileRoleAuthorityExtend userAuthMobileRoleAuthorityExtendCreateDtoToUserAuthMobileRoleAuthorityExtend(UserAuthMobileRoleAuthorityExtendCreateDto createDto){

        return userAuthMobileRoleAuthorityExtendMapStruct.userAuthMobileRoleAuthorityExtendCreateDtoToUserAuthMobileRoleAuthorityExtend(createDto);
    }

    public UserAuthMobileRoleAuthorityExtend userAuthMobileRoleAuthorityExtendUpdateDtoToUserAuthMobileRoleAuthorityExtend(UserAuthMobileRoleAuthorityExtendUpdateDto updateDto){

        return userAuthMobileRoleAuthorityExtendMapStruct.userAuthMobileRoleAuthorityExtendUpdateDtoToUserAuthMobileRoleAuthorityExtend(updateDto);
    }

    public void createValidation(Headers headers, UserAuthMobileRoleAuthorityExtendCreateDto userAuthMobileRoleAuthorityExtendCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, UserAuthMobileRoleAuthorityExtendUpdateDto userAuthMobileRoleAuthorityExtendUpdateDto){
        //LOGIC HERE
    }
    public UserAuthMobileRoleAuthorityExtend data(Headers headers, UserAuthMobileRoleAuthorityExtend userAuthMobileRoleAuthorityExtend, Integer updateStatus){

        UserAuthMobileRoleAuthorityExtend data = null;


        //LOGIC HERE

        return data;
    }
}


