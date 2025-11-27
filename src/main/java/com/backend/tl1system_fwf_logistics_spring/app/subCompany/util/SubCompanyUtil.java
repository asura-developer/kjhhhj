package com.backend.tl1system_fwf_logistics_spring.app.subCompany.util;

import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompany;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompanyCreateDto;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompanyFilterDto;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompanyUpdateDto;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.repository.SubCompanyRepository;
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
public class SubCompanyUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private SubCompanyRepository subCompanyRepository;
    private MsgLocaleUtil msgLocaleUtil;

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
    public void setSubCompanyRepository(SubCompanyRepository subCompanyRepository) {
        this.subCompanyRepository = subCompanyRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }



    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("scpn.sub_company_id");
        fields.add("scpn.sub_company_code");
        fields.add("COALESCE(scpnt.sub_company_title, scpn.sub_company_title) as sub_company_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);
        fields.add("cpn.company_id");
        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, SubCompanyFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("subCompanyIds",filterDto!=null && filterDto.subCompanyIds()!=null ? filterDto.subCompanyIds() : new ArrayList<>());
        filter.put("subCompanyCodes",filterDto!=null && filterDto.subCompanyCodes()!=null ? filterDto.subCompanyCodes() : new ArrayList<>());
        filter.put("subCompanyTitle", filterDto != null && filterDto.subCompanyTitle() != null ? filterDto.subCompanyTitle() : null);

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
                                    "       when scpn.active_at <= now() and (scpn.expire_at > now() or scpn.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("scpn.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(scpn.created_by) as scpn_created_by");
                            fields.add("(scpncrb.username) as scpn_created_by_username");
                            fields.add("(scpncrb.full_name) as scpn_created_by_full_name");

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((scpn.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as scpn_created_at");
                            }
                            else {
                                fields.add("(scpn.created_at) as scpn_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(scpn.created_by) as scpn_created_by");
                            fields.add("(scpncrb.username) as scpn_created_by_username");
                            fields.add("(scpncrb.full_name) as scpn_created_by_full_name");
                            break;

                        case "createdAt":
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((scpn.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as scpn_created_at");
                            }
                            else {
                                fields.add("(scpn.created_at) as scpn_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(scpn.updated_by) as scpn_updated_by");
                            fields.add("(scpnupb.username) as scpn_updated_by_username");
                            fields.add("(scpnupb.full_name) as scpn_updated_by_full_name");

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((scpn.updated_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as scpn_updated_at");
                            }
                            else {
                                fields.add("(scpn.updated_at) as scpn_updated_at");
                            }
                            break;

                        case "updatedBy":
                            fields.add("(scpn.updated_by) as scpn_updated_by");
                            fields.add("(scpnupb.username) as scpn_updated_by_username");
                            fields.add("(scpnupb.full_name) as scpn_updated_by_full_name");
                            break;

                        case "updatedAt":
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((scpn.updated_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as scpn_updated_at");
                            }
                            else {
                                fields.add("(scpn.updated_at) as scpn_updated_at");
                            }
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

                    case "subCompanyCode":
                        sort.put("field", "scpn.sub_company_code");
                        sortFields.add(sort);
                        break;

                    case "subCompanyTitle":
                        sort.put("field", "scpn.sub_company_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "scpn.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "scpn.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "scpn.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "scpn.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }



    public void createValidation(Headers headers, SubCompanyCreateDto subCompanyCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, SubCompanyUpdateDto subCompanyUpdateDto){
        //LOGIC HERE
    }
    public SubCompany data(Headers headers, SubCompany subCompany, Integer updateStatus){

        SubCompany data = null;


        //LOGIC HERE

        return data;
    }

    public Map<String, Object> getSelectionBySubCompanyId(Headers headers, UUID subCompanyId, Boolean isCheckedExist){

        String sql = new SQL(){{
            SELECT("scpn.sub_company_id");
            SELECT("scpn.sub_company_code");
            SELECT("COALESCE(scpnt.sub_company_title, scpn.sub_company_title) as sub_company_title_lang");
            FROM("sub_company as scpn");
            LEFT_OUTER_JOIN("sub_company_title as scpnt on scpnt.sub_company_id = scpn.sub_company_id and scpnt.lang = '"+ headers.getLanguage() +"' and scpnt.enable_status = 1 and scpnt.deleted_status = 0");
            WHERE("scpn.sub_company_id" + appUtil.uuidToStringWithQuote(subCompanyId));
            WHERE("scpn.deleted_status = 0");
        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("subCompanyId", appUtil.hasColumn(rs, "sub_company_id"));
            objMap.put("subCompanyCode", appUtil.hasColumn(rs, "sub_company_code"));
            objMap.put("subCompanyTitle", appUtil.hasColumn(rs, "sub_company_title_lang"));
            return objMap;
        };
        try {
            return jdbcTemplate.queryForObject(sql, mapper);
        } catch (Exception e) {
            if(isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "SUB_COMPANY_ID_NOT_FOUND");
            }
            return null;
        }
    }
}


