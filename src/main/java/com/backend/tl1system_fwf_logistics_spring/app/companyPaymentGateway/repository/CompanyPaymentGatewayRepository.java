package com.backend.tl1system_fwf_logistics_spring.app.companyPaymentGateway.repository;

import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentGateway.model.CompanyPaymentGateway;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CompanyPaymentGatewayRepository extends CrudRepository<CompanyPaymentGateway, UUID> {

    @Query(
        value = "select * from company_payment_gateway " +
                "where company_payment_gateway_id = :companyPaymentGatewayId " +
                "and enable_status = 1 " +
                "and deleted_status = 0",
        nativeQuery = true
    )
    CompanyPaymentGateway findByCompanyPaymentGatewayIdActive(UUID companyPaymentGatewayId);
}
