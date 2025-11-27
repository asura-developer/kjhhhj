package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.util;

import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.repository.BranchPaymentGatewayRepository;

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
public class BranchPaymentGatewayUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private BranchPaymentGatewayRepository branchPaymentGatewayRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final BranchPaymentGatewayMapStruct branchPaymentGatewayMapStruct;

    public BranchPaymentGatewayUtil(BranchPaymentGatewayMapStruct branchPaymentGatewayMapStruct) {
        this.branchPaymentGatewayMapStruct = branchPaymentGatewayMapStruct;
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
    public void setBranchPaymentGatewayRepository(BranchPaymentGatewayRepository branchPaymentGatewayRepository) {
        this.branchPaymentGatewayRepository = branchPaymentGatewayRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }



    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("bpg.company_payment_gateway_id");
        fields.add("spg.system_payment_gateway_code");
        fields.add("COALESCE(cpgt.payment_gateway_title, cpg.payment_gateway_title) as payment_gateway_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, BranchPaymentGatewayFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("excludeCompanyPaymentGatewayIds", filterDto != null && filterDto.excludeCompanyPaymentGatewayIds() != null ? filterDto.excludeCompanyPaymentGatewayIds() : new ArrayList<>());
        filter.put("companyPaymentGatewayIds", filterDto != null && filterDto.companyPaymentGatewayIds() != null ? filterDto.companyPaymentGatewayIds() : new ArrayList<>());
        filter.put("branchPaymentGatewayCodes", filterDto != null && filterDto.branchPaymentGatewayCodes() != null ? filterDto.branchPaymentGatewayCodes() : new ArrayList<>());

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

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when bpg.active_at <= now() and (bpg.expire_at > now() or bpg.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("bpg.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(bpg.created_by) as bpg_created_by");
                            fields.add("(bpgcrb.username) as bpg_created_by_username");
                            fields.add("(bpgcrb.full_name) as bpg_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((bpg.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as bpg_created_at");
                            }
                            else {
                                fields.add("(bpg.created_at) as bpg_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(bpg.created_by) as bpg_created_by");
                            fields.add("(bpgcrb.username) as bpg_created_by_username");
                            fields.add("(bpgcrb.full_name) as bpg_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((bpg.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as bpg_created_at");
                            }
                            else {
                                fields.add("(bpg.created_at) as bpg_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(bpg.updated_by) as bpg_updated_by");
                            fields.add("(bpgupb.username) as bpg_updated_by_username");
                            fields.add("(bpgupb.full_name) as bpg_updated_by_full_name");
                            fields.add("(bpg.updated_at) as bpg_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(bpg.updated_by) as bpg_updated_by");
                            fields.add("(bpgupb.username) as bpg_updated_by_username");
                            fields.add("(bpgupb.full_name) as bpg_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(bpg.updated_at) as bpg_updated_at");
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

                    case "paymentGatewayTitle":
                        sort.put("field", "payment_gateway_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "bpg.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "bpg.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "bpg.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "bpg.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }

    public List<Map<String, Object>> getSelectionListByBranchId(Headers headers, UUID branchId) {

        SQL sql = new SQL();

        sql.FROM("branch_payment_gateway as bpg");

        sql.JOIN("company_payment_gateway as cpg on cpg.company_payment_gateway_id = bpg.company_payment_gateway_id");
        sql.JOIN("system_payment_gateway as spg on spg.system_payment_gateway_id = cpg.system_payment_gateway_id");
        sql.LEFT_OUTER_JOIN("company_payment_gateway_title as cpgt on cpgt.company_payment_gateway_id = cpg.company_payment_gateway_id and cpgt.lang = '"+ headers.getLanguage() +"' and cpgt.enable_status = 1 and cpgt.deleted_status = 0");

        sql.WHERE("bpg.branch_id" + appUtil.uuidToStringWithQuote(branchId));
        sql.WHERE("bpg.enable_status = 1", "bpg.deleted_status = 0");
        sql.WHERE("cpg.enable_status = 1", "cpg.deleted_status = 0");
        sql.WHERE("spg.enable_status = 1", "spg.deleted_status = 0");

        sql.SELECT("bpg.branch_payment_gateway_id");
        sql.SELECT("bpg.company_payment_gateway_id");
        sql.SELECT("bpg.primary_status");
        sql.SELECT("spg.system_payment_gateway_code");
        sql.SELECT("COALESCE(cpgt.payment_gateway_title, cpg.payment_gateway_title) as payment_gateway_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("branchPaymentGatewayId", appUtil.hasColumn(rs, "branch_payment_gateway_id"));
            objMap.put("companyPaymentGatewayId", appUtil.hasColumn(rs, "company_payment_gateway_id"));
            objMap.put("primaryStatus", appUtil.hasColumn(rs, "primary_status"));
            objMap.put("systemPaymentGatewayCode", appUtil.hasColumn(rs, "system_payment_gateway_code"));
            objMap.put("paymentGatewayTitle", appUtil.hasColumn(rs, "payment_gateway_title_lang"));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }
}


