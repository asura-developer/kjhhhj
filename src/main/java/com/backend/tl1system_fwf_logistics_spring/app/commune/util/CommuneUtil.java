package com.backend.tl1system_fwf_logistics_spring.app.commune.util;

import com.backend.tl1system_fwf_logistics_spring.app.commune.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.commune.repository.CommuneRepository;

import com.backend.tl1system_fwf_logistics_spring.app.country.model.Country;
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

import java.util.*;

@Component
@ExtensionMethod({Extension.class})
public class CommuneUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SqlUtil sqlUtil;
    private CommuneRepository communeRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private final CommuneMapStruct communeMapStruct;

    public CommuneUtil(CommuneMapStruct communeMapStruct) {
        this.communeMapStruct = communeMapStruct;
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
    public void setCommuneRepository(CommuneRepository communeRepository) {
        this.communeRepository = communeRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("com.commune_id");
        fields.add("com.commune_code");
        fields.add("com.commune_short_code");
        fields.add("COALESCE(comt.commune_title, com.commune_title) as commune_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CommuneFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);
        filter.put("communeTitle", filterDto != null ? filterDto.communeTitle() : null);

        filter.put("communeCodes", filterDto != null && filterDto.communeCodes() != null ? filterDto.communeCodes() : new ArrayList<>());
        filter.put("communeShortCodes", filterDto != null && filterDto.communeShortCodes() != null ? filterDto.communeShortCodes() : new ArrayList<>());
        filter.put("countryIds", filterDto != null && filterDto.countryIds() != null ? filterDto.countryIds() : new ArrayList<>());
        filter.put("provinceIds", filterDto != null && filterDto.provinceIds() != null ? filterDto.provinceIds() : new ArrayList<>());
        filter.put("districtIds", filterDto != null && filterDto.districtIds() != null ? filterDto.districtIds() : new ArrayList<>());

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

                        case "communeTitleNative":
                            fields.add("com.commune_title_native");
                            break;

                        case "communeTitleGoogle":
                            fields.add("com.commune_title_google");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when com.active_at <= now() and (com.expire_at > now() or com.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("com.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(com.created_by) as com_created_by");
                            fields.add("(comcrb.username) as com_created_by_username");
                            fields.add("(comcrb.full_name) as com_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((com.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as com_created_at");
                            }
                            else {
                                fields.add("(com.created_at) as com_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(com.created_by) as com_created_by");
                            fields.add("(comcrb.username) as com_created_by_username");
                            fields.add("(comcrb.full_name) as com_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((dst.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as com_created_at");
                            }
                            else {
                                fields.add("(com.created_at) as com_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(com.updated_by) as com_updated_by");
                            fields.add("(comupb.username) as com_updated_by_username");
                            fields.add("(comupb.full_name) as com_updated_by_full_name");
                            fields.add("(com.updated_at) as com_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(com.updated_by) as com_updated_by");
                            fields.add("(comupb.username) as com_updated_by_username");
                            fields.add("(comupb.full_name) as com_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(com.updated_at) as com_updated_at");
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

                    case "communeCode":
                        sort.put("field", "com.commune_code");
                        sortFields.add(sort);
                        break;

                    case "communeShortCode":
                        sort.put("field", "com.commune_short_code");
                        sortFields.add(sort);
                        break;

                    case "communeTitle":
                        sort.put("field", "com.commune_title");
                        sortFields.add(sort);
                        break;

                    case "communeTitleNative":
                        sort.put("field", "com.commune_title_native");
                        sortFields.add(sort);
                        break;

                    case "communeTitleGoogle":
                        sort.put("field", "com.commune_title_google");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "com.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "com.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "com.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "com.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCommuneId(Headers headers, UUID communeId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("commune as com");

        sql.LEFT_OUTER_JOIN("commune_title as comt on comt.commune_id = com.commune_id and comt.lang = '"+ headers.getLanguage() +"' and comt.enable_status = 1 and comt.deleted_status = 0");

        sql.WHERE("com.commune_id" + appUtil.uuidToStringWithQuote(communeId));

        sql.SELECT("com.commune_id");
        sql.SELECT("com.commune_code");
        sql.SELECT("com.commune_short_code");
        sql.SELECT("COALESCE(comt.commune_title, com.commune_title) as commune_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("communeId", appUtil.hasColumn(rs, "commune_id"));
            objMap.put("communeCode", appUtil.hasColumn(rs, "commune_code"));
            objMap.put("communeShortCode", appUtil.hasColumn(rs, "commune_short_code"));
            objMap.put("communeTitle", appUtil.hasColumn(rs, "commune_title_lang"));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMMUNE_ID_NOT_FOUND");
            }
        }

        return null;
    }

    public Commune communeCreateDtoToCommune(CommuneCreateDto createDto){

        return communeMapStruct.communeCreateDtoToCommune(createDto);
    }

    public Commune communeUpdateDtoToCommune(CommuneUpdateDto updateDto){

        return communeMapStruct.communeUpdateDtoToCommune(updateDto);
    }

    public void createValidation(Headers headers, CommuneCreateDto communeCreateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Commune countryCodeExist = communeRepository.findByCommuneCode(communeCreateDto.communeCode());

        if (countryCodeExist != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMMUNE_CODE_ALREADY_EXISTS") + " :(" + communeCreateDto.communeCode() + ").";
        }

        Commune countryShortCodeExist = communeRepository.findByCommuneShortCode(communeCreateDto.communeShortCode());

        if (countryShortCodeExist != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMMUNE_SHORT_CODE_ALREADY_EXISTS") + " :(" + communeCreateDto.communeShortCode() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }

    }
    public void updateValidation(Headers headers, CommuneUpdateDto communeUpdateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Commune country = communeRepository.findByCommuneId(communeUpdateDto.communeId());

        if (country == null){

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMMUNE_ID_NOT_FOUND") + " :(" + communeUpdateDto.communeId() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }
    }
    public Commune data(Headers headers, Commune commune, Integer updateStatus){

        Commune data = null;

        if (updateStatus == 0){

            data = new Commune();

            data.setCommuneCode(commune.getCommuneCode().strAccept(36));
            data.setCommuneShortCode(commune.getCommuneShortCode().strAccept(36));

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {

            data = communeRepository.findByCommuneId(commune.getCommuneId());

            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setDistrict(commune.getDistrict());
        data.setCommuneTitle(commune.getCommuneTitle().strAccept(100));
        data.setCommuneTitleNative(commune.getCommuneTitleNative().strAccept(100));
        data.setCommuneTitleGoogle(commune.getCommuneTitleGoogle().strAccept(100));

        data.setActiveAt(commune.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), commune.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(commune.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), commune.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(commune.getEnableStatus() != null ? commune.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


