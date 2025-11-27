package com.backend.tl1system_fwf_logistics_spring.app.quoteSection.repository;

import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model.QuoteSection;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface QuoteSectionRepository extends CrudRepository<QuoteSection, UUID> {

    @Query(
            value = "select * from quote_section " +
                    "where quote_section_id = :quoteSectionIds " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 ",
            nativeQuery = true
    )
    QuoteSection findByQuoteSectionId(UUID quoteSectionIds);

    @Modifying
    @Query(
            value = "update quote_section " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where quote_section_id in (:quoteSectionIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByQuoteSectionIds(List<UUID> quoteSectionIds, UUID deletedBy, LocalDateTime deletedAt);
}
