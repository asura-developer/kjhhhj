package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository;

import com.backend.tl1system_fwf_logistics_spring.app.company.util.CompanyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.util.CompanySystemAuthorityUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.util.CompanySystemAuthorityPlatformUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.JsonUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class CompanySystemAuthorityDaoImpl implements CompanySystemAuthorityDao {

    private final JdbcTemplate jdbcTemplate;
    private final AppUtil appUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CompanyUtil companyUtil;
    private final UserAuthUtil userAuthUtil;
    private final CompanySystemAuthorityPlatformUtil companySystemAuthorityPlatformUtil;
    private final CompanySystemAuthorityUtil companySystemAuthorityUtil;
    private final SqlUtil sqlUtil;
    private final JsonUtil jsonUtil;

    @Override
    public List<Map<String, Object>> getCompanySystemAuthorities(Headers headers, UUID authId, String sysCode, List<String> authorityCodes, String roleCode, Boolean onlyExtend, Boolean requiredMenu, String platformCode, Boolean isCheckedExist) {

        SQL sqlCompanySystemAuthority = new SQL(){{

            SELECT("csra.company_system_authority_id, usra.user_auth_id");
            if(requiredMenu && Strings.isNotBlank(platformCode)) { SELECT("csap.icon, csap.icon_url, csap.image, csap.image_url, COALESCE(csapt.title, csap.title) as title_lang, COALESCE(csapst.subtitle, csap.subtitle) as subtitle_lang, csap.function_code, csap.function_data"); }

            FROM("user_auth_system_role as uasr");
            JOIN("user_auth as usra on uasr.user_auth_id = usra.user_auth_id");
            JOIN("company_system_role as csr on uasr.company_system_role_id = csr.company_system_role_id");
            JOIN("company_system_role_authority as csra on uasr.company_system_role_id = csra.company_system_role_id");

            if(requiredMenu && Strings.isNotBlank(platformCode)) {

                JOIN("company_system_authority as csa on csra.company_system_authority_id = csa.company_system_authority_id");
                LEFT_OUTER_JOIN("company_system_authority_platform as csap on csa.company_system_authority_id = csap.company_system_authority_id " +
                        "and csap.id = ( " +
                        "select MAX(q.id) from company_system_authority_platform as q " +
                        "where q.company_system_authority_id = csap.company_system_authority_id " +
                        "and q.authority_platform_code = '" + platformCode + "' " +
                        "and q.enable_status = 1 and q.deleted_status = 0 " +
                        "and (q.active_at <= now() and (q.expire_at > now() or q.expire_at is null)))");

                LEFT_OUTER_JOIN("company_system_authority_platform_title as csapt on csapt.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapt.lang = '"+ headers.getLanguage() +"' and csapt.enable_status = 1 and csapt.deleted_status = 0");
                LEFT_OUTER_JOIN("company_system_authority_platform_subtitle as csapst on csapst.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapst.lang = '"+ headers.getLanguage() +"' and csapst.enable_status = 1 and csapst.deleted_status = 0");
            }

            WHERE("uasr.user_auth_id" + appUtil.uuidToStringWithQuote(authId));

            if(Strings.isNotBlank(roleCode) && authorityCodes.isEmpty()){

                AND();
                WHERE("csr.company_system_role_code = '" + roleCode + "'");
            }

            AND();
            WHERE("uasr.enable_status = 1 and uasr.deleted_status = 0");

            AND();
            WHERE("usra.enable_status = 1 and usra.deleted_status = 0");

            AND();
            WHERE("csr.enable_status = 1 and csr.deleted_status = 0");

            AND();
            WHERE("csra.enable_status = 1 and csra.deleted_status = 0");

            AND();
            WHERE("(uasr.active_at <= now() and (uasr.expire_at > now() or uasr.expire_at is null))");

            AND();
            WHERE("(usra.active_at <= now() and (usra.expire_at > now() or usra.expire_at is null))");

            AND();
            WHERE("(csr.active_at <= now() and (csr.expire_at > now() or csr.expire_at is null))");

            AND();
            WHERE("(csra.active_at <= now() and (csra.expire_at > now() or csra.expire_at is null))");
        }};

        SQL sqlCompanySystemAuthorityExtend = new SQL(){{

            SELECT("uasrae.company_system_authority_id, usra.user_auth_id");
            if(requiredMenu && Strings.isNotBlank(platformCode)) { SELECT("csap.icon, csap.icon_url, csap.image, csap.image_url, COALESCE(csapt.title, csap.title) as title_lang, COALESCE(csapst.subtitle, csap.subtitle) as subtitle_lang, csap.function_code, csap.function_data"); }

            FROM("user_auth as usra");
            JOIN("user_auth_system_role_authority_extend as uasrae on usra.user_auth_id = uasrae.user_auth_id");

            if(requiredMenu && Strings.isNotBlank(platformCode)) {

                JOIN("company_system_authority as csa on uasrae.company_system_authority_id = csa.company_system_authority_id");
                LEFT_OUTER_JOIN("company_system_authority_platform as csap on csa.company_system_authority_id = csap.company_system_authority_id " +
                        "and csap.id = ( " +
                        "select MAX(q.id) from company_system_authority_platform as q " +
                        "where q.company_system_authority_id = csap.company_system_authority_id " +
                        "and q.authority_platform_code = '" + platformCode + "' " +
                        "and q.enable_status = 1 and q.deleted_status = 0 " +
                        "and (q.active_at <= now() and (q.expire_at > now() or q.expire_at is null)))");

                LEFT_OUTER_JOIN("company_system_authority_platform_title as csapt on csapt.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapt.lang = '"+ headers.getLanguage() +"' and csapt.enable_status = 1 and csapt.deleted_status = 0");
                LEFT_OUTER_JOIN("company_system_authority_platform_subtitle as csapst on csapst.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapst.lang = '"+ headers.getLanguage() +"' and csapst.enable_status = 1 and csapst.deleted_status = 0");
            }

            WHERE("usra.user_auth_id" + appUtil.uuidToStringWithQuote(authId));

            AND();
            WHERE("usra.enable_status = 1 and usra.deleted_status = 0");

            AND();
            WHERE("uasrae.enable_status = 1 and uasrae.deleted_status = 0");

            AND();
            WHERE("(usra.active_at <= now() and (usra.expire_at > now() or usra.expire_at is null))");

            AND();
            WHERE("(uasrae.active_at <= now() and (uasrae.expire_at > now() or uasrae.expire_at is null))");
        }};


        SQL sqlCompanyMobileRoleAuthority = new SQL(){{

            SELECT("authority.company_system_authority_id, authority.user_auth_id");

            if(requiredMenu && Strings.isNotBlank(platformCode)){

                SELECT("authority.icon, authority.icon_url, authority.image, authority.image_url, authority.title_lang, authority.subtitle_lang, authority.function_code, authority.function_data");

            }

            if(Strings.isNotBlank(roleCode) && authorityCodes.isEmpty()){

                FROM("((" + sqlCompanySystemAuthority + ")) as authority");
            }
            else if(Strings.isBlank(roleCode) && onlyExtend && authorityCodes.isEmpty()){

                FROM("((" + sqlCompanySystemAuthorityExtend + ")) as authority");
            }
            else{

                FROM("((" + sqlCompanySystemAuthority + ") UNION (" + sqlCompanySystemAuthorityExtend + ")) as authority");
            }

            if(Objects.equals(sysCode, "MOB") && authorityCodes.isEmpty()) {

                JOIN("user_auth_mobile_role as uamr on authority.user_auth_id = uamr.user_auth_id");
                JOIN("company_mobile_role as cmrl on uamr.company_mobile_role_id = cmrl.company_mobile_role_id");
                JOIN("company_mobile_role_section as cmrs on cmrl.company_mobile_role_id = cmrs.company_mobile_role_id");
                JOIN("company_mobile_role_authority as cmra on cmrs.company_mobile_role_section_id = cmra.company_mobile_role_section_id and authority.company_system_authority_id = cmra.company_system_authority_id");

                WHERE("uamr.user_auth_id" + appUtil.uuidToStringWithQuote(authId));

                if(Strings.isNotBlank(roleCode)){

                    AND();
                    WHERE("cmrl.company_mobile_role_code = '" + roleCode + "'");
                }

                AND();
                WHERE("uamr.enable_status = 1 and uamr.deleted_status = 0");

                AND();
                WHERE("(uamr.active_at <= now() and (uamr.expire_at > now() or uamr.expire_at is null))");

                AND();
                WHERE("cmrl.enable_status = 1 and cmrl.deleted_status = 0");

                AND();
                WHERE("(cmrl.active_at <= now() and (cmrl.expire_at > now() or cmrl.expire_at is null))");

                AND();
                WHERE("cmrs.enable_status = 1 and cmrs.deleted_status = 0");

                AND();
                WHERE("(cmrs.active_at <= now() and (cmrs.expire_at > now() or cmrs.expire_at is null))");

                AND();
                WHERE("cmra.enable_status = 1 and cmra.deleted_status = 0");

                AND();
                WHERE("(cmra.active_at <= now() and (cmra.expire_at > now() or cmra.expire_at is null))");
            }
        }};

        // Mobile Authority Extend
        SQL sqlCompanyMobileRoleAuthorityExtend = new SQL(){{

            SELECT("uamrae.company_system_authority_id, usra.user_auth_id");
            if(requiredMenu && Strings.isNotBlank(platformCode)) { SELECT("csap.icon, csap.icon_url, csap.image, csap.image_url, COALESCE(csapt.title, csap.title) as title_lang, COALESCE(csapst.subtitle, csap.subtitle) as subtitle_lang, csap.function_code, csap.function_data"); }

            FROM("user_auth as usra");
            JOIN("user_auth_mobile_role_authority_extend as uamrae on usra.user_auth_id = uamrae.user_auth_id");

            if(requiredMenu && Strings.isNotBlank(platformCode)) {

                JOIN("company_system_authority as csa on uamrae.company_system_authority_id = csa.company_system_authority_id");
                LEFT_OUTER_JOIN("company_system_authority_platform as csap on csa.company_system_authority_id = csap.company_system_authority_id " +
                        "and csap.id = ( " +
                        "select MAX(q.id) from company_system_authority_platform as q " +
                        "where q.company_system_authority_id = csap.company_system_authority_id " +
                        "and q.authority_platform_code = '" + platformCode + "' " +
                        "and q.enable_status = 1 and q.deleted_status = 0 " +
                        "and (q.active_at <= now() and (q.expire_at > now() or q.expire_at is null)))");

                LEFT_OUTER_JOIN("company_system_authority_platform_title as csapt on csapt.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapt.lang = '"+ headers.getLanguage() +"' and csapt.enable_status = 1 and csapt.deleted_status = 0");
                LEFT_OUTER_JOIN("company_system_authority_platform_subtitle as csapst on csapst.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapst.lang = '"+ headers.getLanguage() +"' and csapst.enable_status = 1 and csapst.deleted_status = 0");
            }

            WHERE("usra.user_auth_id" + appUtil.uuidToStringWithQuote(authId));

            AND();
            WHERE("usra.enable_status = 1 and usra.deleted_status = 0");

            AND();
            WHERE("uamrae.enable_status = 1 and uamrae.deleted_status = 0");

            AND();
            WHERE("(usra.active_at <= now() and (usra.expire_at > now() or usra.expire_at is null))");

            AND();
            WHERE("(uamrae.active_at <= now() and (uamrae.expire_at > now() or uamrae.expire_at is null))");
        }};

        SQL sqlSystemAuthority = new SQL(){{

            SELECT("syau.system_authority_id, syau.system_authority_code, syau.system_authority_status, authority2.company_system_authority_id");
            if(requiredMenu && Strings.isNotBlank(platformCode)) { SELECT("authority2.icon, authority2.icon_url, authority2.image, authority2.image_url, authority2.title_lang, authority2.subtitle_lang, authority2.function_code, authority2.function_data"); }

            if(Objects.equals(sysCode, "MOB") && authorityCodes.isEmpty()) {

                // Catch only System Extend
                if(Strings.isBlank(roleCode) && onlyExtend){

                    FROM("((" + sqlCompanyMobileRoleAuthorityExtend + ")) as authority2");
                }
                else if(Strings.isNotBlank(roleCode)){

                    FROM("((" + sqlCompanyMobileRoleAuthority + ")) as authority2");
                }
                else{

                    FROM("((" + sqlCompanyMobileRoleAuthority + ") UNION (" + sqlCompanyMobileRoleAuthorityExtend + ")) as authority2");
                }
            }
            else{

                FROM("((" + sqlCompanyMobileRoleAuthority + ")) as authority2");
            }

            JOIN("company_system_authority as csa on authority2.company_system_authority_id = csa.company_system_authority_id");
            JOIN("company_system_module as csmd on csa.company_system_module_id = csmd.company_system_module_id");

            JOIN("system_module as symd on csmd.system_module_id = symd.system_module_id");
            JOIN("system_authority as syau on csa.system_authority_id = syau.system_authority_id and symd.system_module_id = syau.system_module_id");

            if(!Objects.equals(sysCode, "SYS") && !Objects.equals(sysCode, "MOB") && authorityCodes.isEmpty()){ WHERE("1 = 2"); }

            if(!authorityCodes.isEmpty()){

                String str = "";
                for (String arr : authorityCodes) { str += "'" + arr.trim() + "'" + ','; }
                str = str.substring(0, str.length() - 1);
                str += "";

                WHERE("syau.system_authority_code in (" + str + ")");
            }

            WHERE("csa.enable_status = 1 and csa.deleted_status = 0");

            AND();
            WHERE("csmd.enable_status = 1 and csmd.deleted_status = 0");

            AND();
            WHERE("symd.enable_status = 1 and symd.deleted_status = 0");

            AND();
            WHERE("syau.enable_status = 1 and syau.deleted_status = 0");

            AND();
            WHERE("(csa.active_at <= now() and (csa.expire_at > now() or csa.expire_at is null))");

            AND();
            WHERE("(csmd.active_at <= now() and (csmd.expire_at > now() or csmd.expire_at is null))");

            AND();
            WHERE("(symd.active_at <= now() and (symd.expire_at > now() or symd.expire_at is null))");

            AND();
            WHERE("(syau.active_at <= now() and (syau.expire_at > now() or syau.expire_at is null))");

            GROUP_BY("syau.system_authority_id, syau.system_authority_code, authority2.company_system_authority_id");
            if(requiredMenu && Strings.isNotBlank(platformCode)){ GROUP_BY("authority2.icon, authority2.icon_url, authority2.image, authority2.image_url, authority2.title_lang, authority2.subtitle_lang, authority2.function_code, authority2.function_data"); }
        }};

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("systemAuthorityId", appUtil.hasColumn(rs, "system_authority_id"));
            objMap.put("systemAuthorityCode", appUtil.hasColumn(rs, "system_authority_code"));
            objMap.put("systemAuthorityStatus", appUtil.hasColumn(rs, "system_authority_status"));
            objMap.put("companySystemAuthorityId", appUtil.hasColumn(rs, "company_system_authority_id"));

            if(requiredMenu && Strings.isNotBlank(platformCode)){

                objMap.put("icon", appUtil.hasColumn(rs, "icon"));
                objMap.put("iconUrl", appUtil.hasColumn(rs, "icon_url"));
                objMap.put("image", appUtil.hasColumn(rs, "image"));
                objMap.put("imageUrl", appUtil.hasColumn(rs, "image_url"));
                objMap.put("title", appUtil.hasColumn(rs, "title_lang"));
                objMap.put("subtitle", appUtil.hasColumn(rs, "subtitle_lang"));

                objMap.put("functionCode", appUtil.hasColumn(rs, "function_code"));
                objMap.put("functionData", appUtil.hasColumn(rs, "function_data"));
            }

            return objMap;
        };

        try {

            List<Map<String, Object>> data;

            if (requiredMenu && Objects.equals(sysCode, "MOB") && (Objects.equals(platformCode, "ANDROID") || Objects.equals(platformCode, "IOS"))){

                data = getCompanyMobileRoleSection(headers, platformCode, roleCode);


                for (Map<String, Object> map: data){

                    List<Map<String, Object>> authorities = map.get("authorities") != null ? (List<Map<String, Object>>) map.get("authorities") : new ArrayList<>();

                    for (Map<String, Object> authority : authorities){

                        if (Strings.isNotBlank((String) authority.get("functionData"))) {

                            try {

                                authority.put("functionData", jsonUtil.toMap(new JSONObject((String) authority.get("functionData"))));

                            } catch (JSONException e) {

                                authority.put("functionData", null);
                            }
                        }
                    }

                }

            }
            else {

                data = jdbcTemplate.query(sqlSystemAuthority.toString(), mapper);

                for (Map<String, Object> map : data) {

                    if (Strings.isNotBlank((String) map.get("functionData"))) {

                        try {

                            map.put("functionData", jsonUtil.toMap(new JSONObject((String) map.get("functionData"))));

                        } catch (JSONException e) {

                            map.put("functionData", null);
                        }
                    }
                }

            }

            return data;
        }
        catch (Exception e){

            if(isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Authority ID is not found");
            }

            return null;
        }
    }
    private List<Map<String, Object>> getCompanyMobileRoleSection(Headers headers, String platformCode, String roleCode){

        SQL sql = new SQL();

        sql.FROM("user_auth_mobile_role as uamr");

        sql.JOIN("company_mobile_role as cmr on cmr.company_mobile_role_id = uamr.company_mobile_role_id");

        sql.JOIN("company_mobile_role_section as cmrs on cmrs.company_mobile_role_id = uamr.company_mobile_role_id");
        sql.LEFT_OUTER_JOIN("company_mobile_role_section_title as cmrst on cmrst.company_mobile_role_section_id = cmrs.company_mobile_role_section_id and cmrst.lang = '"+ headers.getLanguage() +"' and cmrst.enable_status = 1 and cmrst.deleted_status = 0");

        sql.JOIN("company_mobile_role_authority as cmra on cmra.company_mobile_role_section_id = cmrs.company_mobile_role_section_id");
        sql.JOIN("(" + companySystemAuthorityUtil.userAuthSystemRoleAuthoritySql(headers) + ") as authority on authority.company_system_authority_id = cmra.company_system_authority_id");

        sql.WHERE("uamr.user_auth_id" + appUtil.uuidToStringWithQuote(headers.getOperatedBy().getUserAuthId()));

        sql.AND();
        sql.WHERE("uamr.enable_status = 1", "uamr.deleted_status = 0");

        sql.AND();
        sql.WHERE("(uamr.active_at <= now() and (uamr.expire_at > now() or uamr.expire_at is null))");

        sql.AND();
        sql.WHERE("cmr.enable_status = 1", "cmr.deleted_status = 0");

        sql.AND();
        sql.WHERE("(cmr.active_at <= now() and (cmr.expire_at > now() or cmr.expire_at is null))");

        sql.AND();
        sql.WHERE("cmrs.enable_status = 1", "cmrs.deleted_status = 0");

        if(Strings.isNotBlank(roleCode)){
            sql.AND();
            sql.WHERE("cmr.company_mobile_role_code = '" + roleCode + "'");
        }
        else {
            sql.AND();
            sql.WHERE("uamr.primary_status = 1");
        }

        sql.SELECT("cmrs.company_mobile_role_section_id");
        sql.SELECT("cmrs.company_mobile_role_section_code");
        sql.SELECT("cmrs.section_title");
        sql.SELECT("COALESCE(cmrst.section_title, cmrs.section_title) as section_title_lang");

        sql.GROUP_BY(
                "cmrs.company_mobile_role_section_id",
                "cmrs.company_mobile_role_section_code",
                "cmrs.section_title",
                "section_title_lang"
        );

        sql.ORDER_BY("cmrs.section_order");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("sectionTitle", appUtil.hasColumn(rs, "section_title_lang"));
            objMap.put("authorities", getCompanyMobileRoleAuthorityByCompanyMobileRoleSectionId(headers, (UUID) appUtil.hasColumn(rs, "company_mobile_role_section_id"), platformCode));

            return objMap;
        };

        List<Map<String, Object>> mobileAuthorities;

        mobileAuthorities = jdbcTemplate.query(sql.toString(), mapper);

        SQL mobileExtendSql = new SQL();

        mobileExtendSql.FROM("user_auth_mobile_role_authority_extend as uamrae");

        mobileExtendSql.JOIN("(" + companySystemAuthorityUtil.userAuthSystemRoleAuthoritySql(headers) + ") as authority on authority.company_system_authority_id = uamrae.company_system_authority_id");

        mobileExtendSql.JOIN("company_system_authority as csa on csa.company_system_authority_id = uamrae.company_system_authority_id");
        mobileExtendSql.JOIN("system_authority as sau on sau.system_authority_id = csa.system_authority_id");
        mobileExtendSql.LEFT_OUTER_JOIN("user_auth_mobile_authority_favorite as uamaf on uamaf.company_system_authority_id = uamrae.company_system_authority_id and uamaf.user_auth_id" + appUtil.uuidToStringWithQuote(headers.getOperatedBy().getUserAuthId()) + " and uamaf.id = (" +
                "select max(id) " +
                "from user_auth_mobile_authority_favorite " +
                "where company_system_authority_id = uamrae.company_system_authority_id " +
                "and user_auth_id" + appUtil.uuidToStringWithQuote(headers.getOperatedBy().getUserAuthId()) + " " +
                "and enable_status = 1 " +
                "and deleted_status = 0" +
                ")");
        mobileExtendSql.LEFT_OUTER_JOIN("company_system_authority_platform as csap on csa.company_system_authority_id = csap.company_system_authority_id " +
                "and csap.id = ( " +
                "select MAX(q.id) from company_system_authority_platform as q " +
                "where q.company_system_authority_id = csap.company_system_authority_id " +
                "and q.authority_platform_code = '" + platformCode + "' " +
                "and q.enable_status = 1 and q.deleted_status = 0 " +
                "and (q.active_at <= now() and (q.expire_at > now() or q.expire_at is null)))");

        mobileExtendSql.LEFT_OUTER_JOIN("company_system_authority_platform_title as csapt on csapt.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapt.lang = '"+ headers.getLanguage() +"' and csapt.enable_status = 1 and csapt.deleted_status = 0");
        mobileExtendSql.LEFT_OUTER_JOIN("company_system_authority_platform_subtitle as csapst on csapst.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapst.lang = '"+ headers.getLanguage() +"' and csapst.enable_status = 1 and csapst.deleted_status = 0");

        mobileExtendSql.WHERE("uamrae.user_auth_id" + appUtil.uuidToStringWithQuote(headers.getOperatedBy().getUserAuthId()));

        mobileExtendSql.AND();
        mobileExtendSql.WHERE("uamrae.enable_status = 1", "uamrae.deleted_status = 0");

        mobileExtendSql.AND();
        mobileExtendSql.WHERE("(uamrae.active_at <= now() and (uamrae.expire_at > now() or uamrae.expire_at is null))");

        mobileExtendSql.SELECT("uamaf.user_auth_mobile_authority_favorite_id");
        mobileExtendSql.SELECT("uamrae.company_system_authority_id");
        mobileExtendSql.SELECT("sau.system_authority_id");
        mobileExtendSql.SELECT("sau.system_authority_code");
        mobileExtendSql.SELECT("sau.system_authority_status");
        mobileExtendSql.SELECT("1 as main_authority_status");
        mobileExtendSql.SELECT("csap.icon");
        mobileExtendSql.SELECT("csap.icon_url");
        mobileExtendSql.SELECT("csap.image");
        mobileExtendSql.SELECT("csap.image_url");
        mobileExtendSql.SELECT("COALESCE(csapt.title, csap.title) as title_lang");
        mobileExtendSql.SELECT("COALESCE(csapst.subtitle, csap.subtitle) as subtitle_lang");
        mobileExtendSql.SELECT("csap.function_code");
        mobileExtendSql.SELECT("csap.function_data");

        mobileExtendSql.GROUP_BY("uamaf.user_auth_mobile_authority_favorite_id");
        mobileExtendSql.GROUP_BY("uamrae.company_system_authority_id");
        mobileExtendSql.GROUP_BY("sau.system_authority_id");
        mobileExtendSql.GROUP_BY("sau.system_authority_code");
        mobileExtendSql.GROUP_BY("sau.system_authority_status");
        mobileExtendSql.GROUP_BY("uamrae.company_system_authority_id");
        mobileExtendSql.GROUP_BY("main_authority_status");
        mobileExtendSql.GROUP_BY("csap.icon");
        mobileExtendSql.GROUP_BY("csap.icon_url");
        mobileExtendSql.GROUP_BY("csap.image");
        mobileExtendSql.GROUP_BY("csap.image_url");
        mobileExtendSql.GROUP_BY("title_lang");
        mobileExtendSql.GROUP_BY("subtitle_lang");
        mobileExtendSql.GROUP_BY("csap.function_code");
        mobileExtendSql.GROUP_BY("csap.function_data");
        mobileExtendSql.GROUP_BY("uamrae.id");

        mobileExtendSql.ORDER_BY("uamrae.id");

        List<Map<String, Object>> mobileExtendAuthorities = jdbcTemplate.query(mobileExtendSql.toString(), mobileAuthorityMapper(headers));

        if (!mobileExtendAuthorities.isEmpty()) {

            Map<String, Object> otherExtendObj = new LinkedHashMap<>();

            otherExtendObj.put("sectionTitle", msgLocaleUtil.setMessage(headers.getRequest(), "OTHER"));
            otherExtendObj.put("authorities", mobileExtendAuthorities);

            mobileAuthorities.add(otherExtendObj);
        }

        return mobileAuthorities;

    }
    private List<Map<String, Object>> getCompanyMobileRoleAuthorityByCompanyMobileRoleSectionId(Headers headers, UUID companyMobileRoleSectionId, String platformCode){

        SQL sql = new SQL();

        sql.FROM("company_mobile_role_authority as cmra");

        sql.JOIN("(" + companySystemAuthorityUtil.userAuthSystemRoleAuthoritySql(headers) + ") as authority on authority.company_system_authority_id = cmra.company_system_authority_id");

        sql.JOIN("company_system_authority as csa on csa.company_system_authority_id = cmra.company_system_authority_id");
        sql.JOIN("system_authority as sau on sau.system_authority_id = csa.system_authority_id");
        sql.LEFT_OUTER_JOIN("company_system_authority_platform as csap on csa.company_system_authority_id = csap.company_system_authority_id " +
                "and csap.id = ( " +
                "select MAX(q.id) from company_system_authority_platform as q " +
                "where q.company_system_authority_id = csap.company_system_authority_id " +
                "and q.authority_platform_code = '" + platformCode + "' " +
                "and q.enable_status = 1 and q.deleted_status = 0 " +
                "and (q.active_at <= now() and (q.expire_at > now() or q.expire_at is null)))");

        sql.LEFT_OUTER_JOIN("company_system_authority_platform_title as csapt on csapt.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapt.lang = '"+ headers.getLanguage() +"' and csapt.enable_status = 1 and csapt.deleted_status = 0");
        sql.LEFT_OUTER_JOIN("company_system_authority_platform_subtitle as csapst on csapst.company_system_authority_platform_id = csap.company_system_authority_platform_id and csapst.lang = '"+ headers.getLanguage() +"' and csapst.enable_status = 1 and csapst.deleted_status = 0");

        sql.LEFT_OUTER_JOIN("user_auth_mobile_authority_favorite as uamaf on uamaf.company_system_authority_id = cmra.company_system_authority_id and uamaf.user_auth_id" + appUtil.uuidToStringWithQuote(headers.getOperatedBy().getUserAuthId()) + " and uamaf.id = (" +
                        "select max(id) " +
                        "from user_auth_mobile_authority_favorite " +
                        "where company_system_authority_id = cmra.company_system_authority_id " +
                        "and user_auth_id" + appUtil.uuidToStringWithQuote(headers.getOperatedBy().getUserAuthId()) + " " +
                        "and enable_status = 1 " +
                        "and deleted_status = 0" +
                ")");

        sql.WHERE("cmra.company_mobile_role_section_id" + appUtil.uuidToStringWithQuote(companyMobileRoleSectionId));

        sql.AND();
        sql.WHERE("cmra.enable_status = 1", "cmra.deleted_status = 0");

        sql.AND();
        sql.WHERE("(cmra.active_at <= now() and (cmra.expire_at > now() or cmra.expire_at is null))");

        sql.SELECT("uamaf.user_auth_mobile_authority_favorite_id");
        sql.SELECT("cmra.company_system_authority_id");
        sql.SELECT("sau.system_authority_id");
        sql.SELECT("sau.system_authority_code");
        sql.SELECT("sau.system_authority_status");
        sql.SELECT("cmra.main_authority_status");
        sql.SELECT("csap.icon");
        sql.SELECT("csap.icon_url");
        sql.SELECT("csap.image");
        sql.SELECT("csap.image_url");
        sql.SELECT("COALESCE(csapt.title, csap.title) as title_lang");
        sql.SELECT("COALESCE(csapst.subtitle, csap.subtitle) as subtitle_lang");
        sql.SELECT("csap.function_code");
        sql.SELECT("csap.function_data");

        sql.ORDER_BY("cmra.authority_order");

        return jdbcTemplate.query(sql.toString(), mobileAuthorityMapper(headers));

    }

    private RowMapper<Map<String, Object>> mobileAuthorityMapper(Headers headers){

        return (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("userAuthMobileAuthorityFavoriteId", appUtil.hasColumn(rs, "user_auth_mobile_authority_favorite_id"));
            objMap.put("favoriteStatus", appUtil.hasColumn(rs, "user_auth_mobile_authority_favorite_id") != null ? 1 : 0);
            objMap.put("companySystemAuthorityId", appUtil.hasColumn(rs, "company_system_authority_id"));
            objMap.put("systemAuthorityId", appUtil.hasColumn(rs, "system_authority_id"));
            objMap.put("systemAuthorityCode", appUtil.hasColumn(rs, "system_authority_code"));
            objMap.put("systemAuthorityStatus", appUtil.hasColumn(rs, "system_authority_status"));
            objMap.put("mainAuthorityStatus", appUtil.hasColumn(rs, "main_authority_status"));
            objMap.put("icon", appUtil.hasColumn(rs, "icon"));
            objMap.put("iconUrl", appUtil.hasColumn(rs, "icon_url"));
            objMap.put("image", appUtil.hasColumn(rs, "image"));
            objMap.put("imageUrl", appUtil.hasColumn(rs, "image_url"));
            objMap.put("title", appUtil.hasColumn(rs, "title_lang"));
            objMap.put("subtitle", appUtil.hasColumn(rs, "subtitle_lang"));

            objMap.put("functionCode", appUtil.hasColumn(rs, "function_code"));
            objMap.put("functionData", appUtil.hasColumn(rs, "function_data"));
            return objMap;
        };
    }

    @Override
    public List<Map<String, Object>> getSelectionByCompanySystemRoleIdAndCompanySystemModuleId(Headers headers, UUID companySystemRoleId, UUID companySystemModuleId, Boolean isCheckedExist) {

        String language = headers.getLanguage() != null ? "_" + headers.getLanguage() : "";

        SQL sql = new SQL(){};

        sql.FROM("company_system_authority as csa");

        sql.LEFT_OUTER_JOIN("company_system_authority_title as csat on csat.company_system_authority_id = csa.company_system_authority_id and csat.lang = '"+ headers.getLanguage() +"' and csat.enable_status = 1 and csat.deleted_status = 0");
        sql.JOIN("system_authority as sau on csa.system_authority_id = sau.system_authority_id");
        sql.LEFT_OUTER_JOIN("company_system_role_authority as csra on csa.company_system_authority_id = csra.company_system_authority_id " +
                "and csra.id = ( " +
                "   select max(id) " +
                "   from company_system_role_authority " +
                "   where company_system_authority_id = csra.company_system_authority_id " +
                "   and company_system_role_id" + appUtil.uuidToStringWithQuote(companySystemRoleId) + " " +
                "   and enable_status = 1 and deleted_status = 0" +
                ")"
        );

        sql.WHERE("csa.company_system_module_id" + appUtil.uuidToStringWithQuote(companySystemModuleId));

        sql.AND();
        sql.WHERE("csa.enable_status = 1", "csa.deleted_status = 0");

        sql.AND();
        sql.WHERE("sau.enable_status = 1", "sau.deleted_status = 0");

        sql.SELECT("csra.company_system_role_authority_id");
        sql.SELECT("csa.company_system_authority_id");
        sql.SELECT("sau.system_authority_code");
        sql.SELECT("COALESCE(csat.authority_title, csa.authority_title) as authority_title_lang");
        sql.SELECT("csra.active_at as active_at");
        sql.SELECT("csra.expire_at as expire_at");

        sql.ORDER_BY("authority_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("companySystemRoleAuthorityId", appUtil.hasColumn(rs, "company_system_role_authority_id"));
            objMap.put("companySystemAuthorityId", appUtil.hasColumn(rs, "company_system_authority_id"));
            objMap.put("systemAuthorityCode", appUtil.hasColumn(rs, "system_authority_code"));
            objMap.put("authorityTitle", appUtil.hasColumn(rs, "authority_title_lang"));
            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));
            objMap.put("selected", appUtil.hasColumn(rs, "company_system_role_authority_id") == null ? 0 : 1);

            return objMap;
        };

        try {

            return jdbcTemplate.query(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, msgLocaleUtil.setMessage(headers.getRequest(), "AUTHORITY_ID_NOT_FOUND"));

            }

            return new ArrayList<>();
        }
    }

    @Override
    public List<Map<String, Object>> getSelectionByCompanySystemModuleId(Headers headers, UUID companySystemModuleId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("company_system_authority csa");

        sql.JOIN("system_authority as sysau on sysau.system_authority_id = csa.system_authority_id");
        sql.JOIN("company_system_module as csm on csm.company_system_module_id = csa.company_system_module_id");
        sql.LEFT_OUTER_JOIN("company_system_authority_title as csat on csat.company_system_authority_id = csa.company_system_authority_id and csat.lang = '"+ headers.getLanguage() +"' and csat.enable_status = 1 and csat.deleted_status = 0");

        sql.WHERE("csm.company_system_module_id" + appUtil.uuidToStringWithQuote(companySystemModuleId));

        sql.AND();
        sql.WHERE("csa.deleted_status = 0", "csa.deleted_status = 0");

        sql.AND();
        sql.WHERE("sysau.enable_status = 1", "sysau.deleted_status = 0");

        sql.AND();
        sql.WHERE("csm.enable_status = 1", "csm.deleted_status = 0");

        sql.SELECT("csa.company_system_authority_id");
        sql.SELECT("sysau.system_authority_code");
        sql.SELECT("COALESCE(csat.authority_title, csa.authority_title) as authority_title_lang");
        sql.SELECT("csa.active_at");
        sql.SELECT("csa.expire_at");

        var mapper = new RowMapper<Map<String, Object>>() {
            @Override
            public Map<String, Object> mapRow(ResultSet rs, int rowNum) throws SQLException {

                Map<String, Object> objMap = new LinkedHashMap<>();
                objMap.put("companySystemAuthorityId", appUtil.hasColumn(rs, "company_system_authority_id"));
                objMap.put("systemAuthorityCode", appUtil.hasColumn(rs, "system_authority_code"));
                objMap.put("authorityTitle", appUtil.hasColumn(rs, "authority_title_lang"));
                objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
                objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));

                return objMap;
            }
        };

        if (isCheckedExist) {

            throw new ResponseStatusException(HttpStatus.NOT_FOUND, msgLocaleUtil.setMessage(headers.getRequest(), "AUTHORITY_ID_NOT_FOUND"));

        }

        return jdbcTemplate.query(sql.toString(), mapper);

    }

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();
            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("companySystemAuthorityId", appUtil.hasColumn(rs, "company_system_authority_id"));
            objMap.put("systemAuthorityCode", appUtil.hasColumn(rs, "system_authority_code"));
            objMap.put("authorityTitle", appUtil.hasColumn(rs, "authority_title_lang"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "company":
                            Map<String, Object> companyMap = new LinkedHashMap<>();
                            companyMap.put("companyId", appUtil.hasColumn(rs, "company_id"));
                            companyMap.put("companyCode", appUtil.hasColumn(rs, "company_code"));
                            companyMap.put("companyTitle", appUtil.hasColumn(rs, "company_title_lang"));

                            objMap.put("company", (companyMap.get("companyId") != null && companyMap.get("companyCode") != null && companyMap.get("companyTitle") != null) ? companyMap : companyUtil.getSelectionByCompanyId(headers, (UUID) companyMap.get("companyId"), false));
                            break;

                        case "companySystemModule":
                            Map<String, Object> companySystemModuleMap = new LinkedHashMap<>();
                            companySystemModuleMap.put("companySystemModuleId", appUtil.hasColumn(rs,"company_system_module_id"));
                            companySystemModuleMap.put("moduleTitle", appUtil.hasColumn(rs,"module_title_lang"));

                            objMap.put("companySystemModule", companySystemModuleMap);
                            break;

                        case "activeAt":
                            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"active_at")));
                            break;

                        case "expireAt":
                            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"expire_at")));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs,"active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs,"enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "csa_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "csa_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "csa_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csa_created_at")));
                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "csa_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "csa_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "csa_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csa_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "csa_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "csa_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "csa_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csa_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "csa_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "csa_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "csa_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "csa_updated_at")));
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
        List<UUID> excludeCompanySystemAuthorityIds = (List<UUID>) filter.get("excludeCompanySystemAuthorityIds");
        List<UUID> companySystemModuleIds = (List<UUID>) filter.get("companySystemModuleIds");
        List<String> systemAuthorityCodes = (List<String>) filter.get("systemAuthorityCodes");
        String authorityTitle = (String) filter.get("authorityTitle");
        Integer activeStatus = (Integer) filter.get("activeStatus");
        Integer enableStatus = (Integer) filter.get("enableStatus");
        List<UUID> companyIds = (List<UUID>) filter.get("companyIds");

        SQL sql = new SQL(){};

        sql.FROM("company_system_authority as csa");

        sql.JOIN("system_authority as sau on sau.system_authority_id = csa.system_authority_id");
        sql.LEFT_OUTER_JOIN("company_system_authority_title as csat on csat.company_system_authority_id = csa.company_system_authority_id and csat.lang = '"+ headers.getLanguage() +"' and csat.enable_status = 1 and csat.deleted_status = 0");

        sql.WHERE("csa.visible_status = 1", "csa.deleted_status = 0");

        if (aliasTables.contains("csacrb")) {

            sql.LEFT_OUTER_JOIN("user_auth as csacrb on csacrb.user_auth_id = csa.created_by");
        }

        if (aliasTables.contains("csapb")){

            sql.LEFT_OUTER_JOIN("user_auth as csapb on csapb.user_auth_id = csa.updated_by");
        }

        if(aliasTables.contains("cpn") || aliasTables.contains("cpnsm") || !companyIds.isEmpty()){

            sql.LEFT_OUTER_JOIN("company_system_module as cpnsm on cpnsm.company_system_module_id = csa.company_system_module_id");
            sql.LEFT_OUTER_JOIN("company as cpn on cpn.company_id = cpnsm.company_id");
            sql.LEFT_OUTER_JOIN("company_system_module_title as cpnsmt on cpnsmt.company_system_module_id = cpnsm.company_system_module_id and cpnsmt.lang = '"+ headers.getLanguage() +"' and cpnsmt.enable_status = 1 and cpnsmt.deleted_status = 0");

            if (companyIds != null && !companyIds.isEmpty()) {

                String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companyIds, 1);
                sql.AND();
                sql.WHERE("cpn.company_id" + strCondition);
            }
        }


        if (companySystemModuleIds != null && !companySystemModuleIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, companySystemModuleIds, 1);
            sql.AND();
            sql.WHERE("csa.company_system_module_id" + strCondition);
        }

        if ((excludeCompanySystemAuthorityIds != null) && !excludeCompanySystemAuthorityIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, excludeCompanySystemAuthorityIds, 0);
            sql.AND();
            sql.WHERE("csa.company_system_authority_id" + strCondition);
        }

        if (Strings.isNotBlank(authorityTitle)){

            String strCondition = sqlUtil.setQueryCondition(headers, authorityTitle.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(csa.authority_title)" + strCondition +
                    "or lower(csat.authority_title)" + strCondition +
                    ")"
            );
        }

        if (systemAuthorityCodes != null) {

            if (!systemAuthorityCodes.isEmpty()) {

                String strCondition = sqlUtil.setQueryConditionUniqueString(headers, systemAuthorityCodes);
                sql.AND();
                sql.WHERE("lower(sau.system_authority_code)" + strCondition);
            }
        }

        if (activeStatus != null){
            sql.AND();
            sql.WHERE("(" +
                    "case " +
                    "   when (csa.active_at <= now() and (csa.expire_at > now( ) or csa.expire_at is null)) and csa.enable_status = 1 and csa.deleted_status = 0 " +
                    "       then 1 " +
                    "   else 0 " +
                    "end" +
                    ") = " + activeStatus
            );
        }

        if (enableStatus != null) {
            sql.AND();
            sql.WHERE("csa.enable_status = " + enableStatus);
        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

            String strCondition = sqlUtil.setQueryCondition(headers, search.trim().toLowerCase());
            sql.AND();
            sql.WHERE("(" +
                    "lower(csa.authority_title)" + strCondition +
                    "or lower(csat.authority_title)" + strCondition +
                    "or lower(sau.system_authority_code)" + strCondition +
                    ")"
            );
        }

        return sql;
    }

    private SQL listingSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount) {

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);
        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

        // BUILDER
        SQL sql = listingSqlBuilder(headers, filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
        sql = !isCount ? sqlUtil.orderBy(sql, sorting, "csa.company_system_authority_id") : sql;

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
        //    sql = !isCount ? sqlUtil.orderBy(sql, sorting, "brn.branch_id") : sql;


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
    public Map<String, Object> getDetailByCompanySystemAuthorityId(Headers headers, UUID companySystemAuthorityId) {

        SQL sql = new SQL();

        sql.FROM("company_system_authority as csa");
        sql.JOIN("system_authority as sau on sau.system_authority_id = csa.system_authority_id");

        sql.WHERE("csa.company_system_authority_id" + appUtil.uuidToStringWithQuote(companySystemAuthorityId));

        sql.AND();
        sql.WHERE("csa.deleted_status = 0");

        sql.SELECT("csa.company_system_authority_id");
        sql.SELECT("sau.system_authority_code");
        sql.SELECT("csa.authority_title");
        sql.SELECT("csa.active_at");
        sql.SELECT("csa.expire_at");
        sql.SELECT("csa.enable_status");

        sql.SELECT("csa.created_by");
        sql.SELECT("csa.created_at");
        sql.SELECT("csa.updated_by");
        sql.SELECT("csa.updated_at");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("companySystemAuthorityId", appUtil.hasColumn(rs, "company_system_authority_id"));
            objMap.put("systemAuthorityCode", appUtil.hasColumn(rs, "system_authority_code"));
            objMap.put("authorityTitle", appUtil.hasColumn(rs, "authority_title"));

            objMap.put("companySystemAuthorityPlatforms", companySystemAuthorityPlatformUtil.getSelectionListByCompanySystemAuthorityId(headers, companySystemAuthorityId));

            objMap.put("activeAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "active_at")));
            objMap.put("expireAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "expire_at")));
            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));

            // created info
            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "created_at")));

            // updated info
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
}
