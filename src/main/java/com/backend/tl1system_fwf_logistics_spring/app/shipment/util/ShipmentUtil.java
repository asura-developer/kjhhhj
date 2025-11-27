package com.backend.tl1system_fwf_logistics_spring.app.shipment.util;

import com.backend.tl1system_fwf_logistics_spring.app.agent.model.Agent;
import com.backend.tl1system_fwf_logistics_spring.app.agent.repository.AgentRepository;
import com.backend.tl1system_fwf_logistics_spring.app.agent.util.AgentUtil;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model.AgentContactInfo;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.repository.AgentContactInfoRepository;
import com.backend.tl1system_fwf_logistics_spring.app.branch.model.Branch;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.currency.model.Currency;
import com.backend.tl1system_fwf_logistics_spring.app.currencyRate.model.CurrencyRate;
import com.backend.tl1system_fwf_logistics_spring.app.currencyRate.repository.CurrencyRateRepository;
import com.backend.tl1system_fwf_logistics_spring.app.quote.model.Quote;
import com.backend.tl1system_fwf_logistics_spring.app.quote.repository.QuoteRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.repository.ShipmentRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model.ShipmentContainer;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model.ShipmentContainerSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.repository.ShipmentContainerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.model.ShipmentContainerDetail;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.model.ShipmentContainerDetailSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.model.ShipmentItemCharge;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.model.ShipmentItemChargeSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentReimbursementItemCharge.model.ShipmentReimbursementItemCharge;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentReimbursementItemCharge.model.ShipmentReimbursementItemChargeSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.model.ShipmentRoute;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.model.ShipmentRouteSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.repository.ShipmentRouteRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.model.ShippingMethod;
import com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.repository.ShippingMethodRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shippingService.model.ShippingService;
import com.backend.tl1system_fwf_logistics_spring.app.shippingService.repository.ShippingServiceRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shippingServiceMethod.model.ShippingServiceMethod;
import com.backend.tl1system_fwf_logistics_spring.app.shippingServiceMethod.repository.ShippingServiceMethodRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.model.ShippingTermStatus;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.repository.ShippingTermStatusRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shippingType.model.ShippingType;
import com.backend.tl1system_fwf_logistics_spring.app.shippingType.repository.ShippingTypeRepository;
import com.backend.tl1system_fwf_logistics_spring.app.site.model.Site;
import com.backend.tl1system_fwf_logistics_spring.app.site.repository.SiteRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.DBUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Slf4j
@Component
@ExtensionMethod(Extension.class)
public class ShipmentUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ShipmentRepository shipmentRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ShipmentMapStruct shipmentMapStruct;
    private SqlUtil sqlUtil;
    private CountryUtil countryUtil;
    private ShippingServiceRepository shippingServiceRepository;
    private ShippingTermStatusRepository shippingTermStatusRepository;
    private ShipmentContainerRepository shipmentContainerRepository;
    private ShippingServiceMethodRepository shippingServiceMethodRepository;
    private CurrencyRateRepository currencyRateRepository;
    private ShipmentRouteRepository shipmentRouteRepository;
    private AgentContactInfoRepository agentContactInfoRepository;
    private AgentUtil agentUtil;
    private AgentRepository agentRepository;
    private SiteRepository siteRepository;
    private ShippingMethodRepository shippingMethodRepository;
    private QuoteRepository quoteRepository;
    private DBUtil dbUtil;
    private ShippingTypeRepository shippingTypeRepository;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setShipmentRepository(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setShipmentMapStruct(ShipmentMapStruct shipmentMapStruct) {
        this.shipmentMapStruct = shipmentMapStruct;
    }
    @Autowired
    public void setSqlUtil(SqlUtil sqlUtil) {
        this.sqlUtil = sqlUtil;
    }
    @Autowired
    public void setCountryUtil(CountryUtil countryUtil) {
        this.countryUtil = countryUtil;
    }
    @Autowired
    public void setShippingServiceRepository(ShippingServiceRepository shippingServiceRepository) {
        this.shippingServiceRepository = shippingServiceRepository;
    }
    @Autowired
    public void setShippingTermStatusRepository(ShippingTermStatusRepository shippingTermStatusRepository) {
        this.shippingTermStatusRepository = shippingTermStatusRepository;
    }
    @Autowired
    public void setShipmentContainerRepository(ShipmentContainerRepository shipmentContainerRepository) {
        this.shipmentContainerRepository = shipmentContainerRepository;
    }
    @Autowired
    public void setShippingServiceMethodRepository(ShippingServiceMethodRepository shippingServiceMethodRepository) {
        this.shippingServiceMethodRepository = shippingServiceMethodRepository;
    }
    @Autowired
    public void setCurrencyRateRepository(CurrencyRateRepository currencyRateRepository) {
        this.currencyRateRepository = currencyRateRepository;
    }
    @Autowired
    public void setShipmentRouteRepository(ShipmentRouteRepository shipmentRouteRepository) {
        this.shipmentRouteRepository = shipmentRouteRepository;
    }

    @Autowired
    public void setAgentContactInfoRepository(AgentContactInfoRepository agentContactInfoRepository) {
        this.agentContactInfoRepository = agentContactInfoRepository;
    }

    @Autowired
    public void setAgentUtil(AgentUtil agentUtil) {
        this.agentUtil = agentUtil;
    }
    @Autowired
    public void setAgentRepository(AgentRepository agentRepository) {
        this.agentRepository = agentRepository;
    }
    @Autowired
    public void setSiteRepository(SiteRepository siteRepository) {
        this.siteRepository = siteRepository;
    }
    @Autowired
    public void setShippingMethodRepository(ShippingMethodRepository shippingMethodRepository) {
        this.shippingMethodRepository = shippingMethodRepository;
    }
    @Autowired
    public void setQuoteRepository(QuoteRepository quoteRepository) {
        this.quoteRepository = quoteRepository;
    }

    @Autowired
    public void setDbUtil(DBUtil dbUtil) {
        this.dbUtil = dbUtil;
    }
    @Autowired
    public void setShippingTypeRepository(ShippingTypeRepository shippingTypeRepository) {
        this.shippingTypeRepository = shippingTypeRepository;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("shp.shipment_id");
        fields.add("shp.shipment_tracking_number");
        fields.add("shp.mbl_number");
        fields.add("shp.hbl_number");
        fields.add("shp.job_number");
        fields.add("shp.bl_code");
        fields.add("shp.invoice_packing_number");
        fields.add("shp.issued_bill_status");


        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    private String generateShipmentTrackingNumber() {

        Long accountNumber;

        do {

            accountNumber = new Random().nextLong(1000000000001L, 9999999999999L);

        } while (sqlUtil.findRecordExistString("shipment", "shipment_tracking_number", Long.toString(accountNumber)));

        return String.valueOf(accountNumber);
    }
    private String generateShipmentContainerTrackingNumber() {

        Long accountNumber;

        do {

            accountNumber = new Random().nextLong(1000000000001L, 9999999999999L);

        } while (sqlUtil.findRecordExistString("shipment_container", "shipment_container_tracking_number", Long.toString(accountNumber)));

        return String.valueOf(accountNumber);
    }
    private String generateShipmentItemTrackingNumber() {

        Long accountNumber;

        do {

            accountNumber = new Random().nextLong(1000000000001L, 9999999999999L);

        } while (sqlUtil.findRecordExistString("shipment_container_detail", "shipment_item_tracking_number", Long.toString(accountNumber)));

        return String.valueOf(accountNumber);
    }
    private String generateShipmentRouteTrackingNumber() {

        Long accountNumber;

        do {

            accountNumber = new Random().nextLong(1000000000001L, 9999999999999L);

        } while (sqlUtil.findRecordExistString("shipment_route", "shipment_route_tracking_number", Long.toString(accountNumber)));

        return String.valueOf(accountNumber);
    }

    private void routeValidation(Headers headers, UUID shippingServiceId, List<ShipmentRouteSaveDto> routes){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Map<String, Object> operationCountry = countryUtil.getSelectionByCountryId(headers, headers.getCurrentBranch().getCountry().getCountryId(), false);

        List<ShippingServiceMethod> shippingServiceMethods = shippingServiceMethodRepository.findByShippingServiceId(shippingServiceId);

        List<UUID> shippingMethodIds = !shippingServiceMethods.isEmpty() ? shippingServiceMethods.stream().map(ShippingServiceMethod::getShippingMethod).map(ShippingMethod::getShippingMethodId).toList() : new ArrayList<>();

        AgentContactInfo agentContactInfo;

        if (!routes.isEmpty()) {

            int index = 0;

            for (ShipmentRouteSaveDto route : routes) {


                if (shippingServiceId == null){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPPING_SERVICE_ID_REQUIRED");
                    break;
                }

                if (route.shippingMethodId() != null){

                    ShippingMethod shippingMethod = shippingMethodRepository.findByShippingMethodId(route.shippingMethodId());

                    // DOMESTIC
                    if (shippingMethod != null && Objects.equals(shippingMethod.getShippingMethodCode(), "DOM")){

                        if (!route.originCountryId().equals(headers.getCurrentBranch().getCountry().getCountryId()) || !route.destinationCountryId().equals(headers.getCurrentBranch().getCountry().getCountryId())){
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ORIGIN_DESTINATION_COUNTRY_MUST_BE_IN") + " " + operationCountry.get("countryTitle") + " :(Route: " + (index + 1) + ").";;
                            break;
                        }
                    }
                }


                agentContactInfo = agentContactInfoRepository.findByAgent(route.agentId(),shippingServiceId);

                boolean agentSupportsService = agentContactInfo != null && agentContactInfo.getShippingService() != null && agentContactInfo.getShippingService().getShippingServiceId().equals(shippingServiceId);

                if (!agentSupportsService) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "AGENT_DOES_NOT_SUPPORT_THIS_SHIPPING_SERVICE") + " :(Route: " + (index + 1) + ").";
                    break;
                }

                if (Strings.isNotBlank(route.hblNumber())) {

                    ShipmentRoute shipmentRoute;
                    if (route.shipmentRouteId() == null) {
                        shipmentRoute = shipmentRouteRepository.findByHBLNumber(route.hblNumber());
                    } else {
                        shipmentRoute = shipmentRouteRepository.findByHBLNumber(route.hblNumber(), route.shipmentRouteId());
                    }
                    if (shipmentRoute != null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "HBL_NUMBER_ALREADY_EXIST") + " :(Route: " + (index + 1) + ").";

                        break;
                    }
                }

                if (!shippingMethodIds.contains(route.shippingMethodId())) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "INVALID_SHIPPING_METHOD");
                    break;
                }

                if ((route.etdAt() != null && route.etaAt() != null) && route.etdAt().isAfter(route.etaAt())) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ETD_MUST_BE_LESS_THAN_ETA") + " :(Route: " + (index + 1) + ")";
                    break;
                }

                if (index > 0){
                    for (int i = index - 1; i >= 0 ; i--) {
                        if ((route.etdAt() != null && routes.get(i).etaAt() != null) && route.etdAt().isBefore(routes.get(i).etaAt())) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ETD_MUST_BE_GREATER_THAN_ETA") + " :(Route: " + (index + 1) + " & Route: " + (i + 1) + ")";
                            break;
                        }
                    }
                }

                if (errStatus) {
                    break;
                }

                index++;
            }
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }

    private void originDestinationValidation(Headers headers, UUID shippingServiceId, UUID originCountryId, UUID destinationCountryId, UUID placeOfReceiptCountryId, UUID loadingSiteId, UUID dischargeSizeId, UUID placeOfDeliveryCountryId){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (shippingServiceId != null) {

            ShippingService shippingService = shippingServiceRepository.findByShippingServiceIdActive(shippingServiceId);
            Branch currentBranch = headers.getCurrentBranch();
            Map<String, Object> operationCountry = countryUtil.getSelectionByCountryId(headers, currentBranch.getCountry().getCountryId(), false);

            if (shippingService != null) {

//                if(shippingService.getServiceStatus() != 3 && originCountryId != null && originCountryId.equals(destinationCountryId)){
//                    errStatus = true;
//                    errCode = HttpStatus.BAD_REQUEST;
//                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ORIGIN_DESTINATION_MUST_BE_DIFFERENT");
//                }

                if (!errStatus) {

                    // IMPORT
//                    if (shippingService.getServiceStatus() == 1) {
//                        if (destinationCountryId != null) {
//                            if (!currentBranch.getCountry().getCountryId().equals(destinationCountryId)) {
//                                errStatus = true;
//                                errCode = HttpStatus.BAD_REQUEST;
//                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DESTINATION_COUNTRY_MUST_BE_IN") + " " + operationCountry.get("countryTitle");
//                            }
//                        }
//                    }

                    // EXPORT
//                    else if (shippingService.getServiceStatus() == 2) {
//                        if (originCountryId != null) {
//                            if (!currentBranch.getCountry().getCountryId().equals(originCountryId)) {
//                                errStatus = true;
//                                errCode = HttpStatus.BAD_REQUEST;
//                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ORIGIN_COUNTRY_MUST_BE_IN") + " " + operationCountry.get("countryTitle");
//                            }
//                        }
//                    }

                    // DOMESTIC
//                    else if (shippingService.getServiceStatus() == 3) {
//                        if (originCountryId != null) {
//                            if (!currentBranch.getCountry().getCountryId().equals(originCountryId) || !currentBranch.getCountry().getCountryId().equals(destinationCountryId)) {
//                                errStatus = true;
//                                errCode = HttpStatus.BAD_REQUEST;
//                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ORIGIN_DESTINATION_COUNTRY_MUST_BE_IN") + " " + operationCountry.get("countryTitle");
//                            }
//                        }
//                    }


                    if (!errStatus) {

                        if (originCountryId != null) {

                            Map<String, Object> originCountry = countryUtil.getSelectionByCountryId(headers, originCountryId, false);

                            if (originCountry != null) {

                                if (placeOfReceiptCountryId != null && !placeOfReceiptCountryId.equals(originCountryId)) {
                                    errStatus = true;
                                    errCode = HttpStatus.BAD_REQUEST;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PLACE_OF_RECEIPT_COUNTRY_MUST_BE_IN") + " " + originCountry.get("countryTitle");
                                }

                                if (!errStatus && loadingSiteId != null) {

                                    Site loadingSite = siteRepository.findBySiteId(loadingSiteId);

                                    if (loadingSite != null && !loadingSite.getCountry().getCountryId().equals(originCountryId)) {
                                        errStatus = true;
                                        errCode = HttpStatus.BAD_REQUEST;
                                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "LOADING_SITE_COUNTRY_MUST_BE_IN") + " " + originCountry.get("countryTitle");
                                    }
                                }

                            }

                            if (!errStatus && destinationCountryId != null) {

                                Map<String, Object> destinationCountry = countryUtil.getSelectionByCountryId(headers, destinationCountryId, false);

                                if (destinationCountry != null) {

                                    if (dischargeSizeId != null) {

                                        Site dischageSite = siteRepository.findBySiteId(dischargeSizeId);

                                        if (dischageSite != null && !dischageSite.getCountry().getCountryId().equals(destinationCountryId)) {
                                            errStatus = true;
                                            errCode = HttpStatus.BAD_REQUEST;
                                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DISCHARGE_SITE_COUNTRY_MUST_BE_IN") + " " + destinationCountry.get("countryTitle");
                                        }

                                        if (!errStatus && placeOfDeliveryCountryId != null && !placeOfDeliveryCountryId.equals(destinationCountryId)) {
                                            errStatus = true;
                                            errCode = HttpStatus.BAD_REQUEST;
                                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PLACE_OF_DELIVERY_COUNTRY_MUST_BE_IN") + " " + destinationCountry.get("countryTitle");
                                        }
                                    }
                                }
                            }

                        }
                    }
                }
            }
            else {
                errStatus = true;
                errCode = HttpStatus.NOT_FOUND;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPPING_SERVICE_ID_NOT_FOUND");
            }

        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ShipmentFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        filter.put("mblNumbers", filterDto != null && filterDto.mblNumbers() != null ? filterDto.mblNumbers() : new ArrayList<>());
        filter.put("hblNumbers", filterDto != null && filterDto.hblNumbers() != null ? filterDto.hblNumbers() : new ArrayList<>());
        filter.put("jobNumbers", filterDto != null && filterDto.jobNumbers() != null ? filterDto.jobNumbers() : new ArrayList<>());
        filter.put("blCodes", filterDto != null && filterDto.blCodes() != null ? filterDto.blCodes() : new ArrayList<>());
        filter.put("customerIds", filterDto != null && filterDto.customerIds() != null ? filterDto.customerIds() : new ArrayList<>());
        filter.put("finalDestinationAgentIds", filterDto != null && filterDto.finalDestinationAgentIds() != null ? filterDto.finalDestinationAgentIds() : new ArrayList<>());
        filter.put("shippingServiceIds", filterDto != null && filterDto.shippingServiceIds() != null ? filterDto.shippingServiceIds() : new ArrayList<>());

        filter.put("createdFromAt", filterDto != null && filterDto.createdFromAt() != null ? filterDto.createdFromAt() : null);
        filter.put("createdToAt", filterDto != null && filterDto.createdToAt() != null ? filterDto.createdToAt() : null);

//        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
//        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 501) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    public Map<String, Object> generateShipmentStatementAmountListingFilter(Headers headers, ShipmentStatementAmountFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();

        filter.put("shipmentId", filterDto != null && filterDto.shipmentId() != null ? filterDto.shipmentId() : null);

        return filter;
    }

    public Map<String, Object> generateCustomerShipmentBillFilter(Headers headers, CustomerShipmentBillFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();

        filter.put("shipmentId", filterDto != null ? filterDto.shipmentId() : null);
        filter.put("shipmentRouteIds", filterDto != null && filterDto.shipmentRouteIds() != null ? filterDto.shipmentRouteIds() : new ArrayList<>());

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

                        case "customer":
                            fields.add("csm.customer_id");
                            fields.add("csm.account_number");
                            fields.add("csm.username");
                            fields.add("csm.customer_name");
                            fields.add("csm.full_name");
                            break;

                        case "finalDestinationAgent":
                            fields.add("agn.agent_id");
                            fields.add("agn.agent_code");
                            fields.add("agn.agent_name");
                            break;

                        case "shippingService":
                            fields.add("ssv.shipping_service_id");
                            fields.add("ssv.shipping_service_code");
                            fields.add("COALESCE(ssvt.shipping_service_title, ssv.shipping_service_title) as shipping_service_title_lang");
                            break;

                        case "shippingTerm":
                            fields.add("shptm.shipping_term_id");
                            fields.add("shptm.shipping_term_code");
                            fields.add("shptm.shipping_term_title");

                            fields.add("sts.shipping_term_status_id");
                            fields.add("sts.shipping_term_status_code");
                            fields.add("sts.shipping_term_status_title");
                            break;

                        case "incoterm":
                            fields.add("ico.incoterm_id");
                            fields.add("ico.incoterm_code");
                            fields.add("ico.incoterm_title");
                            break;

                        case "shipper":
                            fields.add("shp.shipper");
                            break;

                        case "checkPoint":
                            fields.add("chp.check_point_id");
                            fields.add("chp.check_point_code");
                            fields.add("chp.check_point_id");
                            fields.add("COALESCE(chpt.check_point_title, chp.check_point_title) as check_point_title_lang");
                            break;

                        case "shipperLocation":
                            fields.add("(spctr.country_id) as spctr_shipper_country_id");
                            fields.add("(spctr.country_code) as spctr_shipper_country_code");
                            fields.add("COALESCE(spctrt.country_title, spctr.country_title) as spctr_shipper_country_title_lang");

                            fields.add("(spprv.province_id) as spprv_shipper_province_id");
                            fields.add("(spprv.province_code) as spprv_shipper_province_code");
                            fields.add("COALESCE(spprvt.province_title, spprv.province_title) as spprv_shipper_province_title_lang");

                            fields.add("(spdst.district_id) as spdst_shipper_district_id");
                            fields.add("(spdst.district_code) as spdst_shipper_district_code");
                            fields.add("COALESCE(spdstt.district_title, spdst.district_title) as spdst_shipper_district_title_lang");

                            fields.add("(spcom.commune_id) as spcom_shipper_commune_id");
                            fields.add("(spcom.commune_code) as spcom_shipper_commune_code");
                            fields.add("COALESCE(spcomt.commune_title, spcom.commune_title) as spcom_shipper_commune_title_lang");

                            fields.add("(spvlg.village_id) as spvlg_shipper_village_id");
                            fields.add("(spvlg.village_code) as spvlg_shipper_village_code");
                            fields.add("COALESCE(spvlgt.village_title, spvlg.village_title) as spvlg_shipper_village_title_lang");
                            break;

                        case "consignee":
                            fields.add("shp.consignee");
                            break;

                        case "consigneeLocation":
                            fields.add("(cnctr.country_id) as cnctr_consignee_country_id");
                            fields.add("(cnctr.country_code) as cnctr_consignee_country_code");
                            fields.add("COALESCE(cnctrt.country_title, cnctr.country_title) as cnctr_consignee_country_title_lang");

                            fields.add("(cnprv.province_id) as cnprv_consignee_province_id");
                            fields.add("(cnprv.province_code) as cnprv_consignee_province_code");
                            fields.add("COALESCE(cnprvt.province_title, cnprv.province_title) as cnprv_consignee_province_title_lang");

                            fields.add("(cndst.district_id) as cndst_consignee_district_id");
                            fields.add("(cndst.district_code) as cndst_consignee_district_code");
                            fields.add("COALESCE(cndstt.district_title, cndst.district_title) as cndst_consignee_district_title_lang");

                            fields.add("(cncom.commune_id) as cncom_consignee_commune_id");
                            fields.add("(cncom.commune_code) as cncom_consignee_commune_code");
                            fields.add("COALESCE(cncomt.commune_title, cncom.commune_title) as cncom_consignee_commune_title_lang");

                            fields.add("(cnvlg.village_id) as cnvlg_consignee_village_id");
                            fields.add("(cnvlg.village_code) as cnvlg_consignee_village_code");
                            fields.add("COALESCE(cnvlgt.village_title, cnvlg.village_title) as cnvlg_consignee_village_title_lang");
                            break;


                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when shp.active_at <= now() and (shp.expire_at > now() or shp.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("shp.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(shp.created_by) as shp_created_by");
                            fields.add("(shpcrb.username) as shp_created_by_username");
                            fields.add("(shpcrb.full_name) as shp_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((shp.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as shp_created_at");
                            }
                            else {
                                fields.add("(shp.created_at) as shp_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(shp.created_by) as shp_created_by");
                            fields.add("(shpcrb.username) as shp_created_by_username");
                            fields.add("(shpcrb.full_name) as shp_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((shp.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as shp_created_at");
                            }
                            else {
                                fields.add("(shp.created_at) as shp_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(shp.updated_by) as shp_updated_by");
                            fields.add("(shpupb.username) as shp_updated_by_username");
                            fields.add("(shpupb.full_name) as shp_updated_by_full_name");
                            fields.add("(shp.updated_at) as shp_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(shp.updated_by) as shp_updated_by");
                            fields.add("(shpupb.username) as shp_updated_by_username");
                            fields.add("(shpupb.full_name) as shp_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(shp.updated_at) as shp_updated_at");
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

                    case "createdBy":
                        sort.put("field", "shp.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "shp.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "shp.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "shp.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }

    public Map<String, Object> getSelectionByShipmentId(Headers headers, UUID shipmentId, Boolean isCheckedExist) {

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

    public Shipment shipmentCreateDtoToShipment(ShipmentCreateDto createDto){

        Shipment shipment = shipmentMapStruct.shipmentCreateDtoToShipment(createDto);

        if (createDto.customerId() == null) {
            shipment.setCustomer(null);
        }
        if (createDto.shippingServiceId() == null) {
            shipment.setShippingService(null);
        }
        if (createDto.shippingTermStatusId() == null) {
            shipment.setShippingTermStatus(null);
        }
        if (createDto.incotermId() == null) {
            shipment.setIncoterm(null);
        }

        if (createDto.shipperCountryId() == null) {
            shipment.setShipperCountry(null);
        }
        if (createDto.shipperProvinceId() == null) {
            shipment.setShipperProvince(null);
        }
        if (createDto.shipperDistrictId() == null) {
            shipment.setShipperDistrict(null);
        }
        if (createDto.shipperCommuneId() == null) {
            shipment.setShipperCommune(null);
        }
        if (createDto.shipperVillageId() == null) {
            shipment.setShipperVillage(null);
        }

        if (createDto.consigneeCountryId() == null) {
            shipment.setConsigneeCountry(null);
        }
        if (createDto.consigneeProvinceId() == null) {
            shipment.setConsigneeProvince(null);
        }
        if (createDto.consigneeDistrictId() == null) {
            shipment.setConsigneeDistrict(null);
        }
        if (createDto.consigneeCommuneId() == null) {
            shipment.setConsigneeCommune(null);
        }
        if (createDto.consigneeVillageId() == null) {
            shipment.setConsigneeVillage(null);
        }

        if (createDto.placeOfReceiptCountryId() == null) {
            shipment.setPlaceOfReceiptCountry(null);
        }
        if (createDto.placeOfReceiptProvinceId() == null) {
            shipment.setPlaceOfReceiptProvince(null);
        }
        if (createDto.placeOfReceiptDistrictId() == null) {
            shipment.setPlaceOfReceiptDistrict(null);
        }
        if (createDto.placeOfReceiptCommuneId() == null) {
            shipment.setPlaceOfReceiptCommune(null);
        }
        if (createDto.placeOfReceiptVillageId() == null) {
            shipment.setPlaceOfReceiptVillage(null);
        }

        if (createDto.loadingSiteId() == null) {
            shipment.setLoadingSite(null);
        }
        if (createDto.dischargeSiteId() == null) {
            shipment.setDischargeSite(null);
        }

        if (createDto.placeOfDeliveryCountryId() == null) {
            shipment.setPlaceOfDeliveryCountry(null);
        }
        if (createDto.placeOfDeliveryProvinceId() == null) {
            shipment.setPlaceOfDeliveryProvince(null);
        }
        if (createDto.placeOfDeliveryDistrictId() == null) {
            shipment.setPlaceOfDeliveryDistrict(null);
        }
        if (createDto.placeOfDeliveryCommuneId() == null) {
            shipment.setPlaceOfDeliveryCommune(null);
        }
        if (createDto.placeOfDeliveryVillageId() == null) {
            shipment.setPlaceOfDeliveryVillage(null);
        }

        if (createDto.uomId() == null) {
            shipment.setUom(null);
        }
        if (createDto.freightCurrencyId() == null) {
            shipment.setFreightCurrency(null);
        }
        if (createDto.companyPaymentMethodId() == null) {
            shipment.setCompanyPaymentMethod(null);
        }

        if(!createDto.shipmentContainers().isEmpty()){
            for (ShipmentContainer shipmentContainer : shipment.getShipmentContainers()){

                if (shipmentContainer.getContainerSize().getContainerSizeId() == null){
                    shipmentContainer.setContainerSize(null);
                }

                if(!shipmentContainer.getShipmentItems().isEmpty()){
                    for (ShipmentContainerDetail shipmentItem : shipmentContainer.getShipmentItems()){
                        if (shipmentItem.getCommodity().getCommodityId() == null){
                            shipmentItem.setCommodity(null);
                        }
                    }
                }
            }
        }

        if (createDto.shipmentRoutes() != null && !createDto.shipmentRoutes().isEmpty()){

            for (ShipmentRoute shipmentRoute : shipment.getShipmentRoutes()) {

                if (shipmentRoute.getShipment().getShipmentId() == null){
                    shipmentRoute.setShipment(null);
                }
                if (shipmentRoute.getAgent().getAgentId() == null){
                    shipmentRoute.setAgent(null);
                }

                if (shipmentRoute.getOriginCountry().getCountryId() == null){
                    shipmentRoute.setOriginCountry(null);
                }
                if (shipmentRoute.getOriginProvince().getProvinceId() == null){
                    shipmentRoute.setOriginProvince(null);
                }
                if (shipmentRoute.getOriginDistrict().getDistrictId() == null){
                    shipmentRoute.setOriginDistrict(null);
                }
                if (shipmentRoute.getOriginCommune().getCommuneId() == null){
                    shipmentRoute.setOriginCommune(null);
                }
                if (shipmentRoute.getOriginVillage().getVillageId() == null){
                    shipmentRoute.setOriginVillage(null);
                }

                if (shipmentRoute.getDestinationCountry().getCountryId() == null){
                    shipmentRoute.setDestinationCountry(null);
                }
                if (shipmentRoute.getDestinationProvince().getProvinceId() == null){
                    shipmentRoute.setDestinationProvince(null);
                }
                if (shipmentRoute.getDestinationDistrict().getDistrictId() == null){
                    shipmentRoute.setDestinationDistrict(null);
                }
                if (shipmentRoute.getDestinationCommune().getCommuneId() == null){
                    shipmentRoute.setDestinationCommune(null);
                }
                if (shipmentRoute.getDestinationVillage().getVillageId() == null){
                    shipmentRoute.setDestinationVillage(null);
                }

                if (shipmentRoute.getShippingMethod().getShippingMethodId() == null){
                    shipmentRoute.setShippingMethod(null);
                }
            }
        }

        return shipment;
    }

    public Shipment shipmentUpdateDtoToShipment(ShipmentUpdateDto updateDto){

        Shipment shipment = shipmentMapStruct.shipmentUpdateDtoToShipment(updateDto);

        if (updateDto.customerId() == null) {
            shipment.setCustomer(null);
        }
        if (updateDto.shippingServiceId() == null) {
            shipment.setShippingService(null);
        }
        if (updateDto.shippingTermStatusId() == null) {
            shipment.setShippingTermStatus(null);
        }
        if (updateDto.incotermId() == null) {
            shipment.setIncoterm(null);
        }

        if (updateDto.shipperCountryId() == null) {
            shipment.setShipperCountry(null);
        }
        if (updateDto.shipperProvinceId() == null) {
            shipment.setShipperProvince(null);
        }
        if (updateDto.shipperDistrictId() == null) {
            shipment.setShipperDistrict(null);
        }
        if (updateDto.shipperCommuneId() == null) {
            shipment.setShipperCommune(null);
        }
        if (updateDto.shipperVillageId() == null) {
            shipment.setShipperVillage(null);
        }

        if (updateDto.consigneeCountryId() == null) {
            shipment.setConsigneeCountry(null);
        }
        if (updateDto.consigneeProvinceId() == null) {
            shipment.setConsigneeProvince(null);
        }
        if (updateDto.consigneeDistrictId() == null) {
            shipment.setConsigneeDistrict(null);
        }
        if (updateDto.consigneeCommuneId() == null) {
            shipment.setConsigneeCommune(null);
        }
        if (updateDto.consigneeVillageId() == null) {
            shipment.setConsigneeVillage(null);
        }

        if (updateDto.placeOfReceiptCountryId() == null) {
            shipment.setPlaceOfReceiptCountry(null);
        }
        if (updateDto.placeOfReceiptProvinceId() == null) {
            shipment.setPlaceOfReceiptProvince(null);
        }
        if (updateDto.placeOfReceiptDistrictId() == null) {
            shipment.setPlaceOfReceiptDistrict(null);
        }
        if (updateDto.placeOfReceiptCommuneId() == null) {
            shipment.setPlaceOfReceiptCommune(null);
        }
        if (updateDto.placeOfReceiptVillageId() == null) {
            shipment.setPlaceOfReceiptVillage(null);
        }

        if (updateDto.loadingSiteId() == null) {
            shipment.setLoadingSite(null);
        }
        if (updateDto.dischargeSiteId() == null) {
            shipment.setDischargeSite(null);
        }

        if (updateDto.placeOfDeliveryCountryId() == null) {
            shipment.setPlaceOfDeliveryCountry(null);
        }
        if (updateDto.placeOfDeliveryProvinceId() == null) {
            shipment.setPlaceOfDeliveryProvince(null);
        }
        if (updateDto.placeOfDeliveryDistrictId() == null) {
            shipment.setPlaceOfDeliveryDistrict(null);
        }
        if (updateDto.placeOfDeliveryCommuneId() == null) {
            shipment.setPlaceOfDeliveryCommune(null);
        }
        if (updateDto.placeOfDeliveryVillageId() == null) {
            shipment.setPlaceOfDeliveryVillage(null);
        }

        if (updateDto.uomId() == null) {
            shipment.setUom(null);
        }
        if (updateDto.freightCurrencyId() == null) {
            shipment.setFreightCurrency(null);
        }
        if (updateDto.companyPaymentMethodId() == null) {
            shipment.setCompanyPaymentMethod(null);
        }

        if(!updateDto.shipmentContainers().isEmpty()){
            for (ShipmentContainer shipmentContainer : shipment.getShipmentContainers()){

                if (shipmentContainer.getContainerSize().getContainerSizeId() == null){
                    shipmentContainer.setContainerSize(null);
                }

                if(!shipmentContainer.getShipmentItems().isEmpty()){
                    for (ShipmentContainerDetail shipmentItem : shipmentContainer.getShipmentItems()){
                        if (shipmentItem.getCommodity().getCommodityId() == null){
                            shipmentItem.setCommodity(null);
                        }
                    }
                }
            }
        }

        if (updateDto.shipmentRoutes() != null && !updateDto.shipmentRoutes().isEmpty()){

            for (ShipmentRoute shipmentRoute : shipment.getShipmentRoutes()) {

                if (shipmentRoute.getShipment().getShipmentId() == null){
                    shipmentRoute.setShipment(null);
                }
                if (shipmentRoute.getAgent().getAgentId() == null){
                    shipmentRoute.setAgent(null);
                }

                if (shipmentRoute.getOriginCountry().getCountryId() == null){
                    shipmentRoute.setOriginCountry(null);
                }
                if (shipmentRoute.getOriginProvince().getProvinceId() == null){
                    shipmentRoute.setOriginProvince(null);
                }
                if (shipmentRoute.getOriginDistrict().getDistrictId() == null){
                    shipmentRoute.setOriginDistrict(null);
                }
                if (shipmentRoute.getOriginCommune().getCommuneId() == null){
                    shipmentRoute.setOriginCommune(null);
                }
                if (shipmentRoute.getOriginVillage().getVillageId() == null){
                    shipmentRoute.setOriginVillage(null);
                }

                if (shipmentRoute.getDestinationCountry().getCountryId() == null){
                    shipmentRoute.setDestinationCountry(null);
                }
                if (shipmentRoute.getDestinationProvince().getProvinceId() == null){
                    shipmentRoute.setDestinationProvince(null);
                }
                if (shipmentRoute.getDestinationDistrict().getDistrictId() == null){
                    shipmentRoute.setDestinationDistrict(null);
                }
                if (shipmentRoute.getDestinationCommune().getCommuneId() == null){
                    shipmentRoute.setDestinationCommune(null);
                }
                if (shipmentRoute.getDestinationVillage().getVillageId() == null){
                    shipmentRoute.setDestinationVillage(null);
                }

                if (shipmentRoute.getShippingMethod().getShippingMethodId() == null){
                    shipmentRoute.setShippingMethod(null);
                }
            }
        }

        return shipment;
    }

    public Shipment issuedShipmentBillCreateDtoToShipment(IssuedShipmentBillCreateDto createDto){

        return shipmentMapStruct.issuedShipmentBillCreateDtoToShipment(createDto);
    }

    public Shipment shipmentAuthorizationDtoToShipment(ShipmentAuthorizationDto authorizationDto){

        return shipmentMapStruct.shipmentAuthorizationDtoToShipment(authorizationDto);
    }

    public Shipment shipmentStatementAmountCreateDtoToShipment(ShipmentStatementAmountCreateDto createDto){

        Shipment shipment = shipmentMapStruct.shipmentStatementAmountCreateDtoToShipment(createDto);

        if (createDto.quoteId() == null){
            shipment.setQuote(null);
            shipment.setMasterQuote(null);
        }
        else {
            Quote quote = quoteRepository.findByQuoteIdActive(createDto.quoteId());
            if (quote != null){
                shipment.setMasterQuote(quote.getMasterQuote());
            }
        }

        if (createDto.shipmentItemCharges() != null && !createDto.shipmentItemCharges().isEmpty()){

            for (ShipmentItemCharge shipmentItemCharge : shipment.getShipmentItemCharges()) {

                if (shipmentItemCharge.getQuote().getQuoteId() == null){
                    shipmentItemCharge.setQuote(null);
                }

                if (shipmentItemCharge.getCompanyPaymentMethod().getCompanyPaymentMethodId() == null){
                    shipmentItemCharge.setCompanyPaymentMethod(null);
                }

                if (shipmentItemCharge.getChargeableOption().getChargeableOptionId() == null){
                    shipmentItemCharge.setChargeableOption(null);
                }

                if (shipmentItemCharge.getItemChargeType().getItemChargeTypeId() == null){
                    shipmentItemCharge.setItemChargeType(null);
                }

                shipmentItemCharge.setVatRate(shipmentItemCharge.getVatRate() != null ? shipmentItemCharge.getVatRate() : 0);
                shipmentItemCharge.setQuantity(shipmentItemCharge.getQuantity() != null ? shipmentItemCharge.getQuantity() : 0);
                shipmentItemCharge.setAmount(shipmentItemCharge.getAmount() != null ? shipmentItemCharge.getAmount() : 0);

            }
        }

        if (createDto.shipmentReimbursementItemCharges() != null && !createDto.shipmentReimbursementItemCharges().isEmpty()){

            for (ShipmentReimbursementItemCharge shipmentReimbursementItemCharge : shipment.getShipmentReimbursementItemCharges()) {

                if (shipmentReimbursementItemCharge.getQuote().getQuoteId() == null){
                    shipmentReimbursementItemCharge.setQuote(null);
                }

                if (shipmentReimbursementItemCharge.getCompanyPaymentMethod().getCompanyPaymentMethodId() == null){
                    shipmentReimbursementItemCharge.setCompanyPaymentMethod(null);
                }

                if (shipmentReimbursementItemCharge.getChargeableOption().getChargeableOptionId() == null){
                    shipmentReimbursementItemCharge.setChargeableOption(null);
                }

                if (shipmentReimbursementItemCharge.getItemChargeType().getItemChargeTypeId() == null){
                    shipmentReimbursementItemCharge.setItemChargeType(null);
                }

                shipmentReimbursementItemCharge.setVatRate(shipmentReimbursementItemCharge.getVatRate() != null ? shipmentReimbursementItemCharge.getVatRate() : 0);
                shipmentReimbursementItemCharge.setQuantity(shipmentReimbursementItemCharge.getQuantity() != null ? shipmentReimbursementItemCharge.getQuantity() : 0);
                shipmentReimbursementItemCharge.setAmount(shipmentReimbursementItemCharge.getAmount() != null ? shipmentReimbursementItemCharge.getAmount() : 0);

            }
        }

        return shipment;
    }

    public void createValidation(Headers headers, ShipmentCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Shipment shipment;

        shipment = shipmentRepository.findByHblNumber(createDto.hblNumber());

        if (shipment != null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "HBL_NUMBER_ALREADY_EXIST");
        }


        if (!errStatus){

            shipment = shipmentRepository.findByBLCode(createDto.blCode());

            if (shipment != null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "BL_CODE_ALREADY_EXIST");
            }
        }

        if (!errStatus){

            originDestinationValidation(headers, createDto.shippingServiceId(), createDto.shipperCountryId(), createDto.consigneeCountryId(), createDto.placeOfReceiptCountryId(), createDto.loadingSiteId(), createDto.dischargeSiteId(), createDto.placeOfDeliveryCountryId());

        }

        if (!errStatus && createDto.uomId() == null && !createDto.shipmentContainers().isEmpty()){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "UOM_ID_REQUIRED");
        }

        if (!errStatus){

            if (createDto.shipmentContainers() != null && !createDto.shipmentContainers().isEmpty()) {

                for (ShipmentContainerSaveDto containerSaveDto : createDto.shipmentContainers()) {

                    if (!errStatus && containerSaveDto.containerNumber() == null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTAINER_NUMBER_REQUIRED");

                        break;
                    }

                    if (!errStatus) {
                        for (ShipmentContainerDetailSaveDto shipmentItem : containerSaveDto.shipmentItems()) {
                            if (shipmentItem.dimensionLength() != null || shipmentItem.dimensionWidth() != null || shipmentItem.dimensionHeight() != null) {
                                if (shipmentItem.dimensionLength() == null) {
                                    errStatus = true;
                                    errCode = HttpStatus.BAD_REQUEST;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DIMENSION_LENGTH_REQUIRED");
                                    break;
                                }
                                if (shipmentItem.dimensionWidth() == null) {
                                    errStatus = true;
                                    errCode = HttpStatus.BAD_REQUEST;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DIMENSION_WIDTH_REQUIRED");
                                    break;
                                }
                                if (shipmentItem.dimensionHeight() == null) {
                                    errStatus = true;
                                    errCode = HttpStatus.BAD_REQUEST;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DIMENSION_HEIGHT_REQUIRED");
                                    break;
                                }
                            }
                        }
                    }

                }
            }
        }

        if (!errStatus && (createDto.shipmentRoutes() != null && !createDto.shipmentRoutes().isEmpty())) {
            routeValidation(headers, createDto.shippingServiceId(), createDto.shipmentRoutes());
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public void updateValidation(Headers headers, ShipmentUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (updateDto.shipmentId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPMENT_ID_REQUIRED");
        }

        if (!errStatus) {

            Shipment shipment;

            shipment = shipmentRepository.findByShipmentId(updateDto.shipmentId());
            if (shipment == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPMENT_ID_NOT_FOUND");
            }
            else {

                if (shipment.getShipmentClosedStatus() != null && shipment.getShipmentClosedStatus() == 1){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "OPERATION_CLOSED");
                }

                if (!errStatus && shipment.getFreightCurrency() != null && !shipment.getFreightCurrency().getCurrencyId().equals(updateDto.freightCurrencyId()) && !shipment.getShipmentItemCharges().isEmpty()) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CURRENCY_CANNOT_BE_CHANGED");
                }

                Shipment shipmentCheck;
                shipmentCheck = shipmentRepository.findByMblNumber(updateDto.mblNumber(), shipment.getShipmentId());


                if (!errStatus){

                    shipmentCheck = shipmentRepository.findByHblNumber(updateDto.hblNumber(), shipment.getShipmentId());

                    if (shipmentCheck != null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "HBL_NUMBER_ALREADY_EXIST");
                    }
                }

                if (!errStatus){

                    shipmentCheck = shipmentRepository.findByBLCode(updateDto.blCode(), shipment.getShipmentId());

                    if (shipmentCheck != null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "BL_CODE_ALREADY_EXIST");
                    }
                }

            }

            if (!errStatus){

                originDestinationValidation(headers, updateDto.shippingServiceId(), updateDto.shipperCountryId(), updateDto.consigneeCountryId(), updateDto.placeOfReceiptCountryId(), updateDto.loadingSiteId(), updateDto.dischargeSiteId(), updateDto.placeOfDeliveryCountryId());

            }

            if (!errStatus && updateDto.uomId() == null && updateDto.shipmentContainers() != null && !updateDto.shipmentContainers().isEmpty()){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "UOM_ID_REQUIRED");
            }

            if (!errStatus) {

                if (updateDto.shipmentContainers() != null && !updateDto.shipmentContainers().isEmpty()) {
                    for (ShipmentContainerSaveDto containerSaveDto : updateDto.shipmentContainers()) {

                        if (!errStatus && containerSaveDto.containerNumber() == null) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTAINER_NUMBER_REQUIRED");

                            break;
                        }

                        if (!errStatus) {
                            for (ShipmentContainerDetailSaveDto shipmentItem : containerSaveDto.shipmentItems()) {
                                if (shipmentItem.dimensionLength() != null || shipmentItem.dimensionWidth() != null || shipmentItem.dimensionHeight() != null) {
                                    if (shipmentItem.dimensionLength() == null) {
                                        errStatus = true;
                                        errCode = HttpStatus.BAD_REQUEST;
                                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DIMENSION_LENGTH_REQUIRED");
                                        break;
                                    }
                                    if (shipmentItem.dimensionWidth() == null) {
                                        errStatus = true;
                                        errCode = HttpStatus.BAD_REQUEST;
                                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DIMENSION_WIDTH_REQUIRED");
                                        break;
                                    }
                                    if (shipmentItem.dimensionHeight() == null) {
                                        errStatus = true;
                                        errCode = HttpStatus.BAD_REQUEST;
                                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DIMENSION_HEIGHT_REQUIRED");
                                        break;
                                    }
                                }
                            }
                        }

                    }
                }
            }
        }

        if (!errStatus && (updateDto.shipmentRoutes() != null && !updateDto.shipmentRoutes().isEmpty())) {
            routeValidation(headers, updateDto.shippingServiceId(), updateDto.shipmentRoutes());
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }

    public void createIssuedShipmentBillValidation(Headers headers, IssuedShipmentBillCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (createDto.shipmentId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPMENT_ID_REQUIRED");
        }

        if (!errStatus) {

            Shipment shipment;

            shipment = shipmentRepository.findByShipmentIdActive(createDto.shipmentId());

            if (shipment == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPMENT_ID_NOT_FOUND");
            }

            if (!errStatus && Strings.isBlank(shipment.getHblNumber())){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "HBL_NUMBER_REQUIRED");
            }
            if (!errStatus && shipment.getShippingService() == null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPPING_SERVICE_ID_REQUIRED");
            }
            if (!errStatus && shipment.getShippingTerm() == null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPPING_TERM_ID_REQUIRED");
            }
            if (!errStatus && shipment.getCustomer() == null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_REQUIRED");
            }
            if (!errStatus && (shipment.getShipperCountry() == null || shipment.getConsigneeCountry() == null)) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ORIGIN_DESTINATION_REQUIRED");
            }
            if (!errStatus && shipment.getPlaceOfReceiptCountry() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PLACE_OF_RECEIPT_REQUIRED");
            }
            if (!errStatus && shipment.getLoadingSite() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SITE_OF_LOADING_REQUIRED");
            }
            if (!errStatus && shipment.getDischargeSite() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SITE_OF_DISCHARGE_REQUIRED");
            }
            if (!errStatus && shipment.getPlaceOfDeliveryCountry() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PLACE_OF_DELIVERY_REQUIRED");
            }
            if (!errStatus && shipment.getFreightCurrency() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "FREIGHT_CURRENCY_ID_REQUIRED");
            }
            if (!errStatus && shipment.getCompanyPaymentMethod() == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PAYMENT_METHOD_ID_REQUIRED");
            }
            if (!errStatus && (shipment.getShipmentContainers() == null || shipment.getShipmentContainers().isEmpty())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTAINER_INFORMATION_REQUIRED");
            }
            if (!errStatus && (shipment.getShipmentRoutes() == null || shipment.getShipmentRoutes().isEmpty())) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ROUTE_INFORMATION_REQUIRED");
            }
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }

    public void shipmentAuthorizationValidation(Headers headers, ShipmentAuthorizationDto authorizationDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (authorizationDto.shipmentId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPMENT_ID_REQUIRED");
        }

        if (!errStatus &&  Strings.isBlank(authorizationDto.authorizationTo())) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "AUTHORIZATION_TO_REQUIRED");
        }

        if (!errStatus) {

            Shipment shipment;

            shipment = shipmentRepository.findByShipmentIdActive(authorizationDto.shipmentId());

            if (shipment == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPMENT_ID_NOT_FOUND");
            }

            if (!errStatus && (shipment.getIssuedBillStatus() == null || shipment.getIssuedBillStatus() == 0)) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ISSUED_SHIPMENT_REQUIRED");
            }
