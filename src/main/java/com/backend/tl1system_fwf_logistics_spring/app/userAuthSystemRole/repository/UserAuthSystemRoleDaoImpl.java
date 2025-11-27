package com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.repository;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.repository.CompanySystemRoleDao;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthDao;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class UserAuthSystemRoleDaoImpl implements UserAuthSystemRoleDao {

    private final AppUtil appUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthDao userAuthDao;
    private final CompanySystemRoleDao companySystemRoleDao;
    @Override
    public List<Map<String, Object>> getListByUserAuthId(Headers headers, UUID userAuthId, Boolean isCheckedExist) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("userAuthId", userAuthId);

        String sql = new SQL(){{
            SELECT("uasr.user_auth_id");
            SELECT("uasr.company_system_role_id");
            FROM("user_auth_system_role as uasr");
            JOIN("company_system_role as csr on csr.company_system_role_id = uasr.company_system_role_id");
            WHERE("uasr.user_auth_id" + appUtil.uuidToStringWithQuote(userAuthId));
            AND();
            WHERE("uasr.visible_status = 1",
                    "uasr.enable_status = 1",
                    "uasr.deleted_status = 0",
                    "csr.visible_status = 1",
                    "csr.enable_status = 1",
                    "csr.deleted_status = 0"
            );
        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("companySystemRole", companySystemRoleDao.getSelectionListByCompanySystemRoleId(headers, (UUID) appUtil.hasColumn(rs, "company_system_role_id"), false));

            return objMap;
        };

        try {
            return jdbcTemplate.query(sql, mapper);
        }
        catch (Exception e){
            if(isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User Auth ID is not found!");
            }
            return null;
        }
    }
}
