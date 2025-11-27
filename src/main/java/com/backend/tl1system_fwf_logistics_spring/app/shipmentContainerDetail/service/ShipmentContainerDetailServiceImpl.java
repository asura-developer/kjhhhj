
package com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.service;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.repository.ShipmentContainerDetailDao;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.repository.ShipmentContainerDetailRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ShipmentContainerDetailServiceImpl implements ShipmentContainerDetailService {

    private final ShipmentContainerDetailDao shipmentItemDao;
    private final ShipmentContainerDetailRepository shipmentItemRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? shipmentItemDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> shipmentItem = shipmentItemDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : shipmentItem.size()), shipmentItem);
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
    public Map<String, Object> getDetailByShipmentContainerDetailId(Headers headers, UUID shipmentContainerDetailId) {
        return shipmentItemDao.getDetailByShipmentContainerDetailId(headers, shipmentContainerDetailId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, ShipmentContainerDetail shipmentItem) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<ShipmentContainerDetail> shipmentItems, List<UUID> deletedShipmentContainerDetailIds) {

        if (deletedShipmentContainerDetailIds != null && !deletedShipmentContainerDetailIds.isEmpty()) {
            shipmentItemRepository.deleteByShipmentContainerDetailIds(deletedShipmentContainerDetailIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (!shipmentItems.isEmpty()){

            for (ShipmentContainerDetail shipmentItem : shipmentItems){

                ShipmentContainerDetail data = null;

                if (shipmentItem.getShipmentContainerDetailId() == null){

                    data = new ShipmentContainerDetail();
                    data.setShipmentContainerDetailTrackingNumber(shipmentItem.getShipmentContainerDetailTrackingNumber());
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                }
                else {

                    data = shipmentItemRepository.findByShipmentContainerDetailId(shipmentItem.getShipmentContainerDetailId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    }
                    else {

                        data = new ShipmentContainerDetail();
                        data.setShipmentContainerDetailTrackingNumber(shipmentItem.getShipmentContainerDetailTrackingNumber());
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setShipmentContainer(shipmentItem.getShipmentContainer());
                data.setCommodity(shipmentItem.getCommodity());
                data.setCommodityRemark(shipmentItem.getCommodityRemark());
                data.setHsCode(shipmentItem.getHsCode());
                data.setPackageAmount(shipmentItem.getPackageAmount());
                data.setUom(shipmentItem.getUom());
                data.setPieceAmount(shipmentItem.getPieceAmount());
                data.setDimensionLength(shipmentItem.getDimensionLength());
                data.setDimensionWidth(shipmentItem.getDimensionWidth());
                data.setDimensionHeight(shipmentItem.getDimensionHeight());
                data.setDimensionVolume(shipmentItem.getDimensionVolume());
                data.setVolumeCbm(shipmentItem.getVolumeCbm());
                data.setWeightValue(shipmentItem.getWeightValue());
                data.setCbmValue(shipmentItem.getCbmValue());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                shipmentItemRepository.save(data);
            }
        }
    }
}

