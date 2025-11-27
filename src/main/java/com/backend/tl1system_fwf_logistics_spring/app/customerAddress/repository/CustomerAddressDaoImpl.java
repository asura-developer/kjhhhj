
package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.repository;

import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customer.util.CustomerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.util.CustomerAddressUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.app.village.util.VillageUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class CustomerAddressDaoImpl implements CustomerAddressDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final JdbcTemplate jdbcTemplate;
    private final CountryUtil countryUtil;
    private final ProvinceUtil provinceUtil;
    private final DistrictUtil districtUtil;
    private final CommuneUtil communeUtil;
    private final VillageUtil villageUtil;
    private final UserAuthUtil userAuthUtil;
    private final CustomerUtil customerUtil;
    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("customerAddressId", appUtil.hasColumn(rs, "customer_address_id"));
            objMap.put("primaryStatus", appUtil.hasColumn(rs, "primary_status"));
            objMap.put("addressTitle", appUtil.hasColumn(rs, "address_title_lang"));
            objMap.put("contactName", appUtil.hasColumn(rs, "contact_name"));
            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
            objMap.put("contactEmail", appUtil.hasColumn(rs, "contact_email"));
            objMap.put("address", appUtil.hasColumn(rs, "address"));

            Map<String, Object> countryMap = new LinkedHashMap<>();
            countryMap.put("countryId", appUtil.hasColumn(rs, "country_id"));
            countryMap.put("countryCode", appUtil.hasColumn(rs, "country_code"));
            countryMap.put("countryShortCode", appUtil.hasColumn(rs, "country_short_code"));
            countryMap.put("countryTitle", appUtil.hasColumn(rs, "country_title_lang"));
            objMap.put("country", (countryMap.get("countryId") != null && countryMap.get("countryShortCode") != null && countryMap.get("companyTitle") != null) ? countryMap : countryUtil.getSelectionByCountryId(headers, (UUID) countryMap.get("countryId"), false));

            Map<String, Object> provinceMap = new LinkedHashMap<>();
            provinceMap.put("provinceId", appUtil.hasColumn(rs, "province_id"));
            provinceMap.put("provinceCode", appUtil.hasColumn(rs, "province_code"));
            provinceMap.put("provinceShortCode", appUtil.hasColumn(rs, "province_short_code"));
            provinceMap.put("provinceTitle", appUtil.hasColumn(rs, "province_title_lang"));
            objMap.put("province", (provinceMap.get("provinceId") != null && provinceMap.get("provinceShortCode") != null && provinceMap.get("provinceTitle") != null) ? provinceMap : provinceUtil.getSelectionByProvinceId(headers, (UUID) provinceMap.get("provinceId"), false));

            Map<String, Object> districtMap = new LinkedHashMap<>();
            districtMap.put("districtId", appUtil.hasColumn(rs, "district_id"));
            districtMap.put("districtCode", appUtil.hasColumn(rs, "district_code"));
            districtMap.put("districtShortCode", appUtil.hasColumn(rs, "district_short_code"));
            districtMap.put("districtTitle", appUtil.hasColumn(rs, "district_title_lang"));
            objMap.put("district", (districtMap.get("districtId") != null && districtMap.get("districtShortCode") != null && districtMap.get("districtTitle") != null) ? districtMap : districtUtil.getSelectionByDistrictId(headers, (UUID) districtMap.get("districtId"), false));

            Map<String, Object> communeMap = new LinkedHashMap<>();
            communeMap.put("communeId", appUtil.hasColumn(rs, "commune_id"));
            communeMap.put("communeCode", appUtil.hasColumn(rs, "commune_code"));
            communeMap.put("communeShortCode", appUtil.hasColumn(rs, "commune_short_code"));
            communeMap.put("communeTitle", appUtil.hasColumn(rs, "commune_title_lang"));
            objMap.put("commune", (communeMap.get("communeId") != null && communeMap.get("communeShortCode") != null && communeMap.get("communeTitle") != null) ? communeMap : communeUtil.getSelectionByCommuneId(headers, (UUID) communeMap.get("communeId"), false));

            Map<String, Object> villageMap = new LinkedHashMap<>();
            villageMap.put("villageId", appUtil.hasColumn(rs, "commune_id"));
            villageMap.put("villageCode", appUtil.hasColumn(rs, "commune_code"));
            villageMap.put("villageShortCode", appUtil.hasColumn(rs, "commune_short_code"));
            villageMap.put("villageTitle", appUtil.hasColumn(rs, "commune_title_lang"));
            objMap.put("village", (villageMap.get("villageId") != null && villageMap.get("villageShortCode") != null && villageMap.get("villageTitle") != null) ? villageMap : villageUtil.getSelectionByVillageId(headers, (UUID) villageMap.get("villageId"), false));

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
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

        UUID customerId = (UUID) filter.get("customerId");
        String contactName = (String) filter.get("contactName");
        String addressTitle = (String) filter.get("addressTitle");
        String contactPhone = (String) filter.get("contactPhone");
        String contactEmail = (String) filter.get("contactEmail");
        String address = (String) filter.get("address");
        UUID countryId = (UUID) filter.get("countryId");
        UUID provinceId = (UUID) filter.get("provinceId");
        UUID districtId = (UUID) filter.get("districtId");
        UUID communeId = (UUID) filter.get("communeId");
        UUID villageId = (UUID) filter.get("villageId");

        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");


        SQL sql = new SQL();

        sql.FROM("customer_address as cadd");
        sql.LEFT_OUTER_JOIN("customer_address_title as caddt on caddt.customer_address_id = cadd.customer_address_id and caddt.lang = '"+ headers.getLanguage() +"' and caddt.enable_status = 1 and caddt.deleted_status = 0");

        sql.LEFT_OUTER_JOIN("country as ctr on ctr.country_id = cadd.country_id");
        sql.LEFT_OUTER_JOIN("country_title as ctrt on ctrt.country_id = ctr.country_id and ctrt.lang = '"+ headers.getLanguage() +"' and ctrt.enable_status = 1 and ctrt.deleted_status = 0");

        sql.LEFT_OUTER_JOIN("province as prv on prv.province_id = cadd.province_id");
        sql.LEFT_OUTER_JOIN("province_title as prvt on prvt.province_id = prv.province_id and prvt.lang = '"+ headers.getLanguage() +"' and prvt.enable_status = 1 and prvt.deleted_status = 0");

        sql.LEFT_OUTER_JOIN("district as dst on dst.district_id = cadd.district_id");
        sql.LEFT_OUTER_JOIN("district_title as dstt on dstt.district_id = dst.district_id and dstt.lang = '"+ headers.getLanguage() +"' and dstt.enable_status = 1 and dstt.deleted_status = 0");

        sql.LEFT_OUTER_JOIN("commune as com on com.commune_id = cadd.commune_id");
        sql.LEFT_OUTER_JOIN("commune_title as comt on comt.commune_id = com.commune_id and comt.lang = '"+ headers.getLanguage() +"' and comt.enable_status = 1 and comt.deleted_status = 0");

        sql.LEFT_OUTER_JOIN("village as vlg on vlg.village_id = cadd.village_id");
        sql.LEFT_OUTER_JOIN("village_title as vlgt on vlgt.village_id = vlg.village_id and vlgt.lang = '"+ headers.getLanguage() +"' and vlgt.enable_status = 1 and vlgt.deleted_status = 0");


        // WHERE
        sql.WHERE("cadd.customer_id" + appUtil.uuidToStringWithQuote(customerId));

        sql.AND();
        sql.WHERE("cadd.visible_status = 1","cadd.deleted_status = 0");

        if (Strings.isNotBlank(addressTitle)){
            String strCondition = sqlUtil.setQueryCondition(headers, addressTitle);
            sql.AND();
            sql.WHERE("(" +
                    "lower(cadd.address_title)" + strCondition +
                    "or lower(caddt.address_title)" + strCondition +
                    ")"
            );
        }
        if (Strings.isNotBlank(contactName)){
            String strCondition = sqlUtil.setQueryCondition(headers, contactName);
            sql.AND();
            sql.WHERE("lower(cadd.contact_name)" + strCondition
            );
        }
        if (Strings.isNotBlank(contactPhone)){
            String strCondition = sqlUtil.setQueryCondition(headers, contactPhone);
            sql.AND();
            sql.WHERE("lower(cadd.contact_phone)" + strCondition
            );
        }
        if (Strings.isNotBlank(contactEmail)){
            String strCondition = sqlUtil.setQueryCondition(headers, contactEmail);
            sql.AND();
            sql.WHERE("lower(cadd.contact_email)" + strCondition
            );
        }
        if (Strings.isNotBlank(address)){
            String strCondition = sqlUtil.setQueryCondition(headers, address);
            sql.AND();
            sql.WHERE("lower(cadd.address)" + strCondition
            );
        }

        if (countryId != null){
            sql.AND();
            sql.WHERE("cadd.country_id" + appUtil.uuidToStringWithQuote(countryId));
        }
        if (provinceId != null){
            sql.AND();
            sql.WHERE("cadd.province_id" + appUtil.uuidToStringWithQuote(provinceId));
        }
        if (districtId != null){
            sql.AND();
            sql.WHERE("cadd.district_id" + appUtil.uuidToStringWithQuote(districtId));
        }
        if (communeId != null){
            sql.AND();
            sql.WHERE("cadd.commune_id" + appUtil.uuidToStringWithQuote(communeId));
        }
        if (villageId != null){
            sql.AND();
            sql.WHERE("cadd.village_id" + appUtil.uuidToStringWithQuote(villageId));
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (cadd.active_at <= now() and (cadd.expire_at > now( ) or cadd.expire_at is null)) and cadd.enable_status = 1 and cadd.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("cadd.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {
            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(cadd.address)" + strCondition +
                    "or lower(cadd.contact_name)" + strCondition +
                    "or lower(cadd.address_title)" + strCondition +
                    "or lower(caddt.address_title)" + strCondition +
                    "or lower(cadd.contact_phone)" + strCondition +
                    "or lower(cadd.contact_email)" + strCondition +
                    "or lower(ctr.country_title)" + strCondition +
                    "or lower(ctrt.country_title)" + strCondition +
                    "or lower(prv.province_title)" + strCondition +
                    "or lower(prvt.province_title)" + strCondition +
                    "or lower(dst.district_title)" + strCondition +
                    "or lower(dstt.district_title)" + strCondition +
                    "or lower(com.commune_title)" + strCondition +
                    "or lower(comt.commune_title)" + strCondition +
                    "or lower(vlg.village_title)" + strCondition +
                    "or lower(vlgt.village_title)" + strCondition +
                    ")"
            );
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

        // SORTING
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "cadd.id") : sql;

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

        //SAMPLE LEFT_OUTER_JOIN CREATED INTO

    //    sql.LEFT_OUTER_JOIN("user_auth as cuau on brn.created_by = cuau.user_auth_id");
    //    queryFields.add("(cuau.username) as branch_created_by");
    //    queryFields.add("(cuau.full_name) as branch_created_by_full_name");

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = sqlUtil.groupBy(sql);

        // SORTING (SAMPLE)
    //    sql = sqlUtil.orderBy(sql, sorting, "brn.branch_id");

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
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "cadd.id") : sql;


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
    public Map<String, Object> getDetailByCustomerAddressId(Headers headers, UUID customerAddressId) {

        SQL sql = new SQL();

        sql.FROM("customer_address as cadd");

        sql.WHERE("cadd.customer_address_id" + appUtil.uuidToStringWithQuote(customerAddressId));

        sql.AND();
        sql.WHERE("cadd.deleted_status = 0");

        sql.SELECT("*");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("customerAddressId", appUtil.hasColumn(rs, "customer_address_id"));
            objMap.put("customer", customerUtil.getSelectionByCustomerId(headers, (UUID) appUtil.hasColumn(rs, "customer_id"), false));
            objMap.put("primaryStatus", appUtil.hasColumn(rs, "primary_status"));
            objMap.put("addressTitle", appUtil.hasColumn(rs, "address_title"));
            objMap.put("contactName", appUtil.hasColumn(rs, "contact_name"));
            objMap.put("contactPhone", appUtil.hasColumn(rs, "contact_phone"));
            objMap.put("contactEmail", appUtil.hasColumn(rs, "contact_email"));
            objMap.put("address", appUtil.hasColumn(rs, "address"));
            objMap.put("country", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "country_id"), false));
            objMap.put("province", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "province_id"), false));
            objMap.put("district", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "district_id"), false));
            objMap.put("commune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "commune_id"), false));
            objMap.put("village", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "village_id"), false));

            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));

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
}

