package com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.util;

import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.repository.ShipmentRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.repository.ShipmentCheckPointRepository;

import com.backend.tl1system_fwf_logistics_spring.app.checkPoint.model.CheckPoint;
import com.backend.tl1system_fwf_logistics_spring.app.checkPoint.repository.CheckPointRepository;
import com.backend.tl1system_fwf_logistics_spring.app.site.model.Site;
import com.backend.tl1system_fwf_logistics_spring.app.site.repository.SiteRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;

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
@ExtensionMethod(Extension.class)
public class ShipmentCheckPointUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ShipmentCheckPointRepository shipmentCheckPointRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ShipmentCheckPointMapStruct shipmentCheckPointMapStruct;
    private ShipmentRepository shipmentRepository;
    private SiteRepository siteRepository;
    private CheckPointRepository checkPointRepository;
    private UserAuthRepository userAuthRepository;
    private AuthorityUtil authorityUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setShipmentCheckPointRepository(ShipmentCheckPointRepository shipmentCheckPointRepository) {
        this.shipmentCheckPointRepository = shipmentCheckPointRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setShipmentCheckPointMapStruct(ShipmentCheckPointMapStruct shipmentCheckPointMapStruct) {
        this.shipmentCheckPointMapStruct = shipmentCheckPointMapStruct;
    }
    @Autowired
    public void setShipmentRepository(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }
    @Autowired
    public void setCheckPointRepository(CheckPointRepository checkPointRepository) {
        this.checkPointRepository = checkPointRepository;
    }
    @Autowired
    public void setSiteRepository(SiteRepository siteRepository) {
        this.siteRepository = siteRepository;
    }
    @Autowired
    public void setUserAuthRepository(UserAuthRepository userAuthRepository) {
        this.userAuthRepository = userAuthRepository;
    }
    @Autowired
    public void setAuthorityUtil(AuthorityUtil authorityUtil) {
        this.authorityUtil = authorityUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("scp.shipment_check_point_id");
        fields.add("scp.contact_person");
        fields.add("scp.contact_phone");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ShipmentCheckPointFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
    //    filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("shipmentIds", filterDto != null ? filterDto.shipmentIds() : null);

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
                        case "remarkDescription":
                            fields.add("scp.remark_description");
                        break;

                        case "checkPoint":
                            fields.add("chp.check_point_id");
                            fields.add("chp.check_point_code");
                            fields.add("COALESCE(chpt.check_point_title, chp.check_point_title) as check_point_title_lang");
                            break;

                        case "branch":
                            fields.add("brn.branch_id");
                            fields.add("brn.branch_code");
                            fields.add("COALESCE(brnt.branch_title, brn.branch_title) as branch_title_lang");
                            fields.add("brn.timezone");
                            break;

                        case "site":
                            fields.add("sit.site_id");
                            fields.add("sit.site_code");
                            fields.add("COALESCE(sitt.site_title, sit.site_title) as site_title_lang");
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

                        case "destinationSite":
                            fields.add("(dsit.site_id) as dsit_site_id");
                            fields.add("(dsit.site_code) as dsit_site_code");
                            fields.add("COALESCE(dsitt.site_title, dsit.site_title) as dsit_site_title_lang");
                            break;

                        case "destinationLocation":
                            fields.add("(dctr.country_id) as dctr_country_id");
                            fields.add("(dctr.country_code) as dctr_country_code");
                            fields.add("COALESCE(dctrt.country_title, dctr.country_title) as dctr_country_title_lang");

                            fields.add("(dprv.province_id) as dprv_province_id");
                            fields.add("(dprv.province_code) as dprv_province_code");
                            fields.add("COALESCE(dprvt.province_title, dprv.province_title) as dprv_province_title_lang");

                            fields.add("(ddst.district_id) as ddst_district_id");
                            fields.add("(ddst.district_code) as ddst_district_code");
                            fields.add("COALESCE(ddstt.district_title, ddst.district_title) as ddst_district_title_lang");

                            fields.add("(dcom.commune_id) as dcom_commune_id");
                            fields.add("(dcom.commune_code) as dcom_commune_code");
                            fields.add("COALESCE(dcomt.commune_title, dcom.commune_title) as dcom_commune_title_lang");

                            fields.add("(dvlg.village_id) as dvlg_village_id");
                            fields.add("(dvlg.village_code) as dvlg_village_code");
                            fields.add("COALESCE(dvlgt.village_title, dvlg.village_title) as dvlg_village_title_lang");

                            break;

                        case "checkPointBy":
                            fields.add("(scp.check_point_by) as scp_check_point_by");
                            fields.add("(scpcpb.username) as scp_check_point_by_username");
                            fields.add("(scpcpb.full_name) as scp_check_point_by_full_name");
                            break;

                        case "checkPointAt":
                            fields.add("scp.check_point_at");
                            break;

                        case "createdInfo":
                            fields.add("(scp.created_by) as scp_created_by");
                            fields.add("(scpcrb.username) as scp_created_by_username");
                            fields.add("(scpcrb.full_name) as scp_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((scp.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as scp_created_at");
                            }
                            else {
                                fields.add("(scp.created_at) as scp_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(scp.created_by) as scp_created_by");
                            fields.add("(scpcrb.username) as scp_created_by_username");
                            fields.add("(scpcrb.full_name) as scp_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((scp.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as scp_created_at");
                            }
                            else {
                                fields.add("(scp.created_at) as scp_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(scp.updated_by) as scp_updated_by");
                            fields.add("(scpupb.username) as scp_updated_by_username");
                            fields.add("(scpupb.full_name) as scp_updated_by_full_name");
                            fields.add("(scp.updated_at) as scp_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(scp.updated_by) as scp_updated_by");
                            fields.add("(scpupb.username) as scp_updated_by_username");
                            fields.add("(scpupb.full_name) as scp_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(scp.updated_at) as scp_updated_at");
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

                    case "checkPointBy":
                        sort.put("field", "scp.check_point_by");
                        sortFields.add(sort);
                        break;

                    case "checkPointAt":
                        sort.put("field", "scp.check_point_at");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "scp.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "scp.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "scp.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "scp.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByShipmentCheckPointId(Headers headers, UUID shipmentCheckPointId, Boolean isCheckedExist) {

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

    public ShipmentCheckPoint shipmentCheckPointCreateDtoToShipmentCheckPoint(ShipmentCheckPointCreateDto createDto){

        ShipmentCheckPoint shipmentCheckPoint = shipmentCheckPointMapStruct.shipmentCheckPointCreateDtoToShipmentCheckPoint(createDto);

        if (createDto.shipmentId() == null) {
            shipmentCheckPoint.setShipment(null);
        }
        if (createDto.siteId() == null) {
            shipmentCheckPoint.setSite(null);
        }
        if (createDto.checkPointId() == null) {
            shipmentCheckPoint.setCheckPoint(null);
        }
        if (createDto.checkPointBy() == null) {
            shipmentCheckPoint.setCheckPointBy(null);
        }

        return shipmentCheckPoint;
    }

    public ShipmentCheckPoint shipmentCheckPointUpdateDtoToShipmentCheckPoint(ShipmentCheckPointUpdateDto updateDto){

        return shipmentCheckPointMapStruct.shipmentCheckPointUpdateDtoToShipmentCheckPoint(updateDto);
    }

    public void createValidation(Headers headers, ShipmentCheckPointCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Shipment shipment = shipmentRepository.findByShipmentIdActive(createDto.shipmentId());
        if(shipment == null){
            errStatus = true;
            errCode = HttpStatus.NOT_FOUND;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPMENT_ID_NOT_FOUND") + " :(" + createDto.shipmentId() + ").";;
        }

        if(!errStatus){
            if (createDto.siteId() != null) {
                Site site = siteRepository.findBySiteIdActive(createDto.siteId());
                if (site == null) {
                    errStatus = true;
                    errCode = HttpStatus.NOT_FOUND;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SITE_ID_NOT_FOUND") + " :(" + createDto.siteId() + ").";
                }
            }
        }

        if (!errStatus){
            if (createDto.checkPointAt() != null && !authorityUtil.verify(headers, List.of("CMDSCP"), 0)){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMIZE_DATE_DENIED");
            }
        }

        if(!errStatus){

            CheckPoint checkPoint = checkPointRepository.findByCheckPointIdActive(createDto.checkPointId());
            if(checkPoint == null){
                errStatus = true;
                errCode = HttpStatus.NOT_FOUND;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CHECK_POINT_ID_NOT_FOUND") + " :(" + createDto.checkPointId() + ").";
            }
            else {
                if (checkPoint.getOnceOperationStatus() != null && checkPoint.getOnceOperationStatus() == 1) {

                    List<CheckPoint> checkPoints = checkPointRepository.findByCheckPointCode(List.of("2025004", "2025005")); // Delivered, Cancel

                    if (!checkPoints.isEmpty()) {
                        List<UUID> checkPointIds = checkPoints.stream().map(CheckPoint::getCheckPointId).toList();
                        List<ShipmentCheckPoint> shipmentCheckPoints = shipmentCheckPointRepository.findCheckPoint(createDto.shipmentId(), checkPointIds);
                        if (!shipmentCheckPoints.isEmpty()) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "OPERATION_CLOSED");
                        }
                    }

                    if (!errStatus) {

                        List<ShipmentCheckPoint> shipmentCheckPoints = shipmentCheckPointRepository.findCheckPoint(createDto.shipmentId(), checkPoint.getCheckPointId());
                        if (!shipmentCheckPoints.isEmpty()) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "OPERATION_EXIST");
                        }
                    }

                }
            }
        }

        if(!errStatus){
            UserAuth userAuth = userAuthRepository.findByUserAuthIdActive(createDto.checkPointBy());
            if(userAuth == null){
                errStatus = true;
                errCode = HttpStatus.NOT_FOUND;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "USER_AUTH_ID_NOT_FOUND") + " :(" + createDto.checkPointBy() + ").";
            }
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public void updateValidation(Headers headers, ShipmentCheckPointUpdateDto updateDto){
        //LOGIC HERE
    }
    public ShipmentCheckPoint data(Headers headers, ShipmentCheckPoint shipmentCheckPoint, Integer updateStatus){

        ShipmentCheckPoint data = null;

        Site site = siteRepository.findBySiteId(shipmentCheckPoint.getSite() != null ? shipmentCheckPoint.getSite().getSiteId() : null);

        if (updateStatus == 0){

            data = new ShipmentCheckPoint();
            data.setBranch(headers.getCurrentBranch());

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {
            data = shipmentCheckPointRepository.findByShipmentCheckPointId(shipmentCheckPoint.getShipmentCheckPointId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setShipment(shipmentCheckPoint.getShipment());
        data.setCheckPoint(shipmentCheckPoint.getCheckPoint());
        data.setSite(site);

        data.setCountry(site != null ? site.getCountry() : data.getBranch().getCountry());
        data.setProvince(site != null ? site.getProvince() : data.getBranch().getProvince());
        data.setDistrict(site != null ? site.getDistrict() : data.getBranch().getDistrict());
        data.setCommune(site != null ? site.getCommune() : data.getBranch().getCommune());
        data.setVillage(site != null ? site.getVillage() : data.getBranch().getVillage());

        data.setContactPerson(shipmentCheckPoint.getContactPerson());
        data.setContactPhone(shipmentCheckPoint.getContactPhone());

        data.setCheckPoint(shipmentCheckPoint.getCheckPoint());
        data.setCheckPointBy(shipmentCheckPoint.getCheckPointBy());
        data.setCheckPointAt(shipmentCheckPoint.getCheckPointAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), shipmentCheckPoint.getCheckPointAt()) : headers.getOperatedAt());

        data.setRemarkDescription(shipmentCheckPoint.getRemarkDescription().strAccept(250));

        data.setActiveAt(headers.getOperatedAt());
        data.setExpireAt(null);
        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(1);
        data.setDeletedStatus(0);

        return data;
    }
}


