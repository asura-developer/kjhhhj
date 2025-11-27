
package com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.service;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.repository.ShipmentContainerDao;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.repository.ShipmentContainerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.model.ShipmentContainerDetail;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.service.ShipmentContainerDetailService;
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
public class ShipmentContainerServiceImpl implements ShipmentContainerService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final ShipmentContainerDao shipmentContainerDao;
    private final ShipmentContainerRepository shipmentContainerRepository;
    private final ShipmentContainerMapStruct shipmentContainerMapStruct;
    private final JdbcTemplate jdbcTemplate;
    private final ShipmentContainerDetailService shipmentContainerDetailService;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? shipmentContainerDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> shipmentContainer = shipmentContainerDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : shipmentContainer.size()), shipmentContainer);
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
    public Map<String, Object> getDetailByShipmentContainerId(Headers headers, UUID shipmentContainerId) {
        return shipmentContainerDao.getDetailByShipmentContainerId(headers, shipmentContainerId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, ShipmentContainer shipmentContainer) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<ShipmentContainer> shipmentContainers, List<UUID> deletedShipmentContainerIds) {

        if (deletedShipmentContainerIds != null && !deletedShipmentContainerIds.isEmpty()) {
            shipmentContainerRepository.deleteByShipmentContainerIds(deletedShipmentContainerIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!shipmentContainers.isEmpty()){

            for (ShipmentContainer shipmentContainer : shipmentContainers){

                ShipmentContainer data = null;

                if (shipmentContainer.getShipmentContainerId() == null){

                    data = new ShipmentContainer();
                    data.setShipmentContainerTrackingNumber(shipmentContainer.getShipmentContainerTrackingNumber());
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                }
                else {

                    data = shipmentContainerRepository.findByShipmentContainerId(shipmentContainer.getShipmentContainerId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new ShipmentContainer();
                        data.setShipmentContainerTrackingNumber(shipmentContainer.getShipmentContainerTrackingNumber());
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setShipment(shipmentContainer.getShipment());
                data.setContainerNumber(shipmentContainer.getContainerNumber());
                data.setContainerSize(shipmentContainer.getContainerSize());
                data.setContainerSealNumber(shipmentContainer.getContainerSealNumber());

                data.setTotalPackageAmount(shipmentContainer.getTotalPackageAmount());
                data.setUom(shipmentContainer.getUom());
                data.setTotalPieceAmount(shipmentContainer.getTotalPieceAmount());
                data.setTotalWeight(shipmentContainer.getTotalWeight());
                data.setTotalCbm(shipmentContainer.getTotalCbm());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                shipmentContainerRepository.save(data);

                // SHIPMENT ITEM
                List<ShipmentContainerDetail> shipmentItems = shipmentContainer.getShipmentItems();
                for (ShipmentContainerDetail shipmentItem : shipmentItems) {
                    shipmentItem.setShipmentContainer(data);
                }

                shipmentContainerDetailService.saveAll(headers, shipmentItems, shipmentContainer.getDeletedShipmentContainerDetailIds());
            }
        }
    }
}

