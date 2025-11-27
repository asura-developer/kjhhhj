package com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.repository;


import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model.QuoteItemCharge;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface QuoteItemChargeRepository extends CrudRepository<QuoteItemCharge, UUID> {

   @Query(
           value = "select * from quote_item_charge " +
                   "where quote_item_charge_id = :quoteItemChargeId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   QuoteItemCharge findByQuoteItemChargeId(UUID quoteItemChargeId);

   @Modifying
   @Query(
           value = "update quote_item_charge " +
                   "set deleted_by = :deletedBy, " +
                   "deleted_at = :deletedAt, " +
                   "operation_status = 0, " +
                   "visible_status = 0, " +
                   "enable_status = 0, " +
                   "deleted_status = 1 " +
                   "where quote_item_charge_id in (:quoteItemChargeIds) " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Integer deleteByQuoteItemChargeId(List<UUID> quoteItemChargeIds, UUID deletedBy, LocalDateTime deletedAt);

   @Query(
           value = "select * from quote_item_charge " +
                   "where quote_id = :quoteId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   List<QuoteItemCharge> findByQuoteId(UUID quoteId);

}
