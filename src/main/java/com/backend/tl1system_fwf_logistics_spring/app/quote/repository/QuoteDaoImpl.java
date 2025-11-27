
package com.backend.tl1system_fwf_logistics_spring.app.quote.repository;

import com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.util.ChargeableOptionUtil;
import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.currency.util.CurrencyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customer.util.CustomerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.util.FileManagerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.util.ItemChargeTypeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model.MasterQuote;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.repository.MasterQuoteRepository;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.quote.model.Quote;
import com.backend.tl1system_fwf_logistics_spring.app.quote.util.QuoteUtil;
import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.util.QuoteCommodityUtil;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.util.QuoteItemChargeUtil;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.util.QuoteSectionUtil;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.util.SalesmanTeamUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.repository.ShipmentRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shippingService.util.ShippingServiceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.app.village.util.VillageUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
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
public class QuoteDaoImpl implements QuoteDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;
    private final ShippingServiceUtil shippingServiceUtil;
    private final CustomerUtil customerUtil;
    private final CountryUtil countryUtil;
    private final ProvinceUtil provinceUtil;
    private final DistrictUtil districtUtil;
    private final CommuneUtil communeUtil;
    private final VillageUtil villageUtil;
    private final CurrencyUtil currencyUtil;
    private final SalesmanTeamUtil salesmanTeamUtil;
    private final QuoteCommodityUtil quoteCommodityUtil;
    private final QuoteSectionUtil quoteSectionUtil;
    private final QuoteItemChargeUtil quoteItemChargeUtil;
    private final FileManagerUtil fileManagerUtil;
    private final ShipmentRepository shipmentRepository;
    private final ChargeableOptionUtil chargeableOptionUtil;
    private final QuoteRepository quoteRepository;
    private final ItemChargeTypeUtil itemChargeTypeUtil;
    private final QuoteUtil quoteUtil;
    private final MasterQuoteRepository masterQuoteRepository;


    private SQL quoteItemChargeSql(Headers headers, UUID quoteSectionId) {

        SQL sql = new SQL();

        sql.FROM("quote_item_charge qis");

        sql.JOIN("quote_section as qse on qse.quote_section_id = qis.quote_section_id and qse.enable_status = 1 and qse.deleted_status = 0");

        sql.JOIN("chargeable_option as chb on chb.chargeable_option_id = qis.chargeable_option_id");
        sql.LEFT_OUTER_JOIN("chargeable_option_title as chbt on chbt.chargeable_option_id = chb.chargeable_option_id and chbt.lang = '"+ headers.getLanguage() +"' and chbt.enable_status = 1 and chbt.deleted_status = 0");

        sql.WHERE("qis.quote_section_id" + appUtil.uuidToStringWithQuote(quoteSectionId));

        sql.AND();
        sql.WHERE("qis.enable_status = 1", "qis.deleted_status = 0");

        sql.SELECT("qis.item_charge_title as statement_title");
        sql.SELECT("chb.chargeable_option_code");
        sql.SELECT("COALESCE(chbt.chargeable_option_title, chb.chargeable_option_title) as chargeable_option_title_lang");
        sql.SELECT("qis.quantity");
        sql.SELECT("qis.amount");
        sql.SELECT("qis.amount_usd");
        sql.SELECT("qis.total_amount");
        sql.SELECT("qis.total_amount_usd");
        sql.SELECT("qis.vat_rate");
        sql.SELECT("qis.vat_amount");
        sql.SELECT("qis.vat_amount_usd");
        sql.SELECT("qis.grand_total_amount");
        sql.SELECT("qis.grand_total_amount_usd");


        return sql;
    }

    private SQL quoteReimbursementStatementSql(Headers headers, UUID quoteSectionId) {

        SQL sql = new SQL();

        sql.FROM("quote_reimbursement_statement qrs");

        sql.JOIN("quote_section as qse on qse.quote_section_id = qrs.quote_section_id and qse.enable_status = 1 and qse.deleted_status = 0");

        sql.JOIN("chargeable_option as chb on chb.chargeable_option_id = qrs.chargeable_option_id");
        sql.LEFT_OUTER_JOIN("chargeable_option_title as chbt on chbt.chargeable_option_id = chb.chargeable_option_id and chbt.lang = '"+ headers.getLanguage() +"' and chbt.enable_status = 1 and chbt.deleted_status = 0");

        sql.WHERE("qrs.quote_section_id" + appUtil.uuidToStringWithQuote(quoteSectionId));

        sql.AND();
        sql.WHERE("qrs.enable_status = 1", "qrs.deleted_status = 0");

        sql.SELECT("CONCAT(qrs.reimbursement_statement_title, '(AGAINST RECEIPT)') as statement_title");
        sql.SELECT("chb.chargeable_option_code");
        sql.SELECT("COALESCE(chbt.chargeable_option_title, chb.chargeable_option_title) as chargeable_option_title_lang");
        sql.SELECT("qrs.quantity");
        sql.SELECT("qrs.amount");
        sql.SELECT("qrs.amount_usd");
        sql.SELECT("qrs.total_amount");
        sql.SELECT("qrs.total_amount_usd");
        sql.SELECT("qrs.vat_rate");
        sql.SELECT("qrs.vat_amount");
        sql.SELECT("qrs.vat_amount_usd");
        sql.SELECT("qrs.grand_total_amount");
        sql.SELECT("qrs.grand_total_amount_usd");

        return sql;
    }

    private List<Map<String, Object>> getItemSectionList(Headers headers, UUID quoteId) {

        SQL sql = new SQL();

        sql.FROM("quote_section as qse");

        sql.WHERE("qse.quote_id" + appUtil.uuidToStringWithQuote(quoteId));

        sql.AND();
        sql.WHERE("qse.enable_status = 1", "qse.deleted_status = 0");

        sql.SELECT("qse.quote_section_id");
        sql.SELECT("qse.section_title");

        sql.ORDER_BY("qse.section_order");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("quoteSectionId", appUtil.hasColumn(rs, "quote_section_id"));
            objMap.put("sectionTitle", appUtil.hasColumn(rs, "section_title"));
            objMap.put("statements", getItemChargedList(headers, (UUID) appUtil.hasColumn(rs, "quote_section_id")));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }

    private List<Map<String, Object>> getItemChargedList(Headers headers, UUID quoteSectionId) {

        SQL sql = new SQL();

        sql.SELECT("* from (" + quoteItemChargeSql(headers, quoteSectionId) + " UNION ALL " + quoteReimbursementStatementSql(headers, quoteSectionId) + ") as inv_charged");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("statementTitle", appUtil.hasColumn(rs, "statement_title"));
            objMap.put("chargeableOptionCode", appUtil.hasColumn(rs, "chargeable_option_code"));
            objMap.put("chargeableOptionTitle", appUtil.hasColumn(rs, "chargeable_option_title_lang"));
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

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("masterQuoteId", appUtil.hasColumn(rs, "master_quote_id"));
            objMap.put("masterQuoteNumber", appUtil.hasColumn(rs, "master_quote_number"));
            objMap.put("quoteId", appUtil.hasColumn(rs, "quote_id"));
            objMap.put("quoteNumber", appUtil.hasColumn(rs, "quote_number"));
            objMap.put("awardedStatus", appUtil.hasColumn(rs, "awarded_status") != null ? appUtil.hasColumn(rs, "awarded_status") : 0);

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
                            customerMap.put("customerCode", appUtil.hasColumn(rs, "customer_code"));
                            customerMap.put("customerName", appUtil.hasColumn(rs, "customer_name_lang"));
                            objMap.put("customer", (customerMap.get("customerId") != null && customerMap.get("customerCode") != null && customerMap.get("customerName") != null) ? customerMap : customerUtil.getSelectionByCustomerId(headers, (UUID) customerMap.get("customerId"), false));
                            break;

                        case "shippingService":
                            Map<String, Object> shippingServiceMap = new LinkedHashMap<>();
                            shippingServiceMap.put("shippingServiceId", appUtil.hasColumn(rs, "shipping_service_id"));
                            shippingServiceMap.put("shippingServiceCode", appUtil.hasColumn(rs, "shipping_service_code"));
                            shippingServiceMap.put("shippingServiceTitle", appUtil.hasColumn(rs, "shipping_service_title_lang"));
                            objMap.put("shippingService", (shippingServiceMap.get("shippingServiceId") != null && shippingServiceMap.get("shippingServiceCode") != null && shippingServiceMap.get("shippingServiceTitle") != null) ? shippingServiceMap : shippingServiceUtil.getSelectionByShippingServiceId(headers, (UUID) shippingServiceMap.get("shippingServiceId"), false));
                            break;

                        case "originLocation":
                            countryMap = new LinkedHashMap<>();
                            countryMap.put("countryId", appUtil.hasColumn(rs, "orctr_origin_country_id"));
                            countryMap.put("countryCode", appUtil.hasColumn(rs, "orctr_origin_country_code"));
                            countryMap.put("countryTitle", appUtil.hasColumn(rs, "orctr_origin_country_title_lang"));
                            objMap.put("originCountry", (countryMap.get("countryId") != null && countryMap.get("countryCode") != null && countryMap.get("countryTitle") != null) ? countryMap : countryUtil.getSelectionByCountryId(headers, (UUID) countryMap.get("countryId"), false));

                            provinceMap = new LinkedHashMap<>();
                            provinceMap.put("provinceId", appUtil.hasColumn(rs, "orprv_origin_province_id"));
                            provinceMap.put("provinceCode", appUtil.hasColumn(rs, "orprv_origin_province_code"));
                            provinceMap.put("provinceTitle", appUtil.hasColumn(rs, "orprv_origin_province_title_lang"));
                            objMap.put("originProvince", (provinceMap.get("provinceId") != null && provinceMap.get("provinceCode") != null && provinceMap.get("provinceTitle") != null) ? provinceMap : provinceUtil.getSelectionByProvinceId(headers, (UUID) provinceMap.get("provinceId"), false));

                            districtMap = new LinkedHashMap<>();
                            districtMap.put("districtId", appUtil.hasColumn(rs, "ordst_origin_district_id"));
                            districtMap.put("districtCode", appUtil.hasColumn(rs, "ordst_origin_district_code"));
                            districtMap.put("districtTitle", appUtil.hasColumn(rs, "ordst_origin_district_title_lang"));
                            objMap.put("originDistrict", (districtMap.get("districtId") != null && districtMap.get("districtCode") != null && districtMap.get("districtTitle") != null) ? districtMap : districtUtil.getSelectionByDistrictId(headers, (UUID) districtMap.get("districtId"), false));

                            communeMap = new LinkedHashMap<>();
                            communeMap.put("communeId", appUtil.hasColumn(rs, "orcom_origin_commune_id"));
                            communeMap.put("communeCode", appUtil.hasColumn(rs, "orcom_origin_commune_code"));
                            communeMap.put("communeTitle", appUtil.hasColumn(rs, "orcom_origin_commune_title_lang"));
                            objMap.put("originCommune", (communeMap.get("communeId") != null && communeMap.get("communeCode") != null && communeMap.get("communeTitle") != null) ? communeMap : communeUtil.getSelectionByCommuneId(headers, (UUID) communeMap.get("communeId"), false));

                            villageMap = new LinkedHashMap<>();
                            villageMap.put("villageId", appUtil.hasColumn(rs, "orvlg_origin_village_id"));
                            villageMap.put("villageCode", appUtil.hasColumn(rs, "orvlg_origin_village_code"));
                            villageMap.put("villageTitle", appUtil.hasColumn(rs, "orvlg_origin_village_title_lang"));
                            objMap.put("originVillage", (villageMap.get("villageId") != null && villageMap.get("villageCode") != null && villageMap.get("villageTitle") != null) ? villageMap : villageUtil.getSelectionByVillageId(headers, (UUID) villageMap.get("villageId"), false));
                            break;

                        case "destinationLocation":
                            countryMap = new LinkedHashMap<>();
                            countryMap.put("countryId", appUtil.hasColumn(rs, "dctr_destination_country_id"));
                            countryMap.put("countryCode", appUtil.hasColumn(rs, "dctr_destination_country_code"));
                            countryMap.put("countryTitle", appUtil.hasColumn(rs, "dctr_destination_country_title_lang"));
                            objMap.put("destinationCountry", (countryMap.get("countryId") != null && countryMap.get("countryCode") != null && countryMap.get("countryTitle") != null) ? countryMap : countryUtil.getSelectionByCountryId(headers, (UUID) countryMap.get("countryId"), false));

                            provinceMap = new LinkedHashMap<>();
                            provinceMap.put("provinceId", appUtil.hasColumn(rs, "dprv_destination_province_id"));
                            provinceMap.put("provinceCode", appUtil.hasColumn(rs, "dprv_destination_province_code"));
                            provinceMap.put("provinceTitle", appUtil.hasColumn(rs, "dprv_destination_province_title_lang"));
                            objMap.put("destinationProvince", (provinceMap.get("provinceId") != null && provinceMap.get("provinceCode") != null && provinceMap.get("provinceTitle") != null) ? provinceMap : provinceUtil.getSelectionByProvinceId(headers, (UUID) provinceMap.get("provinceId"), false));

                            districtMap = new LinkedHashMap<>();
                            districtMap.put("districtId", appUtil.hasColumn(rs, "ddst_destination_district_id"));
                            districtMap.put("districtCode", appUtil.hasColumn(rs, "ddst_destination_district_code"));
                            districtMap.put("districtTitle", appUtil.hasColumn(rs, "ddst_destination_district_title_lang"));
                            objMap.put("destinationDistrict", (districtMap.get("districtId") != null && districtMap.get("districtCode") != null && districtMap.get("districtTitle") != null) ? districtMap : districtUtil.getSelectionByDistrictId(headers, (UUID) districtMap.get("districtId"), false));

                            communeMap = new LinkedHashMap<>();
                            communeMap.put("communeId", appUtil.hasColumn(rs, "dcom_destination_commune_id"));
                            communeMap.put("communeCode", appUtil.hasColumn(rs, "dcom_destination_commune_code"));
                            communeMap.put("communeTitle", appUtil.hasColumn(rs, "dcom_destination_commune_title_lang"));
                            objMap.put("destinationCommune", (communeMap.get("communeId") != null && communeMap.get("communeCode") != null && communeMap.get("communeTitle") != null) ? communeMap : communeUtil.getSelectionByCommuneId(headers, (UUID) communeMap.get("communeId"), false));

                            villageMap = new LinkedHashMap<>();
                            villageMap.put("villageId", appUtil.hasColumn(rs, "dvlg_destination_village_id"));
                            villageMap.put("villageCode", appUtil.hasColumn(rs, "dvlg_destination_village_code"));
                            villageMap.put("villageTitle", appUtil.hasColumn(rs, "dvlg_destination_village_title_lang"));
                            objMap.put("destinationVillage", (villageMap.get("villageId") != null && villageMap.get("villageCode") != null && villageMap.get("villageTitle") != null) ? villageMap : villageUtil.getSelectionByVillageId(headers, (UUID) villageMap.get("villageId"), false));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "mqt_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "mqt_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "mqt_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "mqt_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "mqt_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "mqt_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "mqt_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "mqt_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "mqt_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "mqt_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "mqt_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "mqt_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "mqt_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "mqt_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "mqt_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "mqt_updated_at")));
                            break;

                        case "activeAt":
                            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "mqt_active_at")));
                            break;

                        case "expireAt":
                            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "mqt_expire_at")));
                            break;

                        default:
                            break;

                    }
                }
            }

            return objMap;
        };
    }

    private RowMapper<Map<String, Object>> invoiceChargedShipmentMapper(Headers headers, Shipment shipment, Integer status) {

        return (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            String chargeableOptionCode = appUtil.hasColumn(rs, "chargeable_option_code") != null ? (String) appUtil.hasColumn(rs, "chargeable_option_code") : null;
            double quoteQty = appUtil.hasColumn(rs, "quantity") != null ? (Double) appUtil.hasColumn(rs, "quantity") : 0;
            double amount = appUtil.hasColumn(rs, "amount")  != null ? appUtil.roundNumber((Double) appUtil.hasColumn(rs, "amount"), 2) : 0;
            Double vatRate = appUtil.hasColumn(rs, "vat_rate")  != null ? appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_rate"), 2) : null;
            double vatAmount = 0;
            Double quantity = null;
            double totalAmount = 0;
            double grandTotalAmount = 0;

            if (shipment != null && chargeableOptionCode != null) {

                // Container Charge
                if (chargeableOptionCode.equals("CNT") && !shipment.getShipmentContainers().isEmpty()) {
                    quantity = quoteQty > 0 ? shipment.getShipmentContainers().size() * quoteQty : 0;
                    quantity = appUtil.roundNumber(quantity, 3);
                    vatAmount = appUtil.roundNumber(amount * quantity * (vatRate == null ? 0 : vatRate) / 100, 2);
                    totalAmount = appUtil.roundNumber((amount * quantity) , 2);
                    grandTotalAmount = appUtil.roundNumber((amount * quantity) + vatAmount , 2);
                    quantity = quantity > 0 ? quantity : null;

                }
                // CBM Charge
                else if (chargeableOptionCode.equals("CBM") && shipment.getTotalCbm() != null && shipment.getTotalCbm() > 0) {
                    double totalCbm = appUtil.roundNumber(shipment.getTotalCbm(), 3);
                    quantity = quoteQty > 0 ? totalCbm * quoteQty : 0;
                    quantity = appUtil.roundNumber(quantity, 3);
                    vatAmount = appUtil.roundNumber(amount * quantity * (vatRate == null ? 0 : vatRate) / 100, 2);
                    totalAmount = appUtil.roundNumber((amount * quantity) , 2);
                    grandTotalAmount = appUtil.roundNumber((amount * quantity) + vatAmount , 2);
                    quantity = quantity > 0 ? quantity : null;

                }
                // KGS Charge
                else if (chargeableOptionCode.equals("KGS") && shipment.getTotalWeight() != null && shipment.getTotalWeight() > 0) {
                    double totalWeight = appUtil.roundNumber(shipment.getTotalWeight(), 3);
                    quantity = quoteQty > 0 ? totalWeight * quoteQty : 0;
                    quantity = appUtil.roundNumber(quantity, 3);
                    vatAmount = appUtil.roundNumber(amount * quantity * (vatRate == null ? 0 : vatRate) / 100, 2);
                    totalAmount = appUtil.roundNumber((amount * quantity) , 2);
                    grandTotalAmount = appUtil.roundNumber((amount * quantity) + vatAmount , 2);
                    quantity = quantity > 0 ? quantity : null;

                }

                // Unit Charge == PCS
                else if ((chargeableOptionCode.equals("UNT") || chargeableOptionCode.equals("PCS")) && shipment.getTotalPieceAmount() != null && shipment.getTotalPieceAmount() > 0) {
                    int totalPieceAmount = shipment.getTotalPieceAmount();
                    quantity = quoteQty > 0 ? totalPieceAmount * quoteQty : 0;
                    quantity = appUtil.roundNumber(quantity, 3);
                    vatAmount = appUtil.roundNumber(amount * quantity * (vatRate == null ? 0 : vatRate) / 100, 2);
                    totalAmount = appUtil.roundNumber((amount * quantity) , 2);
                    grandTotalAmount = appUtil.roundNumber((amount * quantity) + vatAmount , 2);
                    quantity = quantity > 0 ? quantity : null;

                }

                // Set Charge ****
                // Trip Charge ****

                // Per Package Charge
                else if (chargeableOptionCode.equals("PKG") && shipment.getTotalPackageAmount() != null && shipment.getTotalPackageAmount() > 0) {
                    int totalPackageAmount = shipment.getTotalPackageAmount();
                    quantity = quoteQty > 0 ? totalPackageAmount * quoteQty : 0;
                    quantity = appUtil.roundNumber(quantity, 3);
                    vatAmount = appUtil.roundNumber(amount * quantity * (vatRate == null ? 0 : vatRate) / 100, 2);
                    totalAmount = appUtil.roundNumber((amount * quantity) , 2);
                    grandTotalAmount = appUtil.roundNumber((amount * quantity) + vatAmount , 2);
                    quantity = quantity > 0 ? quantity : null;

                }
                // Per Shipment Charge
                else if (chargeableOptionCode.equals("SHT")) {
                    quantity = quoteQty > 0 ? 1 * quoteQty : 0;
                    quantity = appUtil.roundNumber(quantity, 3);
                    vatAmount = appUtil.roundNumber(amount * quantity * (vatRate == null ? 0 : vatRate) / 100, 2);
                    totalAmount = appUtil.roundNumber((amount * quantity) , 2);
                    grandTotalAmount = appUtil.roundNumber((amount * quantity) + vatAmount , 2);
                    quantity = quantity > 0 ? quantity : null;

                }

            }

            totalAmount = totalAmount > 0 ? totalAmount : amount;

            objMap.put("quoteId", appUtil.hasColumn(rs, "quote_id"));
            objMap.put("chargeableOption", chargeableOptionUtil.getSelectionByChargeableOptionId(headers, (UUID) appUtil.hasColumn(rs, "chargeable_option_id"), false));

            // ShipmentItemCharge
            if (status != null && status == 1) {
                objMap.put("itemChargeType", itemChargeTypeUtil.getSelectionByItemChargeTypeId(headers, (UUID) appUtil.hasColumn(rs, "item_charge_type_id"), false));
                objMap.put("itemChargeTitle", appUtil.hasColumn(rs, "item_charge_title"));
            }

            objMap.put("vatRate", vatRate);
            objMap.put("vatAmount", vatAmount);
            objMap.put("quantity", quantity);
            objMap.put("amount", amount);
            objMap.put("totalAmount", totalAmount);
            objMap.put("grandTotalAmount", grandTotalAmount);

            return objMap;
        };
    }


    private SQL listingSqlBuilder(Headers headers, Map<String, Object> filter, List<String> fields){

        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

        String search = (String) filter.get("search");

       // List<String> quoteCodes = (List<String>) filter.get("quoteCodes");
        List<UUID> customerIds = (List<UUID>) filter.get("customerIds");
        List<UUID> shippingServiceIds = (List<UUID>) filter.get("shippingServiceIds");
        List<String > masterQuoteNumbers  = (List<String>) filter.get("masterQuoteNumbers");

        List<String > salesReferenceIds  = (List<String>) filter.get("salesReferenceIds");
        UUID createdBy = (UUID) filter.get("createdBy");

        LocalDateTime createdFromAt = (LocalDateTime) filter.get("createdFromAt");
        LocalDateTime createdToAt = (LocalDateTime) filter.get("createdToAt");

        LocalDateTime activeFromAt = (LocalDateTime) filter.get("activeFromAt");
        LocalDateTime activeToAt = (LocalDateTime) filter.get("activeToAt");

        LocalDateTime expireFromAt = (LocalDateTime) filter.get("expireFromAt");
        LocalDateTime expireToAt = (LocalDateTime) filter.get("expireToAt");

        Integer activeStatus = (Integer) filter.get("activeStatus");

        SQL sql = new SQL();

        sql.FROM("master_quote as mqt");
        sql.JOIN("quote as qtt on qtt.quote_id = mqt.last_quote_id");

        if(aliasTables.contains("mqtcrb")){
            sql.LEFT_OUTER_JOIN("user_auth as mqtcrb on mqtcrb.user_auth_id = mqt.created_by");
        }

        if (aliasTables.contains("mqtupb")){

            sql.LEFT_OUTER_JOIN("user_auth as mqtupb on mqtupb.user_auth_id = mqt.updated_by");

        }

        if(aliasTables.contains("csm")){

            sql.LEFT_OUTER_JOIN("customer as csm on csm.customer_id = mqt.customer_id");
        }

        if (aliasTables.contains("ssv")){
            sql.LEFT_OUTER_JOIN("shipping_service as ssv on ssv.shipping_service_id = qtt.shipping_service_id");
            sql.LEFT_OUTER_JOIN("shipping_service_title as ssvt on ssvt.shipping_service_id = ssv.shipping_service_id and ssvt.lang = '"+ headers.getLanguage() +"' and ssvt.enable_status = 1 and ssvt.deleted_status = 0");
        }

        if(aliasTables.contains("orctr")){

            sql.LEFT_OUTER_JOIN("country as orctr on orctr.country_id = qtt.origin_country_id");
            sql.LEFT_OUTER_JOIN("country_title as orctrt on orctrt.country_id = orctr.country_id and orctrt.lang = '"+ headers.getLanguage() +"' and orctrt.enable_status = 1 and orctrt.deleted_status = 0");
        }
        if(aliasTables.contains("orprv")){

            sql.LEFT_OUTER_JOIN("province as orprv on orprv.province_id = qtt.origin_province_id");
            sql.LEFT_OUTER_JOIN("province_title as orprvt on orprvt.province_id = orprv.province_id and orprvt.lang = '"+ headers.getLanguage() +"' and orprvt.enable_status = 1 and orprvt.deleted_status = 0");
        }
        if(aliasTables.contains("ordst")){

            sql.LEFT_OUTER_JOIN("district as ordst on ordst.district_id = qtt.origin_district_id");
            sql.LEFT_OUTER_JOIN("district_title as ordstt on ordstt.district_id = ordst.district_id and ordstt.lang = '"+ headers.getLanguage() +"' and ordstt.enable_status = 1 and ordstt.deleted_status = 0");
        }
        if(aliasTables.contains("orcom")){

            sql.LEFT_OUTER_JOIN("commune as orcom on orcom.commune_id = qtt.origin_commune_id");
            sql.LEFT_OUTER_JOIN("commune_title as orcomt on orcomt.commune_id = orcom.commune_id and orcomt.lang = '"+ headers.getLanguage() +"' and orcomt.enable_status = 1 and orcomt.deleted_status = 0");
        }
        if(aliasTables.contains("orvlg")){

            sql.LEFT_OUTER_JOIN("village as orvlg on orvlg.village_id = qtt.origin_village_id");
            sql.LEFT_OUTER_JOIN("village_title as orvlgt on orvlgt.village_id = orvlg.village_id and orvlgt.lang = '"+ headers.getLanguage() +"' and orvlgt.enable_status = 1 and orvlgt.deleted_status = 0");
        }

        if(aliasTables.contains("dctr")){

            sql.LEFT_OUTER_JOIN("country as dctr on dctr.country_id = qtt.destination_country_id");
            sql.LEFT_OUTER_JOIN("country_title as dctrt on dctrt.country_id = dctr.country_id and dctrt.lang = '"+ headers.getLanguage() +"' and dctrt.enable_status = 1 and dctrt.deleted_status = 0");
        }
        if(aliasTables.contains("dprv")){

            sql.LEFT_OUTER_JOIN("province as dprv on dprv.province_id = qtt.destination_province_id");
            sql.LEFT_OUTER_JOIN("province_title as dprvt on dprvt.province_id = dprv.province_id and dprvt.lang = '"+ headers.getLanguage() +"' and dprvt.enable_status = 1 and dprvt.deleted_status = 0");
        }
        if(aliasTables.contains("ddst")){

            sql.LEFT_OUTER_JOIN("district as ddst on ddst.district_id = qtt.destination_district_id");
            sql.LEFT_OUTER_JOIN("district_title as ddstt on ddstt.district_id = ddst.district_id and ddstt.lang = '"+ headers.getLanguage() +"' and ddstt.enable_status = 1 and ddstt.deleted_status = 0");
        }
        if(aliasTables.contains("dcom")){

            sql.LEFT_OUTER_JOIN("commune as dcom on dcom.commune_id = qtt.destination_commune_id");
            sql.LEFT_OUTER_JOIN("commune_title as dcomt on dcomt.commune_id = dcom.commune_id and dcomt.lang = '"+ headers.getLanguage() +"' and dcomt.enable_status = 1 and dcomt.deleted_status = 0");
        }
        if(aliasTables.contains("dvlg")){

            sql.LEFT_OUTER_JOIN("village as dvlg on dvlg.village_id = qtt.destination_village_id");
            sql.LEFT_OUTER_JOIN("village_title as dvlgt on dvlgt.village_id = dvlg.village_id and dvlgt.lang = '"+ headers.getLanguage() +"' and dvlgt.enable_status = 1 and dvlgt.deleted_status = 0");
        }

        // WHERE
        sql.WHERE("mqt.visible_status = 1", "mqt.deleted_status = 0");


        if (customerIds != null && !customerIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, customerIds, 1);
            sql.AND();
            sql.WHERE("mqt.customer_id"  + strCondition);
        }

        if (shippingServiceIds != null && !shippingServiceIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, shippingServiceIds, 1);
            sql.AND();
            sql.WHERE("qtt.shipping_service_id" + strCondition);
        }

        if (masterQuoteNumbers != null && !masterQuoteNumbers.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, masterQuoteNumbers);
            sql.AND();
            sql.WHERE("lower(mqt.master_quote_number)" + strCondition);
        }

        if (salesReferenceIds != null && !salesReferenceIds.isEmpty()){

            sql.LEFT_OUTER_JOIN("salesman_team as smt on smt.salesman_team_id = qtt.salesman_team_id");

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, salesReferenceIds);
            sql.AND();
            sql.WHERE("lower(smt.sales_reference_id)"  + strCondition);
        }

        if (createdBy != null) {
            sql.AND();
            sql.WHERE("mqt.created_by" + appUtil.uuidToStringWithQuote(createdBy));
        }

        if (createdFromAt != null) {

            sql.AND();
            sql.WHERE("mqt.created_at >= '" + appUtil.localDateTimeToUTC(headers.getTimezone(), createdFromAt) + "'");

        }

        if (createdToAt != null) {

            sql.AND();
            sql.WHERE("mqt.created_at <= '" + appUtil.localDateTimeToUTC(headers.getTimezone(), createdToAt)  + "'");

        }

        if (activeFromAt != null) {

            sql.AND();
            sql.WHERE("mqt.active_at >= '" + appUtil.localDateTimeToUTC(headers.getTimezone(), activeFromAt) + "'");

        }

        if (activeToAt != null) {

            sql.AND();
            sql.WHERE("mqt.active_at <= '" + appUtil.localDateTimeToUTC(headers.getTimezone(), activeToAt)  + "'");

        }

        if (expireFromAt != null) {

            sql.AND();
            sql.WHERE("mqt.expire_at >= '" + appUtil.localDateTimeToUTC(headers.getTimezone(), expireFromAt) + "'");

        }

        if (expireToAt != null) {

            sql.AND();
            sql.WHERE("mqt.expire_at <= '" + appUtil.localDateTimeToUTC(headers.getTimezone(), expireToAt)  + "'");

        }

        if (activeStatus != null){

            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (mqt.active_at <= now() and (mqt.expire_at > now( ) or mqt.expire_at is null)) and mqt.enable_status = 1 and mqt.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }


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
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "qtt.id") : sql;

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
    public Map<String, Object> getDetailByMasterQuoteId(Headers headers, UUID masterQuoteId) {

        String language = appUtil.getLanguage(headers);
        SQL sql = new SQL();

        sql.FROM("master_quote as mqt");
        sql.JOIN("quote as qtt on qtt.quote_id = mqt.last_quote_id");

        sql.WHERE("mqt.master_quote_id" + appUtil.uuidToStringWithQuote(masterQuoteId));

        sql.AND();
        sql.WHERE("mqt.deleted_status = 0");

        sql.SELECT("mqt.master_quote_id");
        sql.SELECT("mqt.master_quote_number");
        sql.SELECT("mqt.customer_id");

        sql.SELECT("qtt.quote_id");
        sql.SELECT("qtt.quote_number");
        sql.SELECT("qtt.customer_name");
        sql.SELECT("qtt.contact_name");
        sql.SELECT("qtt.contact_phone");
        sql.SELECT("qtt.contact_email");
        sql.SELECT("qtt.customer_address");
        sql.SELECT("qtt.customer_position");
        sql.SELECT("qtt.shipping_service_id");
        sql.SELECT("qtt.salesman_team_id");

        sql.SELECT("qtt.origin_country_id");
        sql.SELECT("qtt.origin_province_id");
        sql.SELECT("qtt.origin_district_id");
        sql.SELECT("qtt.origin_commune_id");
        sql.SELECT("qtt.origin_village_id");

        sql.SELECT("qtt.destination_country_id");
        sql.SELECT("qtt.destination_province_id");
        sql.SELECT("qtt.destination_district_id");
        sql.SELECT("qtt.destination_commune_id");
        sql.SELECT("qtt.destination_village_id");

        sql.SELECT("qtt.currency_id");

        sql.SELECT("qtt.vat_rate");
        sql.SELECT("qtt.vat_amount");

        sql.SELECT("mqt.awarded_status");
        sql.SELECT("mqt.awarded_by");
        sql.SELECT("mqt.awarded_reference_file_manager_id");
        sql.SELECT("mqt.awarded_at");

        sql.SELECT("qtt.quote_remark");
        sql.SELECT("qtt.payment_term_second");

        sql.SELECT("mqt.enable_status");

        sql.SELECT("qtt.issued_at");
        sql.SELECT("mqt.active_at");
        sql.SELECT("mqt.expire_at");
        sql.SELECT("mqt.created_by");
        sql.SELECT("mqt.created_at");
        sql.SELECT("mqt.updated_by");
        sql.SELECT("mqt.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("masterQuoteId", appUtil.hasColumn(rs, "master_quote_id"));
            objMap.put("masterQuoteNumber", appUtil.hasColumn(rs, "master_quote_number"));
            objMap.put("customer", customerUtil.getSelectionByCustomerId(headers, (UUID) appUtil.hasColumn(rs, "customer_id"), false));

            objMap.put("quoteId", appUtil.hasColumn(rs, "quote_id"));
            objMap.put("quoteNumber", appUtil.hasColumn(rs, "quote_number"));
            objMap.put("customerName", appUtil.hasColumn(rs, "customer_name"));
            objMap.put("contactName", appUtil.hasColumn(rs, "contact_name"));
            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
            objMap.put("contactEmail", appUtil.hasColumn(rs, "contact_email"));
            objMap.put("customerAddress", appUtil.hasColumn(rs, "customer_address"));
            objMap.put("customerPosition", appUtil.hasColumn(rs, "customer_position"));

            objMap.put("shippingService", shippingServiceUtil.getByShippingServiceId(headers, (UUID) appUtil.hasColumn(rs, "shipping_service_id"), false));

            objMap.put("salesmanTeam", salesmanTeamUtil.getSelectionBySalesmanTeamId(headers, (UUID) appUtil.hasColumn(rs, "salesman_team_id"), false));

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

            objMap.put("currency", currencyUtil.getSelectionByCurrencyId(headers, (UUID) appUtil.hasColumn(rs, "currency_id"), false));

            objMap.put("vatRate", appUtil.hasColumn(rs, "vat_rate"));
            objMap.put("vatAmount", appUtil.hasColumn(rs, "vat_amount"));

            objMap.put("awardedStatus", appUtil.hasColumn(rs, "awarded_status") != null ? appUtil.hasColumn(rs, "awarded_status") : 0);
            objMap.put("awardedBy",  userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "awarded_by"), false));
            objMap.put("awardedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "awarded_at")));
            objMap.put("awardedReferenceFileManager", fileManagerUtil.getSelectionByFileManagerId(headers, (UUID) appUtil.hasColumn(rs, "awarded_reference_file_manager_id"), false));

            objMap.put("quoteRemark", appUtil.hasColumn(rs, "quote_remark"));
            objMap.put("paymentTermSecond", appUtil.hasColumn(rs, "payment_term_second"));

            objMap.put("quoteCommodities", quoteCommodityUtil.getListByQuoteId(headers,(UUID) appUtil.hasColumn(rs, "quote_id"), false));
            objMap.put("quoteSections", quoteSectionUtil.getListByQuoteId(headers,(UUID) appUtil.hasColumn(rs, "quote_id"), false));

            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));

            objMap.put("issuedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "issued_at")));
            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));

            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "created_at")));

            objMap.put("updatedBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "updated_by"), false));
            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "updated_at")));

            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            return null;

        }
    }

    @Override
    public Map<String, Object> getStatementAmountByShipment(Headers headers, Map<String, Object> filter) {

        String masterQuoteNumber = (String) filter.get("masterQuoteNumber");
        UUID shipmentId = (UUID) filter.get("shipmentId");

        MasterQuote masterQuote = masterQuoteRepository.findByMasterQuoteNumberActive(masterQuoteNumber);
        Shipment shipment = shipmentRepository.findByShipmentIdActive(shipmentId);

        UUID quoteId = masterQuote != null && masterQuote.getLastQuote() != null ? masterQuote.getLastQuote().getQuoteId() : null;

        Quote quote = quoteRepository.findByQuoteIdActive(quoteId);


        SQL sql = new SQL();

        sql.FROM("quote_item_charge as qis");

        sql.LEFT_OUTER_JOIN("chargeable_option as chb on chb.chargeable_option_id = qis.chargeable_option_id");

        sql.WHERE("qis.enable_status = 1", "qis.deleted_status = 0");

        sql.AND();
        sql.WHERE("qis.quote_id" + appUtil.uuidToStringWithQuote(quoteId));

        sql.AND();
        sql.WHERE("qis.active_at <= now() and (qis.expire_at > now() or qis.expire_at is null)");

        sql.SELECT("qis.quote_id");
        sql.SELECT("qis.chargeable_option_id");
        sql.SELECT("chb.chargeable_option_code");
        sql.SELECT("qis.item_charge_type_id");
        sql.SELECT("qis.item_charge_title");
        sql.SELECT("qis.amount");
        sql.SELECT("qis.vat_rate");
        sql.SELECT("qis.quantity");

        List<Map<String, Object>> shipmentItemCharges = jdbcTemplate.query(sql.toString(), invoiceChargedShipmentMapper(headers, shipment, 1));


        sql = new SQL();

        sql.FROM("quote_reimbursement_statement as qrs");

        sql.LEFT_OUTER_JOIN("chargeable_option as chb on chb.chargeable_option_id = qrs.chargeable_option_id");

        sql.WHERE("qrs.quote_id" + appUtil.uuidToStringWithQuote(quoteId));

        sql.AND();
        sql.WHERE("qrs.enable_status = 1", "qrs.deleted_status = 0");

        sql.AND();
        sql.WHERE("qrs.active_at <= now() and (qrs.expire_at > now() or qrs.expire_at is null)");

        sql.SELECT("qrs.quote_id");
        sql.SELECT("qrs.chargeable_option_id");
        sql.SELECT("chb.chargeable_option_code");
        sql.SELECT("qrs.reimbursement_statement_type_id");
        sql.SELECT("qrs.reimbursement_statement_title");
        sql.SELECT("qrs.amount");
        sql.SELECT("qrs.vat_rate");
        sql.SELECT("qrs.quantity");

        List<Map<String, Object>> shipmentReimburseStatements = jdbcTemplate.query(sql.toString(), invoiceChargedShipmentMapper(headers, shipment, 2));

        Map<String, Object> invoiceChargedMap = new LinkedHashMap<>();
        invoiceChargedMap.put("vatRate", quote != null && quote.getVatRate() != null ? quote.getVatRate() : 0);
        invoiceChargedMap.put("quote", quoteUtil.getSelectionByQuoteId(headers, quote != null ? quote.getQuoteId() : null, false));
        invoiceChargedMap.put("shipmentItemCharges", shipmentItemCharges);
        invoiceChargedMap.put("shipmentReimburseStatements", shipmentReimburseStatements);

        return invoiceChargedMap;
    }

    @Override
    public List<Map<String, Object>> getShipmentQuoteAvailableList(Headers headers, UUID shipmentId) {

        Shipment shipment = shipmentRepository.findByShipmentIdActive(shipmentId);


        if (shipment != null) {

            UUID customerId = shipment.getCustomer() != null ? shipment.getCustomer().getCustomerId() : null;
            UUID shippingServiceId = shipment.getShippingService() != null ? shipment.getShippingService().getShippingServiceId() : null;

            UUID originCountryId = shipment.getShipperCountry() != null ? shipment.getShipperCountry().getCountryId() : null;
            UUID originProvinceId = shipment.getShipperProvince() != null ? shipment.getShipperProvince().getProvinceId() : null;
            UUID originDistrictId = shipment.getShipperDistrict() != null ? shipment.getShipperDistrict().getDistrictId() : null;
            UUID originCommuneId = shipment.getShipperCommune() != null ? shipment.getShipperCommune().getCommuneId() : null;
            UUID originVillageId = shipment.getShipperVillage() != null ? shipment.getShipperVillage().getVillageId() : null;

            UUID destinationCountryId = shipment.getConsigneeCountry() != null ? shipment.getConsigneeCountry().getCountryId() : null;
            UUID destinationProvinceId = shipment.getConsigneeProvince() != null ? shipment.getConsigneeProvince().getProvinceId() : null;
            UUID destinationDistrictId = shipment.getConsigneeDistrict() != null ? shipment.getConsigneeDistrict().getDistrictId() : null;
            UUID destinationCommuneId = shipment.getConsigneeCommune() != null ? shipment.getConsigneeCommune().getCommuneId() : null;
            UUID destinationVillageId = shipment.getConsigneeVillage() != null ? shipment.getConsigneeVillage().getVillageId() : null;

            SQL sql = new SQL();

            sql.FROM("quote as qtt");

            sql.WHERE("qtt.customer_id" + appUtil.uuidToStringWithQuote(customerId));

            sql.AND();
            sql.WHERE("qtt.shipping_service_id" + appUtil.uuidToStringWithQuote(shippingServiceId));

            sql.AND();
            sql.WHERE("qtt.origin_country_id" + appUtil.uuidToStringWithQuote(originCountryId));

            sql.AND();
            sql.WHERE("qtt.origin_province_id" + appUtil.uuidToStringWithQuote(originProvinceId));

            sql.AND();
            sql.WHERE("qtt.origin_district_id" + appUtil.uuidToStringWithQuote(originDistrictId));

            sql.AND();
            sql.WHERE("qtt.origin_commune_id" + appUtil.uuidToStringWithQuote(originCommuneId));

            sql.AND();
            sql.WHERE("qtt.origin_village_id" + appUtil.uuidToStringWithQuote(originVillageId));

            sql.AND();
            sql.WHERE("qtt.destination_country_id" + appUtil.uuidToStringWithQuote(destinationCountryId));

            sql.AND();
            sql.WHERE("qtt.destination_province_id" + appUtil.uuidToStringWithQuote(destinationProvinceId));

            sql.AND();
            sql.WHERE("qtt.destination_district_id" + appUtil.uuidToStringWithQuote(destinationDistrictId));

            sql.AND();
            sql.WHERE("qtt.destination_commune_id" + appUtil.uuidToStringWithQuote(destinationCommuneId));

            sql.AND();
            sql.WHERE("qtt.destination_village_id" + appUtil.uuidToStringWithQuote(destinationVillageId));

            sql.AND();
            sql.WHERE("qtt.enable_status = 1", "qtt.deleted_status = 0");

            sql.AND();
            sql.WHERE("qtt.active_at <= now() and (qtt.expire_at > now() or qtt.expire_at is null)");

            sql.AND();
            sql.WHERE("qtt.issued_status = 1", "qtt.customer_signed_status = 1");

            sql.SELECT("qtt.quote_id");
            sql.SELECT("qtt.quote_number");

            RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

                Map<String, Object> objMap = new LinkedHashMap<>();

                objMap.put("quoteId", appUtil.hasColumn(rs, "quote_id"));
                objMap.put("quoteNumber", appUtil.hasColumn(rs, "quote_number"));

                return objMap;
            };

            return jdbcTemplate.query(sql.toString(), mapper);


        }

        return new ArrayList<>();

    }

    @Override
    public List<Map<String, Object>> getQuoteBill(Headers headers, List<UUID> quoteIds) {

        String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, quoteIds, 1);

        SQL sql = new SQL();

        sql.FROM("quote as qtt");
        sql.JOIN("master_quote as mqt on mqt.master_quote_id = qtt.master_quote_id");

        sql.WHERE("qtt.quote_id" + strCondition);

        sql.AND();
        sql.WHERE("mqt.enable_status = 1", "mqt.deleted_status = 0");

        sql.AND();
        sql.WHERE("qtt.enable_status = 1", "qtt.deleted_status = 0");

        sql.SELECT("mqt.master_quote_id");
        sql.SELECT("mqt.master_quote_number");
        sql.SELECT("mqt.customer_id");

        sql.SELECT("qtt.quote_id");
        sql.SELECT("qtt.quote_number");
        sql.SELECT("qtt.customer_name");
        sql.SELECT("qtt.contact_name");
        sql.SELECT("qtt.contact_phone");
        sql.SELECT("qtt.contact_email");
        sql.SELECT("qtt.customer_address");
        sql.SELECT("qtt.customer_position");
        sql.SELECT("qtt.shipping_service_id");
        sql.SELECT("qtt.salesman_team_id");

        sql.SELECT("qtt.origin_country_id");
        sql.SELECT("qtt.origin_province_id");
        sql.SELECT("qtt.origin_district_id");
        sql.SELECT("qtt.origin_commune_id");
        sql.SELECT("qtt.origin_village_id");

        sql.SELECT("qtt.destination_country_id");
        sql.SELECT("qtt.destination_province_id");
        sql.SELECT("qtt.destination_district_id");
        sql.SELECT("qtt.destination_commune_id");
        sql.SELECT("qtt.destination_village_id");

        sql.SELECT("qtt.currency_id");

        sql.SELECT("qtt.vat_rate");
        sql.SELECT("qtt.vat_amount");

        sql.SELECT("qtt.quote_remark");
        sql.SELECT("qtt.payment_term_second");

        sql.SELECT("mqt.enable_status");

        sql.SELECT("qtt.issued_at");
        sql.SELECT("mqt.active_at");
        sql.SELECT("mqt.expire_at");
        sql.SELECT("mqt.created_by");
        sql.SELECT("mqt.created_at");
        sql.SELECT("mqt.updated_by");
        sql.SELECT("mqt.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("masterQuoteId", appUtil.hasColumn(rs, "master_quote_id"));
            objMap.put("masterQuoteNumber", appUtil.hasColumn(rs, "master_quote_number"));
            objMap.put("quoteId", appUtil.hasColumn(rs, "quote_id"));
            objMap.put("quoteNumber", appUtil.hasColumn(rs, "quote_number"));
            objMap.put("customerName", appUtil.hasColumn(rs, "customer_name"));
            objMap.put("contactName", appUtil.hasColumn(rs, "contact_name"));
            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
            objMap.put("contactEmail", appUtil.hasColumn(rs, "contact_email"));
            objMap.put("customerAddress", appUtil.hasColumn(rs, "customer_address"));
            objMap.put("customerPosition", appUtil.hasColumn(rs, "customer_position"));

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

            objMap.put("shippingService", shippingServiceUtil.getByShippingServiceId(headers, (UUID) appUtil.hasColumn(rs, "shipping_service_id"), false));

            objMap.put("currency", currencyUtil.getSelectionByCurrencyId(headers, (UUID) appUtil.hasColumn(rs, "currency_id"), false));

            objMap.put("totalAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_amount"), 2));
            objMap.put("totalAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_amount_usd"), 2));

            objMap.put("vatRate", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_rate"), 2));
            objMap.put("vatAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_amount"), 2));
            objMap.put("vatAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "vat_amount_usd"), 2));

            objMap.put("grandTotalAmount", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "grand_total_amount"), 2));
            objMap.put("grandTotalAmountUsd", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "grand_total_amount_usd"), 2));

            objMap.put("issuedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "issued_at")));

            objMap.put("quoteRemark", appUtil.hasColumn(rs, "quote_remark"));
            objMap.put("paymentTermSecond", appUtil.hasColumn(rs, "payment_term_second"));

            objMap.put("quoteCommodities", quoteCommodityUtil.getListByQuoteId(headers,(UUID) appUtil.hasColumn(rs, "quote_id"), false));

            objMap.put("itemCharges", getItemSectionList(headers, (UUID) appUtil.hasColumn(rs, "quote_id")));

            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));

            objMap.put("createdBy", userAuthUtil.getByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "created_at")));

            objMap.put("updatedBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "updated_by"), false));
            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "updated_at")));

            return objMap;

        };

        return jdbcTemplate.query(sql.toString(), mapper);

    }

    @Override
    public List<Map<String, Object>> getIssuedHistoryList(Headers headers, Map<String, Object> filter) {

        UUID masterQuoteId = (UUID) filter.get("masterQuoteId");

        SQL sql = new SQL();

        sql.FROM("quote as qtt");

        sql.WHERE("qtt.master_quote_id" + appUtil.uuidToStringWithQuote(masterQuoteId));

        sql.AND();
        sql.WHERE("qtt.visible_status = 1", "qtt.enable_status = 1", "qtt.deleted_status = 0");

        sql.SELECT("*");

        sql.ORDER_BY("qtt.created_at");


        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("quoteId", appUtil.hasColumn(rs, "quote_id"));
            objMap.put("quoteNumber", appUtil.hasColumn(rs, "quote_number"));
            objMap.put("customerName", appUtil.hasColumn(rs, "customer_name"));
            objMap.put("contactName", appUtil.hasColumn(rs, "contact_name"));
            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
            objMap.put("contactEmail", appUtil.hasColumn(rs, "contact_email"));
            objMap.put("customerAddress", appUtil.hasColumn(rs, "customer_address"));
            objMap.put("customerPosition", appUtil.hasColumn(rs, "customer_position"));

            objMap.put("issuedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "issued_at")));

            objMap.put("createdBy", userAuthUtil.getByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "created_at")));

            return objMap;

        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }
}

