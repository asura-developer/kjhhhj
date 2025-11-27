package com.backend.tl1system_fwf_logistics_spring.app.checkPoint.util;

import com.backend.tl1system_fwf_logistics_spring.app.checkPoint.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.checkPoint.repository.CheckPointRepository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.experimental.ExtensionMethod;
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
@ExtensionMethod(Extension.class)
public class CheckPointUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CheckPointRepository checkPointRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CheckPointMapStruct checkPointMapStruct;

    public CheckPointUtil(CheckPointMapStruct checkPointMapStruct) {
        this.checkPointMapStruct = checkPointMapStruct;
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
    public void setCheckPointRepository(CheckPointRepository checkPointRepository) {
        this.checkPointRepository = checkPointRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }



    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields.add("chp.check_point_id");
        fields.add("chp.check_point_code");
        fields.add("COALESCE(cpt.check_point_title, chp.check_point_title) as check_point_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CheckPointFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("checkPointCodes", filterDto != null && filterDto.checkPointCodes() != null ? filterDto.checkPointCodes() : new ArrayList<>());
        filter.put("checkPointTitle", filterDto != null ? filterDto.checkPointTitle() : null);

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
                                    "       when chp.active_at <= now() and (chp.expire_at > now() or chp.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("chp.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(chp.created_by) as chp_created_by");
                            fields.add("(chpcrb.username) as chp_created_by_username");
                            fields.add("(chpcrb.full_name) as chp_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((chp.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as chp_created_at");
                            }
                            else {
                                fields.add("(chp.created_at) as chp_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(chp.created_by) as chp_created_by");
                            fields.add("(chpcrb.username) as chp_created_by_username");
                            fields.add("(chpcrb.full_name) as chp_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((chp.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as chp_created_at");
                            }
                            else {
                                fields.add("(chp.created_at) as chp_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(chp.updated_by) as chp_updated_by");
                            fields.add("(chpupb.username) as chp_updated_by_username");
                            fields.add("(chpupb.full_name) as chp_updated_by_full_name");
                            fields.add("(chp.updated_at) as chp_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(chp.updated_by) as chp_updated_by");
                            fields.add("(chpupb.username) as chp_updated_by_username");
                            fields.add("(chpupb.full_name) as chp_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(chp.updated_at) as chp_updated_at");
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

                    case "checkPointTitle":
                        sort.put("field", "check_point_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "chp.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "chp.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "chp.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "chp.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCheckPointId(Headers headers, UUID checkPointId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("check_point as chp");

        sql.WHERE("chp.check_point_id" + appUtil.uuidToStringWithQuote(checkPointId));

        sql.SELECT("chp.check_point_id");
        sql.SELECT("chp.check_point_code");
        sql.SELECT("COALESCE(chpt.check_point_title, chp.check_point_title) as check_point_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("checkPointId", rs.getString("check_point_id"));
            objMap.put("checkPointCode", rs.getString("check_point_code"));
            objMap.put("checkPointTitle", rs.getString("check_point_title_lang"));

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

    public CheckPoint checkPointCreateDtoToCheckPoint(CheckPointCreateDto createDto){

        return checkPointMapStruct.checkPointCreateDtoToCheckPoint(createDto);
    }

    public CheckPoint checkPointUpdateDtoToCheckPoint(CheckPointUpdateDto updateDto){

        return checkPointMapStruct.checkPointUpdateDtoToCheckPoint(updateDto);
    }

    public void createValidation(Headers headers, CheckPointCreateDto checkPointCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CheckPointUpdateDto checkPointUpdateDto){
        //LOGIC HERE
    }
    public CheckPoint data(Headers headers, CheckPoint checkPoint, Integer updateStatus){

        CheckPoint data = null;

        if (updateStatus == 1){

            data = checkPointRepository.findByCheckPointId(checkPoint.getCheckPointId());

            data.setCheckPointStatusCode(checkPoint.getCheckPointStatusCode().strAccept(36));
            data.setCheckPointTitle(checkPoint.getCheckPointTitle().strAccept(100));
            data.setNextWordTitle(checkPoint.getNextWordTitle().strAccept(100));
            data.setPushNotificationStatus(checkPoint.getPushNotificationStatus());
            data.setNotificationTitle(checkPoint.getNotificationTitle().strAccept(100));
            data.setNotificationMessage(checkPoint.getNotificationMessage().strAccept(120));
            data.setIconUrl(checkPoint.getIconUrl());

            data.setActiveAt(checkPoint.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), checkPoint.getActiveAt()) : data.getActiveAt());
            data.setExpireAt(checkPoint.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), checkPoint.getExpireAt()) : null);

            data.setOperationStatus(1);
            data.setVisibleStatus(1);
            data.setEnableStatus(checkPoint.getEnableStatus() != null ? checkPoint.getEnableStatus() : 0);
            data.setDeletedStatus(0);

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }


        return data;
    }
}


