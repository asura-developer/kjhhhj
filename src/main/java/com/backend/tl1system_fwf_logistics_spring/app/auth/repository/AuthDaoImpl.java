package com.backend.tl1system_fwf_logistics_spring.app.auth.repository;

import com.backend.tl1system_fwf_logistics_spring.app.branch.repository.BranchDao;
import com.backend.tl1system_fwf_logistics_spring.app.branch.util.BranchUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.repository.UserAuthSystemRoleDao;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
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
public class AuthDaoImpl implements AuthDao{

    private final AppUtil appUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthSystemRoleDao userAuthSystemRoleDao;
    private final BranchDao branchDao;
    private final BranchUtil branchUtil;
    @Override
    public Map<String, Object> getByUsername(Headers headers, String username, Boolean isCheckedExist) {

        String sql = new SQL(){{
            SELECT("*");
            FROM("user_auth as uau");
            WHERE("uau.username = '"+ username +"'");
        }}.toString();

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("userAuthId", appUtil.hasColumn(rs, "user_auth_id"));
            objMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
            objMap.put("username", appUtil.hasColumn(rs, "username"));
            objMap.put("password", appUtil.hasColumn(rs, "password"));
            objMap.put("firstName", appUtil.hasColumn(rs, "first_name"));
            objMap.put("lastName", appUtil.hasColumn(rs, "last_name"));
            objMap.put("gender", appUtil.hasColumn(rs, "gender"));
            objMap.put("branch", branchUtil.getSelectionByBranchId(headers, (UUID) appUtil.hasColumn(rs, "branch_id"), false));
            objMap.put("userAuthSystemRoles", userAuthSystemRoleDao.getListByUserAuthId(headers, (UUID) appUtil.hasColumn(rs, "user_auth_id"), false));
            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql, mapper);
        }
        catch (Exception e){
            if(isCheckedExist) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Username doesn't exist!");
            }
            return null;
        }
    }
}
