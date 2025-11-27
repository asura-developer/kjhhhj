package com.backend.tl1system_fwf_logistics_spring.app.customerSector.repository;

import com.backend.tl1system_fwf_logistics_spring.app.customerSector.model.CustomerSector;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CustomerSectorRepository extends CrudRepository<CustomerSector, UUID> {
   @Query(
           value = "select * from customer_sector " +
                   "where customer_sector_id = :customerSectorId " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   CustomerSector findByCustomerSectorId(UUID customerSectorId);

   @Query(
           value = "select * from customer_sector " +
                   "where customer_sector_code = :customerSectorCode ",
           nativeQuery = true
   )
   CustomerSector findByCustomerSectorCode(String customerSectorCode);
}
