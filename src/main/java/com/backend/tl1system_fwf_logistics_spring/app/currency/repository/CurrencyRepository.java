package com.backend.tl1system_fwf_logistics_spring.app.currency.repository;
import com.backend.tl1system_fwf_logistics_spring.app.currency.model.Currency;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CurrencyRepository extends CrudRepository<Currency, UUID> {

    @Query(
            value = "select * from currency " +
                    "where currency_id = :currencyId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Currency findByCurrencyIdActive(UUID currencyId);
}
