 package com.backend.tl1system_fwf_logistics_spring.app.location.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.location.model.Location;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface LocationRepository extends CrudRepository<Location, UUID> {

 }