//            if (!errStatus && shipment.getServiceStatus() == null) {
//                errStatus = true;
//                errCode = HttpStatus.BAD_REQUEST;
//                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPPING_SERVICE_ID_REQUIRED");
//            }
//            if (!errStatus && shipment.getServiceStatus() != 1) {
//                errStatus = true;
//                errCode = HttpStatus.BAD_REQUEST;
//                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ALLOWED_ONLY_SHIPMENT_IMPORT");
//            }

        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }

    public void createShipmentStatementAmountValidation(Headers headers, ShipmentStatementAmountCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Shipment shipment = null;
        Quote quote = null;

        if (createDto.shipmentId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPMENT_ID_REQUIRED");
        }


        if (!errStatus && createDto.quoteId() != null) {

            quote = quoteRepository.findByQuoteIdActive(createDto.quoteId());

            if (quote == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_NOT_FOUND_OR_EXPIRED");
            }
//            if (!errStatus && (quote.getIssuedStatus() == null || quote.getIssuedStatus() == 0)) {
//                errStatus = true;
//                errCode = HttpStatus.BAD_REQUEST;
//                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_NOT_ISSUED");
//            }
//            if (!errStatus && (quote.getCustomerSignedStatus() == null || quote.getCustomerSignedStatus() == 0)) {
//                errStatus = true;
//                errCode = HttpStatus.BAD_REQUEST;
//                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_NOT_SIGNED");
//            }
        }

        if (!errStatus) {

            shipment = shipmentRepository.findByShipmentId(createDto.shipmentId());

            if (shipment == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPMENT_ID_NOT_FOUND");
            }
            else {

                if (shipment.getShipmentClosedStatus() != null && shipment.getShipmentClosedStatus() == 1){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "OPERATION_CLOSED");
                }

                if (!errStatus && shipment.getFreightCurrency() == null){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PLEASE_CHOOSE_CURRENCY");
                }
            }
        }

        if (!errStatus && createDto.shipmentItemCharges().isEmpty() && createDto.shipmentReimbursementItemCharges().isEmpty()){

            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRED_AT_LEAST_ONE_RECORD");

        }

        if (!errStatus) {

            int index = 1;
            for (ShipmentItemChargeSaveDto statement : createDto.shipmentItemCharges()){

                if (statement.quoteId() != null){
                    if (!statement.quoteId().equals(createDto.quoteId())){
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_NUMBER_NOT_MATCHED") + " (Invoice Statement: " + index + ")";
                        break;
                    }
                }

                if (shipment.getQuote() != null && statement.quoteId() != null){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ONCE_TIME_SHIPMENT_GENERATE_QUOTE") + " (Invoice Statement: " + index + ")";
                    break;
                }

                if (statement.itemChargeTypeId() == null) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "STATEMENT_TYPE_ID_REQUIRED");
                    break;
                }
                if (Strings.isBlank(statement.itemChargeTitle())) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "STATEMENT_TITLE_REQUIRED");
                    break;
                }
                if (statement.companyPaymentMethodId() == null) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_PAYMENT_METHOD_ID_REQUIRED");
                    break;
                }
                if (statement.quantity() == null || statement.quantity() <= 0) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUANTITY_REQUIRED");
                    break;
                }
                if (statement.amount() == null || statement.amount() <= 0) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "AMOUNT_REQUIRED");
                    break;
                }

                if (statement.quoteId() != null && !statement.quoteId().equals(createDto.quoteId())){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ALLOWED_ONLY_ONE_QUOTE_PER_OPERATION");
                    break;
                }

                index ++;
            }
        }

        if (!errStatus) {

            int index = 1;
            for (ShipmentReimbursementItemChargeSaveDto statement : createDto.shipmentReimbursementItemCharges()){

                if (statement.quoteId() != null){
                    if (!statement.quoteId().equals(createDto.quoteId())){
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_NUMBER_NOT_MATCHED") + " (Reimbursement Statement: " + index + ")";
                        break;
                    }
                }

                if (shipment.getQuote() != null && statement.quoteId() != null){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ONCE_TIME_SHIPMENT_GENERATE_QUOTE") + " (Reimbursement Statement: " + index + ")";
                    break;
                }

                if (statement.itemChargeTypeId() == null) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "STATEMENT_TYPE_ID_REQUIRED");
                    break;
                }
                if (Strings.isBlank(statement.itemChargeTitle())) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "STATEMENT_TITLE_REQUIRED");
                    break;
                }
                if (statement.companyPaymentMethodId() == null) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_PAYMENT_METHOD_ID_REQUIRED");
                    break;
                }
                if (statement.quantity() == null || statement.quantity() <= 0) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUANTITY_REQUIRED");
                    break;
                }
                if (statement.amount() == null || statement.amount() <= 0) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "AMOUNT_REQUIRED");
                    break;
                }
                if (statement.quoteId() != null && !statement.quoteId().equals(createDto.quoteId())){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ALLOWED_ONLY_ONE_QUOTE_PER_OPERATION");
                    break;
                }

                index ++;
            }
        }

        if (!errStatus && quote != null) {

            UUID shpCustomerId = shipment.getCustomer() != null ? shipment.getCustomer().getCustomerId() : null;
            UUID shpShippingServiceId = shipment.getShippingService() != null ? shipment.getShippingService().getShippingServiceId() : null;
            UUID shpShipperCountryId = shipment.getShipperCountry() != null ? shipment.getShipperCountry().getCountryId() : null;
            UUID shpConsigneeCountryId = shipment.getConsigneeCountry() != null ? shipment.getConsigneeCountry().getCountryId() : null;

            UUID qttCustomerId = quote.getCustomer() != null ? quote.getCustomer().getCustomerId() : null;
            UUID qttShippingServiceId = quote.getShippingService() != null ? quote.getShippingService().getShippingServiceId() : null;
            UUID qttOriginCountryId = quote.getOriginCountry() != null ? quote.getOriginCountry().getCountryId() : null;
            UUID qttDestinationCountryId = quote.getDestinationCountry() != null ? quote.getDestinationCountry().getCountryId() : null;

            if (shpCustomerId == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPMENT_CUSTOMER_REQUIRED");
            }
            if (!errStatus && shpShippingServiceId == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPPING_SERVICE_REQUIRED");
            }
            if (!errStatus && (shpShipperCountryId == null || shpConsigneeCountryId == null)) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPMENT_ORIGIN_DESTINATION_REQUIRED");
            }

            if (!errStatus && !shpCustomerId.equals(qttCustomerId)) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_NOT_MATCHED");
            }
            if (!errStatus && !shpShippingServiceId.equals(qttShippingServiceId)) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPPING_SERVICE_NOT_MATCHED");
            }
            if (!errStatus && (!shpShipperCountryId.equals(qttOriginCountryId) || !shpConsigneeCountryId.equals(qttDestinationCountryId))) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ORIGIN_DESTINATION_NOT_MATCHED");
            }

        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }

    public Shipment data(Headers headers, Shipment shipment, Integer updateStatus){

        Shipment data = null;

        ShippingService shippingService = (shipment.getShippingService() != null && shipment.getShippingService().getShippingServiceId() != null) ? shippingServiceRepository.findByShippingServiceIdActive(shipment.getShippingService().getShippingServiceId()) : null;
        ShippingTermStatus shippingTermStatus = (shipment.getShippingTermStatus() != null && shipment.getShippingTermStatus().getShippingTermStatusId() != null) ?  shippingTermStatusRepository.findByShippingTermStatusIdActive(shipment.getShippingTermStatus().getShippingTermStatusId()) : null;

        ShippingType shippingType = shippingService != null ? shippingTypeRepository.findByShippingTypeIdActive(shippingService.getShippingType().getShippingTypeId()) : null;

        if (updateStatus == 0){
            data = new Shipment();

            String jobNumber = null;

            if (shippingType != null && shippingType.getShippingTypeCode() != null){
                switch (shippingType.getShippingTypeCode()){
                    case "IMP":
                        jobNumber = dbUtil.generateSequence("JOB_IMP");
                        break;
                    case "EXP":
                        jobNumber = dbUtil.generateSequence("JOB_EXP");
                        break;
                    case "DOM":
                        jobNumber = dbUtil.generateSequence("JOB_DOM");
                        break;
                    default:
                        break;
                }
            }

            data.setJobNumber(jobNumber);


            data.setCompany(headers.getCompany());
            data.setSubCompany(headers.getSubCompany());
            data.setCompany(headers.getCompany());
            data.setBranch(headers.getOperatedBranch());
            data.setOperationBranch(headers.getCurrentBranch());

            data.setShipmentTrackingNumber(generateShipmentTrackingNumber());

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {
            data = shipmentRepository.findByShipmentId(shipment.getShipmentId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setLogisticService(shipment.getLogisticService());
        data.setMasterQuote(shipment.getMasterQuote());
        data.setQuote(shipment.getQuote());

        data.setMblNumber(shipment.getMblNumber().strAccept(20));
        data.setHblNumber(shipment.getHblNumber().strAccept(20));
        data.setBlCode(shipment.getBlCode().strAccept(20));
        data.setInvoicePackingNumber(shipment.getInvoicePackingNumber().strAccept(20));

        data.setCustomer(shipment.getCustomer());
        data.setShippingService(shippingService);
//        data.setServiceStatus(shippingService != null ? shippingService.getServiceStatus() : null);
        data.setShippingTerm(shipment.getShippingTerm());
        data.setShippingTerm(shippingTermStatus != null ? shippingTermStatus.getShippingTerm() : null);
        data.setShippingTermStatus(shippingTermStatus);
        data.setIncoterm(shipment.getIncoterm());

        data.setShipper(shipment.getShipper().strAccept(300));
        data.setShipperName(shipment.getShipperName().strAccept(100));
        data.setShipperPhoneNumber(shipment.getShipperPhoneNumber().strAccept(100));
        data.setShipperEmail(shipment.getShipperEmail().strAccept(100));
        data.setShipperCountry(shipment.getShipperCountry());
        data.setShipperProvince(shipment.getShipperProvince());
        data.setShipperDistrict(shipment.getShipperDistrict());
        data.setShipperCommune(shipment.getShipperCommune());
        data.setShipperVillage(shipment.getShipperVillage());
        data.setShipperAddress(shipment.getShipperAddress().strAccept(250));

        data.setConsignee(shipment.getConsignee().strAccept(300));
        data.setConsigneeName(shipment.getConsigneeName().strAccept(100));
        data.setConsigneePhoneNumber(shipment.getConsigneePhoneNumber().strAccept(100));
        data.setConsigneeEmail(shipment.getConsigneeEmail().strAccept(100));
        data.setConsigneeCountry(shipment.getConsigneeCountry());
        data.setConsigneeProvince(shipment.getConsigneeProvince());
        data.setConsigneeDistrict(shipment.getConsigneeDistrict());
        data.setConsigneeCommune(shipment.getConsigneeCommune());
        data.setConsigneeVillage(shipment.getConsigneeVillage());
        data.setConsigneeAddress(shipment.getConsigneeAddress().strAccept(250));

        data.setNotifyParty(shipment.getNotifyParty().strAccept(250));

        data.setPlaceOfReceiptCountry(shipment.getPlaceOfReceiptCountry());
        data.setPlaceOfReceiptProvince(shipment.getPlaceOfReceiptProvince());
        data.setPlaceOfReceiptDistrict(shipment.getPlaceOfReceiptDistrict());
        data.setPlaceOfReceiptCommune(shipment.getPlaceOfReceiptCommune());
        data.setPlaceOfReceiptVillage(shipment.getPlaceOfReceiptVillage());

        data.setLoadingSite(shipment.getLoadingSite());
        data.setDischargeSite(shipment.getDischargeSite());

        data.setPlaceOfDeliveryCountry(shipment.getPlaceOfDeliveryCountry());
        data.setPlaceOfDeliveryProvince(shipment.getPlaceOfDeliveryProvince());
        data.setPlaceOfDeliveryDistrict(shipment.getPlaceOfDeliveryDistrict());
        data.setPlaceOfDeliveryCommune(shipment.getPlaceOfDeliveryCommune());
        data.setPlaceOfDeliveryVillage(shipment.getPlaceOfDeliveryVillage());

        data.setPreCarriageBy(shipment.getPreCarriageBy().strAccept(100));

        data.setFreightCurrency(shipment.getFreightCurrency());
        data.setCompanyPaymentMethod(shipment.getCompanyPaymentMethod());

        data.setShippingMark(shipment.getShippingMark().strAccept(500));
        data.setShipmentRemark(shipment.getShipmentRemark().strAccept(500));
        data.setDescription(shipment.getDescription());

        List<UUID> deletedShipmentContainerIds = shipment.getDeletedShipmentContainerIds() != null ? appUtil.excludeUUIDBlank(shipment.getDeletedShipmentContainerIds()) : new ArrayList<>();
        List<ShipmentContainer> shipmentContainers = shipment.getShipmentContainers() != null ? shipment.getShipmentContainers() : new ArrayList<>();

        List<UUID> deletedShipmentRouteIds = shipment.getDeletedShipmentRouteIds() != null ? appUtil.excludeUUIDBlank(shipment.getDeletedShipmentRouteIds()) : new ArrayList<>();
        List<ShipmentRoute> shipmentRoutes = shipment.getShipmentRoutes() != null ? shipment.getShipmentRoutes() : new ArrayList<>();

        int shipmentTotalPackageAmount = 0;
        int shipmentTotalPieceAmount = 0;
        double shipmentTotalWeight = 0;
        double shipmentTotalCbm = 0;

        // CONTAINER
        for (ShipmentContainer shipmentContainer : shipmentContainers){

            if (shipmentContainer.getShipmentContainerId() == null) {
                shipmentContainer.setShipmentContainerTrackingNumber(generateShipmentContainerTrackingNumber());
            }

            // REMOVE DELETED SHIPMENT CONTAINER ID ARRAY IF IT EXIST IN SHIPMENT CONTAINER LIST
            boolean deleteExist = false;
            for (UUID deletedShipmentContainerId : deletedShipmentContainerIds) {

                if (deletedShipmentContainerId.equals(shipmentContainer.getShipmentContainerId())) {

                    deleteExist = true;
                    break;

                }
            }

            if (deleteExist) {
                deletedShipmentContainerIds = appUtil.removeArrayElement(deletedShipmentContainerIds, shipmentContainer.getShipmentContainerId());
            }


            int totalPackageAmount = 0;
            int totalPieceAmount = 0;
            double totalWeightValue = 0;
            double totalCbmValue = 0;

            deleteExist = false;

            List<UUID> deletedShipmentContainerDetailIds = shipmentContainer.getDeletedShipmentContainerDetailIds() != null ? appUtil.excludeUUIDBlank(shipmentContainer.getDeletedShipmentContainerDetailIds()) : new ArrayList<>();

            for (ShipmentContainerDetail shipmentItem : shipmentContainer.getShipmentItems()) {

                for (UUID deletedShipmentContainerDetailId : deletedShipmentContainerDetailIds) {

                    if (deletedShipmentContainerDetailId.equals(shipmentItem.getShipmentContainerDetailId())) {

                        deleteExist = true;
                        break;

                    }
                }

                if (deleteExist) {
                    deletedShipmentContainerDetailIds = appUtil.removeArrayElement(deletedShipmentContainerDetailIds, shipmentItem.getShipmentContainerDetailId());
                }


                if (shipmentItem.getShipmentContainerDetailId() == null) {
                    shipmentItem.setShipmentContainerDetailTrackingNumber(generateShipmentItemTrackingNumber());
                }

                shipmentItem.setCommodityRemark(shipmentItem.getCommodityRemark().strAccept(100));
                shipmentItem.setHsCode(shipmentItem.getHsCode().strAccept(100));
                shipmentItem.setUom(shipment.getUom());

                Double shipmentDimensionLength = shipmentItem.getDimensionLength() != null ? appUtil.roundNumber(shipmentItem.getDimensionLength(), 3) : null;
                Double shipmentDimensionWidth = shipmentItem.getDimensionWidth() != null ? appUtil.roundNumber(shipmentItem.getDimensionWidth(), 3) : null;
                Double shipmentDimensionHeight = shipmentItem.getDimensionHeight() != null ? appUtil.roundNumber(shipmentItem.getDimensionHeight(), 3) : null;
                Double shipmentDimensionVolume = null;
                Double shipmentVolumeCbm = null;
                Double shipmentWeightValue = shipmentItem.getWeightValue() != null ? appUtil.roundNumber(shipmentItem.getWeightValue(), 3) : 0;
                Double shipmentCbmValue = shipmentItem.getCbmValue() != null ? appUtil.roundNumber(shipmentItem.getCbmValue(), 3) : 0;

                shipmentItem.setDimensionLength(shipmentDimensionLength);
                shipmentItem.setDimensionWidth(shipmentDimensionWidth);
                shipmentItem.setDimensionHeight(shipmentDimensionHeight);

                if (shipmentDimensionLength != null && shipmentDimensionWidth != null && shipmentDimensionHeight != null) {
                    shipmentDimensionVolume = shipmentDimensionLength * shipmentDimensionWidth * shipmentDimensionHeight;
                    shipmentVolumeCbm = shipmentDimensionVolume / 1000000;
                }
                shipmentItem.setDimensionVolume(shipmentDimensionVolume);
                shipmentItem.setVolumeCbm(shipmentVolumeCbm);
                shipmentItem.setWeightValue(shipmentWeightValue > 0 ? shipmentWeightValue : null);
                shipmentItem.setCbmValue(shipmentCbmValue > 0 ? shipmentCbmValue : null);

                totalPackageAmount += shipmentItem.getPackageAmount() != null ? shipmentItem.getPackageAmount() : 0;
                totalPieceAmount += shipmentItem.getPieceAmount() != null ? shipmentItem.getPieceAmount() : 0;

                totalWeightValue += shipmentWeightValue;
                totalCbmValue += shipmentCbmValue;
            }

            shipmentContainer.setDeletedShipmentContainerDetailIds(shipment.getShipmentId() != null ? deletedShipmentContainerDetailIds : new ArrayList<>());
            shipmentContainer.setContainerNumber(shipmentContainer.getContainerNumber().strAccept(50));
            shipmentContainer.setContainerSealNumber(shipmentContainer.getContainerSealNumber().strAccept(50));
            shipmentContainer.setTotalPackageAmount(totalPackageAmount);
            shipmentContainer.setUom(shipment.getUom());
            shipmentContainer.setTotalPieceAmount(totalPieceAmount);
            shipmentContainer.setTotalWeight(appUtil.roundNumber(totalWeightValue, 3));
            shipmentContainer.setTotalCbm(appUtil.roundNumber(totalCbmValue, 3));

            shipmentTotalPackageAmount += totalPackageAmount;
            shipmentTotalPieceAmount += totalPieceAmount;
            shipmentTotalWeight += totalWeightValue;
            shipmentTotalCbm += totalCbmValue;

        }



        // ROUTE
        for (ShipmentRoute shipmentRoute : shipmentRoutes){

            // REMOVE DELETED SHIPMENT ROUTE ID ARRAY IF IT EXIST IN SHIPMENT ROUTE LIST
            boolean deleteExist = false;
            for (UUID deletedShipmentRouteId : deletedShipmentRouteIds) {

                if (deletedShipmentRouteId.equals(shipmentRoute.getShipmentRouteId())) {

                    deleteExist = true;
                    break;

                }
            }

            if (deleteExist) {
                deletedShipmentRouteIds = appUtil.removeArrayElement(deletedShipmentRouteIds, shipmentRoute.getShipmentRouteId());
            }


            if(shipmentRoute.getShipmentRouteId() == null){
                shipmentRoute.setShipmentRouteTrackingNumber(generateShipmentRouteTrackingNumber().strAccept(20));
            }
            shipmentRoute.setMblNumber(shipmentRoute.getMblNumber().strAccept(20));
            shipmentRoute.setHblNumber(shipmentRoute.getHblNumber().strAccept(20));
            shipmentRoute.setCarrierName(shipmentRoute.getCarrierName().strAccept(100));
            shipmentRoute.setVesselName(shipmentRoute.getVesselName().strAccept(100));
            shipmentRoute.setVoyageNumber(shipmentRoute.getVoyageNumber().strAccept(100));

            if(shipmentRoute.getAgent() != null && shipmentRoute.getAgent().getAgentId() != null) {

                Agent agent = agentRepository.findByAgentId(shipmentRoute.getAgent().getAgentId());

                shipmentRoute.setAgentName(agent.getAgentName());

                if(shipment.getShippingService() != null && shipment.getShippingService().getShippingServiceId() != null) {

                    AgentContactInfo agentContactInfo = agentContactInfoRepository.findByAgent(shipmentRoute.getAgent().getAgentId(),shipment.getShippingService().getShippingServiceId());
                    shipmentRoute.setAgentContactName(agentContactInfo.getContactName().strAccept(100));
                    shipmentRoute.setAgentContactEmail(agentContactInfo.getContactEmail().strAccept(100));
                    shipmentRoute.setAgentContactPhone(agentContactInfo.getContactPhone().strAccept(100));
                    shipmentRoute.setAgentContactFaxNumber(agentContactInfo.getContactFaxNumber().strAccept(100));
                    shipmentRoute.setAgentContactFmcNumber(agentContactInfo.getContactFmcNumber().strAccept(100));
                }

            }
        }

//        data.setOriginDepartureAt(!shipmentRoutes.isEmpty() ? shipmentRoutes.get(0).getEtdAt() : null);
//        data.setFinalDestinationAgent(!shipmentRoutes.isEmpty() ? shipmentRoutes.get(shipmentRoutes.size() - 1).getAgent() : null);
//        data.setFinalDestinationCarrierName(!shipmentRoutes.isEmpty() ? shipmentRoutes.get(shipmentRoutes.size() - 1).getCarrierName() : null);
//        data.setFinalDestinationVoyageNumber(!shipmentRoutes.isEmpty() ? shipmentRoutes.get(shipmentRoutes.size() - 1).getVoyageNumber() : null);
//        data.setFinalEtaDestinationAt(!shipmentRoutes.isEmpty() ? shipmentRoutes.get(shipmentRoutes.size() - 1).getEtaAt() : null);

        data.setTotalPackageAmount(shipmentTotalPackageAmount);
        data.setUom(shipment.getUom());
        data.setTotalPieceAmount(shipmentTotalPieceAmount);
        data.setTotalWeight(appUtil.roundNumber(shipmentTotalWeight, 3));
        data.setTotalCbm(appUtil.roundNumber(shipmentTotalCbm, 3));

        data.setShipmentContainers(shipmentContainers);
        data.setDeletedShipmentContainerIds(shipment.getShipmentId() != null ? deletedShipmentContainerIds : new ArrayList<>());

        data.setShipmentRoutes(shipmentRoutes);
        data.setDeletedShipmentRouteIds(shipment.getShipmentId() != null ? deletedShipmentRouteIds : new ArrayList<>());

        data.setActiveAt(headers.getOperatedAt());
        data.setExpireAt(null);
        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(1);
        data.setDeletedStatus(0);

        return data;
    }

    public Shipment shipmentStatementAmountData(Headers headers, Shipment shipment){

        Shipment data = shipmentRepository.findByShipmentId(shipment.getShipmentId());

        List<ShipmentItemCharge> shipmentItemCharges = shipment.getShipmentItemCharges() != null ? shipment.getShipmentItemCharges() : new ArrayList<>();
        List<ShipmentReimbursementItemCharge> shipmentReimbursementItemCharges = shipment.getShipmentReimbursementItemCharges() != null ? shipment.getShipmentReimbursementItemCharges() : new ArrayList<>();

        Currency currency = data.getFreightCurrency();

        CurrencyRate baseCurrencyRate = null;
        CurrencyRate usdCurrencyRate = null;

        if (currency != null) {
            baseCurrencyRate = currencyRateRepository.findByCurrencyIdActive(headers.getCompany().getCompanyId(), currency.getCurrencyId());
            usdCurrencyRate = currencyRateRepository.findByCurrencyIdActive(headers.getCompany().getCompanyId(), UUID.fromString("b1fc53ab-a2b7-41a9-afca-0c6d6760c111"));
        }

        Double baseExchangeRate = (baseCurrencyRate != null && baseCurrencyRate.getExchangeRate() != null) ? baseCurrencyRate.getExchangeRate() : 0;
        Double usdExchangeRate = (usdCurrencyRate != null && usdCurrencyRate.getExchangeRate() != null) ? usdCurrencyRate.getExchangeRate() : 0;

        for (ShipmentItemCharge shipmentItemCharge : shipmentItemCharges) {

            shipmentItemCharge.setCompany(headers.getCompany());
            shipmentItemCharge.setBranch(headers.getCurrentBranch());
            shipmentItemCharge.setShipment(shipment);
            shipmentItemCharge.setCurrency(currency);

            Double vatRate = shipmentItemCharge.getVatRate() != null ? appUtil.roundNumber(shipmentItemCharge.getVatRate(), 2) : 0;

            Double quantity = shipmentItemCharge.getQuantity() != null ? appUtil.roundNumber(shipmentItemCharge.getQuantity(), 3) : 0;

            Double amount = shipmentItemCharge.getAmount() != null ? appUtil.roundNumber(shipmentItemCharge.getAmount(), 2) : 0;
            Double amountUsd = (baseExchangeRate > 0 && usdExchangeRate > 0) ? appUtil.roundNumber(amount / baseExchangeRate * usdExchangeRate, 2) : 0;

            Double totalAmount = appUtil.roundNumber((amount * quantity), 2);
            Double totalAmountUsd = (baseExchangeRate > 0 && usdExchangeRate > 0) ? appUtil.roundNumber(totalAmount / baseExchangeRate * usdExchangeRate, 2) : 0;

            Double vatAmount = appUtil.roundNumber(totalAmount * vatRate / 100, 2);
            Double vatAmountUsd = (baseExchangeRate > 0 && usdExchangeRate > 0) ? appUtil.roundNumber(vatAmount / baseExchangeRate * usdExchangeRate, 2) : 0;

            Double grandTotalAmount = appUtil.roundNumber(totalAmount + vatAmount, 2);
            Double grandTotalAmountUsd = (baseExchangeRate > 0 && usdExchangeRate > 0) ? appUtil.roundNumber(grandTotalAmount / baseExchangeRate * usdExchangeRate, 2) : 0;

            shipmentItemCharge.setItemChargeTitle(shipmentItemCharge.getItemChargeTitle().strAccept(120));

            shipmentItemCharge.setQuantity(quantity);

            shipmentItemCharge.setAmount(amount);
            shipmentItemCharge.setAmountUsd(amountUsd);

            shipmentItemCharge.setTotalAmount(totalAmount);
            shipmentItemCharge.setTotalAmountUsd(totalAmountUsd);

            shipmentItemCharge.setVatRate(vatRate);
            shipmentItemCharge.setVatAmount(vatAmount);
            shipmentItemCharge.setVatAmountUsd(vatAmountUsd);

            shipmentItemCharge.setGrandTotalAmount(grandTotalAmount);
            shipmentItemCharge.setGrandTotalAmountUsd(grandTotalAmountUsd);

            shipmentItemCharge.setExchangeRate(baseExchangeRate);

            shipmentItemCharge.setCreatedBy(headers.getOperatedBy());
            shipmentItemCharge.setCreatedAt(headers.getOperatedAt());

            shipmentItemCharge.setActiveAt(headers.getOperatedAt());
            shipmentItemCharge.setExpireAt(null);
            shipmentItemCharge.setOperationStatus(1);
            shipmentItemCharge.setVisibleStatus(1);
            shipmentItemCharge.setEnableStatus(1);
            shipmentItemCharge.setDeletedStatus(0);

        }

        for (ShipmentReimbursementItemCharge shipmentReimbursementItemCharge : shipmentReimbursementItemCharges) {

            shipmentReimbursementItemCharge.setCompany(headers.getCompany());
            shipmentReimbursementItemCharge.setBranch(headers.getCurrentBranch());
            shipmentReimbursementItemCharge.setShipment(shipment);
            shipmentReimbursementItemCharge.setCurrency(currency);

            Double vatRate = shipmentReimbursementItemCharge.getVatRate() != null ? appUtil.roundNumber(shipmentReimbursementItemCharge.getVatRate(), 2) : 0;

            Double quantity = shipmentReimbursementItemCharge.getQuantity() != null ? appUtil.roundNumber(shipmentReimbursementItemCharge.getQuantity(), 3) : 0;

            Double amount = shipmentReimbursementItemCharge.getAmount() != null ? appUtil.roundNumber(shipmentReimbursementItemCharge.getAmount(), 2) : 0;
            Double amountUsd = (baseExchangeRate > 0 && usdExchangeRate > 0) ? appUtil.roundNumber(amount / baseExchangeRate * usdExchangeRate, 2) : 0;

            Double totalAmount = appUtil.roundNumber((amount * quantity), 2);
            Double totalAmountUsd = (baseExchangeRate > 0 && usdExchangeRate > 0) ? appUtil.roundNumber(totalAmount / baseExchangeRate * usdExchangeRate, 2) : 0;

            Double vatAmount = appUtil.roundNumber(totalAmount * vatRate / 100, 2);
            Double vatAmountUsd = (baseExchangeRate > 0 && usdExchangeRate > 0) ? appUtil.roundNumber(vatAmount / baseExchangeRate * usdExchangeRate, 2) : 0;

            Double grandTotalAmount = appUtil.roundNumber(totalAmount + vatAmount, 2);
            Double grandTotalAmountUsd = (baseExchangeRate > 0 && usdExchangeRate > 0) ? appUtil.roundNumber(grandTotalAmount / baseExchangeRate * usdExchangeRate, 2) : 0;

            shipmentReimbursementItemCharge.setItemChargeTitle(shipmentReimbursementItemCharge.getItemChargeTitle().strAccept(120));

            shipmentReimbursementItemCharge.setQuantity(quantity);

            shipmentReimbursementItemCharge.setAmount(amount);
            shipmentReimbursementItemCharge.setAmountUsd(amountUsd);

            shipmentReimbursementItemCharge.setTotalAmount(totalAmount);
            shipmentReimbursementItemCharge.setTotalAmountUsd(totalAmountUsd);

            shipmentReimbursementItemCharge.setVatRate(vatRate);
            shipmentReimbursementItemCharge.setVatAmount(vatAmount);
            shipmentReimbursementItemCharge.setVatAmountUsd(vatAmountUsd);

            shipmentReimbursementItemCharge.setGrandTotalAmount(grandTotalAmount);
            shipmentReimbursementItemCharge.setGrandTotalAmountUsd(grandTotalAmountUsd);

            shipmentReimbursementItemCharge.setExchangeRate(baseExchangeRate);

            shipmentReimbursementItemCharge.setCreatedBy(headers.getOperatedBy());
            shipmentReimbursementItemCharge.setCreatedAt(headers.getOperatedAt());

            shipmentReimbursementItemCharge.setActiveAt(headers.getOperatedAt());
            shipmentReimbursementItemCharge.setExpireAt(null);
            shipmentReimbursementItemCharge.setOperationStatus(1);
            shipmentReimbursementItemCharge.setVisibleStatus(1);
            shipmentReimbursementItemCharge.setEnableStatus(1);
            shipmentReimbursementItemCharge.setDeletedStatus(0);

        }

        data.setQuote(shipment.getQuote());
        data.setShipmentItemCharges(shipmentItemCharges);
        data.setShipmentReimbursementItemCharges(shipmentReimbursementItemCharges);

        return data;
    }

    public Shipment issuedShipmentBillData(Headers headers, Shipment shipment) {

        Shipment data = shipmentRepository.findByShipmentId(shipment.getShipmentId());

        Shipment shipmentIssued = data != null ? shipmentRepository.findShipmentIssuedByShipmentId(data.getShipmentId()) : null;

        if (data != null && shipmentIssued == null) {
            int issuedStatus = shipment.getIssuedBillStatus() == 1 ? 1 : 0;
            data.setIssuedBillStatus(issuedStatus);
            data.setIssuedBillBranch(issuedStatus == 1 ? headers.getCurrentBranch() : null);
            data.setIssuedBillBy(issuedStatus == 1 ? headers.getOperatedBy() : null);
            data.setIssuedBillAt(issuedStatus == 1 ? headers.getOperatedAt() : null);
        }

        return data;
    }

    public Shipment shipmentAuthorizationData(Headers headers, Shipment shipment) {

        Shipment data = shipmentRepository.findByShipmentIdActive(shipment.getShipmentId());

        Shipment shipmentAuthorization = data != null ? shipmentRepository.findShipmentAuthorizationByShipmentId(data.getShipmentId()) : null;

        if (data != null && shipmentAuthorization == null) {

            data.setAuthorizationTo(shipment.getAuthorizationTo());
            data.setAuthorizationStatus(1);
            data.setAuthorizationBranch(headers.getCurrentBranch());
            data.setAuthorizationBy(headers.getOperatedBy());
            data.setAuthorizationAt(headers.getOperatedAt());
        }

        return data;
    }


}


