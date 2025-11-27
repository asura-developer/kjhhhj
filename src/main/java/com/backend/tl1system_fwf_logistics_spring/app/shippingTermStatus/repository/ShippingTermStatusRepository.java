package com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.model.ShippingTermStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface ShippingTermStatusRepository extends CrudRepository<ShippingTermStatus, UUID> {


   @Query(
           value = "select * from shipping_term_status " +
                   "where shipping_term_status_id = :shippingTermStatusId " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   ShippingTermStatus findByShippingTermStatusId(UUID shippingTermStatusId);

   @Query(
           value = "select * from shipping_term_status " +
                   "where shipping_term_status_id = :shippingTermStatusId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0 " +
                   "and (active_at <= now() and (expire_at > now() or expire_at is null))" ,
           nativeQuery = true
   )
   ShippingTermStatus findByShippingTermStatusIdActive(UUID shippingTermStatusId);
}
