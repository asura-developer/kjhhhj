package com.backend.tl1system_fwf_logistics_spring.exportUtil;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
@AllArgsConstructor
public class SheetWorkBookUtil {

    private String sheetName;
    private List<ColumnUtil> columnData;
    private List<Map<String, Object>> rowData;
    private MergeCellUtil mergeCell;

}
