package com.backend.tl1system_fwf_logistics_spring.app.customerSector.util;

import com.backend.tl1system_fwf_logistics_spring.app.commodity.model.Commodity;
import com.backend.tl1system_fwf_logistics_spring.app.commodityType.model.CommodityType;
import com.backend.tl1system_fwf_logistics_spring.app.customerSector.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.customerSector.repository.CustomerSectorRepository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.experimental.ExtensionMethod;
import org.apache.ibatis.jdbc.SQL;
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
public class CustomerSectorUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CustomerSectorRepository customerSectorRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CustomerSectorMapStruct customerSectorMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setCustomerSectorRepository(CustomerSectorRepository customerSectorRepository) {
        this.customerSectorRepository = customerSectorRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCustomerSectorMapStruct(CustomerSectorMapStruct customerSectorMapStruct) {
        this.customerSectorMapStruct = customerSectorMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cse.customer_sector_id");
        fields.add("cse.customer_sector_code");
        fields.add("COALESCE(cset.customer_sector_title, cse.customer_sector_title) as customer_sector_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CustomerSectorFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("customerSectorCodes", filterDto != null && filterDto.customerSectorCodes() != null ? filterDto.customerSectorCodes() : new ArrayList<>());
        filter.put("customerSectorTitle", filterDto != null ? filterDto.customerSectorTitle(): null);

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

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when cse.active_at <= now() and (cse.expire_at > now() or cse.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cse.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(cse.created_by) as cse_created_by");
                            fields.add("(csecrb.username) as cse_created_by_username");
                            fields.add("(csecrb.full_name) as cse_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cse.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cse_created_at");
                            }
                            else {
                                fields.add("(cse.created_at) as cse_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cse.created_by) as cse_created_by");
                            fields.add("(csecrb.username) as cse_created_by_username");
                            fields.add("(csecrb.full_name) as cse_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cse.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cse_created_at");
                            }
                            else {
                                fields.add("(cse.created_at) as cse_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cse.updated_by) as cse_updated_by");
                            fields.add("(cseupb.username) as cse_updated_by_username");
                            fields.add("(cseupb.full_name) as cse_updated_by_full_name");
                            fields.add("(cse.updated_at) as cse_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cse.updated_by) as cse_updated_by");
                            fields.add("(cseupb.username) as cse_updated_by_username");
                            fields.add("(cseupb.full_name) as cse_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cse.updated_at) as cse_updated_at");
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

                    case "customerSectorCode":
                        sort.put("field", "cse.customer_sector_code");
                        sortFields.add(sort);
                        break;

                    case "customerSectorTitle":
                        sort.put("field", "customer_sector_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "cse.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cse.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cse.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cse.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCustomerSectorId(Headers headers, UUID customerSectorId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("customer_sector as cse");
        sql.LEFT_OUTER_JOIN("customer_sector_title as cset on cset.customer_sector_id = cse.customer_sector_id and cset.lang = '"+ headers.getLanguage() +"' and cset.enable_status = 1 and cset.deleted_status = 0");

        sql.WHERE("cse.customer_sector_id" + appUtil.uuidToStringWithQuote(customerSectorId));
        sql.AND();
        sql.WHERE("cse.deleted_status = 0");

        sql.SELECT("cse.customer_sector_id");
        sql.SELECT("cse.customer_sector_code");
        sql.SELECT("COALESCE(cset.customer_sector_title, cse.customer_sector_title) as customer_sector_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("customerSectorId", appUtil.hasColumn(rs, "customer_sector_id"));
            objMap.put("customerSectorCode", appUtil.hasColumn(rs, "customer_sector_code"));
            objMap.put("customerSectorTitle", appUtil.hasColumn(rs, "customer_sector_title_lang"));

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

    public CustomerSector customerSectorCreateDtoToCustomerSector(CustomerSectorCreateDto createDto){

        return customerSectorMapStruct.customerSectorCreateDtoToCustomerSector(createDto);
    }

    public CustomerSector customerSectorUpdateDtoToCustomerSector(CustomerSectorUpdateDto updateDto){

        return customerSectorMapStruct.customerSectorUpdateDtoToCustomerSector(updateDto);
    }

    public void createValidation(Headers headers, CustomerSectorCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        CustomerSector customerSector = customerSectorRepository.findByCustomerSectorCode(createDto.customerSectorCode());

        if (customerSector != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_SECTOR_CODE_ALREADY_EXIST") + " :(" + createDto.customerSectorCode() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }
    }
    public void updateValidation(Headers headers, CustomerSectorUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        CustomerSector customerSector = customerSectorRepository.findByCustomerSectorId(updateDto.customerSectorId());

        if (customerSector == null){

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_SECTOR_ID_NOT_FOUND") + " :(" + updateDto.customerSectorId() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }
    }
    public CustomerSector data(Headers headers, CustomerSector customerSector, Integer updateStatus){

        CustomerSector data = null;

        if (updateStatus == 0){

            data = new CustomerSector();

            data.setCustomerSectorCode(customerSector.getCustomerSectorCode().strAccept(36));

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {

            data = customerSectorRepository.findByCustomerSectorId(customerSector.getCustomerSectorId());

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setCustomerSectorTitle(customerSector.getCustomerSectorTitle().strAccept(100));

        data.setActiveAt(customerSector.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), customerSector.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(customerSector.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), customerSector.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(customerSector.getEnableStatus() != null ? customerSector.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


