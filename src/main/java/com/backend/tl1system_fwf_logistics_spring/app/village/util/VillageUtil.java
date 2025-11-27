package com.backend.tl1system_fwf_logistics_spring.app.village.util;

import com.backend.tl1system_fwf_logistics_spring.app.village.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.village.repository.VillageRepository;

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

import static org.apache.ibatis.jdbc.SqlBuilder.FROM;

@Component
@ExtensionMethod({Extension.class})
public class VillageUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private VillageRepository villageRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private VillageMapStruct villageMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setVillageRepository(VillageRepository villageRepository) {
        this.villageRepository = villageRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setVillageMapStruct(VillageMapStruct villageMapStruct) {
        this.villageMapStruct = villageMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("vlg.village_id");
        fields.add("vlg.village_code");
        fields.add("vlg.village_short_code");
        fields.add("COALESCE(vlgt.village_title, vlg.village_title) as village_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, VillageFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("villageTitle", filterDto != null ? filterDto.villageTitle() : null);

        filter.put("villageCodes", filterDto != null && filterDto.villageCodes() != null ? filterDto.villageCodes() : new ArrayList<>());
        filter.put("villageShortCodes", filterDto != null && filterDto.villageShortCodes() != null ? filterDto.villageShortCodes() : new ArrayList<>());

        filter.put("countryIds", filterDto != null && filterDto.countryIds() != null ? filterDto.countryIds() : new ArrayList<>());
        filter.put("provinceIds", filterDto != null && filterDto.provinceIds() != null ? filterDto.provinceIds() : new ArrayList<>());
        filter.put("districtIds", filterDto != null && filterDto.districtIds() != null ? filterDto.districtIds() : new ArrayList<>());
        filter.put("communeIds", filterDto != null && filterDto.communeIds() != null ? filterDto.communeIds() : new ArrayList<>());

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 251) ? pageSize : 25));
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

                        case "country":
                        case "countryTitle":
                            fields.add("prv.country_id");
                            break;

                        case "province":
                        case "provinceTitle":
                            fields.add("dst.province_id");
                            break;

                        case "district":
                        case "districtTitle":
                            fields.add("com.district_id");
                            break;

                        case "commune":
                        case "communeTitle":
                            fields.add("com.commune_id");
                            break;

                        case "villageTitleNative":
                            fields.add("vlg.village_title_native");
                            break;

                        case "villageTitleGoogle":
                            fields.add("vlg.village_title_google");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when vlg.active_at <= now() and (vlg.expire_at > now() or vlg.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("vlg.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(vlg.created_by) as vlg_created_by");
                            fields.add("(vlgcrb.username) as vlg_created_by_username");
                            fields.add("(vlgcrb.full_name) as vlg_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((vlg.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as vlg_created_at");
                            }
                            else {
                                fields.add("(vlg.created_at) as vlg_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(vlg.created_by) as vlg_created_by");
                            fields.add("(vlgcrb.username) as vlg_created_by_username");
                            fields.add("(vlgcrb.full_name) as vlg_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((dst.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as vlg_created_at");
                            }
                            else {
                                fields.add("(vlg.created_at) as vlg_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(vlg.updated_by) as vlg_updated_by");
                            fields.add("(vlgupb.username) as vlg_updated_by_username");
                            fields.add("(vlgupb.full_name) as vlg_updated_by_full_name");
                            fields.add("(vlg.updated_at) as vlg_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(vlg.updated_by) as vlg_updated_by");
                            fields.add("(vlgupb.username) as vlg_updated_by_username");
                            fields.add("(vlgupb.full_name) as vlg_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(vlg.updated_at) as vlg_updated_at");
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

                    case "villageCode":
                        sort.put("field", "vlg.village_code");
                        sortFields.add(sort);
                        break;

                    case "villageShortCode":
                        sort.put("field", "vlg.village_short_code");
                        sortFields.add(sort);
                        break;

                    case "villageTitle":
                        sort.put("field", "vlg.village_title");
                        sortFields.add(sort);
                        break;

                    case "villageTitleNative":
                        sort.put("field", "vlg.village_title_native");
                        sortFields.add(sort);
                        break;

                    case "villageTitleGoogle":
                        sort.put("field", "vlg.village_title_google");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "vlg.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "vlg.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "vlg.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "vlg.updated_at");
                        sortFields.add(sort);
                        break;
                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByVillageId(Headers headers, UUID villageId, Boolean isCheckedExist) {

        String language = appUtil.getLanguage(headers);

        String sql = new SQL(){{

            FROM("village as vlg");

            LEFT_OUTER_JOIN("village_title as vlgt on vlgt.village_id = vlg.village_id and vlgt.lang = '"+ headers.getLanguage() +"' and vlgt.enable_status = 1 and vlgt.deleted_status = 0");

            WHERE("vlg.village_id" + appUtil.uuidToStringWithQuote(villageId));

            SELECT("vlg.village_id");
            SELECT("vlg.village_code");
            SELECT("vlg.village_short_code");
            SELECT("COALESCE(vlgt.village_title, vlg.village_title) as village_title_lang");

        }}.toString();
        
        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("villageId", appUtil.hasColumn(rs, "village_id"));
            objMap.put("villageCode", appUtil.hasColumn(rs, "village_code"));
            objMap.put("villageShortCode", appUtil.hasColumn(rs, "village_short_code"));
            objMap.put("villageTitle", appUtil.hasColumn(rs, "village_title_lang"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "VILLAGE_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public Village villageCreateDtoToVillage(VillageCreateDto createDto){

        return villageMapStruct.villageCreateDtoToVillage(createDto);
    }

    public Village villageUpdateDtoToVillage(VillageUpdateDto updateDto){

        return villageMapStruct.villageUpdateDtoToVillage(updateDto);
    }

    public void createValidation(Headers headers, VillageCreateDto villageCreateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Village villageCodeExist = villageRepository.findByVillageCode(villageCreateDto.villageCode());

        if (villageCodeExist != null) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "VILLAGE_CODE_ALREADY_EXISTS") + " :(" + villageCreateDto.villageCode() + ").";
        }

        Village villageShortCodeExist = villageRepository.findByVillageShortCode(villageCreateDto.villageShortCode());

        if (villageShortCodeExist != null) {

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "VILLAGE_SHORT_CODE_ALREADY_EXISTS") + " :(" + villageCreateDto.villageShortCode() + ").";
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }

    }
    public void updateValidation(Headers headers, VillageUpdateDto villageUpdateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Village village = villageRepository.findByVillageId(villageUpdateDto.villageId());

        if (village == null) {

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "VILLAGE_ID_NOT_FOUND") + " :(" + villageUpdateDto.villageId() + ").";
        }

        if (errStatus) {

            throw new ResponseStatusException(errCode, errMessage);
        }

    }
    public Village data(Headers headers, Village village, Integer updateStatus){

        Village data = null;

        if (updateStatus == 0){

            data = new Village();

            data.setVillageCode(village.getVillageCode().strAccept(36));
            data.setVillageShortCode(village.getVillageShortCode().strAccept(36));

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {

            data = villageRepository.findByVillageId(village.getVillageId());

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setCommune(village.getCommune());
        data.setVillageTitle(village.getVillageTitle().strAccept(100));
        data.setVillageTitleNative(village.getVillageTitleNative().strAccept(100));
        data.setVillageTitleGoogle(village.getVillageTitleGoogle().strAccept(100));

        data.setActiveAt(village.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), village.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(village.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), village.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(village.getEnableStatus() != null ? village.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


