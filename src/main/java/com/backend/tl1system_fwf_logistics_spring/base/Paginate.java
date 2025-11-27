package com.backend.tl1system_fwf_logistics_spring.base;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Paginate {
    public static Map<String, Object> starPage(Integer pageNum, Integer pageSize, Integer total, List<Map<String, Object>> dataList){

        Map<String, Object> data = new LinkedHashMap<>();
        pageSize = pageSize == 0 ? total : pageSize;
        int pages = pageSize > 0 ? ((total / pageSize) + ((total % pageSize) > 0 ? 1 : 0)) : 1;
        data.put("data", dataList);
        data.put("total", total);
        data.put("currentPage", pageNum);
        data.put("perPage", pageSize);
        data.put("lastPage", pages);
        return data;
    }
}
