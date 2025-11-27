 package com.backend.tl1system_fwf_logistics_spring.app.uom.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.uom.model.Uom;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface UomRepository extends CrudRepository<Uom, UUID> {

 }
