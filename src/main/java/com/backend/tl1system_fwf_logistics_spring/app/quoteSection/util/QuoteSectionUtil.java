package com.backend.tl1system_fwf_logistics_spring.app.quoteSection.util;

import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.util.QuoteItemChargeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model.*;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;

import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
public class QuoteSectionUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private QuoteSectionMapStruct quoteSectionMapStruct;
    private QuoteItemChargeUtil quoteItemChargeUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setQuoteSectionMapStruct(QuoteSectionMapStruct quoteSectionMapStruct) {
        this.quoteSectionMapStruct = quoteSectionMapStruct;
    }
    @Autowired
    public void setQuoteItemChargeUtil(QuoteItemChargeUtil quoteItemChargeUtil) {
        this.quoteItemChargeUtil = quoteItemChargeUtil;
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




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, QuoteSectionFilterDto filterDto){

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


    public Map<String, Object> getSelectionByQuoteSectionId(Headers headers, UUID quoteSectionId, Boolean isCheckedExist) {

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

    public List<Map<String, Object>> getListByQuoteId(Headers headers, UUID quoteId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("quote_section as qse");

        sql.WHERE("qse.quote_id" + appUtil.uuidToStringWithQuote(quoteId));

        sql.AND();
        sql.WHERE("qse.enable_status = 1", "qse.deleted_status = 0");

        sql.SELECT("qse.quote_section_id");
        sql.SELECT("qse.section_title");

        sql.ORDER_BY("qse.section_order");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("quoteSectionId", appUtil.hasColumn(rs, "quote_section_id"));
            objMap.put("sectionTitle", appUtil.hasColumn(rs, "section_title"));
            objMap.put("quoteItemCharges", quoteItemChargeUtil.getListByQuoteSectionId(headers, (UUID) appUtil.hasColumn(rs, "quote_section_id"), false));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }

    public QuoteSection quoteSectionCreateDtoToQuoteSection(QuoteSectionCreateDto createDto){

        return quoteSectionMapStruct.quoteSectionCreateDtoToQuoteSection(createDto);
    }

    public QuoteSection quoteSectionUpdateDtoToQuoteSection(QuoteSectionUpdateDto updateDto){

        return quoteSectionMapStruct.quoteSectionUpdateDtoToQuoteSection(updateDto);
    }

    public void createValidation(Headers headers, QuoteSectionCreateDto quoteSectionCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, QuoteSectionUpdateDto quoteSectionUpdateDto){
        //LOGIC HERE
    }
    public QuoteSection data(Headers headers, QuoteSection quoteSection, Integer updateStatus){

        QuoteSection data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


