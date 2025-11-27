
package com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.service;

import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.repository.AgentContactInfoDao;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.repository.AgentContactInfoRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;
import lombok.RequiredArgsConstructor;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@ExtensionMethod(Extension.class)
public class AgentContactInfoServiceImpl implements AgentContactInfoService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AgentContactInfoDao agentContactInfoDao;
    private final AgentContactInfoRepository agentContactInfoRepository;
    private final AgentContactInfoMapStruct agentContactInfoMapStruct;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? agentContactInfoDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> agentContactInfo = agentContactInfoDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : agentContactInfo.size()), agentContactInfo);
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
    public Map<String, Object> getDetailByAgentContactInfoId(Headers headers, UUID agentContactInfoId) {
        return agentContactInfoDao.getDetailByAgentContactInfoId(headers, agentContactInfoId);
    }


    @Override
    @Transactional
    public UUID save(Headers headers, AgentContactInfo agentContactInfo) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<AgentContactInfo> agentContactInfos,List<UUID> deletedAgentContactInfoIds) {

        if(deletedAgentContactInfoIds != null && !deletedAgentContactInfoIds.isEmpty()) {
            agentContactInfoRepository.deleteByAgentContactInfoId(deletedAgentContactInfoIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if(!agentContactInfos.isEmpty()) {
            for (AgentContactInfo agentContactInfo : agentContactInfos) {
                AgentContactInfo data = null;

                if(agentContactInfo.getAgentContactInfoId() == null) {
                    data = new AgentContactInfo();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);
                }else {
                    data = agentContactInfoRepository.findByAgentContactInfoId(agentContactInfo.getAgentContactInfoId());

                    if(data != null) {
                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());
                    }else {
                        data = new AgentContactInfo();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);

                    }
                }

                data.setAgent(agentContactInfo.getAgent());
                data.setContactName(agentContactInfo.getContactName().strAccept(120));
                data.setContactEmail(agentContactInfo.getContactEmail().strAccept(100));
                data.setContactPhone(agentContactInfo.getContactPhone().strAccept(100));
                data.setContactFmcNumber(agentContactInfo.getContactFmcNumber().strAccept(100));
                data.setContactFaxNumber(agentContactInfo.getContactFaxNumber().strAccept(100));
                data.setShippingService(agentContactInfo.getShippingService());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                agentContactInfoRepository.save(data);

            }
        }

    }


}

