package com.backend.tl1system_fwf_logistics_spring.app.company.util;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class CompanyUtil {
    private JdbcTemplate jdbcTemplate;
    private AppUtil appUtil;

    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    public Map<String, Object> getSelectionByCompanyId(Headers headers, UUID companyId, Boolean isCheckedExist){

        String sql = new SQL(){{

            FROM("company as cpn");

            LEFT_OUTER_JOIN("company_title as cpnt on cpnt.company_id = cpn.company_id and cpnt.lang = '"+ headers.getLanguage() +"' and cpnt.enable_status = 1 and cpnt.deleted_status = 0");

            WHERE("cpn.company_id" + appUtil.uuidToStringWithQuote(companyId));
            WHERE("cpn.enable_status = 1", "cpn.deleted_status = 0");

            SELECT("cpn.company_id");
            SELECT("cpn.company_code");
            SELECT("COALESCE(cpnt.company_title, cpn.company_title) as company_title_lang");

        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {
            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("companyId", appUtil.hasColumn(rs, "company_id"));
            objMap.put("companyCode", appUtil.hasColumn(rs, "company_code"));
            objMap.put("companyTitle", appUtil.hasColumn(rs, "company_title_lang"));
            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql, mapper);

        } catch (Exception e) {

            if(isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COMPANY_ID_NOT_FOUND");
            }

            return null;
        }
    }

}
