package com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.service;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRole;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface SalesmanTeamService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, SalesmanTeam salesmanTeam);

     void saveAll(Headers headers, List<SalesmanTeam> salesmanTeams, List<UUID> deletedSalesmanTeamIds);

     Map<String, Object> getDetailBySalesmanTeamId(Headers headers, UUID salesmanTeamId);
}
