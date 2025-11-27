
package com.backend.tl1system_fwf_logistics_spring.app.agent.service;

import com.backend.tl1system_fwf_logistics_spring.app.agent.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.agent.repository.AgentDao;
import com.backend.tl1system_fwf_logistics_spring.app.agent.repository.AgentRepository;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model.AgentContactInfo;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.service.AgentContactInfoService;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentServiceImpl implements AgentService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AgentDao agentDao;
    private final AgentRepository agentRepository;
    private final AgentMapStruct agentMapStruct;
    private final JdbcTemplate jdbcTemplate;
    private final AgentContactInfoService agentContactInfoService;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? agentDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> agent = agentDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : agent.size()), agent);
    }

    @Override
    public Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, List<ColumnUtil> columnData){

        // Match Data & Columns
        List<Map<String, Object>> rowData = new ArrayList<>();

        Map<String, Object> exportData = new LinkedHashMap<>();
        exportData.put("columnData", columnData);
        exportData.put("rowData", rowData);

        return exportData;
    }

    @Override
    public Map<String, Object> getDetailByAgentId(Headers headers, UUID agentId) {
        return agentDao.getDetailByAgentId(headers, agentId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, Agent agent) {

        List<AgentContactInfo> agentContactInfos = new ArrayList<>(agent.getAgentContactInfos());

        agentRepository.save(agent);

        // AGENT CONTACT INFO
        for (AgentContactInfo agentContactInfo : agentContactInfos) {
            agentContactInfo.setAgent(agent);
        }

        agentContactInfoService.saveAll(headers, agentContactInfos,agent.getDeletedAgentContactInfoIds());

        return agent.getAgentId();

    }

}

