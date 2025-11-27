package com.backend.tl1system_fwf_logistics_spring.app.agent.util;

import com.backend.tl1system_fwf_logistics_spring.app.agent.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.agent.repository.AgentRepository;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model.AgentContactInfo;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model.AgentContactInfoSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.util.AgentContactInfoUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Slf4j
@Component
@ExtensionMethod(Extension.class)
public class AgentUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private AgentRepository agentRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private AgentMapStruct agentMapStruct;
    private AgentContactInfoUtil agentContactInfoUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setAgentRepository(AgentRepository agentRepository) {
        this.agentRepository = agentRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setAgentMapStruct(AgentMapStruct agentMapStruct) {
        this.agentMapStruct = agentMapStruct;
    }
    @Autowired
    public void setAgentContactInfoUtil(AgentContactInfoUtil agentContactInfoUtil) {
        this.agentContactInfoUtil = agentContactInfoUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("agn.agent_id");
        fields.add("agn.agent_code");
        fields.add("agn.agent_name");
        fields.add("agn.vat_tin");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public void agentContactInfoValidation(Headers headers ,List<AgentContactInfoSaveDto> contactInfos) {
        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Set<UUID> shippingServiceIds = new HashSet<>();

        if (!contactInfos.isEmpty()){

            int index = 0;

            for (AgentContactInfoSaveDto contactInfo: contactInfos) {

                if (contactInfo.shippingServiceId() != null && !shippingServiceIds.add(contactInfo.shippingServiceId())) {
                    errStatus = true;
                    errCode = HttpStatus.CONFLICT;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPPING_SERVICE_EXIST");
                    break;
                }

                if (contactInfo.shippingServiceId() == null) {
                    errStatus = true;
                    errCode = HttpStatus.NOT_FOUND;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPPING_SERVICE_ID_REQUIRED");
                    break;
                }


                if(contactInfo.agentId() == null) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "AGENT_ID_REQUIRED");
                    break;
                }

                if( Strings.isBlank(contactInfo.contactName())) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTACT_NAME_REQUIRED") + " :(" + contactInfo.contactName() + ").";
                }

                if(Strings.isBlank(contactInfo.contactPhone())) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTACT_PHONE_REQUIRED") + " :(" + contactInfo.contactPhone() + ").";
                }

                if (errStatus) {
                    break;
                }

                index++;

            }

        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }


    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, AgentFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("agentCodes", filterDto != null && filterDto.agentCodes() != null ? filterDto.agentCodes() : new ArrayList<>());
        filter.put("agentName", filterDto != null ? filterDto.agentName() : null);
        filter.put("vatTin", filterDto != null ? filterDto.vatTin() : null);
        filter.put("countryIds", filterDto != null && filterDto.countryIds() != null ? filterDto.countryIds() : new ArrayList<>());
        filter.put("provinceIds", filterDto != null && filterDto.provinceIds() != null ? filterDto.provinceIds() : new ArrayList<>());
        filter.put("districtIds", filterDto != null && filterDto.districtIds() != null ? filterDto.districtIds() : new ArrayList<>());
        filter.put("communeIds", filterDto != null && filterDto.communeIds() != null ? filterDto.communeIds() : new ArrayList<>());
        filter.put("villageIds", filterDto != null && filterDto.villageIds() != null ? filterDto.villageIds() : new ArrayList<>());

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

                        case "vatTin":
                            fields.add("agn.vat_tin");
                            break;

                        case "location":
                            fields.add("ctr.country_id");
                            fields.add("ctr.country_code");
                            fields.add("COALESCE(ctrt.country_title, ctr.country_title) as country_title_lang");

                            fields.add("prv.province_id");
                            fields.add("prv.province_code");
                            fields.add("COALESCE(prvt.province_title, prv.province_title) as province_title_lang");

                            fields.add("dst.district_id");
                            fields.add("dst.district_code");
                            fields.add("COALESCE(dstt.district_title, dst.district_title) as district_title_lang");

                            fields.add("com.commune_id");
                            fields.add("com.commune_code");
                            fields.add("COALESCE(comt.commune_title, com.commune_title) as commune_title_lang");

                            fields.add("vlg.village_id");
                            fields.add("vlg.village_code");
                            fields.add("COALESCE(vlgt.village_title, vlg.village_title) as village_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when agn.active_at <= now() and (agn.expire_at > now() or agn.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("agn.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(agn.created_by) as agn_created_by");
                            fields.add("(agncrb.username) as agn_created_by_username");
                            fields.add("(agncrb.full_name) as agn_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((agn.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as agn_created_at");
                            }
                            else {
                                fields.add("(agn.created_at) as agn_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(agn.created_by) as agn_created_by");
                            fields.add("(agncrb.username) as agn_created_by_username");
                            fields.add("(agncrb.full_name) as agn_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((agn.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as agn_created_at");
                            }
                            else {
                                fields.add("(agn.created_at) as agn_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(agn.updated_by) as agn_updated_by");
                            fields.add("(agnupb.username) as agn_updated_by_username");
                            fields.add("(agnupb.full_name) as agn_updated_by_full_name");
                            fields.add("(agn.updated_at) as agn_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(agn.updated_by) as agn_updated_by");
                            fields.add("(agnupb.username) as agn_updated_by_username");
                            fields.add("(agnupb.full_name) as agn_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(agn.updated_at) as agn_updated_at");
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


    public Map<String, Object> getSelectionByAgentId(Headers headers, UUID agentId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("agent agn");

        sql.WHERE("agn.agent_id" + appUtil.uuidToStringWithQuote(agentId));

        sql.SELECT("agn.agent_id");
        sql.SELECT("agn.agent_code");
        sql.SELECT("agn.agent_name");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("agentId", appUtil.hasColumn(rs, "agent_id"));
            objMap.put("agentCode", appUtil.hasColumn(rs, "agent_code"));
            objMap.put("agentName", appUtil.hasColumn(rs, "agent_name"));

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
    public Map<String, Object> getByAgentId(Headers headers, UUID agentId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("agent agn");

        sql.WHERE("agn.agent_id" + appUtil.uuidToStringWithQuote(agentId));

        sql.SELECT("agn.agent_id");
        sql.SELECT("agn.agent_code");
        sql.SELECT("agn.agent_name");
        sql.SELECT("agn.vat_tin");
        sql.SELECT("agn.address");
        sql.SELECT("agn.company_title");
        sql.SELECT("agn.company_subtitle");
        sql.SELECT("agn.description");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("agentId", appUtil.hasColumn(rs, "agent_id"));
            objMap.put("agentCode", appUtil.hasColumn(rs, "agent_code"));
            objMap.put("agentName", appUtil.hasColumn(rs, "agent_name"));
            objMap.put("vatTin", appUtil.hasColumn(rs, "vat_tin"));
            objMap.put("address", appUtil.hasColumn(rs, "address"));
            objMap.put("companyTitle", appUtil.hasColumn(rs, "company_title"));
            objMap.put("companySubtitle", appUtil.hasColumn(rs, "company_subtitle"));
            objMap.put("description", appUtil.hasColumn(rs, "description"));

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

    public Map<String,Object> getAgentByShipmentRouteId(Headers headers,UUID agentId, UUID shipmentRouteId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("agent agn");

        sql.LEFT_OUTER_JOIN("shipment_route as shr on shr.agent_id = agn.agent_id and shr.enable_status = 1 and shr.deleted_status = 0");

        sql.WHERE("agn.enable_status = 1", "agn.deleted_status = 0");

        if (agentId != null) {

            sql.AND();
            sql.WHERE("agn.agent_id" + appUtil.uuidToStringWithQuote(agentId));
        }

        if (shipmentRouteId != null) {

            sql.AND();
            sql.WHERE("shr.shipment_route_id" + appUtil.uuidToStringWithQuote(shipmentRouteId));
        }

        sql.SELECT("agn.agent_id");
        sql.SELECT("agn.agent_code");
        sql.SELECT("agn.agent_name");
        sql.SELECT("agn.vat_tin");
        sql.SELECT("agn.address");
        sql.SELECT("agn.company_title");
        sql.SELECT("agn.company_subtitle");
        sql.SELECT("agn.description");

        sql.SELECT("shr.agent_name");
        sql.SELECT("shr.agent_contact_name");
        sql.SELECT("shr.agent_contact_phone");
        sql.SELECT("shr.agent_contact_email");
        sql.SELECT("shr.agent_contact_fax_number");
        sql.SELECT("shr.agent_contact_fmc_number");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("agentId", appUtil.hasColumn(rs, "agent_id"));
            objMap.put("agentCode", appUtil.hasColumn(rs, "agent_code"));
//            objMap.put("agentName", appUtil.hasColumn(rs, "agent_name"));
            objMap.put("vatTin", appUtil.hasColumn(rs, "vat_tin"));
            objMap.put("address", appUtil.hasColumn(rs, "address"));
            objMap.put("companyTitle", appUtil.hasColumn(rs, "company_title"));
            objMap.put("companySubtitle", appUtil.hasColumn(rs, "company_subtitle"));
            objMap.put("description", appUtil.hasColumn(rs, "description"));
            objMap.put("agentName", appUtil.hasColumn(rs, "agent_name"));
            objMap.put("contactName", appUtil.hasColumn(rs, "agent_contact_name"));
            objMap.put("contactPhone", appUtil.hasColumn(rs, "agent_contact_phone"));
            objMap.put("contactEmail", appUtil.hasColumn(rs, "agent_contact_email"));
            objMap.put("contactFaxNumber", appUtil.hasColumn(rs, "agent_contact_fax_number"));
            objMap.put("contactFmcNumber", appUtil.hasColumn(rs, "agent_contact_fmc_number"));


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

    public Agent agentCreateDtoToAgent(AgentCreateDto createDto){

        Agent agent = agentMapStruct.agentCreateDtoToAgent(createDto);

        if (createDto.companyLogoFileId() == null) {
            agent.setCompanyLogoFile(null);
        }

        if (createDto.countryId() == null) {
            agent.setCountry(null);
        }

        if (createDto.provinceId() == null) {
            agent.setProvince(null);
        }

        if (createDto.districtId() == null) {
            agent.setDistrict(null);
        }

        if (createDto.communeId() == null) {
            agent.setCommune(null);
        }

        if (createDto.villageId() == null) {
            agent.setVillage(null);
        }

        if(!createDto.agentContactInfos().isEmpty()) {
            for (AgentContactInfo agentContactInfo : agent.getAgentContactInfos()){

                if(agentContactInfo.getAgent().getAgentId() == null) {
                    agentContactInfo.setAgent(null);
                }

                if (agentContactInfo.getShippingService().getShippingServiceId() == null) {
                    agentContactInfo.setShippingService(null);
                }
            }
        }

        return agent;
    }

    public Agent agentUpdateDtoToAgent(AgentUpdateDto updateDto){

        Agent agent = agentMapStruct.agentUpdateDtoToAgent(updateDto);

        if (updateDto.companyLogoFileId() == null) {
            agent.setCompanyLogoFile(null);
        }

        if (updateDto.countryId() == null) {
            agent.setCountry(null);
        }

        if (updateDto.provinceId() == null) {
            agent.setProvince(null);
        }

        if (updateDto.districtId() == null) {
            agent.setDistrict(null);
        }

        if (updateDto.communeId() == null) {
            agent.setCommune(null);
        }

        if (updateDto.villageId() == null) {
            agent.setVillage(null);
        }

        if(!updateDto.agentContactInfos().isEmpty()) {
            for (AgentContactInfo agentContactInfo : agent.getAgentContactInfos()){

                if(agentContactInfo.getAgent().getAgentId() == null) {
                    agentContactInfo.setAgent(null);
                }

                if (agentContactInfo.getShippingService().getShippingServiceId() == null) {
                    agentContactInfo.setShippingService(null);
                }
            }
        }

        return agent;
    }

    public void createValidation(Headers headers, AgentCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (Strings.isBlank(createDto.agentCode())){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "AGENT_CODE_REQUIRED");
        }

        Agent agent;

        if (!errStatus) {

            agent = agentRepository.findByAgentCode(createDto.agentCode().trim());

            if (agent != null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "AGENT_CODE_ALREADY_EXIST") + " :(" + createDto.agentCode() + ").";
            }
        }

        if(!errStatus && (createDto.agentContactInfos().isEmpty())){
            agentContactInfoValidation(headers, createDto.agentContactInfos());
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public void updateValidation(Headers headers, AgentUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Agent agent = agentRepository.findByAgentId(updateDto.agentId());

        if (agent == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "AGENT_ID_NOT_FOUND") + " :(" + updateDto.agentId() + ").";
        }

        if(!errStatus && (!updateDto.agentContactInfos().isEmpty())){
            agentContactInfoValidation(headers, updateDto.agentContactInfos());
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public Agent data(Headers headers, Agent agent, Integer updateStatus){

        Agent data = null;

        if (updateStatus == 0){

            data = new Agent();

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {

            data = agentRepository.findByAgentId(agent.getAgentId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        if (data.getAgentId() == null || Strings.isBlank(data.getAgentCode())) {
            data.setAgentCode(Strings.isNotBlank(agent.getAgentCode()) ? agent.getAgentCode().strAccept(36).replace(" ", "").trim() : null);
        }
        data.setAgentCode(Strings.isNotBlank(agent.getAgentCode()) ? agent.getAgentCode().strAccept(36).replace(" ", "").trim() : null);
        data.setAgentName(agent.getAgentName().strAccept(100));
        data.setVatTin(Strings.isNotBlank(agent.getVatTin()) ? agent.getVatTin().replace(" ", "").strAccept(50) : null);
        data.setAddress(agent.getAddress().strAccept(250));
        data.setCountry(agent.getCountry());
        data.setProvince(agent.getProvince());
        data.setDistrict(agent.getDistrict());
        data.setCommune(agent.getCommune());
        data.setVillage(agent.getVillage());

        data.setCompanyLogoFile(agent.getCompanyLogoFile());
        data.setCompanyTitle(agent.getCompanyTitle().strAccept(250));
        data.setCompanySubtitle(agent.getCompanySubtitle().strAccept(250));
        data.setDescription(agent.getDescription().strAccept(500));

        List<UUID> deletedAgentContactInfoIds = agent.getDeletedAgentContactInfoIds() != null ? appUtil.excludeUUIDBlank(agent.getDeletedAgentContactInfoIds()) : new ArrayList<>();
        List<AgentContactInfo> agentContactInfos = agent.getAgentContactInfos() != null ? agent.getAgentContactInfos() : new ArrayList<>();

        // AGENT CONTACT INFO
        for(AgentContactInfo agentContactInfo : agentContactInfos) {

            // REMOVE DELETED AGENT CONTACT INFO IF IT EXISTS IN DELETED AGENT CONTACT INFO IDS
            boolean deleteExist = false;
            for ( UUID deleteAgentContactInfoId : deletedAgentContactInfoIds) {

                if(deleteAgentContactInfoId.equals(agentContactInfo.getAgentContactInfoId())) {

                    deleteExist = true;
                    break;

                }
            }

            if(deleteExist) {
                deletedAgentContactInfoIds = appUtil.removeArrayElement(deletedAgentContactInfoIds, agentContactInfo.getAgentContactInfoId());
            }

        }

        data.setAgentContactInfos(agentContactInfos);
        data.setDeletedAgentContactInfoIds(agent.getAgentId() != null ? deletedAgentContactInfoIds : new ArrayList<>());

        data.setActiveAt(agent.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), agent.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(agent.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), agent.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(agent.getEnableStatus() != null ? agent.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


