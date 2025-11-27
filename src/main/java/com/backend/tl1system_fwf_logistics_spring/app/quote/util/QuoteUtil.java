package com.backend.tl1system_fwf_logistics_spring.app.quote.util;

import com.backend.tl1system_fwf_logistics_spring.app.currency.repository.CurrencyRepository;
import com.backend.tl1system_fwf_logistics_spring.app.currencyRate.repository.CurrencyRateRepository;
import com.backend.tl1system_fwf_logistics_spring.app.customer.model.Customer;
import com.backend.tl1system_fwf_logistics_spring.app.customer.repository.CustomerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model.MasterQuote;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model.MasterQuoteDeleteDto;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model.MasterQuoteMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model.MasterQuoteUpdateAwardedDto;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.repository.MasterQuoteRepository;
import com.backend.tl1system_fwf_logistics_spring.app.quote.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.quote.repository.QuoteRepository;

import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.model.QuoteCommodity;
import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.repository.QuoteCommodityRepository;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model.QuoteItemCharge;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model.QuoteItemChargeSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.repository.QuoteItemChargeRepository;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model.QuoteSection;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model.QuoteSectionSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.model.Salesman;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.repository.SalesmanRepository;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.repository.SalesmanTeamRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.repository.ShipmentRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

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

import java.util.*;

