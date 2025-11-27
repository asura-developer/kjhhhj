package com.backend.tl1system_fwf_logistics_spring.util;

import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class DBUtil {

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

    public Boolean findRecordExistByString(String tableName, String fieldCondition, String conditionValue){
        String sql = new SQL(){{
            SELECT("select exists(select "+ fieldCondition +" from "+ tableName +" where "+ fieldCondition +" = "+ conditionValue +") as is_record_exist");
        }}.toString();

        RowMapper<Boolean> mapper = new RowMapper<Boolean>() {
            @Override
            public Boolean mapRow(ResultSet rs, int rowNum) throws SQLException {
                return rs.getBoolean("is_record_exist");
            }
        };

        return jdbcTemplate.queryForObject(sql, mapper);
    }

    public String generateSequence(String moduleCode){

        if (Strings.isNotBlank(moduleCode)) {

            SQL sql = new SQL();

            sql.FROM("config_seq_formatter");

            sql.WHERE("module_code = '" + moduleCode + "'");

            sql.SELECT("module_code");
            sql.SELECT("module_title");
            sql.SELECT("concat(" +
                    "COALESCE(prefix_code, '')," +
                    "(CASE WHEN operation_date IS NOT null AND year_formatter IS NOT null THEN to_char(operation_date, year_formatter) ELSE null END)," +
                    "(CASE WHEN operation_date IS NOT null AND month_formatter IS NOT null THEN to_char(operation_date, month_formatter) ELSE null END)," +
                    "(CASE WHEN operation_date IS NOT null AND day_formatter IS NOT null THEN to_char(operation_date, day_formatter) ELSE null END)," +
                    "LPAD((max_seq+1)::text, seq_digit, '0')" +
                    ") generate_number"
            );

            RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

                Map<String, Object> objMap = new LinkedHashMap<>();
                objMap.put("moduleCode", appUtil.hasColumn(rs, "module_code"));
                objMap.put("moduleTitle", appUtil.hasColumn(rs, "module_title"));
                objMap.put("generateNumber", appUtil.hasColumn(rs, "generate_number"));

                return objMap;

            };

            List<Map<String, Object>> results = jdbcTemplate.query(sql.toString(), mapper);

            if (!results.isEmpty()) {

                Map<String, Object> result = results.get(0);

                SQL sqlUpdate = new SQL();
                sqlUpdate.UPDATE("config_seq_formatter");
                sqlUpdate.SET("max_seq = max_seq + 1");
                sqlUpdate.WHERE("module_code = '" + moduleCode + "'");
                jdbcTemplate.update(sqlUpdate.toString());

                return result.get("generateNumber").toString();

            }

        }

        return null;
    }


}
