package com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.util;

import com.backend.tl1system_fwf_logistics_spring.app.commodity.util.CommodityUtil;
import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.repository.QuoteCommodityRepository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;

import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
public class QuoteCommodityUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private QuoteCommodityRepository quoteCommodityRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private QuoteCommodityMapStruct quoteCommodityMapStruct;
    private CommodityUtil commodityUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setQuoteCommodityRepository(QuoteCommodityRepository quoteCommodityRepository) {
        this.quoteCommodityRepository = quoteCommodityRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setQuoteCommodityMapStruct(QuoteCommodityMapStruct quoteCommodityMapStruct) {
        this.quoteCommodityMapStruct = quoteCommodityMapStruct;
    }
    @Autowired
    public void setCommodityUtil(CommodityUtil commodityUtil) {
        this.commodityUtil = commodityUtil;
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




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, QuoteCommodityFilterDto filterDto){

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


    public Map<String, Object> getSelectionByQuoteCommodityId(Headers headers, UUID quoteCommodityId, Boolean isCheckedExist) {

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

        sql.FROM("quote_commodity as qtc");

        sql.WHERE("qtc.quote_id" + appUtil.uuidToStringWithQuote(quoteId));

        sql.AND();
        sql.WHERE("qtc.enable_status = 1", "qtc.deleted_status = 0");

        sql.SELECT("qtc.quote_commodity_id");
        sql.SELECT("qtc.commodity_id");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("quoteCommodityId", appUtil.hasColumn(rs, "quote_commodity_id"));

            objMap.put("commodity", commodityUtil.getSelectionByCommodityId(headers, (UUID) appUtil.hasColumn(rs, "commodity_id"), false));


            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);

    }

    public QuoteCommodity quoteCommodityCreateDtoToQuoteCommodity(QuoteCommodityCreateDto createDto){

        return quoteCommodityMapStruct.quoteCommodityCreateDtoToQuoteCommodity(createDto);
    }

    public QuoteCommodity quoteCommodityUpdateDtoToQuoteCommodity(QuoteCommodityUpdateDto updateDto){

        return quoteCommodityMapStruct.quoteCommodityUpdateDtoToQuoteCommodity(updateDto);
    }

    public void createValidation(Headers headers, QuoteCommodityCreateDto quoteCommodityCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, QuoteCommodityUpdateDto quoteCommodityUpdateDto){
        //LOGIC HERE
    }
    public QuoteCommodity data(Headers headers, QuoteCommodity quoteCommodity, Integer updateStatus){

        QuoteCommodity data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


