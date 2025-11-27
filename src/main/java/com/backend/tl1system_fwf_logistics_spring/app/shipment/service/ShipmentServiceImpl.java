
package com.backend.tl1system_fwf_logistics_spring.app.shipment.service;

import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.repository.ShipmentDao;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.repository.ShipmentRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.model.ShipmentCheckPoint;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.repository.ShipmentCheckPointRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model.ShipmentContainer;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.repository.ShipmentContainerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.service.ShipmentContainerService;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.model.ShipmentContainerDetail;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.model.ShipmentItemCharge;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.repository.ShipmentItemChargeRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentReimbursementItemCharge.model.ShipmentReimbursementItemCharge;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentReimbursementItemCharge.repository.ShipmentReimbursementItemChargeRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.model.ShipmentRoute;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.service.ShipmentRouteService;
import com.backend.tl1system_fwf_logistics_spring.app.checkPoint.model.CheckPoint;
import com.backend.tl1system_fwf_logistics_spring.app.checkPoint.repository.CheckPointRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.repository.ShipmentContainerDetailRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ShipmentServiceImpl implements ShipmentService {

    private final ShipmentDao shipmentDao;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentContainerService shipmentContainerService;
    private final ShipmentRouteService shipmentRouteService;
    private final CheckPointRepository checkPointRepository;
    private final ShipmentCheckPointRepository shipmentCheckPointRepository;
    private final ShipmentContainerRepository shipmentContainerRepository;
    private final ShipmentItemChargeRepository shipmentItemChargeRepository;
    private final AppUtil appUtil;
    private final ShipmentContainerDetailRepository shipmentItemRepository;
    private final ShipmentReimbursementItemChargeRepository shipmentReimbursementItemChargeRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? shipmentDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> shipment = shipmentDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : shipment.size()), shipment);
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
    public List<Map<String, Object>> getCustomerBillList(Headers headers, Map<String, Object> filter) {
        return shipmentDao.getCustomerBillList(headers, filter);
    }

    @Override
    public Map<String, Object> getDetailByShipmentId(Headers headers, UUID shipmentId) {
        return shipmentDao.getDetailByShipmentId(headers, shipmentId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, Shipment shipment) {

        boolean isNew = shipment.getShipmentId() == null;

        List<ShipmentContainer> shipmentContainers = new ArrayList<>(shipment.getShipmentContainers());
        List<ShipmentRoute> shipmentRoutes = new ArrayList<>(shipment.getShipmentRoutes());

        shipmentRepository.save(shipment);

        // SHIPMENT CONTAINER
        if (!shipmentContainers.isEmpty()) {
            for (ShipmentContainer shipmentContainer : shipmentContainers) {
                shipmentContainer.setShipment(shipment);
            }
        }
        shipmentContainerService.saveAll(headers, shipmentContainers, shipment.getDeletedShipmentContainerIds());


        // ROUTE
        if (!shipmentRoutes.isEmpty()) {
            for (ShipmentRoute shipmentRoute : shipmentRoutes) {
                shipmentRoute.setShipment(shipment);
            }
        }
        shipmentRouteService.saveAll(headers, shipmentRoutes, shipment.getDeletedShipmentRouteIds());


        // CHECK POINT
        // Create Booking
        if (isNew) {
            CheckPoint checkPoint = checkPointRepository.findByCheckPointCode("2025001");

            if (checkPoint != null) {

                ShipmentCheckPoint shipmentCheckPoint = new ShipmentCheckPoint();
                shipmentCheckPoint.setShipment(shipment);
                shipmentCheckPoint.setCheckPoint(checkPoint);
                shipmentCheckPoint.setBranch(headers.getCurrentBranch());
                shipmentCheckPoint.setCountry(headers.getCurrentBranch().getCountry());
                shipmentCheckPoint.setProvince(headers.getCurrentBranch().getProvince());
                shipmentCheckPoint.setDistrict(headers.getCurrentBranch().getDistrict());
                shipmentCheckPoint.setCommune(headers.getCurrentBranch().getCommune());
                shipmentCheckPoint.setVillage(headers.getCurrentBranch().getVillage());

                shipmentCheckPoint.setContactPerson(headers.getOperatedBy().getFullName());
                shipmentCheckPoint.setContactPhone(headers.getOperatedBy().getContactPhone());
                shipmentCheckPoint.setCheckPointBy(headers.getOperatedBy());
                shipmentCheckPoint.setCheckPointAt(headers.getOperatedAt());

                shipmentCheckPoint.setActiveAt(headers.getOperatedAt());
                shipmentCheckPoint.setExpireAt(null);
                shipmentCheckPoint.setOperationStatus(1);
                shipmentCheckPoint.setVisibleStatus(1);
                shipmentCheckPoint.setEnableStatus(1);
                shipmentCheckPoint.setDeletedStatus(0);

                shipmentCheckPoint.setCreatedBy(headers.getOperatedBy());
                shipmentCheckPoint.setCreatedAt(headers.getOperatedAt());

                shipmentCheckPointRepository.save(shipmentCheckPoint);

                // UPDATE LAST CHECK POINT TO SHIPMENT
                Shipment shipmentData = shipmentRepository.findByShipmentId(shipment.getShipmentId());
                shipmentData.setLastShipmentCheckPoint(shipmentCheckPoint);
                shipmentRepository.save(shipmentData);
            }
        }

        // RE-UPDATE TOTAL AMOUNT
        if (!isNew) {

            int shipmentTotalPackageAmount = 0;
            int shipmentTotalPieceAmount = 0;
            double shipmentTotalWeight = 0;
            double shipmentTotalCbm = 0;

            shipmentContainers = new ArrayList<>(shipmentContainerRepository.findByShipmentId(shipment.getShipmentId()));

            for (ShipmentContainer shipmentContainer : shipmentContainers) {

                int totalPackageAmount = 0;
                int totalPieceAmount = 0;
                double totalWeightValue = 0;
                double totalCbmValue = 0;

                ShipmentContainer shipmentContainerData = shipmentContainerRepository.findByShipmentContainerId(shipmentContainer.getShipmentContainerId());

                List<ShipmentContainerDetail> shipmentItems = shipmentItemRepository.findByShipmentContainerId(shipmentContainer.getShipmentContainerId());
                for (ShipmentContainerDetail shipmentItem : shipmentItems) {

                    totalPackageAmount += shipmentItem.getPackageAmount() != null ? shipmentItem.getPackageAmount() : 0;
                    totalPieceAmount += shipmentItem.getPieceAmount() != null ? shipmentItem.getPieceAmount() : 0;

                    totalWeightValue += shipmentItem.getWeightValue() != null ? appUtil.roundNumber(shipmentItem.getWeightValue(), 3) : 0;
                    totalCbmValue += shipmentItem.getCbmValue() != null ? appUtil.roundNumber(shipmentItem.getCbmValue(), 3) : 0;
                }

                shipmentContainerData.setTotalPackageAmount(totalPackageAmount);
                shipmentContainerData.setTotalPieceAmount(totalPieceAmount);
                shipmentContainerData.setTotalWeight(appUtil.roundNumber(totalWeightValue, 3));
                shipmentContainerData.setTotalCbm(appUtil.roundNumber(totalCbmValue, 3));

                shipmentContainerRepository.save(shipmentContainerData);

                shipmentTotalPackageAmount += totalPackageAmount;
                shipmentTotalPieceAmount += totalPieceAmount;
                shipmentTotalWeight += totalWeightValue;
                shipmentTotalCbm += totalCbmValue;

            }

            Shipment shipmentData = shipmentRepository.findByShipmentId(shipment.getShipmentId());

            shipmentData.setTotalPackageAmount(shipmentTotalPackageAmount);
            shipmentData.setTotalPieceAmount(shipmentTotalPieceAmount);
            shipmentData.setTotalWeight(appUtil.roundNumber(shipmentTotalWeight, 3));
            shipmentData.setTotalCbm(appUtil.roundNumber(shipmentTotalCbm, 3));

            shipmentRepository.save(shipmentData);

        }

        return shipment.getShipmentId();

    }

    @Override
    public UUID issuedBill(Headers headers, Shipment shipment) {
        shipmentRepository.save(shipment);
        return shipment.getShipmentId();
    }

    @Override
    public UUID shipmentAuthorization(Headers headers, Shipment shipment) {
        shipmentRepository.save(shipment);
        return shipment.getShipmentId();
    }

    @Override
    @Transactional
    public UUID saveShipmentStatementAmount(Headers headers, Shipment shipment) {

        List<ShipmentItemCharge> shipmentItemCharges = shipment.getShipmentItemCharges() != null ? new ArrayList<>(shipment.getShipmentItemCharges()) : new ArrayList<>();
        List<ShipmentReimbursementItemCharge> shipmentReimbursementItemCharges = shipment.getShipmentReimbursementItemCharges() != null ? new ArrayList<>(shipment.getShipmentReimbursementItemCharges()) : new ArrayList<>();

        if (!shipmentItemCharges.isEmpty()) {
            shipmentItemChargeRepository.saveAll(shipmentItemCharges);
        }

        if (!shipmentReimbursementItemCharges.isEmpty()) {
            shipmentReimbursementItemChargeRepository.saveAll(shipmentReimbursementItemCharges);
        }


        Shipment shipmentData = shipmentRepository.findByShipmentId(shipment.getShipmentId());

        if (shipmentData != null && shipmentData.getQuote() == null) {
            shipmentData.setMasterQuote(shipment.getMasterQuote());
            shipmentData.setQuote(shipment.getQuote());
            shipmentRepository.save(shipmentData);
        }

        return shipment.getShipmentId();
    }

    @Override
    public List<Map<String, Object>> getShipmentStatementAmountList(Headers headers, Map<String, Object> filter) {

        return shipmentDao.getShipmentStatementAmountList(headers, filter);
    }
}

