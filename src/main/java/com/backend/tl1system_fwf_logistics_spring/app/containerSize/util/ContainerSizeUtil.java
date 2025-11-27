package com.backend.tl1system_fwf_logistics_spring.app.containerSize.util;

import com.backend.tl1system_fwf_logistics_spring.app.containerSize.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.containerSize.repository.ContainerSizeRepository;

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
public class ContainerSizeUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ContainerSizeRepository containerSizeRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ContainerSizeMapStruct containerSizeMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setContainerSizeRepository(ContainerSizeRepository containerSizeRepository) {
        this.containerSizeRepository = containerSizeRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setContainerSizeMapStruct(ContainerSizeMapStruct containerSizeMapStruct) {
        this.containerSizeMapStruct = containerSizeMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cnts.container_size_id");
        fields.add("cnts.container_size_code");
        fields.add("cnts.container_size_title");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ContainerSizeFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("containerSizeCodes", filterDto != null && filterDto.containerSizeCodes() != null ? filterDto.containerSizeCodes() : new ArrayList<>());
        filter.put("containerSizeTitle", filterDto != null ? filterDto.containerSizeTitle() : null);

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

                        case "loadWeight":
                            fields.add("cnts.load_weight");
                            break;

                        case "loadCbm":
                            fields.add("cnts.load_cbm");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when cnts.active_at <= now() and (cnts.expire_at > now() or cnts.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cnts.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(cnts.created_by) as cnts_created_by");
                            fields.add("(cntscrb.username) as cnts_created_by_username");
                            fields.add("(cntscrb.full_name) as cnts_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cnts.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cnts_created_at");
                            }
                            else {
                                fields.add("(cnts.created_at) as cnts_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cnts.created_by) as cnts_created_by");
                            fields.add("(cntscrb.username) as cnts_created_by_username");
                            fields.add("(cntscrb.full_name) as cnts_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cnts.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cnts_created_at");
                            }
                            else {
                                fields.add("(cnts.created_at) as cnts_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cnts.updated_by) as cnts_updated_by");
                            fields.add("(cntsupb.username) as cnts_updated_by_username");
                            fields.add("(cntsupb.full_name) as cnts_updated_by_full_name");
                            fields.add("(cnts.updated_at) as cnts_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cnts.updated_by) as cnts_updated_by");
                            fields.add("(cntsupb.username) as cnts_updated_by_username");
                            fields.add("(cntsupb.full_name) as cnts_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cnts.updated_at) as cnts_updated_at");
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

                    case "containerSizeCode":
                        sort.put("field", "cnts.container_size_code");
                        sortFields.add(sort);
                        break;

                    case "containerSizeTitle":
                        sort.put("field", "container_size_title");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "cnts.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cnts.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cnts.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cnts.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByContainerSizeId(Headers headers, UUID containerSizeId, Boolean isCheckedExist) {


        SQL sql = new SQL();

        sql.FROM("container_size cnts");

        sql.WHERE("cnts.container_size_id" + appUtil.uuidToStringWithQuote(containerSizeId));

        sql.SELECT("cnts.container_size_id");
        sql.SELECT("cnts.container_size_code");
        sql.SELECT("cnts.container_size_title");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("containerSize", appUtil.hasColumn(rs, "container_size_id"));
            objMap.put("containerSizeCode", appUtil.hasColumn(rs, "container_size_code"));
            objMap.put("containerSizeTitle", appUtil.hasColumn(rs, "container_size_title"));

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

    public ContainerSize containerSizeCreateDtoToContainerSize(ContainerSizeCreateDto createDto){

        return containerSizeMapStruct.containerSizeCreateDtoToContainerSize(createDto);
    }

    public ContainerSize containerSizeUpdateDtoToContainerSize(ContainerSizeUpdateDto updateDto){

        return containerSizeMapStruct.containerSizeUpdateDtoToContainerSize(updateDto);
    }

    public void createValidation(Headers headers, ContainerSizeCreateDto containerSizeCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ContainerSizeUpdateDto containerSizeUpdateDto){
        //LOGIC HERE
    }
    public ContainerSize data(Headers headers, ContainerSize containerSize, Integer updateStatus){

        ContainerSize data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


