package com.backend.tl1system_fwf_logistics_spring.app.shipment.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface ShipmentRepository extends CrudRepository<Shipment, UUID> {

   @Query(
           value = "select * from shipment " +
                   "where shipment_id = :shipmentId " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Shipment findByShipmentId(UUID shipmentId);

   @Query(
           value = "select * from shipment " +
                   "where shipment_id = :shipmentId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Shipment findByShipmentIdActive(UUID shipmentId);

   @Query(
           value = "select * from shipment " +
                   "where shipment_id = :shipmentId " +
                   "and issued_bill_status = 1 " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Shipment findShipmentIssuedByShipmentId(UUID shipmentId);

   @Query(
           value = "select * from shipment " +
                   "where shipment_id = :shipmentId " +
                   "and authorization_status = 1 " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Shipment findShipmentAuthorizationByShipmentId(UUID shipmentId);

   @Query(
           value = "select * from shipment " +
                   "where mbl_number = :mblNumber ",
           nativeQuery = true
   )
   Shipment findByMblNumber(String mblNumber);
   @Query(
           value = "select * from shipment " +
                   "where mbl_number = :mblNumber " +
                   "and shipment_id != :excludeShipmentId ",
           nativeQuery = true
   )
   Shipment findByMblNumber(String mblNumber, UUID excludeShipmentId);


   @Query(
           value = "select * from shipment " +
                   "where hbl_number = :hblNumber ",
           nativeQuery = true
   )
   Shipment findByHblNumber(String hblNumber);

   @Query(
           value = "select * from shipment " +
                   "where hbl_number = :hblNumber " +
                   "and shipment_id != :excludeShipmentId ",
           nativeQuery = true
   )
   Shipment findByHblNumber(String hblNumber, UUID excludeShipmentId);

   @Query(
           value = "select * from shipment " +
                   "where job_number = :jobNumber ",
           nativeQuery = true
   )
   Shipment findByJobNumber(String jobNumber);

   @Query(
           value = "select * from shipment " +
                   "where job_number = :jobNumber " +
                   "and shipment_id != :excludeShipmentId ",
           nativeQuery = true
   )
   Shipment findByJobNumber(String jobNumber, UUID excludeShipmentId);

   @Query(
           value = "select * from shipment " +
                   "where bl_code = :blCode ",
           nativeQuery = true
   )
   Shipment findByBLCode(String blCode);

   @Query(
           value = "select * from shipment " +
                   "where bl_code = :blCode " +
                   "and shipment_id != :excludeShipmentId ",
           nativeQuery = true
   )
   Shipment findByBLCode(String blCode, UUID excludeShipmentId);

   @Query(
           value = "select * from shipment " +
                   "where invoice_packing_number = :invoicePackingNumber ",
           nativeQuery = true
   )
   Shipment findByInvoicePackingNumber(String invoicePackingNumber);

   @Query(
           value = "select * from shipment " +
                   "where invoice_packing_number = :invoicePackingNumber " +
                   "and shipment_id != :excludeShipmentId ",
           nativeQuery = true
   )
   Shipment findByInvoicePackingNumber(String invoicePackingNumber, UUID excludeShipmentId);

    @Query(
              value = "select case when count(*) > 0 then true else false end from shipment " +
                      "where quote_id = :quoteId " +
                      "and enable_status = 1 " +
                      "and deleted_status = 0 " +
                      "limit 1",
              nativeQuery = true
    )
   boolean checkQuoteExistInShipment(UUID quoteId);
}
