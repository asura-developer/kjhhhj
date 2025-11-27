package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.util;

import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.repository.BranchPaymentMethodRepository;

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
public class BranchPaymentMethodUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private BranchPaymentMethodRepository branchPaymentMethodRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final BranchPaymentMethodMapStruct branchPaymentMethodMapStruct;

    public BranchPaymentMethodUtil(BranchPaymentMethodMapStruct branchPaymentMethodMapStruct) {
        this.branchPaymentMethodMapStruct = branchPaymentMethodMapStruct;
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
    public void setBranchPaymentMethodRepository(BranchPaymentMethodRepository branchPaymentMethodRepository) {
        this.branchPaymentMethodRepository = branchPaymentMethodRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }


    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("bpm.company_payment_method_id");
        fields.add("spm.system_payment_method_code");
        fields.add("COALESCE(cpmt.payment_method_title, cpm.payment_method_title) as payment_method_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, BranchPaymentMethodFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("excludeCompanyPaymentMethodIds", filterDto != null && filterDto.excludeCompanyPaymentMethodIds() != null ? filterDto.excludeCompanyPaymentMethodIds() : new ArrayList<>());
        filter.put("companyPaymentMethodIds", filterDto != null && filterDto.companyPaymentMethodIds() != null ? filterDto.companyPaymentMethodIds() : new ArrayList<>());
        filter.put("branchPaymentMethodCodes", filterDto != null && filterDto.branchPaymentMethodCodes() != null ? filterDto.branchPaymentMethodCodes() : new ArrayList<>());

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
                                    "       when bpm.active_at <= now() and (bpm.expire_at > now() or bpm.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("bpm.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(bpm.created_by) as bpm_created_by");
                            fields.add("(bpmcrb.username) as bpm_created_by_username");
                            fields.add("(bpmcrb.full_name) as bpm_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((bpm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as bpm_created_at");
                            }
                            else {
                                fields.add("(bpm.created_at) as bpm_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(bpm.created_by) as bpm_created_by");
                            fields.add("(bpmcrb.username) as bpm_created_by_username");
                            fields.add("(bpmcrb.full_name) as bpm_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((bpm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as bpm_created_at");
                            }
                            else {
                                fields.add("(bpm.created_at) as bpm_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(bpm.updated_by) as bpm_updated_by");
                            fields.add("(bpmupb.username) as bpm_updated_by_username");
                            fields.add("(bpmupb.full_name) as bpm_updated_by_full_name");
                            fields.add("(bpm.updated_at) as bpm_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(bpm.updated_by) as bpm_updated_by");
                            fields.add("(bpmupb.username) as bpm_updated_by_username");
                            fields.add("(bpmupb.full_name) as bpm_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(bpm.updated_at) as bpm_updated_at");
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

                    case "paymentMethodTitle":
                        sort.put("field", "payment_method_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "bpm.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "bpm.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "bpm.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "bpm.updated_at");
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

        sql.FROM("branch_payment_method as bpm");

        sql.JOIN("company_payment_method as cpm on cpm.company_payment_method_id = bpm.company_payment_method_id");
        sql.JOIN("system_payment_method as spm on spm.system_payment_method_id = cpm.system_payment_method_id");
        sql.LEFT_OUTER_JOIN("company_payment_method_title as cpmt on cpmt.company_payment_method_id = cpm.company_payment_method_id and cpmt.lang = '"+ headers.getLanguage() +"' and cpmt.enable_status = 1 and cpmt.deleted_status = 0");

        sql.WHERE("bpm.branch_id" + appUtil.uuidToStringWithQuote(branchId));
        sql.WHERE("bpm.enable_status = 1", "bpm.deleted_status = 0");
        sql.WHERE("cpm.enable_status = 1", "cpm.deleted_status = 0");
        sql.WHERE("spm.enable_status = 1", "spm.deleted_status = 0");

        sql.SELECT("bpm.branch_payment_method_id");
        sql.SELECT("bpm.company_payment_method_id");
        sql.SELECT("bpm.primary_status");
        sql.SELECT("spm.system_payment_method_code");
        sql.SELECT("COALESCE(cpmt.payment_method_title, cpm.payment_method_title) as payment_method_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("branchPaymentMethodId", appUtil.hasColumn(rs, "branch_payment_method_id"));
            objMap.put("companyPaymentMethodId", appUtil.hasColumn(rs, "company_payment_method_id"));
            objMap.put("primaryStatus", appUtil.hasColumn(rs, "primary_status"));
            objMap.put("systemPaymentMethodCode", appUtil.hasColumn(rs, "system_payment_method_code"));
            objMap.put("paymentMethodTitle", appUtil.hasColumn(rs, "payment_method_title_lang"));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }
}


