package com.backend.tl1system_fwf_logistics_spring.app.site.util;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.Branch;
import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.site.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.site.repository.SiteRepository;
import com.backend.tl1system_fwf_logistics_spring.app.village.util.VillageUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import lombok.experimental.ExtensionMethod;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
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
@ExtensionMethod({Extension.class})
public class SiteUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private SiteRepository siteRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private SiteMapStruct siteMapStruct;
    private CountryUtil countryUtil;
    private ProvinceUtil provinceUtil;
    private DistrictUtil districtUtil;
    private CommuneUtil communeUtil;
    private VillageUtil villageUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setSiteRepository(SiteRepository siteRepository) {
        this.siteRepository = siteRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setSiteMapStruct(SiteMapStruct siteMapStruct) {
        this.siteMapStruct = siteMapStruct;
    }
    @Autowired
    public void setCountryUtil(CountryUtil countryUtil) {
        this.countryUtil = countryUtil;
    }
    @Autowired
    public void setProvinceUtil(ProvinceUtil provinceUtil) {
        this.provinceUtil = provinceUtil;
    }
    @Autowired
    public void setDistrictUtil(DistrictUtil districtUtil) {
        this.districtUtil = districtUtil;
    }
    @Autowired
    public void setCommuneUtil(CommuneUtil communeUtil) {
        this.communeUtil = communeUtil;
    }
    @Autowired
    public void setVillageUtil(VillageUtil villageUtil) {
        this.villageUtil = villageUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("sit.site_id");
        fields.add("sit.site_code");
        fields.add("COALESCE(sitt.site_title, sit.site_title) as site_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, SiteFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("subCompanyIds", filterDto != null && filterDto.subCompanyIds() != null ? filterDto.subCompanyIds() : new ArrayList<>());
        filter.put("companySiteTypeIds", filterDto != null && filterDto.companySiteTypeIds() != null ? filterDto.companySiteTypeIds() : new ArrayList<>());
        filter.put("siteCodes", filterDto != null && filterDto.siteCodes() != null ? filterDto.siteCodes() : new ArrayList<>());
        filter.put("siteTitle", filterDto != null ? filterDto.siteTitle(): null);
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

                        case "contactPerson":
                            fields.add("sit.contact_person");
                            break;

                        case "contactPhone":
                            fields.add("sit.contact_phone");
                            break;

                        case "company":
                        case "companyTitle":
                            fields.add("cpn.company_id");
                            fields.add("cpn.company_code");
                            fields.add("COALESCE(cpnt.company_title, cpn.company_title) as company_title_lang");

                            break;

                        case "subCompany":
                        case "subCompanyTitle":
                            fields.add("scpn.sub_company_id");
                            fields.add("scpn.sub_company_code");
                            fields.add("COALESCE(scpnt.sub_company_title, scpn.sub_company_title) as sub_company_title_lang");
                            break;

                        case "branch":
                            fields.add("brn.branch_id");
                            fields.add("brn.branch_code");
                            fields.add("COALESCE(brnt.branch_title, brn.branch_title) as branch_title_lang");
                            break;

                        case "companySiteType":
                        case "siteTypeTitle":
                            fields.add("cst.company_site_type_id");
                            fields.add("cst.company_site_type_code");
                            fields.add("COALESCE(cstt.site_type_title, cst.site_type_title) as site_type_title_lang");
                            break;

                        case "location":
                            fields.add("ctr.country_id");
                            fields.add("ctr.country_code");
                            fields.add("COALESCE(ctrt.country_title, ctr.country_title) as country_title_lang");

                            fields.add("prv.province_id");
                            fields.add("prv.province_code");
                            fields.add("COALESCE(prvt.province_title, prv.province_title) as province_title_lang");

                            fields.add("dst.district_id");
                            fields.add("dst.district_code");
                            fields.add("COALESCE(dstt.district_title, dst.district_title) as district_title_lang");

                            fields.add("com.commune_id");
                            fields.add("com.commune_code");
                            fields.add("COALESCE(comt.commune_title, com.commune_title) as commune_title_lang");

                            fields.add("vlg.village_id");
                            fields.add("vlg.village_code");
                            fields.add("COALESCE(vlgt.village_title, vlg.village_title) as village_title_lang");
                            break;

                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when sit.active_at <= now() and (sit.expire_at > now() or sit.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("sit.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(sit.created_by) as sit_created_by");
                            fields.add("(sitcrb.username) as sit_created_by_username");
                            fields.add("(sitcrb.full_name) as sit_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((sit.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as sit_created_at");
                            }
                            else {
                                fields.add("(sit.created_at) as sit_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(sit.created_by) as sit_created_by");
                            fields.add("(sitcrb.username) as sit_created_by_username");
                            fields.add("(sitcrb.full_name) as sit_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((sit.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as sit_created_at");
                            }
                            else {
                                fields.add("(sit.created_at) as sit_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(sit.updated_by) as sit_updated_by");
                            fields.add("(situpb.username) as sit_updated_by_username");
                            fields.add("(situpb.full_name) as sit_updated_by_full_name");
                            fields.add("(sit.updated_at) as sit_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(sit.updated_by) as sit_updated_by");
                            fields.add("(situpb.username) as sit_updated_by_username");
                            fields.add("(situpb.full_name) as sit_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(sit.updated_at) as sit_updated_at");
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

                    case "siteCode":
                        sort.put("field", "sit.site_code");
                        sortFields.add(sort);
                        break;

                    case "siteTitle":
                        sort.put("field", "site_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "sit.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "sit.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "sit.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "sit.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionBySiteId(Headers headers, UUID siteId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("site as sit");

        sql.LEFT_OUTER_JOIN("site_title as sitt on sitt.site_id = sit.site_id and sitt.lang = '" + headers.getLanguage() + "' and sitt.enable_status = 1 and sitt.deleted_status = 0");

        sql.WHERE("sit.site_id" + appUtil.uuidToStringWithQuote(siteId));

        sql.SELECT("sit.site_id");
        sql.SELECT("sit.site_code");
        sql.SELECT("COALESCE(sitt.site_title, sit.site_title) as site_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("siteId", appUtil.hasColumn(rs, "site_id"));
            objMap.put("siteCode", appUtil.hasColumn(rs, "site_code"));
            objMap.put("siteTitle", appUtil.hasColumn(rs, "site_title_lang"));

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
    public Map<String, Object> getSelectionWithLocationBySiteId(Headers headers, UUID siteId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("site as sit");

        sql.LEFT_OUTER_JOIN("site_title as sitt on sitt.site_id = sit.site_id and sitt.lang = '" + headers.getLanguage() + "' and sitt.enable_status = 1 and sitt.deleted_status = 0");

        sql.WHERE("sit.site_id" + appUtil.uuidToStringWithQuote(siteId));

        sql.SELECT("sit.site_id");
        sql.SELECT("sit.site_code");
        sql.SELECT("COALESCE(sitt.site_title, sit.site_title) as site_title_lang");
        sql.SELECT("sit.country_id");
        sql.SELECT("sit.province_id");
        sql.SELECT("sit.district_id");
        sql.SELECT("sit.commune_id");
        sql.SELECT("sit.village_id");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("siteId", appUtil.hasColumn(rs, "site_id"));
            objMap.put("siteCode", appUtil.hasColumn(rs, "site_code"));
            objMap.put("siteTitle", appUtil.hasColumn(rs, "site_title_lang"));
            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "province_id"), false));
            objMap.put("district", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "district_id"), false));
            objMap.put("commune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "commune_id"), false));
            objMap.put("village", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "village_id"), false));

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

    public Site siteCreateDtoToSite(SiteCreateDto createDto){

        Site site = siteMapStruct.siteCreateDtoToSite(createDto);

        if (createDto.subCompanyId() == null) {
            site.setSubCompany(null);
        }

        if (createDto.branchId() == null) {
            site.setBranch(null);
        }

        if (createDto.companySiteTypeId() == null) {
            site.setCompanySiteType(null);
        }


        if (createDto.countryId() == null) {
            site.setCountry(null);
        }

        if (createDto.provinceId() == null) {
            site.setProvince(null);
        }

        if (createDto.districtId() == null) {
            site.setDistrict(null);
        }

        if (createDto.communeId() == null) {
            site.setCommune(null);
        }

        if (createDto.villageId() == null) {
            site.setVillage(null);
        }

        return site;
    }

    public Site siteUpdateDtoToSite(SiteUpdateDto updateDto){

        Site site = siteMapStruct.siteUpdateDtoToSite(updateDto);

        if (updateDto.subCompanyId() == null) {
            site.setSubCompany(null);
        }

        if (updateDto.branchId() == null) {
            site.setBranch(null);
        }

        if (updateDto.companySiteTypeId() == null) {
            site.setCompanySiteType(null);
        }


        if (updateDto.countryId() == null) {
            site.setCountry(null);
        }

        if (updateDto.provinceId() == null) {
            site.setProvince(null);
        }

        if (updateDto.districtId() == null) {
            site.setDistrict(null);
        }

        if (updateDto.communeId() == null) {
            site.setCommune(null);
        }

        if (updateDto.villageId() == null) {
            site.setVillage(null);
        }

        return site;
    }

    public void createValidation(Headers headers, SiteCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Site site = siteRepository.findBySiteCode(createDto.siteCode().trim());

        if (site != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SITE_CODE_ALREADY_EXIST") + " :(" + createDto.siteCode() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }
    }
    public void updateValidation(Headers headers, SiteUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Site site = siteRepository.findBySiteId(updateDto.siteId());

        // CHECK SITE ID VALID
        if(site == null){

            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SITE_ID_NOT_FOUND") + " :(" + updateDto.siteId() + ").";
        }

        // CHECK SITE CODE EXIST
        Site siteExist = siteRepository.findBySiteCode(updateDto.siteCode().trim(), updateDto.siteId());

        if(!errStatus && siteExist != null){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SITE_CODE_ALREADY_EXIST") + " :(" + updateDto.siteCode() + ").";
        }

        if (errStatus){

            throw new ResponseStatusException(errCode, errMessage);

        }

    }
    public Site data(Headers headers, Site site, Integer updateStatus){

        Site data = null;

        if (updateStatus == 0){

            data = new Site();
            data.setSiteCode(site.getSiteCode().strAccept(36));
            data.setCompany(headers.getCompany());
            data.setSubCompany(site.getSubCompany());
            data.setBranch(site.getBranch());

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {

            data = siteRepository.findBySiteId(site.getSiteId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setCompanySiteType(site.getCompanySiteType());
        data.setSiteTitle(site.getSiteTitle().strAccept(100));
        data.setPostalCode(site.getPostalCode().strAccept(50));
        data.setContactPerson(site.getContactPerson().strAccept(100));
        data.setContactPhone(Strings.isNotBlank(site.getContactPhone()) ? site.getContactPhone().replace(" ", "").strAccept(100) : null);

        data.setSiteAddress(site.getSiteAddress().strAccept(250));
        data.setCountry(site.getCountry());
        data.setProvince(site.getProvince());
        data.setDistrict(site.getDistrict());
        data.setCommune(site.getCommune());
        data.setVillage(site.getVillage());
        data.setLatitude(site.getLatitude());
        data.setLongitude(site.getLongitude());
        data.setTimezone(site.getTimezone());

        data.setActiveAt(site.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), site.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(site.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), site.getExpireAt()) : null);
        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(site.getEnableStatus() != null ? site.getEnableStatus() : 0);
        data.setDeletedStatus(0);

        return data;
    }
}


