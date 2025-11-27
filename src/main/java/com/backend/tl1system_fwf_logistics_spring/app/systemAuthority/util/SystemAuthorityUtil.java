package com.backend.tl1system_fwf_logistics_spring.app.systemAuthority.util;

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
public class SystemAuthorityUtil {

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

    public Map<String, Object> selectSystemAuthoritySelectionBySystemAuthorityId(Headers headers, UUID systemAuthorityId, Boolean isCheckedExist){

        String sql = new SQL(){{
            SELECT("sau.system_authority_id");
            SELECT("sau.system_authority_code");
            SELECT("COALESCE(saut.authority_title, sau.authority_title) as authority_title_lang");
            FROM("system_authority as sau");
            WHERE("sau.system_authority_id" + appUtil.uuidToStringWithQuote(systemAuthorityId));
            WHERE("sau.visible_status = 1",
                    "sau.enable_status = 1",
                    "sau.deleted_status = 0"
            );
        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("systemAuthorityId", appUtil.hasColumn(rs, "system_authority_id"));
            objMap.put("systemAuthorityCode", appUtil.hasColumn(rs, "system_authority_code"));
            objMap.put("authorityTitle", appUtil.hasColumn(rs, "authority_title"));
            return objMap;
        };
        try {
            return jdbcTemplate.queryForObject(sql, mapper);
        } catch (Exception e) {
            if(isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "SYSTEM_AUTHORITY_ID_NOT_FOUND");
            }
            return null;
        }
    }
}
