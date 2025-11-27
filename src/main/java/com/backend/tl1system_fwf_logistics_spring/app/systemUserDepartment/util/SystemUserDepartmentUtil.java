package com.backend.tl1system_fwf_logistics_spring.app.systemUserDepartment.util;

import com.backend.tl1system_fwf_logistics_spring.app.systemUserDepartment.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.systemUserDepartment.repository.SystemUserDepartmentRepository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class SystemUserDepartmentUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private SystemUserDepartmentRepository systemUserDepartmentRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final SystemUserDepartmentMapStruct systemUserDepartmentMapStruct;

    public SystemUserDepartmentUtil(SystemUserDepartmentMapStruct systemUserDepartmentMapStruct) {
        this.systemUserDepartmentMapStruct = systemUserDepartmentMapStruct;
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
    public void setSystemUserDepartmentRepository(SystemUserDepartmentRepository systemUserDepartmentRepository) {
        this.systemUserDepartmentRepository = systemUserDepartmentRepository;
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




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, SystemUserDepartmentFilterDto filterDto){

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

    public List<String> generateListingFields(Headers headers, List<String> requestFields, List<Map<String, String>> sorting){

        List<String> fields = new ArrayList<>();
        List<String> fieldGenerated = new ArrayList<>();



        // Unique fields
        HashSet<String> tableFields = new HashSet<>(fields);
        fieldGenerated = new ArrayList<>(new HashSet<>(tableFields));

        return fieldGenerated;
    }


    public List<Map<String, String>> generateListingSorting(List<Map<String, String>> sorting){

        List<Map<String, String>> sortFields = new ArrayList<>();

        if(sorting != null) {

            for (Map<String, String> sort : sorting) {

            }
        }

        return sortFields;
    }


//    public Map<String, Object> getSelectionBySystemUserDepartmentId(Headers headers, UUID systemUserDepartmentId, Boolean isCheckedExist) {
//
//        SQL sql = new SQL();
//
//        sql.FROM("");
//
//        sql.WHERE("");
//
//        sql.SELECT("");
//
//        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {
//
//            Map<String, Object> objMap = new LinkedHashMap<>();
//
//
//            return objMap;
//        };
//
//        try {
//
//            return jdbcTemplate.queryForObject(sql, mapper);
//
//        } catch (Exception e) {
//
//            if (isCheckedExist) {
//
//                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "BRAND_ID_NOT_FOUND");
//            }
//        }
//
//        return null;
//    }

    public SystemUserDepartment systemUserDepartmentCreateDtoToSystemUserDepartment(SystemUserDepartmentCreateDto createDto){

        return systemUserDepartmentMapStruct.systemUserDepartmentCreateDtoToSystemUserDepartment(createDto);
    }

    public SystemUserDepartment systemUserDepartmentUpdateDtoToSystemUserDepartment(SystemUserDepartmentUpdateDto updateDto){

        return systemUserDepartmentMapStruct.systemUserDepartmentUpdateDtoToSystemUserDepartment(updateDto);
    }

    public void createValidation(Headers headers, SystemUserDepartmentCreateDto systemUserDepartmentCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, SystemUserDepartmentUpdateDto systemUserDepartmentUpdateDto){
        //LOGIC HERE
    }
    public SystemUserDepartment data(Headers headers, SystemUserDepartment systemUserDepartment, Integer updateStatus){

        SystemUserDepartment data = null;


        //LOGIC HERE

        return data;
    }
}


