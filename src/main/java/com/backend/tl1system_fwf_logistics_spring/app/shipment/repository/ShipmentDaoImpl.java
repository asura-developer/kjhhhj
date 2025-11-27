
package com.backend.tl1system_fwf_logistics_spring.app.shipment.repository;

import com.backend.tl1system_fwf_logistics_spring.app.agent.util.AgentUtil;
import com.backend.tl1system_fwf_logistics_spring.app.branch.util.BranchUtil;
import com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.util.ChargeableOptionUtil;
import com.backend.tl1system_fwf_logistics_spring.app.checkPoint.util.CheckPointUtil;
import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.util.CompanyPaymentMethodUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.currency.util.CurrencyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customer.util.CustomerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.incoterm.util.IncotermUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.quote.util.QuoteUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.util.ShipmentUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.util.ShipmentContainerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.util.ShipmentRouteUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.util.ShippingMethodUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shippingService.util.ShippingServiceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTerm.util.ShippingTermUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.util.ShippingTermStatusUtil;
import com.backend.tl1system_fwf_logistics_spring.app.site.util.SiteUtil;
import com.backend.tl1system_fwf_logistics_spring.app.uom.util.UomUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.app.village.util.VillageUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class ShipmentDaoImpl implements ShipmentDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final ShipmentUtil shipmentUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;
    private final CountryUtil countryUtil;
    private final ProvinceUtil provinceUtil;
    private final DistrictUtil districtUtil;
    private final CommuneUtil communeUtil;
    private final VillageUtil villageUtil;
    private final CustomerUtil customerUtil;
    private final AgentUtil agentUtil;
    private final ShippingServiceUtil shippingServiceUtil;
    private final ShippingTermUtil shippingTermUtil;
    private final ShippingTermStatusUtil shippingTermStatusUtil;
    private final IncotermUtil incotermUtil;
    private final SiteUtil siteUtil;
    private final UomUtil uomUtil;
    private final CurrencyUtil currencyUtil;
    private final CompanyPaymentMethodUtil companyPaymentMethodUtil;
    private final ChargeableOptionUtil chargeableOptionUtil;
    private final ShipmentContainerUtil shipmentContainerUtil;
    private final ShipmentRouteUtil shipmentRouteUtil;
    private final ShippingMethodUtil shippingMethodUtil;
    private final BranchUtil branchUtil;
    private final CheckPointUtil checkPointUtil;
    private final QuoteUtil quoteUtil;
    private final AuthorityUtil authorityUtil;


    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("shipmentId", appUtil.hasColumn(rs, "shipment_id"));
            objMap.put("shipmentTrackingNumber", appUtil.hasColumn(rs, "shipment_tracking_number"));
            objMap.put("mblNumber", appUtil.hasColumn(rs, "mbl_number"));
            objMap.put("hblNumber", appUtil.hasColumn(rs, "hbl_number"));
            objMap.put("jobNumber", appUtil.hasColumn(rs, "job_number"));
            objMap.put("blCode", appUtil.hasColumn(rs, "bl_code"));
            objMap.put("invoicePackingNumber", appUtil.hasColumn(rs, "invoice_packing_number"));
            objMap.put("issuedBillStatus", appUtil.hasColumn(rs, "issued_bill_status") != null ? appUtil.hasColumn(rs, "issued_bill_status") : 0);

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            Map<String, Object> countryMap = null;
            Map<String, Object> provinceMap = null;
            Map<String, Object> districtMap = null;
            Map<String, Object> communeMap = null;
            Map<String, Object> villageMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "customer":
                            Map<String, Object> customerMap = new LinkedHashMap<>();
                            customerMap.put("customerId", appUtil.hasColumn(rs, "customer_id"));
                            customerMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
                            customerMap.put("username", appUtil.hasColumn(rs, "username"));
                            customerMap.put("customerName", appUtil.hasColumn(rs, "customer_name"));
                            customerMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
                            objMap.put("customer", (customerMap.get("customerId") != null && customerMap.get("accountNumber") != null && customerMap.get("username") != null && customerMap.get("customerName") != null && customerMap.get("fullName") != null) ? customerMap : customerUtil.getSelectionByCustomerId(headers, (UUID) customerMap.get("customerId"), false));
                            break;

                        case "finalDestinationAgent":
                            Map<String, Object> agentMap = new LinkedHashMap<>();
                            agentMap.put("agentId", appUtil.hasColumn(rs, "agent_id"));
                            agentMap.put("agentCode", appUtil.hasColumn(rs, "agent_code"));
                            agentMap.put("agentName", appUtil.hasColumn(rs, "agent_name"));
                            objMap.put("finalDestinationAgent", (agentMap.get("agentId") != null && agentMap.get("agentCode") != null && agentMap.get("agentName") != null) ? agentMap : agentUtil.getSelectionByAgentId(headers, (UUID) agentMap.get("agentId"), false));
                            break;

                        case "shippingService":
                            Map<String, Object> shippingServiceMap = new LinkedHashMap<>();
                            shippingServiceMap.put("shippingServiceId", appUtil.hasColumn(rs, "shipping_service_id"));
                            shippingServiceMap.put("shippingServiceCode", appUtil.hasColumn(rs, "shipping_service_code"));
                            shippingServiceMap.put("shippingServiceTitle", appUtil.hasColumn(rs, "shipping_service_title_lang"));
                            objMap.put("shippingService", (shippingServiceMap.get("shippingServiceId") != null && shippingServiceMap.get("shippingServiceCode") != null && shippingServiceMap.get("shippingServiceTitle") != null) ? shippingServiceMap : shippingServiceUtil.getSelectionByShippingServiceId(headers, (UUID) shippingServiceMap.get("shippingServiceId"), false));
                            break;

                        case "shippingTerm":
                            Map<String, Object> shippingTermMap = new LinkedHashMap<>();
                            shippingTermMap.put("shippingTermId", appUtil.hasColumn(rs, "shipping_term_id"));
                            shippingTermMap.put("shippingTermCode", appUtil.hasColumn(rs, "shipping_term_code"));
                            shippingTermMap.put("shippingTermTitle", appUtil.hasColumn(rs, "shipping_term_title"));
                            objMap.put("shippingTerm", (shippingTermMap.get("shippingTermId") != null && shippingTermMap.get("shippingTermCode") != null && shippingTermMap.get("shippingTermTitle") != null) ? shippingTermMap : shippingTermUtil.getSelectionByShippingTermId(headers, (UUID) shippingTermMap.get("shippingTermId"), false));

                            Map<String, Object> shippingTermStatusMap = new LinkedHashMap<>();
                            shippingTermStatusMap.put("shippingTermStatusId", appUtil.hasColumn(rs, "shipping_term_status_id"));
                            shippingTermStatusMap.put("shippingTermStatusCode", appUtil.hasColumn(rs, "shipping_term_status_code"));
                            shippingTermStatusMap.put("shippingTermStatusTitle", appUtil.hasColumn(rs, "shipping_term_status_title"));
                            objMap.put("shippingTermStatus", (shippingTermStatusMap.get("shippingTermStatusId") != null && shippingTermStatusMap.get("shippingTermStatusCode") != null && shippingTermStatusMap.get("shippingTermStatusTitle") != null) ? shippingTermStatusMap : shippingTermStatusUtil.getSelectionByShippingTermStatusId(headers, (UUID) shippingTermStatusMap.get("shippingTermStatusId"), false));
                            break;

                        case "incoterm":
                            Map<String, Object> incotermMap = new LinkedHashMap<>();
                            incotermMap.put("incotermId", appUtil.hasColumn(rs, "incoterm_id"));
                            incotermMap.put("incotermCode", appUtil.hasColumn(rs, "incoterm_code"));
                            incotermMap.put("incotermTitle", appUtil.hasColumn(rs, "incoterm_title"));
                            objMap.put("incoterm", (incotermMap.get("incotermId") != null && incotermMap.get("incotermCode") != null && incotermMap.get("incotermTitle") != null) ? incotermMap : agentUtil.getSelectionByAgentId(headers, (UUID) incotermMap.get("incotermId"), false));
                            break;

                        case "checkPoint":
                            Map<String, Object> checkPointMap = new LinkedHashMap<>();
                            checkPointMap.put("checkPointId", appUtil.hasColumn(rs, "check_point_id"));
                            checkPointMap.put("checkPointCode", appUtil.hasColumn(rs, "check_point_code"));
                            checkPointMap.put("checkPointTitle", appUtil.hasColumn(rs, "check_point_title_lang"));
                            objMap.put("checkPoint", (checkPointMap.get("checkPointId") != null && checkPointMap.get("checkPointCode") != null && checkPointMap.get("checkPointTitle") != null) ? checkPointMap : checkPointUtil.getSelectionByCheckPointId(headers, (UUID) checkPointMap.get("checkPointId"), false));
                            break;

                        case "shipper":
                            objMap.put("shipper", appUtil.hasColumn(rs, "shipper"));
                            break;

                        case "shipperLocation":
                            countryMap = new LinkedHashMap<>();
                            countryMap.put("countryId", appUtil.hasColumn(rs, "spctr_shipper_country_id"));
                            countryMap.put("countryCode", appUtil.hasColumn(rs, "spctr_shipper_country_code"));
                            countryMap.put("countryTitle", appUtil.hasColumn(rs, "spctr_shipper_country_title_lang"));
                            objMap.put("shipperCountry", (countryMap.get("countryId") != null && countryMap.get("countryCode") != null && countryMap.get("countryTitle") != null) ? countryMap : countryUtil.getSelectionByCountryId(headers, (UUID) countryMap.get("countryId"), false));

                            provinceMap = new LinkedHashMap<>();
                            provinceMap.put("provinceId", appUtil.hasColumn(rs, "spprv_shipper_province_id"));
                            provinceMap.put("provinceCode", appUtil.hasColumn(rs, "spprv_shipper_province_code"));
                            provinceMap.put("provinceTitle", appUtil.hasColumn(rs, "spprv_shipper_province_title_lang"));
                            objMap.put("shipperProvince", (provinceMap.get("provinceId") != null && provinceMap.get("provinceCode") != null && provinceMap.get("provinceTitle") != null) ? provinceMap : provinceUtil.getSelectionByProvinceId(headers, (UUID) provinceMap.get("provinceId"), false));

                            districtMap = new LinkedHashMap<>();
                            districtMap.put("districtId", appUtil.hasColumn(rs, "spdst_shipper_district_id"));
                            districtMap.put("districtCode", appUtil.hasColumn(rs, "spdst_shipper_district_code"));
                            districtMap.put("districtTitle", appUtil.hasColumn(rs, "spdst_shipper_district_title_lang"));
                            objMap.put("shipperDistrict", (districtMap.get("districtId") != null && districtMap.get("districtCode") != null && districtMap.get("districtTitle") != null) ? districtMap : districtUtil.getSelectionByDistrictId(headers, (UUID) districtMap.get("districtId"), false));

                            communeMap = new LinkedHashMap<>();
                            communeMap.put("communeId", appUtil.hasColumn(rs, "spcom_shipper_commune_id"));
                            communeMap.put("communeCode", appUtil.hasColumn(rs, "spcom_shipper_commune_code"));
                            communeMap.put("communeTitle", appUtil.hasColumn(rs, "spcom_shipper_commune_title_lang"));
                            objMap.put("shipperCommune", (communeMap.get("communeId") != null && communeMap.get("communeCode") != null && communeMap.get("communeTitle") != null) ? communeMap : communeUtil.getSelectionByCommuneId(headers, (UUID) communeMap.get("communeId"), false));

                            villageMap = new LinkedHashMap<>();
                            villageMap.put("villageId", appUtil.hasColumn(rs, "spvlg_shipper_village_id"));
                            villageMap.put("villageCode", appUtil.hasColumn(rs, "spvlg_shipper_village_code"));
                            villageMap.put("villageTitle", appUtil.hasColumn(rs, "spvlg_shipper_village_title_lang"));
                            objMap.put("shipperVillage", (villageMap.get("villageId") != null && villageMap.get("villageCode") != null && villageMap.get("villageTitle") != null) ? villageMap : villageUtil.getSelectionByVillageId(headers, (UUID) villageMap.get("villageId"), false));
                            break;

                        case "consignee":
                            objMap.put("consignee", appUtil.hasColumn(rs, "consignee"));
                            break;

                        case "consigneeLocation":
                            countryMap = new LinkedHashMap<>();
                            countryMap.put("countryId", appUtil.hasColumn(rs, "cnctr_consignee_country_id"));
                            countryMap.put("countryCode", appUtil.hasColumn(rs, "cnctr_consignee_country_code"));
                            countryMap.put("countryTitle", appUtil.hasColumn(rs, "cnctr_consignee_country_title_lang"));
                            objMap.put("consigneeCountry", (countryMap.get("countryId") != null && countryMap.get("countryCode") != null && countryMap.get("countryTitle") != null) ? countryMap : countryUtil.getSelectionByCountryId(headers, (UUID) countryMap.get("countryId"), false));

                            provinceMap = new LinkedHashMap<>();
                            provinceMap.put("provinceId", appUtil.hasColumn(rs, "cnprv_consignee_province_id"));
                            provinceMap.put("provinceCode", appUtil.hasColumn(rs, "cnprv_consignee_province_code"));
                            provinceMap.put("provinceTitle", appUtil.hasColumn(rs, "cnprv_consignee_province_title_lang"));
                            objMap.put("consigneeProvince", (provinceMap.get("provinceId") != null && provinceMap.get("provinceCode") != null && provinceMap.get("provinceTitle") != null) ? provinceMap : provinceUtil.getSelectionByProvinceId(headers, (UUID) provinceMap.get("provinceId"), false));

                            districtMap = new LinkedHashMap<>();
                            districtMap.put("districtId", appUtil.hasColumn(rs, "cndst_consignee_district_id"));
                            districtMap.put("districtCode", appUtil.hasColumn(rs, "cndst_consignee_district_code"));
                            districtMap.put("districtTitle", appUtil.hasColumn(rs, "cndst_consignee_district_title_lang"));
                            objMap.put("consigneeDistrict", (districtMap.get("districtId") != null && districtMap.get("districtCode") != null && districtMap.get("districtTitle") != null) ? districtMap : districtUtil.getSelectionByDistrictId(headers, (UUID) districtMap.get("districtId"), false));

                            communeMap = new LinkedHashMap<>();
                            communeMap.put("communeId", appUtil.hasColumn(rs, "cncom_consignee_commune_id"));
                            communeMap.put("communeCode", appUtil.hasColumn(rs, "cncom_consignee_commune_code"));
                            communeMap.put("communeTitle", appUtil.hasColumn(rs, "cncom_consignee_commune_title_lang"));
                            objMap.put("consigneeCommune", (communeMap.get("communeId") != null && communeMap.get("communeCode") != null && communeMap.get("communeTitle") != null) ? communeMap : communeUtil.getSelectionByCommuneId(headers, (UUID) communeMap.get("communeId"), false));

                            villageMap = new LinkedHashMap<>();
                            villageMap.put("villageId", appUtil.hasColumn(rs, "cnvlg_consignee_village_id"));
                            villageMap.put("villageCode", appUtil.hasColumn(rs, "cnvlg_consignee_village_code"));
                            villageMap.put("villageTitle", appUtil.hasColumn(rs, "cnvlg_consignee_village_title_lang"));
                            objMap.put("consigneeVillage", (villageMap.get("villageId") != null && villageMap.get("villageCode") != null && villageMap.get("villageTitle") != null) ? villageMap : villageUtil.getSelectionByVillageId(headers, (UUID) villageMap.get("villageId"), false));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "shp_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "shp_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "shp_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "shp_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "shp_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "shp_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "shp_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "shp_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "shp_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "shp_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "shp_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "shp_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "shp_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "shp_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "shp_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "shp_updated_at")));
                            break;

                        default:
                            break;

                    }
                }
            }

            return objMap;
        };
    }


    private SQL listingSqlBuilder(Headers headers, Map<String, Object> filter, List<String> fields){

        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

        String search = (String) filter.get("search");

        List<String> mblNumbers = (List<String>) filter.get("mblNumbers");
        List<String> hblNumbers = (List<String>) filter.get("hblNumbers");
        List<String> jobNumbers = (List<String>) filter.get("jobNumbers");
        List<String> blCodes = (List<String>) filter.get("blCodes");
        List<String> invoicePackingNumbers = (List<String>) filter.get("invoicePackingNumbers");
        List<UUID> customerIds = (List<UUID>) filter.get("customerIds");
        List<UUID> finalDestinationAgentIds = (List<UUID>) filter.get("finalDestinationAgentIds");
        List<UUID> shippingServiceIds = (List<UUID>) filter.get("shippingServiceIds");

        LocalDateTime createdFromAt = (LocalDateTime) filter.get("createdFromAt");
        LocalDateTime createdToAt = (LocalDateTime) filter.get("createdToAt");

        SQL sql = new SQL();

        sql.FROM("shipment as shp");

        if (aliasTables.contains("shpcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as shpcrb on shpcrb.user_auth_id = shp.created_by");

        }

        if (aliasTables.contains("shpupb")){

            sql.LEFT_OUTER_JOIN("user_auth as shpupb on shpupb.user_auth_id = shp.updated_by");

        }

        if(aliasTables.contains("csm")){

            sql.LEFT_OUTER_JOIN("customer as csm on csm.customer_id = shp.customer_id");
        }

        if(aliasTables.contains("agn")){

            sql.LEFT_OUTER_JOIN("agent as agn on agn.agent_id = shp.final_destination_agent_id");
        }

        if (aliasTables.contains("ssv")){
            sql.LEFT_OUTER_JOIN("shipping_service as ssv on ssv.shipping_service_id = shp.shipping_service_id");
            sql.LEFT_OUTER_JOIN("shipping_service_title as ssvt on ssvt.shipping_service_id = ssv.shipping_service_id and ssvt.lang = '"+ headers.getLanguage() +"' and ssvt.enable_status = 1 and ssvt.deleted_status = 0");
        }

        if (aliasTables.contains("shptm")) {
            sql.LEFT_OUTER_JOIN("shipping_term as shptm on shptm.shipping_term_id = shp.shipping_term_id");
        }

        if (aliasTables.contains("sts")) {
            sql.LEFT_OUTER_JOIN("shipping_term_status as sts on sts.shipping_term_status_id = shp.shipping_term_status_id");
        }

        if (aliasTables.contains("ico")) {
            sql.LEFT_OUTER_JOIN("incoterm as ico on ico.incoterm_id = shp.incoterm_id");
        }

        if (aliasTables.contains("chp")){
            sql.LEFT_OUTER_JOIN("shipment_check_point as scp on scp.shipment_check_point_id = shp.last_shipment_check_point_id");
            sql.LEFT_OUTER_JOIN("check_point as chp on chp.check_point_id = scp.check_point_id");
            sql.LEFT_OUTER_JOIN("check_point_title as chpt on chpt.check_point_id = chp.check_point_id and chpt.lang = '"+ headers.getLanguage() +"' and chpt.enable_status = 1 and chpt.deleted_status = 0");
        }

        // SHIPPER LOCATION
        if(aliasTables.contains("spctr")){

            sql.LEFT_OUTER_JOIN("country as spctr on spctr.country_id = shp.shipper_country_id");
            sql.LEFT_OUTER_JOIN("country_title as spctrt on spctrt.country_id = spctr.country_id and spctrt.lang = '"+ headers.getLanguage() +"' and spctrt.enable_status = 1 and spctrt.deleted_status = 0");
        }
        if(aliasTables.contains("spprv")){

            sql.LEFT_OUTER_JOIN("province as spprv on spprv.province_id = shp.shipper_province_id");
            sql.LEFT_OUTER_JOIN("province_title as spprvt on spprvt.province_id = spprv.province_id and spprvt.lang = '"+ headers.getLanguage() +"' and spprvt.enable_status = 1 and spprvt.deleted_status = 0");
        }
        if(aliasTables.contains("spdst")){

            sql.LEFT_OUTER_JOIN("district as spdst on spdst.district_id = shp.shipper_district_id");
            sql.LEFT_OUTER_JOIN("district_title as spdstt on spdstt.district_id = spdst.district_id and spdstt.lang = '"+ headers.getLanguage() +"' and spdstt.enable_status = 1 and spdstt.deleted_status = 0");
        }
        if(aliasTables.contains("spcom")){

            sql.LEFT_OUTER_JOIN("commune as spcom on spcom.commune_id = shp.shipper_commune_id");
            sql.LEFT_OUTER_JOIN("commune_title as spcomt on spcomt.commune_id = spcom.commune_id and spcomt.lang = '"+ headers.getLanguage() +"' and spcomt.enable_status = 1 and spcomt.deleted_status = 0");
        }
        if(aliasTables.contains("spvlg")){

            sql.LEFT_OUTER_JOIN("village as spvlg on spvlg.village_id = shp.shipper_village_id");
            sql.LEFT_OUTER_JOIN("village_title as spvlgt on spvlgt.village_id = spvlg.village_id and spvlgt.lang = '"+ headers.getLanguage() +"' and spvlgt.enable_status = 1 and spvlgt.deleted_status = 0");
        }

        // CONSIGNEE LOCATION
        if(aliasTables.contains("cnctr")){

            sql.LEFT_OUTER_JOIN("country as cnctr on cnctr.country_id = shp.consignee_country_id");
            sql.LEFT_OUTER_JOIN("country_title as cnctrt on cnctrt.country_id = cnctr.country_id and cnctrt.lang = '"+ headers.getLanguage() +"' and cnctrt.enable_status = 1 and cnctrt.deleted_status = 0");
        }
        if(aliasTables.contains("cnprv")){

            sql.LEFT_OUTER_JOIN("province as cnprv on cnprv.province_id = shp.consignee_province_id");
            sql.LEFT_OUTER_JOIN("province_title as cnprvt on cnprvt.province_id = cnprv.province_id and cnprvt.lang = '"+ headers.getLanguage() +"' and cnprvt.enable_status = 1 and cnprvt.deleted_status = 0");
        }
        if(aliasTables.contains("cndst")){

            sql.LEFT_OUTER_JOIN("district as cndst on cndst.district_id = shp.consignee_district_id");
            sql.LEFT_OUTER_JOIN("district_title as cndstt on cndstt.district_id = cndst.district_id and cndstt.lang = '"+ headers.getLanguage() +"' and cndstt.enable_status = 1 and cndstt.deleted_status = 0");
        }
        if(aliasTables.contains("cncom")){

            sql.LEFT_OUTER_JOIN("commune as cncom on cncom.commune_id = shp.consignee_commune_id");
            sql.LEFT_OUTER_JOIN("commune_title as cncomt on cncomt.commune_id = cncom.commune_id and cncomt.lang = '"+ headers.getLanguage() +"' and cncomt.enable_status = 1 and cncomt.deleted_status = 0");
        }
        if(aliasTables.contains("cnvlg")){

            sql.LEFT_OUTER_JOIN("village as cnvlg on cnvlg.village_id = shp.consignee_village_id");
            sql.LEFT_OUTER_JOIN("village_title as cnvlgt on cnvlgt.village_id = cnvlg.village_id and cnvlgt.lang = '"+ headers.getLanguage() +"' and cnvlgt.enable_status = 1 and cnvlgt.deleted_status = 0");
        }

        // WHERE
        sql.WHERE("shp.visible_status = 1", "shp.deleted_status = 0");

        if (mblNumbers != null && !mblNumbers.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, mblNumbers);
            sql.AND();
            sql.WHERE("lower(shp.mbl_number)" + strCondition);
        }

        if (hblNumbers != null && !hblNumbers.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, hblNumbers);
            sql.AND();
            sql.WHERE("lower(shp.hbl_number)" + strCondition);
        }

        if (jobNumbers != null && !jobNumbers.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, jobNumbers);
            sql.AND();
            sql.WHERE("lower(shp.job_number)" + strCondition);
        }

        if (blCodes != null && !blCodes.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, blCodes);
            sql.AND();
            sql.WHERE("lower(shp.bl_code)" + strCondition);
        }

        if (invoicePackingNumbers != null && !invoicePackingNumbers.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, invoicePackingNumbers);
            sql.AND();
            sql.WHERE("lower(shp.invoice_packing_number)" + strCondition);
        }

        if (customerIds != null && !customerIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, customerIds, 1);
            sql.AND();
            sql.WHERE("shp.customer_id"  + strCondition);
        }

        if (finalDestinationAgentIds != null && !finalDestinationAgentIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, finalDestinationAgentIds, 1);
            sql.AND();
            sql.WHERE("shp.final_destination_agent_id"  + strCondition);
        }

        if (shippingServiceIds != null && !shippingServiceIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, shippingServiceIds, 1);
            sql.AND();
            sql.WHERE("shp.shipping_service_id"  + strCondition);
        }

        if (createdFromAt != null) {

            sql.AND();
            sql.WHERE("shp.created_at >= '" + appUtil.localDateTimeToUTC(headers.getTimezone(), createdFromAt) + "'");

        }

        if (createdToAt != null) {

            sql.AND();
            sql.WHERE("shp.created_at <= '" + appUtil.localDateTimeToUTC(headers.getTimezone(), createdToAt)  + "'");

        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

        }

        return sql;
    }

    private SQL listingSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount) {

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "shp.id") : sql;

        // PAGINATE
        if(!isCount) {

            int pageNum = (int) filter.get("pageNum");
            int pageSize = (int) filter.get("pageSize");

            if (pageSize > 0) {

                sql.LIMIT(pageSize);
                sql.OFFSET((long) (pageNum - 1) * pageSize);
            }
        }

        return sql;
    }

    private SQL listingExportSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting){

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = sqlUtil.groupBy(sql);

        // SORTING (SAMPLE)
        // sql = sqlUtil.orderBy(sql, sorting, "id");

        return sql;
    }

    private SQL listingExportSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount){

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
        // sql = !isCount ? sqlUtil.orderBy(sql, sorting, "id") : sql;

        return sql;
    }

    @Override
    public Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, true).toString();
        return sqlUtil.recordCountAble(sql);
    }

    @Override
    public List<Map<String, Object>> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, false).toString();
        return jdbcTemplate.query(sql, listMapper(headers, fields));
    }

    @Override
    public List<Map<String, Object>> getCustomerBillList(Headers headers, Map<String, Object> filter) {

        UUID shipmentId = (UUID) filter.get("shipmentId");
        List<UUID> shipmentRouteIds = (List<UUID>) filter.get("shipmentRouteIds");

        SQL sql = new SQL();

        sql.FROM("shipment as shp");

        sql.LEFT_OUTER_JOIN("shipment_route as shr on shr.shipment_id = shp.shipment_id and shr.enable_status = 1 and shr.deleted_status = 0");

        sql.WHERE("shp.enable_status = 1", "shp.deleted_status = 0");

        if (shipmentId != null) {

            sql.AND();
            sql.WHERE("shp.shipment_id" + appUtil.uuidToStringWithQuote(shipmentId));
        }

        if (shipmentRouteIds != null && !shipmentRouteIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, shipmentRouteIds, 1);
            sql.AND();
            sql.WHERE("shr.shipment_route_id"  + strCondition);
        }

        sql.SELECT("shp.shipment_id");
        sql.SELECT("shp.shipment_tracking_number");
        sql.SELECT("shp.job_number");
        sql.SELECT("shp.bl_code");
        sql.SELECT("shp.invoice_packing_number");
        sql.SELECT("shp.mbl_number");
        sql.SELECT("shp.hbl_number");
        sql.SELECT("shp.customer_id");
        sql.SELECT("shp.shipping_service_id");
        sql.SELECT("shp.shipping_term_status_id");
        sql.SELECT("shp.incoterm_id");
        sql.SELECT("shp.shipper");
        sql.SELECT("shp.shipper_country_id");
        sql.SELECT("shp.shipper_province_id");
        sql.SELECT("shp.shipper_district_id");
        sql.SELECT("shp.shipper_commune_id");
        sql.SELECT("shp.shipper_village_id");

        sql.SELECT("shp.consignee");
        sql.SELECT("shp.consignee_country_id");
        sql.SELECT("shp.consignee_province_id");
        sql.SELECT("shp.consignee_district_id");
        sql.SELECT("shp.consignee_commune_id");
        sql.SELECT("shp.consignee_village_id");
        sql.SELECT("shp.origin_etd_at");

        sql.SELECT("shp.notify_party");

        sql.SELECT("shr.shipment_route_id");
        sql.SELECT("shr.mbl_number as route_mbl_number");
        sql.SELECT("shr.hbl_number as route_hbl_number");
        sql.SELECT("shr.agent_id");
        sql.SELECT("shr.agent_name");
        sql.SELECT("shr.agent_contact_name");
        sql.SELECT("shr.agent_contact_phone");
        sql.SELECT("shr.agent_contact_email");
        sql.SELECT("shr.agent_contact_fax_number");
        sql.SELECT("shr.agent_contact_fmc_number");
        sql.SELECT("shr.carrier_name");
        sql.SELECT("shr.vessel_name");
        sql.SELECT("shr.voyage_number");
        sql.SELECT("shr.shipping_method_id");
        sql.SELECT("shr.origin_country_id");
        sql.SELECT("shr.origin_province_id");
        sql.SELECT("shr.origin_district_id");
        sql.SELECT("shr.origin_commune_id");
        sql.SELECT("shr.origin_village_id");
        sql.SELECT("shr.etd_at");
        sql.SELECT("shr.destination_country_id");
        sql.SELECT("shr.destination_province_id");
        sql.SELECT("shr.destination_district_id");
        sql.SELECT("shr.destination_commune_id");
        sql.SELECT("shr.destination_village_id");

        sql.SELECT("shr.eta_at");
        sql.SELECT("shr.order_level");

        sql.SELECT("shp.place_of_receipt_country_id");
        sql.SELECT("shp.place_of_receipt_province_id");
        sql.SELECT("shp.place_of_receipt_district_id");
        sql.SELECT("shp.place_of_receipt_commune_id");
        sql.SELECT("shp.place_of_receipt_village_id");

        sql.SELECT("shp.loading_site_id");
        sql.SELECT("shp.discharge_site_id");

        sql.SELECT("shp.place_of_delivery_country_id");
        sql.SELECT("shp.place_of_delivery_province_id");
        sql.SELECT("shp.place_of_delivery_district_id");
        sql.SELECT("shp.place_of_delivery_commune_id");
        sql.SELECT("shp.place_of_delivery_village_id");

        sql.SELECT("shp.pre_carriage_by");
        sql.SELECT("shp.uom_id");
        sql.SELECT("shp.total_package_amount");
        sql.SELECT("shp.total_piece_amount");
        sql.SELECT("shp.total_weight");
        sql.SELECT("shp.total_cbm");

        sql.SELECT("shp.freight_currency_id");
        sql.SELECT("shp.company_payment_method_id");
        sql.SELECT("shp.issued_bill_status");
        sql.SELECT("shp.issued_bill_branch_id");
        sql.SELECT("shp.issued_bill_at");
        sql.SELECT("shp.shipping_mark");
        sql.SELECT("shp.shipment_remark");
        sql.SELECT("shp.description");

        sql.SELECT("shp.authorization_to");
        sql.SELECT("shp.authorization_status");
        sql.SELECT("shp.authorization_branch_id");
        sql.SELECT("shp.authorization_by");
        sql.SELECT("shp.authorization_at");

        sql.SELECT("shp.created_by");
        sql.SELECT("shp.created_at");
        sql.SELECT("shp.updated_by");
        sql.SELECT("shp.updated_at");

        sql.ORDER_BY("shr.order_level asc");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("shipmentId", appUtil.hasColumn(rs, "shipment_id"));
            objMap.put("shipmentTrackingNumber", appUtil.hasColumn(rs, "shipment_tracking_number"));
            objMap.put("jobNumber", appUtil.hasColumn(rs, "job_number"));
            objMap.put("mblNumber", appUtil.hasColumn(rs, "mbl_number"));
            objMap.put("hblNumber", appUtil.hasColumn(rs, "hbl_number"));
            objMap.put("blCode", appUtil.hasColumn(rs, "bl_code"));
            objMap.put("invoicePackingNumber", appUtil.hasColumn(rs, "invoice_packing_number"));

            objMap.put("customer", customerUtil.getSelectionByCustomerId(headers, (UUID) appUtil.hasColumn(rs, "customer_id"), false));
            objMap.put("shippingService", shippingServiceUtil.getSelectionByShippingServiceId(headers, (UUID) appUtil.hasColumn(rs, "shipping_service_id"), false));

            objMap.put("shippingTermStatus", shippingTermStatusUtil.getSelectionByShippingTermStatusId(headers, (UUID) appUtil.hasColumn(rs, "shipping_term_status_id"), false));

            objMap.put("shipper", appUtil.hasColumn(rs, "shipper"));
            objMap.put("shipperCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "shipper_country_id"), false));
            objMap.put("shipperProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "shipper_province_id"), false));
            objMap.put("shipperDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "shipper_district_id"), false));
            objMap.put("shipperCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "shipper_commune_id"), false));
            objMap.put("shipperVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "shipper_village_id"), false));

            objMap.put("consignee", appUtil.hasColumn(rs, "consignee"));
            objMap.put("consigneeCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "consignee_country_id"), false));
            objMap.put("consigneeProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "consignee_province_id"), false));
            objMap.put("consigneeDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "consignee_district_id"), false));
            objMap.put("consigneeCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "consignee_commune_id"), false));
            objMap.put("consigneeVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "consignee_village_id"), false));

            objMap.put("notifyParty", appUtil.hasColumn(rs, "notify_party"));

            objMap.put("placeOfReceiptCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_country_id"), false));
            objMap.put("placeOfReceiptProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_province_id"), false));
            objMap.put("placeOfReceiptDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_district_id"), false));
            objMap.put("placeOfReceiptCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_commune_id"), false));
            objMap.put("placeOfReceiptVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_village_id"), false));

            objMap.put("loadingSite", siteUtil.getSelectionWithLocationBySiteId(headers, (UUID) appUtil.hasColumn(rs, "loading_site_id"), false));
            objMap.put("dischargeSite", siteUtil.getSelectionWithLocationBySiteId(headers, (UUID) appUtil.hasColumn(rs, "discharge_site_id"), false));

            objMap.put("placeOfDeliverCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_country_id"), false));
            objMap.put("placeOfDeliverProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_province_id"), false));
            objMap.put("placeOfDeliverDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_district_id"), false));
            objMap.put("placeOfDeliverCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_commune_id"), false));
            objMap.put("placeOfDeliverVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_village_id"), false));

            objMap.put("preCarriageBy", appUtil.hasColumn(rs, "pre_carriage_by"));
            objMap.put("uom", uomUtil.getSelectionByUomId(headers, (UUID) appUtil.hasColumn(rs, "uom_id"), false));
            objMap.put("totalPackageAmount", appUtil.hasColumn(rs, "total_package_amount"));
            objMap.put("totalPieceAmount", appUtil.hasColumn(rs, "total_piece_amount"));
            objMap.put("totalWeight", appUtil.hasColumn(rs, "total_weight"));
            objMap.put("totalCbm", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_cbm"), 3));

            objMap.put("freightCurrency", currencyUtil.getSelectionByCurrencyId(headers, (UUID) appUtil.hasColumn(rs, "freight_currency_id"), false));
            objMap.put("companyPaymentMethod", companyPaymentMethodUtil.getSelectionByCompanyPaymentMethodId(headers, (UUID) appUtil.hasColumn(rs, "company_payment_method_id"), false));

            objMap.put("issuedBillStatus", appUtil.hasColumn(rs, "issued_bill_status") != null ? appUtil.hasColumn(rs, "issued_bill_status") : 0);
            objMap.put("issuedBillBranch", branchUtil.getSelectionWithLocationByBranchId(headers, (UUID) appUtil.hasColumn(rs, "issued_bill_branch_id"), false));
            objMap.put("issuedBillAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"issued_bill_at")));

            objMap.put("shippingMark", appUtil.hasColumn(rs, "shipping_mark"));
            objMap.put("shipmentRemark", appUtil.hasColumn(rs, "shipment_remark"));
            objMap.put("description", appUtil.hasColumn(rs, "description"));

            objMap.put("shipmentContainers", shipmentContainerUtil.getListByShipmentId(headers, (UUID) appUtil.hasColumn(rs, "shipment_id")));

            objMap.put("firstOriginDepartureAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"origin_etd_at")));

            Map<String, Object> shipmentRouteMap = new LinkedHashMap<>();
            shipmentRouteMap.put("shipmentRouteId", appUtil.hasColumn(rs, "shipment_route_id"));
            shipmentRouteMap.put("mblNumber", appUtil.hasColumn(rs, "route_mbl_number"));
            shipmentRouteMap.put("hblNumber", appUtil.hasColumn(rs, "route_hbl_number"));

            Map<String, Object> agentMap = agentUtil.getByAgentId(headers, (UUID) appUtil.hasColumn(rs, "agent_id"), false);
            if (agentMap == null) {
                agentMap = new LinkedHashMap<>();
            }
            agentMap.put("agentName", appUtil.hasColumn(rs, "agent_name"));
            agentMap.put("contactName", appUtil.hasColumn(rs, "agent_contact_name"));
            agentMap.put("contactPhone", appUtil.hasColumn(rs, "agent_contact_phone"));
            agentMap.put("contactEmail", appUtil.hasColumn(rs, "agent_contact_email"));
            agentMap.put("contactFaxNumber", appUtil.hasColumn(rs, "agent_contact_fax_number"));
            agentMap.put("contactFmcNumber", appUtil.hasColumn(rs, "agent_contact_fmc_number"));

            shipmentRouteMap.put("agent", agentMap);

            shipmentRouteMap.put("shippingMethod", shippingMethodUtil.getSelectionByShippingMethodId(headers, (UUID) appUtil.hasColumn(rs, "shipping_method_id"), false));
            shipmentRouteMap.put("carrierName", appUtil.hasColumn(rs, "carrier_name"));
            shipmentRouteMap.put("vesselName", appUtil.hasColumn(rs, "vessel_name"));
            shipmentRouteMap.put("voyageNumber", appUtil.hasColumn(rs, "voyage_number"));
            shipmentRouteMap.put("originCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "origin_country_id"), false));
            shipmentRouteMap.put("originProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "origin_province_id"), false));
            shipmentRouteMap.put("originDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "origin_district_id"), false));
            shipmentRouteMap.put("originCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "origin_commune_id"), false));
            shipmentRouteMap.put("originVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "origin_village_id"), false));
            shipmentRouteMap.put("etdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"etd_at")));
            shipmentRouteMap.put("destinationCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "destination_country_id"), false));
            shipmentRouteMap.put("destinationProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "destination_province_id"), false));
            shipmentRouteMap.put("destinationDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "destination_district_id"), false));
            shipmentRouteMap.put("destinationCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "destination_commune_id"), false));
            shipmentRouteMap.put("destinationVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "destination_village_id"), false));
            shipmentRouteMap.put("etaAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"eta_at")));
            shipmentRouteMap.put("orderLevel", appUtil.hasColumn(rs, "order_level"));
            objMap.put("shipmentRoute", shipmentRouteMap);

            objMap.put("authorizationTo", appUtil.hasColumn(rs, "authorization_to"));
            objMap.put("authorizationStatus", appUtil.hasColumn(rs, "authorization_status") != null ? appUtil.hasColumn(rs, "authorization_status") : 0);
            objMap.put("authorizationBranch", branchUtil.getSelectionWithLocationByBranchId(headers, (UUID) appUtil.hasColumn(rs, "authorization_branch_id"), false));
            objMap.put("authorizationBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "authorization_by"), false));
            objMap.put("authorizationAr", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"authorization_at")));

            // created info
            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"created_at")));

            // updated info
            objMap.put("updatedBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"updated_by"), false));
            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"updated_at")));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);


    }

    @Override
    public List<Map<String, Object>> export(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingExportSqlStatement(headers, filter, fields, sorting).toString();
        return jdbcTemplate.queryForList(sql);
    }

    public List<Map<String, Object>> listingExporting(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, Integer exportFileStatus){

        String sql = listingExportSqlStatement(headers, filter, fields, sorting, false).toString();
        List<Map<String, Object>> dataSet = jdbcTemplate.query(sql, listMapper(headers, fields));

        switch (exportFileStatus){

            case 1: // CSV File

                break;
            case 2: // Excel (2017)

                break;
            case 3: // PDF

                break;
            default: // NOTHING

                break;
        }

        return dataSet;
    }


    @Override
    public Map<String, Object> getDetailByShipmentId(Headers headers, UUID shipmentId) {

        SQL sql = new SQL();

        sql.FROM("shipment as shp");

        sql.WHERE("shp.shipment_id" + appUtil.uuidToStringWithQuote(shipmentId));

        sql.AND();
        sql.WHERE("shp.deleted_status = 0");

        sql.SELECT("*");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("shipmentId", appUtil.hasColumn(rs, "shipment_id"));
            objMap.put("shipmentTrackingNumber", appUtil.hasColumn(rs, "shipment_tracking_number"));
            objMap.put("mblNumber", appUtil.hasColumn(rs, "mbl_number"));
            objMap.put("hblNumber", appUtil.hasColumn(rs, "hbl_number"));
            objMap.put("jobNumber", appUtil.hasColumn(rs, "job_number"));
            objMap.put("blCode", appUtil.hasColumn(rs, "bl_code"));
            objMap.put("invoicePackingNumber", appUtil.hasColumn(rs, "invoice_packing_number"));

            objMap.put("customer", customerUtil.getByCustomerId(headers, (UUID) appUtil.hasColumn(rs, "customer_id"), false));
            objMap.put("finalDestinationAgent", agentUtil.getSelectionByAgentId(headers, (UUID) appUtil.hasColumn(rs, "final_destination_agent_id"), false));
            objMap.put("shippingService", shippingServiceUtil.getByShippingServiceId(headers, (UUID) appUtil.hasColumn(rs, "shipping_service_id"), false));

            objMap.put("shippingTermStatus", shippingTermStatusUtil.getSelectionByShippingTermStatusId(headers, (UUID) appUtil.hasColumn(rs, "shipping_term_status_id"), false));

            objMap.put("incoterm", incotermUtil.getSelectionByIncotermId(headers, (UUID) appUtil.hasColumn(rs, "incoterm_id"), false));

            objMap.put("shipper", appUtil.hasColumn(rs, "shipper"));
            objMap.put("shipperCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "shipper_country_id"), false));
            objMap.put("shipperProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "shipper_province_id"), false));
            objMap.put("shipperDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "shipper_district_id"), false));
            objMap.put("shipperCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "shipper_commune_id"), false));
            objMap.put("shipperVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "shipper_village_id"), false));

            objMap.put("consignee", appUtil.hasColumn(rs, "consignee"));
            objMap.put("consigneeCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "consignee_country_id"), false));
            objMap.put("consigneeProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "consignee_province_id"), false));
            objMap.put("consigneeDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "consignee_district_id"), false));
            objMap.put("consigneeCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "consignee_commune_id"), false));
            objMap.put("consigneeVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "consignee_village_id"), false));

            objMap.put("notifyParty", appUtil.hasColumn(rs, "notify_party"));

            objMap.put("placeOfReceiptCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_country_id"), false));
            objMap.put("placeOfReceiptProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_province_id"), false));
            objMap.put("placeOfReceiptDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_district_id"), false));
            objMap.put("placeOfReceiptCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_commune_id"), false));
            objMap.put("placeOfReceiptVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_village_id"), false));

            objMap.put("loadingSite", siteUtil.getSelectionWithLocationBySiteId(headers, (UUID) appUtil.hasColumn(rs, "loading_site_id"), false));
            objMap.put("dischargeSite", siteUtil.getSelectionWithLocationBySiteId(headers, (UUID) appUtil.hasColumn(rs, "discharge_site_id"), false));

            objMap.put("placeOfDeliverCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_country_id"), false));
            objMap.put("placeOfDeliverProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_province_id"), false));
            objMap.put("placeOfDeliverDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_district_id"), false));
            objMap.put("placeOfDeliverCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_commune_id"), false));
            objMap.put("placeOfDeliverVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_village_id"), false));

            objMap.put("preCarriageBy", appUtil.hasColumn(rs, "pre_carriage_by"));
            objMap.put("uom", uomUtil.getSelectionByUomId(headers, (UUID) appUtil.hasColumn(rs, "uom_id"), false));

            objMap.put("freightCurrency", currencyUtil.getSelectionByCurrencyId(headers, (UUID) appUtil.hasColumn(rs, "freight_currency_id"), false));
            objMap.put("companyPaymentMethod", companyPaymentMethodUtil.getSelectionByCompanyPaymentMethodId(headers, (UUID) appUtil.hasColumn(rs, "company_payment_method_id"), false));
            objMap.put("issuedBillStatus", appUtil.hasColumn(rs, "issued_bill_status") != null ? appUtil.hasColumn(rs, "issued_bill_status") : 0);
            objMap.put("shippingMark", appUtil.hasColumn(rs, "shipping_mark"));
            objMap.put("shipmentRemark", appUtil.hasColumn(rs, "shipment_remark"));
            objMap.put("description", appUtil.hasColumn(rs, "description"));

            objMap.put("shipmentContainers", shipmentContainerUtil.getListByShipmentId(headers, (UUID) appUtil.hasColumn(rs, "shipment_id")));
            objMap.put("shipmentRoutes", shipmentRouteUtil.getListByShipmentId(headers, (UUID) appUtil.hasColumn(rs, "shipment_id")));

            objMap.put("authorizationTo", appUtil.hasColumn(rs, "authorization_to"));
            objMap.put("authorizationStatus", appUtil.hasColumn(rs, "authorization_status") != null ? appUtil.hasColumn(rs, "authorization_status") : 0);
            objMap.put("authorizationBranch", branchUtil.getSelectionByBranchId(headers, (UUID) appUtil.hasColumn(rs, "authorization_branch_id"), false));
            objMap.put("authorizationBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "authorization_by"), false));
            objMap.put("authorizationAr", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"authorization_at")));

            objMap.put("quote", quoteUtil.getSelectionByQuoteId(headers, (UUID) appUtil.hasColumn(rs, "quote_id"), false));

            // created info
            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"created_at")));

            // updated info
            objMap.put("updatedBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"updated_by"), false));
            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"updated_at")));


            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            return null;

        }
    }

    @Override
    public List<Map<String, Object>> getShipmentStatementAmountList(Headers headers, Map<String, Object> filter) {

        UUID shipmentId = (UUID) filter.get("shipmentId");

        SQL sisSql = new SQL();

        sisSql.FROM("shipment_item_charge as sis");
        sisSql.JOIN("item_charge_type as ist on ist.item_charge_type_id = sis.item_charge_type_id");
        sisSql.LEFT_OUTER_JOIN("item_charge_type_title as istt on istt.item_charge_type_id = ist.item_charge_type_id and istt.lang = '"+ headers.getLanguage() +"' and istt.enable_status = 1 and istt.deleted_status = 0");

        sisSql.WHERE("sis.shipment_id" + appUtil.uuidToStringWithQuote(shipmentId));

        sisSql.AND();
        sisSql.WHERE("sis.enable_status = 1", "sis.deleted_status = 0");

        sisSql.SELECT("sis.shipment_item_charge_id as statement_id");
        sisSql.SELECT("'INCO' as statement_code");
        sisSql.SELECT("COALESCE(istt.item_charge_type_title, ist.item_charge_type_title) as statement_type_title_lang");
        sisSql.SELECT("sis.item_charge_title as statement_title");
        sisSql.SELECT("sis.chargeable_option_id");
        sisSql.SELECT("sis.currency_id");
        sisSql.SELECT("sis.quantity");
        sisSql.SELECT("sis.amount");
        sisSql.SELECT("sis.amount_usd");
        sisSql.SELECT("sis.total_amount");
        sisSql.SELECT("sis.total_amount_usd");
        sisSql.SELECT("sis.vat_rate");
        sisSql.SELECT("sis.vat_amount");
        sisSql.SELECT("sis.vat_amount_usd");
        sisSql.SELECT("sis.grand_total_amount");
        sisSql.SELECT("sis.grand_total_amount_usd");
        sisSql.SELECT("sis.created_by");
        sisSql.SELECT("sis.created_at");
//        sisSql.ORDER_BY("sis.created_at");


        SQL srsSql = new SQL();

        srsSql.FROM("shipment_reimbursement_item_charge as srs");
        srsSql.JOIN("reimbursement_statement_type as rst on rst.reimbursement_statement_type_id = srs.reimbursement_statement_type_id");
        srsSql.LEFT_OUTER_JOIN("reimbursement_statement_type_title as rstt on rstt.reimbursement_statement_type_id = rst.reimbursement_statement_type_id and rstt.lang = '"+ headers.getLanguage() +"' and rstt.enable_status = 1 and rstt.deleted_status = 0");

        srsSql.WHERE("srs.shipment_id" + appUtil.uuidToStringWithQuote(shipmentId));

        srsSql.AND();
        srsSql.WHERE("srs.enable_status = 1", "srs.deleted_status = 0");

        srsSql.SELECT("srs.shipment_reimbursement_item_charge_id as statement_id");
        srsSql.SELECT("'REIM' as statement_code");
        srsSql.SELECT("COALESCE(rstt.reimbursement_statement_type_title, rst.reimbursement_statement_type_title) as statement_type_title_lang");
        srsSql.SELECT("srs.reimbursement_statement_title as statement_title");
        srsSql.SELECT("srs.chargeable_option_id");
        srsSql.SELECT("srs.currency_id");
        srsSql.SELECT("srs.quantity");
        srsSql.SELECT("srs.amount");
        srsSql.SELECT("srs.amount_usd");
        srsSql.SELECT("srs.total_amount");
        srsSql.SELECT("srs.total_amount_usd");
        srsSql.SELECT("srs.vat_rate");
        srsSql.SELECT("srs.vat_amount");
        srsSql.SELECT("srs.vat_amount_usd");
        srsSql.SELECT("srs.grand_total_amount");
        srsSql.SELECT("srs.grand_total_amount_usd");
        srsSql.SELECT("srs.created_by");
        srsSql.SELECT("srs.created_at");
//        srsSql.ORDER_BY("srs.created_at");


        SQL sql = new SQL();

        sql.SELECT("* from (" + sisSql + " UNION ALL " + srsSql + ") as statement_amount ");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("statementId", appUtil.hasColumn(rs, "statement_id"));
            objMap.put("statementCode", appUtil.hasColumn(rs, "statement_code"));
            objMap.put("statementTypeTitle", appUtil.hasColumn(rs, "statement_type_title_lang"));
            objMap.put("statementTitle", appUtil.hasColumn(rs, "statement_title"));
            objMap.put("chargeableOption", chargeableOptionUtil.getSelectionByChargeableOptionId(headers, (UUID) appUtil.hasColumn(rs, "chargeable_option_id"), false));
            objMap.put("currency", currencyUtil.getSelectionByCurrencyId(headers, (UUID) appUtil.hasColumn(rs, "currency_id"), false));
            objMap.put("quantity", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "quantity"), 3));
            objMap.put("amount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "amount"), 2));
            objMap.put("amountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "amount_usd"), 2));
            objMap.put("totalAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_amount"), 2));
            objMap.put("totalAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_amount_usd"), 2));
            objMap.put("vatRate", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_rate"), 2));
            objMap.put("vatAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_amount"), 2));
            objMap.put("vatAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_amount_usd"), 2));
            objMap.put("grandTotalAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "grand_total_amount"), 2));
            objMap.put("grandTotalAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "grand_total_amount_usd"), 2));
            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "created_at")));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }
}

