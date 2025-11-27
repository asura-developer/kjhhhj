 package com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.model.QuoteCommodity;
 import org.springframework.data.jpa.repository.Modifying;
 import org.springframework.data.jpa.repository.Query;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;

 import java.time.LocalDateTime;
 import java.util.List;
 import java.util.UUID;

 @Repository
 public interface QuoteCommodityRepository extends CrudRepository<QuoteCommodity, UUID> {

  @Query(
          value = "select * from quote_commodity " +
                  "where quote_commodity_id = :quote_commodity_id " +
                  "and enable_status = 1 " +
                  "and deleted_status = 0",
          nativeQuery = true
  )
  QuoteCommodity findByQuoteCommodityId(UUID quote_commodity_id);

  @Modifying
  @Query(
          value = "update quote_commodity " +
                  "set deleted_by = :deletedBy, " +
                  "deleted_at = :deletedAt, " +
                  "operation_status = 0, " +
                  "visible_status = 0, " +
                  "enable_status = 0, " +
                  "deleted_status = 1 " +
                  "where quote_commodity_id in (:quoteCommodityIds) " +
                  "and enable_status = 1 " +
                  "and deleted_status = 0",
          nativeQuery = true
  )
  Integer deleteByQuoteCommodityId(List<UUID> quoteCommodityIds, UUID deletedBy, LocalDateTime deletedAt);

  @Query(
          value = "select * from quote_commodity " +
                  "where quote_id = :quoteId " +
                  "and commodity_id = :commodityId " +
                  "and enable_status = 1 " +
                  "and deleted_status = 0 " +
                  "limit 1 ",
          nativeQuery = true
  )
  QuoteCommodity findExistQuote(UUID quoteId, UUID commodityId);

 }
