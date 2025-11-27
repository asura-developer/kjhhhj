package com.backend.tl1system_fwf_logistics_spring.app.salesTeam.util;

import com.backend.tl1system_fwf_logistics_spring.app.salesGroup.util.SalesGroupUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesTeam.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.salesTeam.repository.SalesTeamRepository;

import com.backend.tl1system_fwf_logistics_spring.app.salesman.model.Salesman;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.repository.SalesmanRepository;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeamSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.repository.SalesmanTeamRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.experimental.ExtensionMethod;
import org.apache.ibatis.jdbc.SQL;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Component
@ExtensionMethod(Extension.class)
public class SalesTeamUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private SalesTeamRepository salesTeamRepository;
    private SalesmanRepository salesmanRepository;
    private SalesmanTeamRepository salesmanTeamRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private SalesTeamMapStruct salesTeamMapStruct;
    private SalesGroupUtil salesGroupUtil;
    private AuthorityUtil authorityUtil;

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
    public void setSalesTeamRepository(SalesTeamRepository salesTeamRepository) {
        this.salesTeamRepository = salesTeamRepository;
    }
    @Autowired
    public void setSalesmanTeamRepository(SalesmanTeamRepository salesmanTeamRepository) {
        this.salesmanTeamRepository = salesmanTeamRepository;
    }

    @Autowired
    public void setSalesmanRepository(SalesmanRepository salesmanRepository) {
        this.salesmanRepository = salesmanRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setSalesTeamMapStruct(SalesTeamMapStruct salesTeamMapStruct) {
        this.salesTeamMapStruct = salesTeamMapStruct;
    }
    @Autowired
    public void setSalesGroupUtil(SalesGroupUtil salesGroupUtil) {
        this.salesGroupUtil = salesGroupUtil;
    }
    @Autowired
    public void setAuthorityUtil(AuthorityUtil authorityUtil) {
        this.authorityUtil = authorityUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields.add("slt.sales_team_id");
        fields.add("slt.sales_team_code");
        fields.add("COALESCE(sltt.sales_team_title, slt.sales_team_title) as sales_team_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, SalesTeamFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("salesGroupIds", filterDto != null && filterDto.salesGroupIds() != null ? filterDto.salesGroupIds() : new ArrayList<>());
        filter.put("salesTeamCodes", filterDto != null && filterDto.salesTeamCodes() != null ? filterDto.salesTeamCodes() : new ArrayList<>());
        filter.put("salesTeamTitle", filterDto != null ? filterDto.salesTeamTitle() : null);
        filter.put("excludeSalesTeamIds", filterDto != null && filterDto.excludeSalesTeamIds() != null ? filterDto.excludeSalesTeamIds() : new ArrayList<>());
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

                        case "salesGroup":
                            fields.add("(slg.sales_group_id) as slg_sales_group_id");
                            fields.add("(slg.sales_group_code) as slg_sales_group_code");
                            fields.add("COALESCE(sgt.sales_group_title, slg.sales_group_title) as sales_group_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when slt.active_at <= now() and (slt.expire_at > now() or slt.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("slt.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(slt.created_by) as slt_created_by");
                            fields.add("(sltcrb.username) as slt_created_by_username");
                            fields.add("(sltcrb.full_name) as slt_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((slt.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as slt_created_at");
                            }
                            else {
                                fields.add("(slt.created_at) as slt_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(slt.created_by) as slt_created_by");
                            fields.add("(sltcrb.username) as slt_created_by_username");
                            fields.add("(sltcrb.full_name) as slt_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((slt.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as slt_created_at");
                            }
                            else {
                                fields.add("(slt.created_at) as slt_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(slt.updated_by) as slt_updated_by");
                            fields.add("(sltupb.username) as slt_updated_by_username");
                            fields.add("(sltupb.full_name) as slt_updated_by_full_name");
                            fields.add("(slt.updated_at) as slt_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(slt.updated_by) as slt_updated_by");
                            fields.add("(sltupb.username) as slt_updated_by_username");
                            fields.add("(sltupb.full_name) as slt_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(slt.updated_at) as slt_updated_at");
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

                    case "salesTeamCode":
                        sort.put("field", "slt.sales_team_code");
                        sortFields.add(sort);
                        break;

                    case "salesTeamTitle":
                        sort.put("field", "sales_team_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "slt.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "slt.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "slt.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "slt.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionBySalesTeamId(Headers headers, UUID salesTeamId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("sales_team as slt");

        sql.LEFT_OUTER_JOIN("sales_team_title as sltt on sltt.sales_team_id = slt.sales_team_id and sltt.lang = '"+ headers.getLanguage() +"' and sltt.enable_status = 1 and sltt.deleted_status = 0");

        sql.WHERE("slt.sales_team_id" + appUtil.uuidToStringWithQuote(salesTeamId));

        sql.AND();
        sql.WHERE("slt.deleted_status = 0");

        sql.SELECT("slt.sales_team_id");
        sql.SELECT("slt.sales_team_code");
        sql.SELECT("COALESCE(sltt.sales_team_title, slt.sales_team_title) as sales_team_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("salesTeamId", appUtil.hasColumn(rs, "sales_team_id"));
            objMap.put("salesTeamCode", appUtil.hasColumn(rs, "sales_team_code"));
            objMap.put("salesTeamTitle", appUtil.hasColumn(rs, "sales_team_title_lang"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
            }
        }

        return null;
    }
    public Map<String, Object> getSelectionWithGroupBySalesTeamId(Headers headers, UUID salesTeamId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("sales_team as slt");

        sql.LEFT_OUTER_JOIN("sales_team_title as sltt on sltt.sales_team_id = slt.sales_team_id and sltt.lang = '"+ headers.getLanguage() +"' and sltt.enable_status = 1 and sltt.deleted_status = 0");

        sql.WHERE("slt.sales_team_id" + appUtil.uuidToStringWithQuote(salesTeamId));

        sql.AND();
        sql.WHERE("slt.deleted_status = 0");

        sql.SELECT("slt.sales_group_id");
        sql.SELECT("slt.sales_team_id");
        sql.SELECT("slt.sales_team_code");
        sql.SELECT("COALESCE(sltt.sales_team_title, slt.sales_team_title) as sales_team_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("salesTeamId", appUtil.hasColumn(rs, "sales_team_id"));
            objMap.put("salesTeamCode", appUtil.hasColumn(rs, "sales_team_code"));
            objMap.put("salesTeamTitle", appUtil.hasColumn(rs, "sales_team_title_lang"));

            objMap.put("salesGroup", salesGroupUtil.getSelectionBySalesGroupId(headers, (UUID) appUtil.hasColumn(rs, "sales_group_id"),false));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public SalesTeam salesTeamCreateDtoToSalesTeam(SalesTeamCreateDto createDto){

        return salesTeamMapStruct.salesTeamCreateDtoToSalesTeam(createDto);
    }

    public SalesTeam salesTeamUpdateDtoToSalesTeam(SalesTeamUpdateDto updateDto){

        return salesTeamMapStruct.salesTeamUpdateDtoToSalesTeam(updateDto);
    }

    public void createValidation(Headers headers, SalesTeamCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        // CHECK CODE EXIST
        SalesTeam salesTeam = salesTeamRepository.findBySalesTeamCode(createDto.salesTeamCode().trim());

        if(salesTeam != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SALES_TEAM_CODE_ALREADY_EXIST") + " :(" + createDto.salesTeamCode() + ").";
        }

        List<UUID> salesmanIds = new ArrayList<>();
        List<String> salesReferenceIds = new ArrayList<>();

        if(!errStatus && !createDto.salesmanTeams().isEmpty()){

            if (createDto.salesmanTeams().size() > 15){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "MEMBERS_CANNOT_EXCEED_15");
            }

            if (!errStatus) {

                for (SalesmanTeamSaveDto salesmanTeam : createDto.salesmanTeams()) {

                    if (salesmanTeam.salesmanId() == null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRED_SALESMAN_ID");
                    }
                    if (!errStatus) {

                        Salesman salesman = salesmanRepository.findBySalesmanIdActive(salesmanTeam.salesmanId());

                        if (salesman == null) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SALESMAN_ID_NOT_FOUND");
                        }
                    }
                    if (!errStatus && salesmanTeam.salesReferenceId() == null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRED_SALES_REFERENCE_ID");
                    }

                    if (!errStatus) {

                        SalesmanTeam salesReferenceExist = salesmanTeamRepository.findBySalesReferenceId(salesmanTeam.salesReferenceId());

                        if (salesReferenceExist != null) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SALES_REFERENCE_ID_ALREADY_EXIST") + " :(" + salesmanTeam.salesReferenceId() + ").";
                        }
                    }
                    if (!errStatus) {

                        // CHECK DUPLICATE SALESMAN
                        if (salesmanIds.contains(salesmanTeam.salesmanId())) {

                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DUPLICATE_SALESMAN_ID") + " :(" + salesmanTeam.salesmanId() + ").";

                        }
                        salesmanIds.add(salesmanTeam.salesmanId());

                        if (!errStatus) {

                            if (salesReferenceIds.contains(salesmanTeam.salesReferenceId())) {
                                errStatus = true;
                                errCode = HttpStatus.BAD_REQUEST;
                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DUPLICATE_SALES_REFERENCE_ID") + " :(" + salesmanTeam.salesReferenceId() + ").";
                            }
                            salesReferenceIds.add(salesmanTeam.salesReferenceId());
                        }
                    }
                }
            }
        }



        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }
    public void updateValidation(Headers headers, SalesTeamUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        // CHECK CODE EXIST
        SalesTeam salesTeam = salesTeamRepository.findBySalesTeamId(updateDto.salesTeamId());

        if(salesTeam == null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SALES_TEAM_ID_NOT_FOUND") + " :(" + updateDto.salesTeamId() + ").";
        }

        List<UUID> salesmanIds = new ArrayList<>();
        List<String> salesReferenceIds = new ArrayList<>();

        if(!errStatus && !updateDto.salesmanTeams().isEmpty()){

            if (updateDto.salesmanTeams().size() > 15){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "MEMBERS_CANNOT_EXCEED_15");
            }

            if (!errStatus) {

                for (SalesmanTeamSaveDto salesmanTeam : updateDto.salesmanTeams()) {

                    if (salesmanTeam.salesmanTeamId() == null) {

                        if (salesmanTeam.salesmanId() == null) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRED_SALESMAN_ID");
                        }
                        if (!errStatus) {

                            Salesman salesman = salesmanRepository.findBySalesmanIdActive(salesmanTeam.salesmanId());

                            if (salesman == null) {
                                errStatus = true;
                                errCode = HttpStatus.BAD_REQUEST;
                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SALESMAN_ID_NOT_FOUND");
                            }
                        }
                        if (!errStatus && salesmanTeam.salesReferenceId() == null) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRED_SALES_REFERENCE_ID");
                        }

                        if (!errStatus) {

                            SalesmanTeam salesReferenceExist = salesmanTeamRepository.findBySalesReferenceId(salesmanTeam.salesReferenceId());

                            if (salesReferenceExist != null) {
                                errStatus = true;
                                errCode = HttpStatus.BAD_REQUEST;
                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SALES_REFERENCE_ID_ALREADY_EXIST") + " :(" + salesmanTeam.salesReferenceId() + ").";
                            }
                        }
                        if (!errStatus) {

                            // CHECK DUPLICATE SALESMAN
                            if (salesmanIds.contains(salesmanTeam.salesmanId())) {

                                errStatus = true;
                                errCode = HttpStatus.BAD_REQUEST;
                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DUPLICATE_SALESMAN_ID") + " :(" + salesmanTeam.salesmanId() + ").";

                            }
                            salesmanIds.add(salesmanTeam.salesmanId());

                            if (!errStatus) {

                                if (salesReferenceIds.contains(salesmanTeam.salesReferenceId())) {
                                    errStatus = true;
                                    errCode = HttpStatus.BAD_REQUEST;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DUPLICATE_SALES_REFERENCE_ID") + " :(" + salesmanTeam.salesReferenceId() + ").";
                                }
                                salesReferenceIds.add(salesmanTeam.salesReferenceId());
                            }
                        }
                    }

                }
            }

            if (!errStatus && !updateDto.deletedSalesmanTeamIds().isEmpty()){

                if (!authorityUtil.verify(headers, List.of("DELSTM"), 0)){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "NO_PERMISSION_DELETE_SALES_TEAM_MEMBER");
                }
            }
        }


        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public SalesTeam data(Headers headers, SalesTeam salesTeam, Integer updateStatus){

        SalesTeam data = null;

        if (updateStatus == 0){

            data = new SalesTeam();

            data.setCompany(headers.getCompany());
            data.setSalesTeamCode(salesTeam.getSalesTeamCode().trim().strAccept(36));

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());

        }
        else {

            data = salesTeamRepository.findBySalesTeamId(salesTeam.getSalesTeamId());

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setSalesGroup(salesTeam.getSalesGroup());
        data.setSalesTeamTitle(salesTeam.getSalesTeamTitle().strAccept(100));

        data.setActiveAt(salesTeam.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), salesTeam.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(salesTeam.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), salesTeam.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(salesTeam.getEnableStatus() != null ? salesTeam.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        // SALESMAN TEAM
        List<UUID> deletedSalesmanTeamIds = salesTeam.getDeletedSalesmanTeamIds() != null ? appUtil.excludeUUIDBlank(salesTeam.getDeletedSalesmanTeamIds()) : new ArrayList<>();

        List<SalesmanTeam> salesmanTeams = salesTeam.getSalesmanTeams() != null ? salesTeam.getSalesmanTeams() : new ArrayList<>();

        // REMOVE SALESMAN TEAM DUPLICATE VALUE
        List<SalesmanTeam> newSalesmanTeams = new ArrayList<>();

        for (SalesmanTeam salesmanTeam : salesmanTeams) {

            boolean isExist = false;

            for (int j = 0; j <= newSalesmanTeams.size() - 1; j++) {

                if (newSalesmanTeams.get(j).getSalesman().getSalesmanId().equals(salesmanTeam.getSalesman().getSalesmanId())) {
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {

                newSalesmanTeams.add(salesmanTeam);

            }
        }

        salesmanTeams = newSalesmanTeams;

        for (SalesmanTeam salesmanTeam : salesmanTeams) {

            if (salesTeam.getSalesTeamId() != null) {

                // REMOVE DELETED USER AUTH SYSTEM ROLE ID ARRAY IF IT EXIST IN USER AUTH SYSTEM ROLE LIST
                boolean deleteExist = false;
                for (UUID deletedSalesmanTeamId : deletedSalesmanTeamIds) {

                    if (deletedSalesmanTeamId.equals(salesmanTeam.getSalesmanTeamId())) {

                        deleteExist = true;
                        break;

                    }
                }

                if (deleteExist) {

                    deletedSalesmanTeamIds = appUtil.removeArrayElement(deletedSalesmanTeamIds, salesmanTeam.getSalesmanTeamId());

                }

            } else {

                salesmanTeam.setSalesmanTeamId(null);

            }
        }

        data.setSalesmanTeams(salesmanTeams);
        data.setDeletedSalesmanTeamIds(salesTeam.getSalesTeamId() != null ? deletedSalesmanTeamIds : new ArrayList<>());

        return data;
    }
}
