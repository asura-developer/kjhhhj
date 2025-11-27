package com.backend.tl1system_fwf_logistics_spring.app.shippingTerm.util;

import com.backend.tl1system_fwf_logistics_spring.app.shippingTerm.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTerm.repository.ShippingTermRepository;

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
public class ShippingTermUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ShippingTermRepository shippingTermRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ShippingTermMapStruct shippingTermMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setShippingTermRepository(ShippingTermRepository shippingTermRepository) {
        this.shippingTermRepository = shippingTermRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setShippingTermMapStruct(ShippingTermMapStruct shippingTermMapStruct) {
        this.shippingTermMapStruct = shippingTermMapStruct;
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




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ShippingTermFilterDto filterDto){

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


    public Map<String, Object> getSelectionByShippingTermId(Headers headers, UUID shippingTermId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("shipping_term as shptm");

        sql.WHERE("shptm.shipping_term_id" + appUtil.uuidToStringWithQuote(shippingTermId));

        sql.SELECT("shptm.shipping_term_id");
        sql.SELECT("shptm.shipping_term_code");
        sql.SELECT("shptm.shipping_term_title");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("shippingTermId", appUtil.hasColumn(rs, "shipping_term_id"));
            objMap.put("shippingTermCode", appUtil.hasColumn(rs, "shipping_term_code"));
            objMap.put("shippingTermTitle", appUtil.hasColumn(rs, "shipping_term_title"));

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

    public ShippingTerm shippingTermCreateDtoToShippingTerm(ShippingTermCreateDto createDto){

        return shippingTermMapStruct.shippingTermCreateDtoToShippingTerm(createDto);
    }

    public ShippingTerm shippingTermUpdateDtoToShippingTerm(ShippingTermUpdateDto updateDto){

        return shippingTermMapStruct.shippingTermUpdateDtoToShippingTerm(updateDto);
    }

    public void createValidation(Headers headers, ShippingTermCreateDto shippingTermCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ShippingTermUpdateDto shippingTermUpdateDto){
        //LOGIC HERE
    }
    public ShippingTerm data(Headers headers, ShippingTerm shippingTerm, Integer updateStatus){

        ShippingTerm data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


