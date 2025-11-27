package com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.repository.CompanyPaymentMethodRepository;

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
public class CompanyPaymentMethodUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CompanyPaymentMethodRepository companyPaymentMethodRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CompanyPaymentMethodMapStruct companyPaymentMethodMapStruct;

    public CompanyPaymentMethodUtil(CompanyPaymentMethodMapStruct companyPaymentMethodMapStruct) {
        this.companyPaymentMethodMapStruct = companyPaymentMethodMapStruct;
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
    public void setCompanyPaymentMethodRepository(CompanyPaymentMethodRepository companyPaymentMethodRepository) {
        this.companyPaymentMethodRepository = companyPaymentMethodRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cpm.company_payment_method_id");
        fields.add("spm.system_payment_method_code");
        fields.add("COALESCE(cpmt.payment_method_title, cpm.payment_method_title) as payment_method_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanyPaymentMethodFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("excludeCompanyPaymentMethodIds", filterDto != null && filterDto.excludeCompanyPaymentMethodIds() != null ? filterDto.excludeCompanyPaymentMethodIds() : new ArrayList<>());
        filter.put("systemPaymentMethodCodes", filterDto != null && filterDto.systemPaymentMethodCodes() != null ? filterDto.systemPaymentMethodCodes() : new ArrayList<>());
        filter.put("paymentMethodTitle", filterDto != null ? filterDto.paymentMethodTitle() : null);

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
                                    "       when cpm.active_at <= now() and (cpm.expire_at > now() or cpm.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cpm.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(cpm.created_by) as cpm_created_by");
                            fields.add("(cpmcrb.username) as cpm_created_by_username");
                            fields.add("(cpmcrb.full_name) as cpm_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cpm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cpm_created_at");
                            }
                            else {
                                fields.add("(cpm.created_at) as cpm_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cpm.created_by) as cpm_created_by");
                            fields.add("(cpmcrb.username) as cpm_created_by_username");
                            fields.add("(cpmcrb.full_name) as cpm_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cpm.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cpm_created_at");
                            }
                            else {
                                fields.add("(cpm.created_at) as cpm_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cpm.updated_by) as cpm_updated_by");
                            fields.add("(cpmupb.username) as cpm_updated_by_username");
                            fields.add("(cpmupb.full_name) as cpm_updated_by_full_name");
                            fields.add("(cpm.updated_at) as cpm_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cpm.updated_by) as cpm_updated_by");
                            fields.add("(cpmupb.username) as cpm_updated_by_username");
                            fields.add("(cpmupb.full_name) as cpm_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cpm.updated_at) as cpm_updated_at");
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
                        sort.put("field", "cpm.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cpm.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cpm.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cpm.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }
            }
        }

        return sortFields;
    }

    public Map<String, Object> getSelectionByCompanyPaymentMethodId(Headers headers, UUID companyPaymentMethodId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("company_payment_method as cpm");
        sql.JOIN("system_payment_method as spm on spm.system_payment_method_id = cpm.system_payment_method_id");
        sql.LEFT_OUTER_JOIN("company_payment_method_title as cpmt on cpmt.company_payment_method_id = cpm.company_payment_method_id and cpmt.lang = '"+ headers.getLanguage() +"' and cpmt.enable_status = 1 and cpmt.deleted_status = 0");

        sql.WHERE("cpm.company_payment_method_id" + appUtil.uuidToStringWithQuote(companyPaymentMethodId));

        sql.SELECT("cpm.company_payment_method_id");
        sql.SELECT("spm.system_payment_method_code");
        sql.SELECT("COALESCE(cpmt.payment_method_title, cpm.payment_method_title) as payment_method_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("companyPaymentMethodId", appUtil.hasColumn(rs, "company_payment_method_id"));
            objMap.put("systemPaymentMethodCode", appUtil.hasColumn(rs, "system_payment_method_code"));
            objMap.put("paymentMethodTitle", appUtil.hasColumn(rs, "payment_method_title_lang"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMPANY_PAYMENT_METHOD_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public CompanyPaymentMethod companyPaymentMethodCreateDtoToCompanyPaymentMethod(CompanyPaymentMethodCreateDto createDto){

        return companyPaymentMethodMapStruct.companyPaymentMethodCreateDtoToCompanyPaymentMethod(createDto);
    }

    public CompanyPaymentMethod companyPaymentMethodUpdateDtoToCompanyPaymentMethod(CompanyPaymentMethodUpdateDto updateDto){

        return companyPaymentMethodMapStruct.companyPaymentMethodUpdateDtoToCompanyPaymentMethod(updateDto);
    }

    public void createValidation(Headers headers, CompanyPaymentMethodCreateDto companyPaymentMethodCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanyPaymentMethodUpdateDto companyPaymentMethodUpdateDto){
        //LOGIC HERE
    }
    public CompanyPaymentMethod data(Headers headers, CompanyPaymentMethod companyPaymentMethod, Integer updateStatus){

        CompanyPaymentMethod data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


