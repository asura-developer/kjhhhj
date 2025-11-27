package com.backend.tl1system_fwf_logistics_spring.app.quote.repository;


import com.backend.tl1system_fwf_logistics_spring.app.quote.model.Quote;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface QuoteRepository extends CrudRepository<Quote, UUID> {

    @Query(
            value = "select count(*) from quote " +
                    "where master_quote_id = :masterQuoteId " ,
            nativeQuery = true
    )
    int countByMasterQuoteId(UUID masterQuoteId);

    @Query(
            value = "select * from quote " +
                    "where quote_number = :quoteNumber " ,
            nativeQuery = true
    )
    Quote findByQuoteNumber(String quoteNumber);

    @Query(
            value = "select * from quote " +
                    "where quote_number = :quoteNumber " +
                    "and (active_at <= now() and (expire_at > now() or expire_at is null)) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Quote findByQuoteNumberActive(String quoteNumber);

    @Query(
            value = "select * from quote " +
                    "where quote_id = :quoteId " ,
            nativeQuery = true
    )
    Quote findByQuoteId(UUID quoteId);

    @Query(
            value = "select * from quote " +
                    "where quote_id = :quoteId " +
                    "and (active_at <= now() and (expire_at > now() or expire_at is null)) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Quote findByQuoteIdActive(UUID quoteId);

    @Query(
            value = "select * from quote " +
                    "where quote_code = :quoteCode",
            nativeQuery = true
    )
    Quote findByQuoteCode(String quoteCode);


    @Query(
            value = "select * from quote " +
                    "where master_quote_id = :masterQuoteId " ,
            nativeQuery = true
    )
    Quote findByMasterQuoteId(UUID masterQuoteId);


    @Query(
            value = "select * from quote " +
                    "where quote_id = :quoteId " +
                    "and issued_status = 1 " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Quote findIssuedStatusByQuoteId(UUID quoteId);

    @Modifying
    @Query(
            value = "update quote " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where quote_id in (:quoteIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByQuoteId(List<UUID> quoteIds, UUID deletedBy, LocalDateTime deletedAt);
}
