package com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.repository;

import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentGateway.model.CompanyPaymentGateway;
import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.model.CompanyPaymentMethod;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CompanyPaymentMethodRepository extends CrudRepository<CompanyPaymentMethod, UUID> {

 @Query(
         value = "select * from company_payment_method " +
                 "where company_payment_method_id = :companyPaymentMethodId " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0",
         nativeQuery = true
 )
 CompanyPaymentMethod findByCompanyPaymentMethodIdActive(UUID companyPaymentMethodId);
}
