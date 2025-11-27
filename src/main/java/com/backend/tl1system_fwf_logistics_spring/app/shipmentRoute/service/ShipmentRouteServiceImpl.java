
package com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.service;

import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model.AgentContactInfo;
import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.repository.AgentContactInfoRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.repository.ShipmentRouteDao;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.repository.ShipmentRouteRepository;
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
public class ShipmentRouteServiceImpl implements ShipmentRouteService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final ShipmentRouteDao shipmentRouteDao;
    private final ShipmentRouteRepository shipmentRouteRepository;
    private final ShipmentRouteMapStruct shipmentRouteMapStruct;
    private final JdbcTemplate jdbcTemplate;
    private final AgentContactInfoRepository agentContactInfoRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? shipmentRouteDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> shipmentRoute = shipmentRouteDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : shipmentRoute.size()), shipmentRoute);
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
    public Map<String, Object> getDetailByShipmentRouteId(Headers headers, UUID shipmentRouteId) {
        return shipmentRouteDao.getDetailByShipmentRouteId(headers, shipmentRouteId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, ShipmentRoute shipmentRoute) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<ShipmentRoute> shipmentRoutes, List<UUID> deletedShipmentRouteIds) {


        if (deletedShipmentRouteIds != null && !deletedShipmentRouteIds.isEmpty()) {
            shipmentRouteRepository.deleteByShipmentRouteIds(deletedShipmentRouteIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!shipmentRoutes.isEmpty()){

            int orderLevel = 1;
            for (ShipmentRoute shipmentRoute : shipmentRoutes){

                ShipmentRoute data = null;

                if (shipmentRoute.getShipmentRouteId() == null){

                    data = new ShipmentRoute();
                    data.setShipmentRouteTrackingNumber(shipmentRoute.getShipmentRouteTrackingNumber());
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                }
                else {

                    data = shipmentRouteRepository.findByShipmentRouteId(shipmentRoute.getShipmentRouteId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new ShipmentRoute();
                        data.setShipmentRouteTrackingNumber(shipmentRoute.getShipmentRouteTrackingNumber());
                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setShipment(shipmentRoute.getShipment());
                data.setMblNumber(shipmentRoute.getMblNumber());
                data.setHblNumber(shipmentRoute.getHblNumber());
                data.setAgent(shipmentRoute.getAgent());



                data.setOriginCountry(shipmentRoute.getOriginCountry());
                data.setOriginProvince(shipmentRoute.getOriginProvince());
                data.setOriginDistrict(shipmentRoute.getOriginDistrict());
                data.setOriginCommune(shipmentRoute.getOriginCommune());
                data.setOriginVillage(shipmentRoute.getOriginVillage());

                data.setDestinationCountry(shipmentRoute.getDestinationCountry());
                data.setDestinationProvince(shipmentRoute.getDestinationProvince());
                data.setDestinationDistrict(shipmentRoute.getDestinationDistrict());
                data.setDestinationCommune(shipmentRoute.getDestinationCommune());
                data.setDestinationVillage(shipmentRoute.getDestinationVillage());

                data.setAgentName(shipmentRoute.getAgentName());
                data.setAgentContactName(shipmentRoute.getAgentContactName());
                data.setAgentContactEmail(shipmentRoute.getAgentContactEmail());
                data.setAgentContactPhone(shipmentRoute.getAgentContactPhone());
                data.setAgentContactFaxNumber(shipmentRoute.getAgentContactFaxNumber());
                data.setAgentContactFmcNumber(shipmentRoute.getAgentContactFmcNumber());

                data.setCarrierName(shipmentRoute.getCarrierName());
                data.setVesselName(shipmentRoute.getVesselName());
                data.setVoyageNumber(shipmentRoute.getVoyageNumber());

                data.setShippingMethod(shipmentRoute.getShippingMethod());

                data.setEtdAt(appUtil.localDateTimeToUTC(headers.getTimezone(), shipmentRoute.getEtdAt()));
                data.setEtaAt(appUtil.localDateTimeToUTC(headers.getTimezone(), shipmentRoute.getEtaAt()));

                data.setOrderLevel(orderLevel);

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                shipmentRouteRepository.save(data);

                orderLevel++;

            }
        }
    }
}

