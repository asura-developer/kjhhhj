package com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.util;

import com.backend.tl1system_fwf_logistics_spring.app.agent.util.AgentUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.repository.ShipmentRouteRepository;

import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.util.ShippingMethodUtil;
import com.backend.tl1system_fwf_logistics_spring.app.village.util.VillageUtil;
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
public class ShipmentRouteUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ShipmentRouteRepository shipmentRouteRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ShipmentRouteMapStruct shipmentRouteMapStruct;
    private CountryUtil countryUtil;
    private ProvinceUtil provinceUtil;
    private DistrictUtil districtUtil;
    private CommuneUtil communeUtil;
    private VillageUtil villageUtil;
    private ShippingMethodUtil shippingMethodUtil;
    private AgentUtil agentUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setShipmentRouteRepository(ShipmentRouteRepository shipmentRouteRepository) {
        this.shipmentRouteRepository = shipmentRouteRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setShipmentRouteMapStruct(ShipmentRouteMapStruct shipmentRouteMapStruct) {
        this.shipmentRouteMapStruct = shipmentRouteMapStruct;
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
    @Autowired
    public void setShippingMethodUtil(ShippingMethodUtil shippingMethodUtil) {
        this.shippingMethodUtil = shippingMethodUtil;
    }
    @Autowired
    public void setAgentUtil(AgentUtil agentUtil) {
        this.agentUtil = agentUtil;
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

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ShipmentRouteFilterDto filterDto){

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


    public Map<String, Object> getSelectionByShipmentRouteId(Headers headers, UUID shipmentRouteId, Boolean isCheckedExist) {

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

    public List<Map<String, Object>> getListByShipmentId(Headers headers, UUID shipmentId) {


        SQL sql = new SQL();

        sql.FROM("shipment_route as shr");

        sql.WHERE("shr.shipment_id" + appUtil.uuidToStringWithQuote(shipmentId));

        sql.AND();
        sql.WHERE("shr.enable_status = 1", "shr.deleted_status = 0");

        sql.SELECT("shr.shipment_route_id");
        sql.SELECT("shr.mbl_number");
        sql.SELECT("shr.hbl_number");
        sql.SELECT("shr.agent_id");

        sql.SELECT("shr.origin_country_id");
        sql.SELECT("shr.origin_province_id");
        sql.SELECT("shr.origin_district_id");
        sql.SELECT("shr.origin_commune_id");
        sql.SELECT("shr.origin_village_id");

        sql.SELECT("shr.destination_country_id");
        sql.SELECT("shr.destination_province_id");
        sql.SELECT("shr.destination_district_id");
        sql.SELECT("shr.destination_commune_id");
        sql.SELECT("shr.destination_village_id");

        sql.SELECT("shr.carrier_name");
        sql.SELECT("shr.vessel_name");
        sql.SELECT("shr.voyage_number");

        sql.SELECT("shr.shipping_method_id");

        sql.SELECT("shr.etd_at");
        sql.SELECT("shr.eta_at");

        sql.ORDER_BY("shr.order_level asc");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("shipmentRouteId", appUtil.hasColumn(rs, "shipment_route_id"));

            objMap.put("mblNumber", appUtil.hasColumn(rs, "mbl_number"));
            objMap.put("hblNumber", appUtil.hasColumn(rs, "hbl_number"));
            objMap.put("agent", agentUtil.getSelectionByAgentId(headers, (UUID) appUtil.hasColumn(rs, "agent_id"), false));
            objMap.put("originCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "origin_country_id"), false));
            objMap.put("originProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "origin_province_id"), false));
            objMap.put("originDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "origin_district_id"), false));
            objMap.put("originCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "origin_commune_id"), false));
            objMap.put("originVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "origin_village_id"), false));

            objMap.put("destinationCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "destination_country_id"), false));
            objMap.put("destinationProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "destination_province_id"), false));
            objMap.put("destinationDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "destination_district_id"), false));
            objMap.put("destinationCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "destination_commune_id"), false));
            objMap.put("destinationVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "destination_village_id"), false));

            objMap.put("carrierName", appUtil.hasColumn(rs, "carrier_name"));
            objMap.put("vesselName", appUtil.hasColumn(rs, "vessel_name"));
            objMap.put("voyageNumber", appUtil.hasColumn(rs, "voyage_number"));

            objMap.put("shippingMethod", shippingMethodUtil.getSelectionByShippingMethodId(headers, (UUID) appUtil.hasColumn(rs, "shipping_method_id"), false));

            objMap.put("etdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "etd_at")));
            objMap.put("etaAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "eta_at")));


            return objMap;
        };


        return jdbcTemplate.query(sql.toString(), mapper);
    }

    public ShipmentRoute shipmentRouteCreateDtoToShipmentRoute(ShipmentRouteCreateDto createDto){

        return shipmentRouteMapStruct.shipmentRouteCreateDtoToShipmentRoute(createDto);
    }

    public ShipmentRoute shipmentRouteUpdateDtoToShipmentRoute(ShipmentRouteUpdateDto updateDto){

        return shipmentRouteMapStruct.shipmentRouteUpdateDtoToShipmentRoute(updateDto);
    }

    public void createValidation(Headers headers, ShipmentRouteCreateDto createDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ShipmentRouteUpdateDto updateDto){
        //LOGIC HERE
    }
    public ShipmentRoute data(Headers headers, ShipmentRoute shipmentRoute, Integer updateStatus){

        ShipmentRoute data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