@Component
@ExtensionMethod(Extension.class)
public class QuoteUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private QuoteRepository quoteRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private QuoteMapStruct quoteMapStruct;
    private AuthorityUtil authorityUtil;
    private SqlUtil sqlUtil;
    private CurrencyRateRepository currencyRateRepository;
    private CurrencyRepository currencyRepository;
    private CustomerRepository customerRepository;
    private QuoteCommodityRepository quoteCommodityRepository;
    private SalesmanRepository salesmanRepository;
    private SalesmanTeamRepository salesmanTeamRepository;
    private ShipmentRepository shipmentRepository;
    private MasterQuoteRepository masterQuoteRepository;
    private QuoteItemChargeRepository quoteItemChargeRepository;
    private MasterQuoteMapStruct masterQuoteMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setQuoteRepository(QuoteRepository quoteRepository) {
        this.quoteRepository = quoteRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setQuoteMapStruct(QuoteMapStruct quoteMapStruct) {
        this.quoteMapStruct = quoteMapStruct;
    }
    @Autowired
    public void setAuthorityUtil(AuthorityUtil authorityUtil) {
        this.authorityUtil = authorityUtil;
    }
    @Autowired
    public void setSqlUtil(SqlUtil sqlUtil) {
        this.sqlUtil = sqlUtil;
    }
    @Autowired
    public void setCurrencyRateRepository(CurrencyRateRepository currencyRateRepository) {
        this.currencyRateRepository = currencyRateRepository;
    }
    @Autowired
    public void setCurrencyRepository(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }
    @Autowired
    public void setCustomerRepository(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    @Autowired
    public void setQuoteCommodityRepository(QuoteCommodityRepository quoteCommodityRepository) {
        this.quoteCommodityRepository = quoteCommodityRepository;
    }
    @Autowired
    public void setSalesmanRepository(SalesmanRepository salesmanRepository) {
        this.salesmanRepository = salesmanRepository;
    }
    @Autowired
    public void setSalesmanTeamRepository(SalesmanTeamRepository salesmanTeamRepository) {
        this.salesmanTeamRepository = salesmanTeamRepository;
    }
    @Autowired
    public void setShipmentRepository(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }
    @Autowired
    public void setMasterQuoteRepository(MasterQuoteRepository masterQuoteRepository) {
        this.masterQuoteRepository = masterQuoteRepository;
    }
    @Autowired
    public void setQuoteItemChargeRepository(QuoteItemChargeRepository quoteItemChargeRepository) {
        this.quoteItemChargeRepository = quoteItemChargeRepository;
    }

    @Autowired
    public void setMasterQuoteMapStruct(MasterQuoteMapStruct masterQuoteMapStruct) {
        this.masterQuoteMapStruct = masterQuoteMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields.add("mqt.master_quote_id");
        fields.add("mqt.master_quote_number");
        fields.add("mqt.awarded_status");
        fields.add("qtt.quote_id");
        fields.add("qtt.quote_number");

        // Default Field

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    private String generateQuoteNumber() {

        Long quoteNumber;

        do {

            quoteNumber = new Random().nextLong(100000001L, 999999999L);

        } while (sqlUtil.findRecordExistString("quote", "quote_number", Long.toString(quoteNumber)));

        return "FWF" + quoteNumber;
    }
    private void checkOperationPermission(Headers headers, UUID masterQuoteId, String operationCode){

        // * Operation Codes:
        // - DTL = Detail
        // - UPD = Update
        // - DEL = Delete

        if (Strings.isNotBlank(operationCode)) {

            boolean errStatus = false;
            HttpStatusCode errCode = null;
            String errMessage = "";

            MasterQuote masterQuote = masterQuoteRepository.findByMasterQuoteId(masterQuoteId);

            if (masterQuote == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "MASTER_QUOTE_ID_NOT_FOUND");
            }

            Quote quote = quoteRepository.findByQuoteId(masterQuote != null && masterQuote.getLastQuote() != null ? masterQuote.getLastQuote().getQuoteId() : null);

            if (quote == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_ID_NOT_FOUND");
            }

            if (!errStatus) {

                if(masterQuote.getCustomer() != null) {

                    Customer customer = customerRepository.findByCustomerId(masterQuote.getCustomer().getCustomerId());

                    // VERIFY SALESMAN PERMISSION
                    if (customer.getSalesmanTeam() != null) {

                        Salesman salesman = salesmanRepository.findByUserAuthId(headers.getOperatedBy().getUserAuthId());

                        if (Objects.equals(operationCode, "DTL")) {

                            // 1. View cross quote
                            if (!authorityUtil.verify(headers, List.of("VICQTT"), 0)) {

                                if (salesman == null) {
                                    errStatus = true;
                                    errCode = HttpStatus.FORBIDDEN;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                                }

                                if (!errStatus) {

                                    List<SalesmanTeam> salesmanTeams = salesmanTeamRepository.findBySalesmanId(salesman.getSalesmanId());

                                    if (salesmanTeams.isEmpty()) {
                                        errStatus = true;
                                        errCode = HttpStatus.FORBIDDEN;
                                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                                    }

                                    if (!errStatus) {

                                        boolean isAuthorized = false;
                                        boolean isViewUnderTeam = authorityUtil.verify(headers, List.of("VIUQTT"), 0);

                                        for (SalesmanTeam salesmanTeam : salesmanTeams) {

                                            // 2. Must be same salesman
                                            if (salesmanTeam.getSalesmanTeamId().equals(customer.getSalesmanTeam().getSalesmanTeamId())) {
                                                isAuthorized = true;
                                                break;
                                            }

                                            // 3. Check permission for allow view same under team
                                            if (isViewUnderTeam) {
                                                if (salesmanTeam.getSalesTeam().getSalesTeamId().equals(customer.getSalesmanTeam().getSalesTeam().getSalesTeamId())) {
                                                    isAuthorized = true;
                                                    break;
                                                }
                                            }
                                        }

                                        if (!isAuthorized) {
                                            errStatus = true;
                                            errCode = HttpStatus.FORBIDDEN;
                                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                                        }
                                    }
                                }
                            }
                        }
                        else if (Objects.equals(operationCode, "UPD")) {

                            // 1. Update cross quote
                            if (!authorityUtil.verify(headers, List.of("UPCQTT"), 0)) {

                                if (salesman == null) {
                                    errStatus = true;
                                    errCode = HttpStatus.FORBIDDEN;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                                }

                                if (!errStatus) {

                                    List<SalesmanTeam> salesmanTeams = salesmanTeamRepository.findBySalesmanId(salesman.getSalesmanId());

                                    if (salesmanTeams.isEmpty()) {
                                        errStatus = true;
                                        errCode = HttpStatus.FORBIDDEN;
                                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                                    }

                                    if (!errStatus) {

                                        boolean isAuthorized = false;
                                        boolean isUpdateUnderTeam = authorityUtil.verify(headers, List.of("UPUQTT"), 0);

                                        for (SalesmanTeam salesmanTeam : salesmanTeams) {

                                            // 2. Must be same salesman
                                            if (salesmanTeam.getSalesmanTeamId().equals(customer.getSalesmanTeam().getSalesmanTeamId())) {
                                                isAuthorized = true;
                                                break;
                                            }

                                            // 3. Check permission for allow view same under team
                                            if (isUpdateUnderTeam) {
                                                if (salesmanTeam.getSalesTeam().getSalesTeamId().equals(customer.getSalesmanTeam().getSalesTeam().getSalesTeamId())) {
                                                    isAuthorized = true;
                                                    break;
                                                }
                                            }
                                        }

                                        if (!isAuthorized) {
                                            errStatus = true;
                                            errCode = HttpStatus.FORBIDDEN;
                                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                                        }
                                    }
                                }
                            }
                        } else if (Objects.equals(operationCode, "DEL")) {

                            // 1. Delete cross quote
                            if (!authorityUtil.verify(headers, List.of("DECQTT"), 0)) {
                                if (salesman == null) {
                                    errStatus = true;
                                    errCode = HttpStatus.FORBIDDEN;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                                }

                                if (!errStatus) {

                                    List<SalesmanTeam> salesmanTeams = salesmanTeamRepository.findBySalesmanId(salesman.getSalesmanId());

                                    if (salesmanTeams.isEmpty()) {
                                        errStatus = true;
                                        errCode = HttpStatus.FORBIDDEN;
                                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                                    }

                                    if (!errStatus) {

                                        boolean isAuthorized = false;
                                        boolean isUpdateUnderTeam = authorityUtil.verify(headers, List.of("DEUQTT"), 0);


                                        for (SalesmanTeam salesmanTeam : salesmanTeams) {

                                            // 2. Must be same salesman
                                            if (salesmanTeam.getSalesmanTeamId().equals(customer.getSalesmanTeam().getSalesmanTeamId())) {
                                                isAuthorized = true;
                                                break;
                                            }

                                            // 3. Check permission for allow delete quote same under team
                                            if (isUpdateUnderTeam) {
                                                if (salesmanTeam.getSalesTeam().getSalesTeamId().equals(customer.getSalesmanTeam().getSalesTeam().getSalesTeamId())) {
                                                    isAuthorized = true;
                                                    break;
                                                }
                                            }
                                        }

                                        if (!isAuthorized) {
                                            errStatus = true;
                                            errCode = HttpStatus.FORBIDDEN;
                                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PERMISSION_DENIED");
                                        }
                                    }
                                }
                            }

                            if(!errStatus){

                                // 4. Check if quote has been used in shipment
                                boolean isExist = shipmentRepository.checkQuoteExistInShipment(quote.getQuoteId());

                                if (isExist) {
                                    errStatus = true;
                                    errCode = HttpStatus.FORBIDDEN;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DELETE_QUOTE_DENIED_WHEN_APPLY_TO_SHIPMENT");
                                }
                            }

                        }
                    }
                }
            }

            if (errStatus) {

                throw new ResponseStatusException(errCode, errMessage);
            }
        }
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, QuoteFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
    //    filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("customerIds", filterDto != null ? filterDto.customerIds() : new ArrayList<>());
        filter.put("shippingServiceIds", filterDto != null ? filterDto.shippingServiceIds() : new ArrayList<>());
        filter.put("masterQuoteNumbers", filterDto != null ? filterDto.masterQuoteNumbers() : new ArrayList<>());

        filter.put("salesReferenceIds", filterDto != null ? filterDto.salesReferenceIds() : new ArrayList<>());
        filter.put("createdBy", filterDto != null ? filterDto.createdBy() : null);

        filter.put("createdFromAt", filterDto != null ? filterDto.createdFromAt() : null);
        filter.put("createdToAt", filterDto != null ? filterDto.createdToAt() : null);

        filter.put("activeFromAt", filterDto != null ? filterDto.activeFromAt() : null);
        filter.put("activeToAt", filterDto != null ? filterDto.activeToAt() : null);

        filter.put("expireFromAt", filterDto != null ? filterDto.expireFromAt() : null);
        filter.put("expireToAt", filterDto != null ? filterDto.expireToAt() : null);

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 501) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    public Map<String, Object> generateIssuedHistoryFilter(Headers headers, QuoteIssuedHistoryFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();

        filter.put("masterQuoteId", filterDto != null ? filterDto.masterQuoteId() : null);

        return filter;
    }

    public Map<String, Object> generateStatementAmountListingFilter(Headers headers, QuoteShipmentFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();

        filter.put("masterQuoteNumber", filterDto != null ? filterDto.masterQuoteNumber() : null);
        filter.put("shipmentId", filterDto != null ? filterDto.shipmentId() : null);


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

                        case "shippingService":
                            fields.add("ssv.shipping_service_id");
                            fields.add("ssv.shipping_service_code");
                            fields.add("COALESCE(ssvt.shipping_service_title, ssv.shipping_service_title) as shipping_service_title_lang");
                            break;

                        case "originLocation":
                            fields.add("(orctr.country_id) as orctr_origin_country_id");
                            fields.add("(orctr.country_code) as orctr_origin_country_code");
                            fields.add("COALESCE(orctrt.country_title, orctr.country_title) as orctr_origin_country_title_lang");

                            fields.add("(orprv.province_id) as orprv_origin_province_id");
                            fields.add("(orprv.province_code) as orprv_origin_province_code");
                            fields.add("COALESCE(orprvt.province_title, orprv.province_title) as orprv_origin_province_title_lang");

                            fields.add("(ordst.district_id) as ordst_origin_district_id");
                            fields.add("(ordst.district_code) as ordst_origin_district_code");
                            fields.add("COALESCE(ordstt.district_title, ordst.district_title) as ordst_origin_district_title_lang");

                            fields.add("(orcom.commune_id) as orcom_origin_commune_id");
                            fields.add("(orcom.commune_code) as orcom_origin_commune_code");
                            fields.add("COALESCE(orcomt.commune_title, orcom.commune_title) as orcom_origin_commune_title_lang");

                            fields.add("(orvlg.village_id) as orvlg_origin_village_id");
                            fields.add("(orvlg.village_code) as orvlg_origin_village_code");
                            fields.add("COALESCE(orvlgt.village_title, orvlg.village_title) as orvlg_origin_village_title_lang");
                            break;

                        case "destinationLocation":
                            fields.add("(dctr.country_id) as dctr_destination_country_id");
                            fields.add("(dctr.country_code) as dctr_destination_country_code");
                            fields.add("COALESCE(dctrt.country_title, dctr.country_title) as dctr_destination_country_title_lang");

                            fields.add("(dprv.province_id) as dprv_destination_province_id");
                            fields.add("(dprv.province_code) as dprv_destination_province_code");
                            fields.add("COALESCE(dprvt.province_title, dprv.province_title) as dprv_destination_province_title_lang");

                            fields.add("(ddst.district_id) as ddst_destination_district_id");
                            fields.add("(ddst.district_code) as ddst_destination_district_code");
                            fields.add("COALESCE(ddstt.district_title, ddst.district_title) as ddst_destination_district_title_lang");

                            fields.add("(dcom.commune_id) as dcom_destination_commune_id");
                            fields.add("(dcom.commune_code) as dcom_destination_commune_code");
                            fields.add("COALESCE(dcomt.commune_title, dcom.commune_title) as dcom_destination_commune_title_lang");

                            fields.add("(dvlg.village_id) as dvlg_destination_village_id");
                            fields.add("(dvlg.village_code) as dvlg_destination_village_code");
                            fields.add("COALESCE(dvlgt.village_title, dvlg.village_title) as dvlg_destination_village_title_lang");
                            break;


                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when mqt.active_at <= now() and (mqt.expire_at > now() or mqt.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("mqt.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(mqt.created_by) as mqt_created_by");
                            fields.add("(mqtcrb.username) as mqt_created_by_username");
                            fields.add("(mqtcrb.full_name) as mqt_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((mqt.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as mqt_created_at");
                            }
                            else {
                                fields.add("(mqt.created_at) as mqt_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(mqt.created_by) as mqt_created_by");
                            fields.add("(mqtcrb.username) as mqt_created_by_username");
                            fields.add("(mqtcrb.full_name) as mqt_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((mqt.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as mqt_created_at");
                            }
                            else {
                                fields.add("(mqt.created_at) as mqt_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(mqt.updated_by) as mqt_updated_by");
                            fields.add("(mqtupb.username) as mqt_updated_by_username");
                            fields.add("(mqtupb.full_name) as mqt_updated_by_full_name");
                            fields.add("(mqt.updated_at) as mqt_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(mqt.updated_by) as mqt_updated_by");
                            fields.add("(mqtupb.username) as mqt_updated_by_username");
                            fields.add("(mqtupb.full_name) as mqt_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(mqt.updated_at) as mqt_updated_at");
                            break;

                        case "activeAt":
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((mqt.active_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as mqt_active_at");
                            }
                            else {
                                fields.add("(mqt.active_at) as mqt_active_at");
                            }
                            break;

                        case "expireAt":
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((mqt.expire_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as mqt_expire_at");
                            }
                            else {
                                fields.add("(mqt.expire_at) as mqt_expire_at");
                            }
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

                    case "quoteNumber":
                        sort.put("field", "qtt.quote_number");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "qtt.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "qtt.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "qtt.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "qtt.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByQuoteId(Headers headers, UUID quoteId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("quote as qtt");

        sql.WHERE("qtt.quote_id" + appUtil.uuidToStringWithQuote(quoteId));

        sql.SELECT("qtt.quote_id");
        sql.SELECT("qtt.quote_number");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("quoteId", appUtil.hasColumn(rs, "quote_id"));
            objMap.put("quoteNumber", appUtil.hasColumn(rs, "quote_number"));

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

    public Quote quoteCreateDtoToQuote(QuoteCreateDto createDto){

        Quote quote = quoteMapStruct.quoteCreateDtoToQuote(createDto);

        if(createDto.customerId() == null) {
            quote.setCustomer(null);
        }

        if(createDto.shippingServiceId() == null) {
            quote.setShippingService(null);
        }

        if(createDto.originCountryId() == null) {
            quote.setOriginCountry(null);
        }
        if(createDto.originProvinceId() == null) {
            quote.setOriginProvince(null);
        }
        if(createDto.originDistrictId() == null) {
            quote.setOriginDistrict(null);
        }
        if(createDto.originCommuneId() == null) {
            quote.setOriginCommune(null);
        }
        if(createDto.originVillageId() == null) {
            quote.setOriginVillage(null);
        }
        if(createDto.destinationCountryId() == null) {
            quote.setDestinationCountry(null);
        }
        if(createDto.destinationProvinceId() == null) {
            quote.setDestinationProvince(null);
        }
        if(createDto.destinationDistrictId() == null) {
            quote.setDestinationDistrict(null);
        }
        if(createDto.destinationCommuneId() == null) {
            quote.setDestinationCommune(null);
        }
        if(createDto.destinationVillageId() == null) {
            quote.setDestinationVillage(null);
        }
        if(createDto.currencyId() == null) {
            quote.setCurrency(null);
        }

        if(createDto.salesmanTeamId() == null) {
            quote.setSalesmanTeam(null);
        }

        if(createDto.quoteCommodities().isEmpty()){
            for (QuoteCommodity quoteCommodity : quote.getQuoteCommodities()) {

                if(quoteCommodity.getCommodity().getCommodityId() == null) {
                    quoteCommodity.setCommodity(null);
                }

            }
        }

        if (!createDto.quoteSections().isEmpty()) {

            for (QuoteSection quoteSection : quote.getQuoteSections()) {

                if (quoteSection.getQuoteItemCharges() != null && !quoteSection.getQuoteItemCharges().isEmpty()) {

                    for (QuoteItemCharge quoteItemCharge : quoteSection.getQuoteItemCharges()) {

                        if (quoteItemCharge.getItemChargeType().getItemChargeTypeId() == null) {
                            quoteItemCharge.setItemChargeType(null);
                        }

                        if (quoteItemCharge.getChargeableOption().getChargeableOptionId() == null) {
                            quoteItemCharge.setChargeableOption(null);
                        }

                        quoteItemCharge.setVatRate(quoteItemCharge.getVatRate() != null ? quoteItemCharge.getVatRate() : 0);
                        quoteItemCharge.setQuantity(quoteItemCharge.getQuantity() != null ? quoteItemCharge.getQuantity() : 0);
                        quoteItemCharge.setAmount(quoteItemCharge.getAmount() != null ? quoteItemCharge.getAmount() : 0);
                    }
                }

            }
        }

        return quote;
    }

    public Quote quoteUpdateDtoToQuote(QuoteUpdateDto updateDto){

        Quote quote = quoteMapStruct.quoteUpdateDtoToQuote(updateDto);

        if(updateDto.customerId() == null) {
            quote.setCustomer(null);
        }

        if(updateDto.shippingServiceId() == null) {
            quote.setShippingService(null);
        }

        if(updateDto.originCountryId() == null) {
            quote.setOriginCountry(null);
        }
        if(updateDto.originProvinceId() == null) {
            quote.setOriginProvince(null);
        }
        if(updateDto.originDistrictId() == null) {
            quote.setOriginDistrict(null);
        }
        if(updateDto.originCommuneId() == null) {
            quote.setOriginCommune(null);
        }
        if(updateDto.originVillageId() == null) {
            quote.setOriginVillage(null);
        }
        if(updateDto.destinationCountryId() == null) {
            quote.setDestinationCountry(null);
        }
        if(updateDto.destinationProvinceId() == null) {
            quote.setDestinationProvince(null);
        }
        if(updateDto.destinationDistrictId() == null) {
            quote.setDestinationDistrict(null);
        }
        if(updateDto.destinationCommuneId() == null) {
            quote.setDestinationCommune(null);
        }
        if(updateDto.destinationVillageId() == null) {
            quote.setDestinationVillage(null);
        }
        if(updateDto.currencyId() == null) {
            quote.setCurrency(null);
        }
        if(updateDto.salesmanTeamId() == null) {
            quote.setSalesmanTeam(null);
        }

        if(updateDto.quoteCommodities().isEmpty()){
            for (QuoteCommodity quoteCommodity : quote.getQuoteCommodities()) {

                if(quoteCommodity.getCommodity().getCommodityId() == null) {
                    quoteCommodity.setCommodity(null);
                }

            }
        }

        if (!updateDto.quoteSections().isEmpty()) {

            for (QuoteSection quoteSection : quote.getQuoteSections()) {

                if (quoteSection.getQuoteItemCharges() != null && !quoteSection.getQuoteItemCharges().isEmpty()) {

                    for (QuoteItemCharge quoteItemCharge : quoteSection.getQuoteItemCharges()) {

                        if (quoteItemCharge.getItemChargeType().getItemChargeTypeId() == null) {
                            quoteItemCharge.setItemChargeType(null);
                        }

                        if (quoteItemCharge.getChargeableOption().getChargeableOptionId() == null) {
                            quoteItemCharge.setChargeableOption(null);
                        }

                        quoteItemCharge.setVatRate(quoteItemCharge.getVatRate() != null ? quoteItemCharge.getVatRate() : 0);
                        quoteItemCharge.setQuantity(quoteItemCharge.getQuantity() != null ? quoteItemCharge.getQuantity() : 0);
                        quoteItemCharge.setAmount(quoteItemCharge.getAmount() != null ? quoteItemCharge.getAmount() : 0);
                    }
                }
            }
        }

        return quote;
    }

    public MasterQuote masterQuoteDeleteDtoToMasterQuote(MasterQuoteDeleteDto deleteDto){

        return masterQuoteMapStruct.masterQuoteDeleteDtoToMasterQuote(deleteDto);
    }

    public MasterQuote quoteUpdateAwardedDtoToMasterQuote(MasterQuoteUpdateAwardedDto updateDto){

        MasterQuote masterQuote = masterQuoteMapStruct.quoteUpdateAwardedDtoToMasterQuote(updateDto);

        if(updateDto.awardedReferenceFileManagerId() == null) {
            masterQuote.setAwardedReferenceFileManager(null);
        }

        return masterQuote;
    }

    public void detailValidation(Headers headers, UUID masterQuoteId) {

        checkOperationPermission(headers, masterQuoteId, "DTL");

    }
    public void statementAmountListingValidation(Headers headers, QuoteShipmentFilterDto filterDto) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        MasterQuote masterQuote = null;
        Quote quote = null;
        Shipment shipment = null;

        if (Strings.isBlank(filterDto.masterQuoteNumber())){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_NUMBER_REQUIRED");
        }

        if (!errStatus && filterDto.shipmentId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPMENT_ID_REQUIRED");
        }

        if (!errStatus) {

            masterQuote = masterQuoteRepository.findByMasterQuoteNumberActive(filterDto.masterQuoteNumber());

            quote = quoteRepository.findByQuoteIdActive(masterQuote != null && masterQuote.getLastQuote() != null ? masterQuote.getLastQuote().getQuoteId() : null);

            if (masterQuote == null || quote == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_NOT_FOUND_OR_EXPIRED");
            }

            if (!errStatus && (masterQuote.getAwardedStatus() == null || masterQuote.getAwardedStatus() == 0)) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_NOT_AWARDED");
            }
        }

        if (!errStatus) {

            shipment = shipmentRepository.findByShipmentIdActive(filterDto.shipmentId());

            if (shipment == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPMENT_ID_NOT_FOUND");
            }
        }

        if (!errStatus) {

            UUID shpCustomerId = shipment.getCustomer() != null ? shipment.getCustomer().getCustomerId() : null;
            UUID shpShippingServiceId = shipment.getShippingService() != null ? shipment.getShippingService().getShippingServiceId() : null;
            UUID shpShipperCountryId = shipment.getShipperCountry() != null ? shipment.getShipperCountry().getCountryId() : null;
            UUID shpConsigneeCountryId = shipment.getConsigneeCountry() != null ? shipment.getConsigneeCountry().getCountryId() : null;

            UUID qttCustomerId = masterQuote != null && masterQuote.getCustomer() != null ? masterQuote.getCustomer().getCustomerId() : null;
            UUID qttShippingServiceId = quote != null && quote.getShippingService() != null ? quote.getShippingService().getShippingServiceId() : null;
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

    public void createValidation(Headers headers, QuoteCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (createDto.masterQuoteId() != null) {

            MasterQuote masterQuote = masterQuoteRepository.findByMasterQuoteId(createDto.masterQuoteId());

            if (masterQuote == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "MASTER_QUOTE_ID_NOT_FOUND");
            }

            if (!errStatus && masterQuote.getAwardedStatus() != null && masterQuote.getAwardedStatus() == 1) {
                errStatus = true;
                errCode = HttpStatus.FORBIDDEN;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CANNOT_BE_CHANGED_QUOTE_ALREADY_AWARDED");
            }
        }

        if (!errStatus && createDto.customerId() != null) {

            Customer customer = customerRepository.findByCustomerId(createDto.customerId());
            if (customer == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_NOT_FOUND");
            }
        }

        if (!errStatus){

            if (createDto.customerId() != null) {

                if (Strings.isBlank(createDto.contactName())){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTACT_NAME_REQUIRED");
                }
                if (!errStatus && Strings.isBlank(createDto.contactPhone())){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTACT_PHONE_REQUIRED");
                }
                if (!errStatus && Strings.isBlank(createDto.customerAddress())){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ADDRESS_REQUIRED");
                }
                if (!errStatus && Strings.isBlank(createDto.customerPosition())){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "POSITION_REQUIRED");
                }

            }
        }

        if (!errStatus && createDto.activeAt().isAfter(createDto.expireAt())){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "EXPIRE_DATE_MUST_BE_GREATER_THAN_ACTIVE_DATE");
        }

        if (!errStatus) {

            for (QuoteSectionSaveDto quoteSectionSave : createDto.quoteSections()) {

                if (Strings.isBlank(quoteSectionSave.sectionTitle())){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SECTION_TITLE_REQUIRED");
                    break;
                }

                if (quoteSectionSave.quoteItemCharges() != null) {

                    for (QuoteItemChargeSaveDto statement : quoteSectionSave.quoteItemCharges()) {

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

                        if (statement.chargeableOptionId() == null) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CHARGEABLE_OPTION_ID_REQUIRED");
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

                    }
                }

            }
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }


    public void updateValidation(Headers headers, QuoteUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (updateDto.masterQuoteId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "MASTER_QUOTE_ID_REQUIRED");
        }

        if (updateDto.quoteId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_ID_REQUIRED");
        }

        if (!errStatus) {

            MasterQuote masterQuote = masterQuoteRepository.findByMasterQuoteId(updateDto.masterQuoteId());

            if (masterQuote == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "MASTER_QUOTE_ID_NOT_FOUND");
            }

            if (!errStatus && masterQuote.getAwardedStatus() != null && masterQuote.getAwardedStatus() == 1) {
                errStatus = true;
                errCode = HttpStatus.FORBIDDEN;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CANNOT_BE_CHANGED_QUOTE_ALREADY_AWARDED");
            }

            if (!errStatus) {

                Quote quote = quoteRepository.findByQuoteId(updateDto.quoteId());

                if (quote == null) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_ID_NOT_FOUND");
                }

                if (!errStatus){

                    checkOperationPermission(headers, masterQuote.getMasterQuoteId(), "UPD");

                }
            }

            if (!errStatus){

                if (updateDto.customerId() != null) {

                    if (Strings.isBlank(updateDto.contactName())){
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTACT_NAME_REQUIRED");
                    }
                    if (!errStatus && Strings.isBlank(updateDto.contactPhone())){
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTACT_PHONE_REQUIRED");
                    }
                    if (!errStatus && Strings.isBlank(updateDto.customerAddress())){
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ADDRESS_REQUIRED");
                    }
                    if (!errStatus && Strings.isBlank(updateDto.customerPosition())){
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "POSITION_REQUIRED");
                    }

                }
            }
        }

        if (!errStatus){

            for (QuoteSectionSaveDto quoteSectionSave : updateDto.quoteSections()) {

                if (Strings.isBlank(quoteSectionSave.sectionTitle())){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SECTION_TITLE_REQUIRED");
                    break;
                }

                if (quoteSectionSave.quoteItemCharges() != null) {

                    for (QuoteItemChargeSaveDto statement : quoteSectionSave.quoteItemCharges()) {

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

                        if (statement.chargeableOptionId() == null) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CHARGEABLE_OPTION_ID_REQUIRED");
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

                    }
                }

            }
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }

    public void deleteValidation(Headers headers, MasterQuoteDeleteDto deleteDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (deleteDto.masterQuoteId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "MASTER_QUOTE_ID_REQUIRED");
        }

        if (!errStatus && Strings.isBlank(deleteDto.deletedRemark())) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DELETED_REMARK_REQUIRED");
        }

        if (!errStatus) {

            MasterQuote masterQuote = masterQuoteRepository.findByMasterQuoteId(deleteDto.masterQuoteId());

            if (masterQuote == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "MASTER_QUOTE_ID_NOT_FOUND");
            }

        }

        if(!errStatus){

            checkOperationPermission(headers, deleteDto.masterQuoteId(), "DEL");

        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public void updateToAwardedValidation(Headers headers, MasterQuoteUpdateAwardedDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Quote quote = null;

        if (updateDto.masterQuoteId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_ID_REQUIRED");
        }

        if (!errStatus) {

            MasterQuote masterQuote = masterQuoteRepository.findByMasterQuoteId(updateDto.masterQuoteId());

            if (masterQuote == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "MASTER_QUOTE_ID_NOT_FOUND");
            }

            if (!errStatus) {

                quote = quoteRepository.findByQuoteIdActive(masterQuote.getLastQuote() != null ? masterQuote.getLastQuote().getQuoteId() : null);

                if (quote == null) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_ID_NOT_FOUND");
                }
            }

            if (!errStatus && masterQuote.getCustomer() == null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CUSTOMER_ID_REQUIRED");
            }

            if (!errStatus && quote.getShippingService() == null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "SHIPPING_SERVICE_ID_REQUIRED");
            }

            if (!errStatus && quote.getCurrency() == null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CURRENCY_ID_REQUIRED");
            }


            if(!errStatus && updateDto.awardedReferenceFileManagerId() == null){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "UPLOAD_FILE_REFERENCE_REQUIRED");
            }
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public void billValidation(Headers headers, List<UUID> quoteIds) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (quoteIds == null || quoteIds.isEmpty()) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_ID_REQUIRED");
        }

        if (!errStatus) {

            for (UUID quoteId : quoteIds) {

                if (quoteId == null) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_ID_REQUIRED");
                }

                if (!errStatus) {

                    Quote quote = quoteRepository.findByQuoteId(quoteId);

                    if (quote == null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUOTE_ID_NOT_FOUND");
                    }
                }
            }
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }

    public Quote data(Headers headers, Quote quote, Integer updateStatus){

        Quote data = null;
        MasterQuote masterQuoteData = null;

        String masterQuoteNumber = null;
        String quoteNumber = null;

        if (updateStatus == 0){

            data = new Quote();

            // MASTER QUOTE

            if (quote.getMasterQuote().getMasterQuoteId() == null){

                masterQuoteData = new MasterQuote();

                masterQuoteData.setCompany(headers.getCompany());

                masterQuoteNumber = quote.getMasterQuote() != null && quote.getMasterQuote().getMasterQuoteNumber() != null  ? quote.getMasterQuote().getMasterQuoteNumber().strAccept(20).replace(" ", "").trim().toUpperCase() : generateQuoteNumber();
                quoteNumber = masterQuoteNumber + " (01)";

                masterQuoteData.setMasterQuoteNumber(masterQuoteNumber);
                masterQuoteData.setCustomer((quote.getMasterQuote() != null && quote.getMasterQuote().getCustomer() != null) ? quote.getMasterQuote().getCustomer() : null);

                masterQuoteData.setCreatedBy(headers.getOperatedBy());
                masterQuoteData.setCreatedAt(headers.getOperatedAt());

            }
            else {

                masterQuoteData = masterQuoteRepository.findByMasterQuoteId(quote.getMasterQuote().getMasterQuoteId());
                masterQuoteNumber = masterQuoteData.getMasterQuoteNumber();

                int quoteSequence = quoteRepository.countByMasterQuoteId(masterQuoteData.getMasterQuoteId());
                quoteNumber = masterQuoteNumber + " (" + String.format("%02d", quoteSequence + 1) + ")";

                if (masterQuoteData.getCustomer() == null){
                    masterQuoteData.setCustomer((quote.getMasterQuote() != null && quote.getMasterQuote().getCustomer() != null) ? quote.getMasterQuote().getCustomer() : null);
                }

                masterQuoteData.setUpdatedBy(headers.getOperatedBy());
                masterQuoteData.setUpdatedAt(headers.getOperatedAt());

            }

            // END MASTER QUOTE

            data.setQuoteId(null);
            data.setQuoteNumber(quoteNumber);

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());

        }
        else {

            masterQuoteData = masterQuoteRepository.findByMasterQuoteId(quote.getMasterQuote().getMasterQuoteId());

            if (masterQuoteData.getCustomer() == null){
                masterQuoteData.setCustomer((quote.getMasterQuote() != null && quote.getMasterQuote().getCustomer() != null) ? quote.getMasterQuote().getCustomer() : null);
            }

            data = quoteRepository.findByQuoteId(quote.getQuoteId());

            data.setUpdatedAt(headers.getOperatedAt());
            data.setUpdatedBy(headers.getOperatedBy());

            masterQuoteData.setUpdatedAt(headers.getOperatedAt());
            masterQuoteData.setUpdatedBy(headers.getOperatedBy());
        }


        masterQuoteData.setActiveAt(quote.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), quote.getActiveAt()) : data.getActiveAt());
        masterQuoteData.setExpireAt(quote.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), quote.getExpireAt()) : null);

        masterQuoteData.setOperationStatus(1);
        masterQuoteData.setVisibleStatus(1);
        masterQuoteData.setEnableStatus(1);
        masterQuoteData.setDeletedStatus(0);

        data.setMasterQuote(masterQuoteData);

        data.setSalesmanTeam(quote.getSalesmanTeam());

        // SET Customer Information
        Customer customer = (masterQuoteData.getCustomer() != null && masterQuoteData.getCustomer().getCustomerId() != null) ? customerRepository.findByCustomerIdActive(masterQuoteData.getCustomer().getCustomerId()) : null;

        if (data.getCustomer() == null) {
            data.setCustomer(customer);
        }

        data.setCustomerName(customer != null ? customer.getCustomerName().strAccept(100) : null);
        data.setCustomerAddress(quote.getCustomerAddress().strAccept(250));
        data.setContactName(quote.getContactName().strAccept(100));
        data.setContactPhone(quote.getContactPhone().strAccept(100));
        data.setContactEmail(quote.getContactEmail().strAccept(100));
        data.setCustomerPosition(quote.getCustomerPosition().strAccept(100));

        data.setShippingService(quote.getShippingService());

        // SET Origin Location
        data.setOriginCountry(quote.getOriginCountry());
        data.setOriginProvince(quote.getOriginProvince());
        data.setOriginDistrict(quote.getOriginDistrict());
        data.setOriginCommune(quote.getOriginCommune());
        data.setOriginVillage(quote.getOriginVillage());

        // SET Destination Location
        data.setDestinationCountry(quote.getDestinationCountry());
        data.setDestinationProvince(quote.getDestinationProvince());
        data.setDestinationDistrict(quote.getDestinationDistrict());
        data.setDestinationCommune(quote.getDestinationCommune());
        data.setDestinationVillage(quote.getDestinationVillage());

        data.setPaymentTermSecond(quote.getPaymentTermSecond());

        data.setCurrency(quote.getCurrency());
        data.setVatRate(quote.getVatRate() != null ? quote.getVatRate() : 0);

        List<UUID> deletedQuoteCommodityIds = quote.getDeletedQuoteCommodityIds() != null ? appUtil.excludeUUIDBlank(quote.getDeletedQuoteCommodityIds()) : new ArrayList<>();
        List<QuoteCommodity> quoteCommodities = quote.getQuoteCommodities() != null ? quote.getQuoteCommodities() : new ArrayList<>();

        // REMOVE COMMODITY DUPLICATE VALUE
        List<QuoteCommodity> newQuoteCommodities = new ArrayList<>();

        for(QuoteCommodity quoteCommodity : quoteCommodities){

            boolean isExist = false;

            for (int j = 0; j <= newQuoteCommodities.size() - 1; j++) {

                if (newQuoteCommodities.get(j).getCommodity().getCommodityId().equals(quoteCommodity.getCommodity().getCommodityId())) {
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {

                newQuoteCommodities.add(quoteCommodity);

            }
        }
        quoteCommodities = newQuoteCommodities;

        // END REMOVE COMMODITY DUPLICATE VALUE

        for(QuoteCommodity quoteCommodity : quoteCommodities){

            if (data.getQuoteId() != null) {

                QuoteCommodity commodityExist = quoteCommodityRepository.findExistQuote(quote.getQuoteId(), quoteCommodity.getCommodity().getCommodityId());

                if (commodityExist != null) {

                    // REPLACE QUOTE COMMODITY ID IF IT IS EXIST
                    if (quoteCommodity.getQuoteCommodityId() == null){

                        quoteCommodity.setQuoteCommodityId(commodityExist.getQuoteCommodityId());
                    }

                    // REMOVE DELETED QUOTE COMMODITY IF IT EXISTS IN DELETED QUOTE COMMODITY IDS
                    boolean deleteExist = false;
                    for (UUID deletedQuoteCommodityId : deletedQuoteCommodityIds) {

                        if (deletedQuoteCommodityId.equals(quoteCommodity.getQuoteCommodityId())) {

                            deleteExist = true;
                            break;

                        }
                    }

                    if (deleteExist) {
                        deletedQuoteCommodityIds = appUtil.removeArrayElement(deletedQuoteCommodityIds, quoteCommodity.getQuoteCommodityId());
                    }
                }
            }
            else {
                quoteCommodity.setQuoteCommodityId(null);
            }
        }

        data.setQuoteCommodities(quoteCommodities);
        data.setDeletedQuoteCommodityIds(quote.getQuoteId() !=null ? deletedQuoteCommodityIds : new ArrayList<>());

        List<UUID> deletedQuoteSectionIds = quote.getDeletedQuoteSectionIds() != null ? appUtil.excludeUUIDBlank(quote.getDeletedQuoteSectionIds()) : new ArrayList<>();
        List<QuoteSection> quoteSections = quote.getQuoteSections() != null ? quote.getQuoteSections() : new ArrayList<>();

        for (QuoteSection quoteSection : quoteSections) {

            if (data.getQuoteId() != null) {

                // REMOVE DELETED QUOTE INVOICE STATEMENT IF IT EXISTS IN DELETED QUOTE INVOICE STATEMENT IDS
                boolean deleteExist = false;
                for (UUID deletedQuoteSectionId : deletedQuoteSectionIds) {

                    if (deletedQuoteSectionId.equals(quoteSection.getQuoteSectionId())) {

                        deleteExist = true;
                        break;

                    }
                }

                if (deleteExist) {
                    deletedQuoteSectionIds = appUtil.removeArrayElement(deletedQuoteSectionIds, quoteSection.getQuoteSectionId());
                }
            }
            else {
                quoteSection.setQuoteSectionId(null);
            }

            List<UUID> deletedQuoteItemChargeIds = quoteSection.getDeletedQuoteItemChargeIds() != null ? appUtil.excludeUUIDBlank(quoteSection.getDeletedQuoteItemChargeIds()) : new ArrayList<>();
            List<QuoteItemCharge> quoteItemCharges = quoteSection.getQuoteItemCharges() != null ? quoteSection.getQuoteItemCharges() : new ArrayList<>();

            for (QuoteItemCharge quoteItemCharge : quoteItemCharges) {

                quoteItemCharge.setCurrency(quote.getCurrency());

                if (data.getQuoteId() != null) {

                    // REMOVE DELETED QUOTE INVOICE STATEMENT IF IT EXISTS IN DELETED QUOTE INVOICE STATEMENT IDS
                    boolean deleteExist = false;
                    for (UUID deletedQuoteItemChargeId : deletedQuoteItemChargeIds) {

                        if (deletedQuoteItemChargeId.equals(quoteItemCharge.getQuoteItemChargeId())) {

                            deleteExist = true;
                            break;

                        }
                    }

                    if (deleteExist) {
                        deletedQuoteItemChargeIds = appUtil.removeArrayElement(deletedQuoteItemChargeIds, quoteItemCharge.getQuoteItemChargeId());
                    }
                }
                else {
                    quoteItemCharge.setQuoteItemChargeId(null);
                }

            }


            quoteSection.setQuoteItemCharges(quoteItemCharges);
            quoteSection.setDeletedQuoteItemChargeIds(quote.getQuoteId() != null ? deletedQuoteItemChargeIds : new ArrayList<>());
            
        }

        data.setVatRate(quote.getVatRate() != null ? quote.getVatRate() : 0);

        data.setQuoteSections(quoteSections);
        data.setDeletedQuoteSectionIds(quote.getQuoteId() != null ? deletedQuoteSectionIds : new ArrayList<>());

        data.setQuoteRemark(quote.getQuoteRemark().strAccept(250));

        if (data.getQuoteId() == null) {
            data.setIssuedAt(quote.getIssuedAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), quote.getIssuedAt()) : null);
        }

        data.setActiveAt(quote.getActiveAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), quote.getActiveAt()) : data.getActiveAt());
        data.setExpireAt(quote.getExpireAt() != null ? appUtil.localDateTimeToUTC(headers.getTimezone(), quote.getExpireAt()) : null);

        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(1);
        data.setDeletedStatus(0);

        return data;
    }

    public MasterQuote updateToAwardedData (Headers headers, MasterQuote masterQuote) {

        MasterQuote data = masterQuoteRepository.findByMasterQuoteId(masterQuote.getMasterQuoteId());

        MasterQuote awarded = masterQuote.getMasterQuoteId() != null ? masterQuoteRepository.findAwardedStatusByMasterQuoteId(masterQuote.getMasterQuoteId()) : null;

        if(data != null && awarded == null) {

            data.setAwardedStatus(1);
            data.setAwardedBy(headers.getOperatedBy());
            data.setAwardedAt(headers.getOperatedAt());
            data.setAwardedReferenceFileManager(masterQuote.getAwardedReferenceFileManager());

        }

        return data;
    }

    public MasterQuote delete(Headers headers, MasterQuote masterQuote) {

        MasterQuote data = masterQuoteRepository.findByMasterQuoteId(masterQuote.getMasterQuoteId());

        if (data != null) {
            data.setDeletedStatus(1);
            data.setDeletedRemark(masterQuote.getDeletedRemark() != null ? masterQuote.getDeletedRemark().strAccept(250) : null);
            data.setDeletedAt(headers.getOperatedAt());
            data.setDeletedBy(headers.getOperatedBy());
        }

        return data;
    }


}


