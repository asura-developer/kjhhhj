package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerTypeTitle.util;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerTypeTitle.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerTypeTitle.repository.CompanyCustomerTypeTitleRepository;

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
public class CompanyCustomerTypeTitleUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CompanyCustomerTypeTitleRepository companyCustomerTypeTitleRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CompanyCustomerTypeTitleMapStruct companyCustomerTypeTitleMapStruct;

    public CompanyCustomerTypeTitleUtil(CompanyCustomerTypeTitleMapStruct companyCustomerTypeTitleMapStruct) {
        this.companyCustomerTypeTitleMapStruct = companyCustomerTypeTitleMapStruct;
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
    public void setCompanyCustomerTypeTitleRepository(CompanyCustomerTypeTitleRepository companyCustomerTypeTitleRepository) {
        this.companyCustomerTypeTitleRepository = companyCustomerTypeTitleRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }



    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CompanyCustomerTypeTitleFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
    //    filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());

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


    public Map<String, Object> getSelectionByCompanyCustomerTypeTitleId(Headers headers, UUID companyCustomerTypeTitleId, Boolean isCheckedExist) {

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

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public CompanyCustomerTypeTitle companyCustomerTypeTitleCreateDtoToCompanyCustomerTypeTitle(CompanyCustomerTypeTitleCreateDto createDto){

        return companyCustomerTypeTitleMapStruct.companyCustomerTypeTitleCreateDtoToCompanyCustomerTypeTitle(createDto);
    }

    public CompanyCustomerTypeTitle companyCustomerTypeTitleUpdateDtoToCompanyCustomerTypeTitle(CompanyCustomerTypeTitleUpdateDto updateDto){

        return companyCustomerTypeTitleMapStruct.companyCustomerTypeTitleUpdateDtoToCompanyCustomerTypeTitle(updateDto);
    }

    public void createValidation(Headers headers, CompanyCustomerTypeTitleCreateDto companyCustomerTypeTitleCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CompanyCustomerTypeTitleUpdateDto companyCustomerTypeTitleUpdateDto){
        //LOGIC HERE
    }
    public CompanyCustomerTypeTitle data(Headers headers, CompanyCustomerTypeTitle companyCustomerTypeTitle, Integer updateStatus){

        CompanyCustomerTypeTitle data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


