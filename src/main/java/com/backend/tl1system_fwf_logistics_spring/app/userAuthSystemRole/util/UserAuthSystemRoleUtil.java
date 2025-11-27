package com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.util;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class UserAuthSystemRoleUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> getSelectionListByUserAuthId(Headers headers, UUID userAuthId){

        SQL sql = new SQL();

        sql.FROM("user_auth_system_role as uasr");
        sql.JOIN("company_system_role as csr on csr.company_system_role_id = uasr.company_system_role_id");
        sql.LEFT_OUTER_JOIN("company_system_role_title as csrt on csrt.company_system_role_id = csr.company_system_role_id and csrt.lang = '"+ headers.getLanguage() +"' and csrt.enable_status = 1 and csrt.deleted_status = 0");

        sql.WHERE("uasr.user_auth_id" + appUtil.uuidToStringWithQuote(userAuthId));

        sql.WHERE("uasr.enable_status = 1", "uasr.deleted_status = 0");
        sql.WHERE("csr.enable_status = 1", "csr.deleted_status = 0");

        sql.SELECT("uasr.user_auth_system_role_id");
        sql.SELECT("uasr.company_system_role_id");
        sql.SELECT("csr.company_system_role_code");
        sql.SELECT("COALESCE(csrt.role_title, csr.role_title) as role_title_lang");

        sql.ORDER_BY("role_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("userAuthSystemRoleId", appUtil.hasColumn(rs, "user_auth_system_role_id"));
            objMap.put("companySystemRoleId", appUtil.hasColumn(rs, "company_system_role_id"));
            objMap.put("companySystemRoleCode", appUtil.hasColumn(rs, "company_system_role_code"));
            objMap.put("roleTitle", appUtil.hasColumn(rs, "role_title_lang"));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);

    }
}
