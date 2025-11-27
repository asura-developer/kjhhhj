package com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.service;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model.AgentContactInfo;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface AgentContactInfoService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, AgentContactInfo agentContactInfo);

     void saveAll(Headers headers, List<AgentContactInfo> agentContactInfos,List<UUID> deletedAgentContactInfoIds);

     Map<String, Object> getDetailByAgentContactInfoId(Headers headers, UUID agentContactInfoId);
}
