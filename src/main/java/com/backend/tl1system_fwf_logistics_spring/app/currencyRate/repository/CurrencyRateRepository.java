package com.backend.tl1system_fwf_logistics_spring.app.currencyRate.repository;

import com.backend.tl1system_fwf_logistics_spring.app.currencyRate.model.CurrencyRate;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CurrencyRateRepository extends CrudRepository<CurrencyRate, UUID> {
    @Query(
            value = "select * from currency_rate " +
                    "where currency_id = :currencyId " +
                    "and company_id = :companyId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CurrencyRate findByCurrencyIdActive(UUID companyId, UUID currencyId);
}
