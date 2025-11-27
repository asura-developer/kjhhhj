
package com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.service;

import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.repository.ShipmentRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.repository.ShipmentCheckPointDao;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.repository.ShipmentCheckPointRepository;
import com.backend.tl1system_fwf_logistics_spring.app.checkPoint.repository.CheckPointRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ShipmentCheckPointServiceImpl implements ShipmentCheckPointService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final ShipmentCheckPointDao shipmentCheckPointDao;
    private final ShipmentCheckPointRepository shipmentCheckPointRepository;
    private final ShipmentCheckPointMapStruct shipmentCheckPointMapStruct;
    private final JdbcTemplate jdbcTemplate;
    private final ShipmentRepository shipmentRepository;
    private final CheckPointRepository checkPointRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? shipmentCheckPointDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> shipmentCheckPoint = shipmentCheckPointDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : shipmentCheckPoint.size()), shipmentCheckPoint);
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
    public Map<String, Object> getDetailByShipmentCheckPointId(Headers headers, UUID shipmentCheckPointId) {
        return shipmentCheckPointDao.getDetailByShipmentCheckPointId(headers, shipmentCheckPointId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, ShipmentCheckPoint shipmentCheckPoint) {

        shipmentCheckPointRepository.save(shipmentCheckPoint);


        // UPDATE LAST PRIMARY ID TO SHIPMENT
        Shipment shipmentData = shipmentRepository.findByShipmentId(shipmentCheckPoint.getShipment().getShipmentId());
        shipmentData.setLastShipmentCheckPoint(shipmentCheckPoint);


//        // UPDATE SHIPMENT CLOSED FOR CHECK POINT DELIVERY AND CANCELLED
//        CheckPoint checkPoint = checkPointRepository.findByCheckPointId(shipmentCheckPoint.getCheckPoint().getCheckPointId());
//
//        if (checkPoint != null && (Objects.equals(checkPoint.getCheckPointCode(), "2025004") || Objects.equals(checkPoint.getCheckPointCode(), "2025005"))) {
//            shipmentData.setShipmentClosedStatus(1);
//            shipmentData.setShipmentClosedBy(headers.getOperatedBy());
//            shipmentData.setShipmentClosedAt(headers.getOperatedAt());
//        }

        shipmentRepository.save(shipmentData);

        return shipmentCheckPoint.getShipmentCheckPointId();

    }

}

