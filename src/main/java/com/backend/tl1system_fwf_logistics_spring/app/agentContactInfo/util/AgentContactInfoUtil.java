package com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.util;

import com.backend.tl1system_fwf_logistics_spring.app.agent.util.AgentUtil;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.repository.AgentContactInfoRepository;

import com.backend.tl1system_fwf_logistics_spring.app.shippingService.util.ShippingServiceUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.extern.slf4j.Slf4j;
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

@Slf4j
@Component
public class AgentContactInfoUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private AgentContactInfoRepository agentContactInfoRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private AgentContactInfoMapStruct agentContactInfoMapStruct;
    private ShippingServiceUtil shippingServiceUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setAgentContactInfoRepository(AgentContactInfoRepository agentContactInfoRepository) {
        this.agentContactInfoRepository = agentContactInfoRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setAgentContactInfoMapStruct(AgentContactInfoMapStruct agentContactInfoMapStruct) {
        this.agentContactInfoMapStruct = agentContactInfoMapStruct;
    }
    @Autowired
    public void setShippingServiceUtil(ShippingServiceUtil shippingServiceUtil) {
        this.shippingServiceUtil = shippingServiceUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }


    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, AgentContactInfoFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
    //    filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 501) ? pageSize : 25));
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


    public Map<String, Object> getSelectionByAgentContactInfoId(Headers headers, UUID agentContactInfoId, Boolean isCheckedExist) {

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

    public AgentContactInfo agentContactInfoCreateDtoToAgentContactInfo(AgentContactInfoCreateDto createDto){

        return agentContactInfoMapStruct.agentContactInfoCreateDtoToAgentContactInfo(createDto);
    }

    public AgentContactInfo agentContactInfoUpdateDtoToAgentContactInfo(AgentContactInfoUpdateDto updateDto){

        return agentContactInfoMapStruct.agentContactInfoUpdateDtoToAgentContactInfo(updateDto);
    }

    public List<Map<String, Object>> getListByAgentId(Headers headers, UUID agentId){

        SQL sql = new SQL();

        sql.FROM("agent_contact_info as aci");

        sql.WHERE("aci.agent_id" + appUtil.uuidToStringWithQuote(agentId));

        sql.AND();
        sql.WHERE("aci.enable_status = 1", "aci.deleted_status = 0");

        sql.SELECT("aci.agent_contact_info_id");
        sql.SELECT("aci.contact_name");
        sql.SELECT("aci.contact_email");
        sql.SELECT("aci.contact_phone");
        sql.SELECT("aci.contact_fax_number");
        sql.SELECT("aci.contact_fmc_number");
        sql.SELECT("aci.shipping_service_id");


        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("agentContactInfoId", appUtil.hasColumn(rs, "agent_contact_info_id"));

            objMap.put("contactName", appUtil.hasColumn(rs, "contact_name"));
            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
            objMap.put("contactEmail", appUtil.hasColumn(rs, "contact_email"));
            objMap.put("contactFmcNumber", appUtil.hasColumn(rs, "contact_fmc_number"));
            objMap.put("contactFaxNumber", appUtil.hasColumn(rs, "contact_fax_number"));
            objMap.put("shippingService", shippingServiceUtil.getSelectionByShippingServiceId(headers, (UUID) appUtil.hasColumn(rs, "shipping_service_id"), false));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }

    public Map<String, Object> getSelectionByShippingServiceIdAndAgentId(Headers headers,UUID agentId,UUID shippingServiceId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("agent_contact_info as aci");

        sql.WHERE("aci.shipping_service_id" + appUtil.uuidToStringWithQuote(shippingServiceId));

        sql.AND();
        sql.WHERE("aci.agent_id" + appUtil.uuidToStringWithQuote(agentId));

        sql.AND();
        sql.WHERE("aci.enable_status = 1", "aci.deleted_status = 0");

        sql.SELECT("aci.contact_name");
        sql.SELECT("aci.contact_email");
        sql.SELECT("aci.contact_phone");
        sql.SELECT("aci.contact_fax_number");
        sql.SELECT("aci.contact_fmc_number");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("contactName", appUtil.hasColumn(rs, "contact_name"));
            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
            objMap.put("contactEmail", appUtil.hasColumn(rs, "contact_email"));
            objMap.put("contactFmcNumber", appUtil.hasColumn(rs, "contact_fmc_number"));
            objMap.put("contactFaxNumber", appUtil.hasColumn(rs, "contact_fax_number"));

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

    public void createValidation(Headers headers, AgentContactInfoCreateDto agentContactInfoCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, AgentContactInfoUpdateDto agentContactInfoUpdateDto){
        //LOGIC HERE
    }
    public AgentContactInfo data(Headers headers, AgentContactInfo agentContactInfo, Integer updateStatus){

        AgentContactInfo data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


