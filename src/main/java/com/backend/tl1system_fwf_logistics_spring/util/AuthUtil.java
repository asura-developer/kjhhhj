package com.backend.tl1system_fwf_logistics_spring.util;

import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthDao;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AuthUtil {

    private final UserAuthDao userAuthDao;
    private final AppUtil appUtil;
    private final JdbcTemplate jdbcTemplate;

    public UserAuth getInfo(Headers headers){

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return appUtil.mapToModel(userAuthDao.getProfileByUsername(headers, username, true), UserAuth.class);
    }
    public Boolean checkTokenValid(String token){

        String sql = new SQL(){{
            SELECT("ual.user_auth_login_id");
            FROM("user_auth_login as ual");
            WHERE("ual.auth_token = '"+ token +"'");
            WHERE("ual.log_out_at is null");
            WHERE("ual.visible_status = 1",
                    "ual.enable_status = 1",
                    "ual.deleted_status = 0"
            );
            LIMIT(1);
        }}.toString();

        String sqlCheckExist = new SQL(){{
            SELECT("exists("+ sql +") as is_record_exist");
        }}.toString();

        RowMapper<Boolean> mapper = new RowMapper<Boolean>() {
            @Override
            public Boolean mapRow(ResultSet rs, int rowNum) throws SQLException {
                return rs.getBoolean("is_record_exist");
            }
        };

        return jdbcTemplate.queryForObject(sqlCheckExist, mapper);
    }
    public Map<String, Object> checkUserAvailable(String username){
        String sql = new SQL(){{
            SELECT("uau.*");
            FROM("user_auth as uau");
            JOIN("branch as crebrn on crebrn.branch_id = uau.branch_id");
            JOIN("branch as opsbrn on opsbrn.branch_id = uau.operation_branch_id");
            JOIN("company as crebrncpn on crebrncpn.company_id = crebrn.company_id");
            JOIN("company as opsbrncpn on opsbrncpn.company_id = opsbrn.company_id");
            WHERE("uau.username = '"+ username +"'");
            WHERE("uau.visible_status = 1",
                    "uau.enable_status = 1",
                    "uau.deleted_status = 0",

                    "crebrn.visible_status = 1",
                    "crebrn.enable_status = 1",
                    "crebrn.deleted_status = 0",

                    "opsbrn.visible_status = 1",
                    "opsbrn.enable_status = 1",
                    "opsbrn.deleted_status = 0",

                    "crebrncpn.visible_status = 1",
                    "crebrncpn.enable_status = 1",
                    "crebrncpn.deleted_status = 0",

                    "opsbrncpn.visible_status = 1",
                    "opsbrncpn.enable_status = 1",
                    "opsbrncpn.deleted_status = 0"
            );

        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("userAuthId", appUtil.hasColumn(rs, "user_auth_id"));
            objMap.put("userAuthId", appUtil.hasColumn(rs, "user_auth_id"));
            return objMap;
        };

        return jdbcTemplate.queryForObject(sql, mapper);
    }
}
