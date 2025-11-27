package com.backend.tl1system_fwf_logistics_spring.app.masterQuote.repository;

import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model.MasterQuote;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface MasterQuoteRepository extends CrudRepository<MasterQuote, UUID> {
    @Query(
            value = "select * from master_quote " +
                    "where master_quote_id = :masterQuoteId " ,
            nativeQuery = true
    )
    MasterQuote findByMasterQuoteId(UUID masterQuoteId);

    @Query(
            value = "select * from master_quote " +
                    "where master_quote_number = :masterQuoteNumber " +
                    "and (active_at <= now() and (expire_at > now() or expire_at is null)) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    MasterQuote findByMasterQuoteNumberActive(String masterQuoteNumber);

    @Query(
            value = "select * from master_quote " +
                    "where master_quote_id = :masterQuoteId " +
                    "and awarded_status = 1 " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    MasterQuote findAwardedStatusByMasterQuoteId(UUID masterQuoteId);
}
