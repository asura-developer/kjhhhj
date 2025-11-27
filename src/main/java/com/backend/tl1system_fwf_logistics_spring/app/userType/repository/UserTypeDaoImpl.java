package com.backend.tl1system_fwf_logistics_spring.app.userType.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class UserTypeDaoImpl implements UserTypeDao{

    private final AppUtil appUtil;
    private final JdbcTemplate jdbcTemplate;
    private final MsgLocaleUtil msgLocaleUtil;
    @Override
    public Map<String, Object> selectUserTypeSelectionByUserTypeId(Headers headers, UUID userTypeId, Boolean isCheckedExist) {

        String language = Strings.isNotBlank(headers.getLanguage()) ? "_" + headers.getLanguage() : "";
        String sql = new SQL() {{
            SELECT("ust.user_type_id");
            SELECT("COALESCE(ustt.user_type_title, ust.user_type_title) as user_type_title_lang");
            FROM("user_type as ust");
            WHERE("ust.user_type_id" + appUtil.uuidToStringWithQuote(userTypeId));
            WHERE("ust.enable_status = 1",
                    "ust.deleted_status = 0"
            );
        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("userTypeId", appUtil.hasColumn(rs, "user_type_id"));
            objMap.put("userTypeTitle", appUtil.hasColumn(rs, "user_type_title"));

            return objMap;
        };

        try {
            return jdbcTemplate.queryForObject(sql, mapper);
        }
        catch (Exception e){
            if(isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, msgLocaleUtil.setMessage(headers.getRequest(), "USERTYPE_ID_NOT_FOUND"));
            }
            return null;
        }
    }
}
