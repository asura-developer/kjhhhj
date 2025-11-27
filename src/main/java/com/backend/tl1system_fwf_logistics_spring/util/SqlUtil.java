package com.backend.tl1system_fwf_logistics_spring.util;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Component
public class SqlUtil {

    private AppUtil appUtil;
    private MsgLocaleUtil msgLocaleUtil;
    private JdbcTemplate jdbcTemplate;
    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }

    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String fieldToProperty(String strValue){

        String strResult = "";
        if (strValue.contains("_")){
            String[] strArr =  strValue.split("_");
            int index = 0;
            for (String str : strArr){
                str = str.toLowerCase();
                if (index > 0){
                    str = str.substring(0, 1).toUpperCase() + str.substring(1);
                }
                strResult = strResult + str;
                index++;
            }
            return strResult;

        }
        return strValue;
    }



    public List<String> aliasTableGenerate(List<String> fields){

        List<String> at = new ArrayList<>();

        for (String field: fields) {

            String[] _fs = field.split(",");

            for (String f: _fs){
                f = f.toLowerCase();
                f = f.replace("concat", "");
                f = f.replace("coalesce", "");
                f = f.replace("case", "");
                f = f.replace("when", "");
                f = f.replace("(", "");
                f = f.replace(")", "");

                String[] a = f.trim().split("\\.");

                if(a.length > 0){

                    boolean exist = false;

                    for (String aliasTable: at){

                        if(aliasTable.equals(a[0])){

                            exist = true; break;
                        }
                    }

                    if(!exist) { at.add(a[0]); }
                }
            }
        }

        return at;
    }

    public SQL orderBy(SQL sql, List<Map<String, String>>sorting, String defaultSortingField){

        if (!sorting.isEmpty()) {

            for (Map<String, String> sort : sorting) {

                List<String> sortingMethod = new ArrayList<>(Arrays.asList("asc", "desc"));
                sql.ORDER_BY(sort.get("field") + " " + (sort.get("status") != null && Strings.isNotBlank(sort.get("status")) && sortingMethod.contains(sort.get("status"))? sort.get("status") : "asc"));
            }
        } else if(!defaultSortingField.isEmpty()){

            sql.ORDER_BY(defaultSortingField);
        }

        return sql;
    }

    public SQL groupBy(SQL sql){

        String sqlFieldsSelected = sql.SELECT().toString().toLowerCase().replaceAll("select ", "");
        List<String> strs = List.of(sqlFieldsSelected.split("from"));
        String str = !strs.isEmpty() ? strs.get(0).trim().replaceAll(" ", "") : null;

        if (Strings.isNotBlank(str)) {

            // concat( && )as
            while (str.contains("concat(") && str.contains(")as")){

                String s = str;
                s = s.substring(s.indexOf("concat("));
                s = s.substring(0, s.indexOf(")as")) + ")as";
                s = s.replaceAll("[^a-zA-Z0-9,._]", "\\\\$0");

                str = str.replaceAll(s, "");
            }

            // coalesce( && )as
            while (str.contains("coalesce(") && str.contains(")as")){

                String s = str;
                s = s.substring(s.indexOf("coalesce("));
                s = s.substring(0, s.indexOf(")as")) + ")as";
                s = s.replaceAll("[^a-zA-Z0-9,._]", "\\\\$0");

                str = str.replaceAll(s, "");
            }

            // (casewhen && end)as
            while (str.contains("(casewhen") && str.contains("end)as")) {

                String s = str;
                s = s.substring(s.indexOf("(casewhen"));
                s = s.substring(0, s.indexOf("end)as")) + "end)as";
                s = s.replaceAll("[^a-zA-Z0-9,._]", "\\\\$0");

                str = str.replaceAll(s, "");
            }



            // ( && )as
            while (str.contains("(") && str.contains(")as")){

                String s = str;
                s = s.substring(s.indexOf("("));
                s = s.substring(0, s.indexOf(")as")) + ")as";
                s = s.replaceAll("[^a-zA-Z0-9,._]", "\\\\$0");

                str = str.replaceAll(s, "");
            }

            List<String> sqlFields = List.of(str.split(","));
            List<String> groupFields = new ArrayList<>();

            for (String field : sqlFields) {

                groupFields.add(field.trim());
            }

            HashSet<String> finalGroup = new HashSet<>(groupFields);

            sql.GROUP_BY(String.join(",", finalGroup));
        }

        return sql;
    }




    public Integer recordCountAble(String sql){

        String sqlStatement = new SQL(){{
            SELECT("count(*) as total_record");
            FROM("(" + sql + ") as count_able");
        }}.toString();

        RowMapper<Integer> rowMapper = (rs, rowNum) -> rs.getInt("total_record");
        return jdbcTemplate.queryForObject(sqlStatement, rowMapper);

    }
    public Boolean findRecordExistString(String tableName, String fieldCondition, String conditionValue){
        String sql = new SQL(){{
            SELECT("exists(select "+ fieldCondition +" from "+ tableName +" where "+ fieldCondition +" = '"+ conditionValue +"') as is_record_exist");
        }}.toString();

        RowMapper<Boolean> mapper = new RowMapper<Boolean>() {
            @Override
            public Boolean mapRow(ResultSet rs, int rowNum) throws SQLException {
                return rs.getBoolean("is_record_exist");
            }
        };

        return jdbcTemplate.queryForObject(sql, mapper);
    }

    public String setQueryCondition(Headers headers, String strSearch){

        String queryResult = null;
        strSearch = strSearch.trim().toLowerCase();

        if (strSearch.contains("*")) {

            if (!appUtil.allCharactersSame(strSearch)) {

                strSearch = strSearch.replaceAll("\\*", "%");
                queryResult = " like '" + strSearch + "' ";
            }
        }
        else if (strSearch.contains(",")){

            String[] array = strSearch.split(",");
            String str = "(";

            for (String arr : array) {

                str += "'" + arr.trim() + "'" + ',';
            }

            str = str.substring(0, str.length() - 1);
            str += ")";
            queryResult = " in " + str + " ";
        }
        else {

            queryResult = " = '" + strSearch + "' ";
        }

        if (queryResult == null){

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, msgLocaleUtil.setMessage(headers.getRequest(), "YOUR_SEARCH_IS_INVALID"));
        }

        return queryResult.toLowerCase();
    }

    public String setQueryConditionUniqueUUID(Headers headers, List<UUID> uuids, int positiveStatus){
        String queryResult = null;
        if (!uuids.isEmpty()){
            if (uuids.size() > 1){
                String str = "(";
                for (UUID uuid : uuids){
                    if (uuid != null) {
                        str += "'" + uuid + "'" + ',';
                    }
                }
                str = str.substring(0, str.length() - 1);
                if (Strings.isNotBlank(str)) {

                    str += ")";
                    queryResult = (positiveStatus == 1 ? " in " : " not in ") + str + " ";
                }
            }
            else {
                if (uuids.get(0) != null) {

                    queryResult = (positiveStatus == 1 ? " = " : " <> ") + "'" + uuids.get(0) + "'";

                }
            }
        }
        if (queryResult == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, msgLocaleUtil.setMessage(headers.getRequest(), "YOUR_SEARCH_IS_INVALID"));
        }
        return queryResult;
    }
    public String setQueryConditionUniqueString(Headers headers, List<String> uniqueValues){

        String queryResult = null;

        if (!uniqueValues.isEmpty()){

            if (uniqueValues.size() > 1){
                String str = "(";
                for (String uniqueValue : uniqueValues){
                    uniqueValue = uniqueValue.trim().toLowerCase();
                    str += "'" + uniqueValue + "'" + ',';
                }
                str = str.substring(0, str.length() - 1);
                if (Strings.isNotBlank(str)) {
                    str += ")";
                    queryResult = " in " + str + " ";
                }
            }
            else {

                String strSearch = uniqueValues.get(0).trim().toLowerCase();
                if (strSearch.contains("*")) {

                    if (!appUtil.allCharactersSame(strSearch)) {

                        strSearch = strSearch.replaceAll("\\*", "%");
                        queryResult = " like '" + strSearch + "' ";
                    }
                }
                else if (strSearch.contains(",")){

                    String[] array = strSearch.split(",");
                    String str = "(";

                    for (String arr : array) {

                        str += "'" + arr.trim() + "'" + ',';
                    }

                    str = str.substring(0, str.length() - 1);
                    str += ")";
                    queryResult = " in " + str + " ";
                }
                else {

                    queryResult = " = '" + strSearch + "' ";
                }

            }
        }

        if (queryResult == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, msgLocaleUtil.setMessage(headers.getRequest(), "YOUR_SEARCH_IS_INVALID"));
        }

        return queryResult;
    }
}
