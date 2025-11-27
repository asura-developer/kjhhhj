package com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.util;

import com.backend.tl1system_fwf_logistics_spring.app.salesman.util.SalesmanUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.repository.SalesmanTeamRepository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import org.apache.catalina.mbeans.SparseUserDatabaseMBean;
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
public class SalesmanTeamUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SalesmanTeamMapStruct salesmanTeamMapStruct;
    private SalesmanUtil salesmanUtil;

    @Autowired
    public void setSalesmanTeamMapStruct(SalesmanTeamMapStruct salesmanTeamMapStruct) {
        this.salesmanTeamMapStruct = salesmanTeamMapStruct;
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
    public void setSalesmanUtil(SalesmanUtil salesmanUtil) {
        this.salesmanUtil = salesmanUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("smt.salesman_team_id");
        fields.add("smt.sales_reference_id");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, SalesmanTeamFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("excludeSalesmanTeamIds", filterDto != null && filterDto.excludeSalesmanTeamIds() != null ? filterDto.excludeSalesmanTeamIds() : new ArrayList<>());
        filter.put("salesReferenceIds", filterDto != null && filterDto.salesReferenceIds() != null ? filterDto.salesReferenceIds() : new ArrayList<>());
        filter.put("inAuthStatus", filterDto != null ? filterDto.inAuthStatus() : null);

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

                        case "salesman":
                            fields.add("(slm.salesman_id) as slm_salesman_id");
                            break;

                        case "salesTeam":
                            fields.add("slt.sales_team_id");
                            fields.add("slt.sales_team_code");
                            fields.add("COALESCE(sltt.sales_team_title, slt.sales_team_title) as sales_team_title_lang");

                            fields.add("slg.sales_group_id");
                            fields.add("slg.sales_group_code");
                            fields.add("COALESCE(slgt.sales_group_title, slg.sales_group_title) as sales_group_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when smt.active_at <= now() and (smt.expire_at > now() or smt.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("smt.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(smt.created_by) as smt_created_by");
                            fields.add("(smtcrb.username) as smt_created_by_username");
                            fields.add("(smtcrb.full_name) as smt_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((smt.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as smt_created_at");
                            }
                            else {
                                fields.add("(smt.created_at) as smt_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(smt.created_by) as smt_created_by");
                            fields.add("(smtcrb.username) as smt_created_by_username");
                            fields.add("(smtcrb.full_name) as smt_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((smt.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as smt_created_at");
                            }
                            else {
                                fields.add("(smt.created_at) as smt_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(smt.updated_by) as smt_updated_by");
                            fields.add("(smtupb.username) as smt_updated_by_username");
                            fields.add("(smtupb.full_name) as smt_updated_by_full_name");
                            fields.add("(smt.updated_at) as smt_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(smt.updated_by) as smt_updated_by");
                            fields.add("(smtupb.username) as smt_updated_by_username");
                            fields.add("(smtupb.full_name) as smt_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(smt.updated_at) as smt_updated_at");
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

                    case "salesGroup":
                        sort.put("field", "sales_group_title_lang");
                        sortFields.add(sort);
                        break;

                    case "salesTeam":
                        sort.put("field", "sales_team_title_lang");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionBySalesmanTeamId(Headers headers, UUID salesmanTeamId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("salesman_team as smt");

        sql.WHERE("smt.salesman_team_id" + appUtil.uuidToStringWithQuote(salesmanTeamId));

        sql.SELECT("smt.salesman_team_id");
        sql.SELECT("smt.sales_reference_id");
        sql.SELECT("smt.salesman_id");
        sql.SELECT("smt.enable_status");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("salesmanTeamId", appUtil.hasColumn(rs, "salesman_team_id"));
            objMap.put("salesReferenceId", appUtil.hasColumn(rs, "sales_reference_id"));
            objMap.put("salesman", salesmanUtil.getSelectionBySalesmanId(headers, (UUID) appUtil.hasColumn(rs, "salesman_id"), false));
            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "SALESMAN_TEAM_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public SalesmanTeam salesmanTeamCreateDtoToSalesmanTeam(SalesmanTeamCreateDto createDto){

        return salesmanTeamMapStruct.salesmanTeamCreateDtoToSalesmanTeam(createDto);
    }

    public SalesmanTeam salesmanTeamUpdateDtoToSalesmanTeam(SalesmanTeamUpdateDto updateDto){

        return salesmanTeamMapStruct.salesmanTeamUpdateDtoToSalesmanTeam(updateDto);
    }

    public void createValidation(Headers headers, SalesmanTeamCreateDto salesmanTeamCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, SalesmanTeamUpdateDto salesmanTeamUpdateDto){
        //LOGIC HERE
    }
    public SalesmanTeam data(Headers headers, SalesmanTeam salesmanTeam, Integer updateStatus){

        SalesmanTeam data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


