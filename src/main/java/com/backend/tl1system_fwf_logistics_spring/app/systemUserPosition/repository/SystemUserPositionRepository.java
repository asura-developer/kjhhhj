 package com.backend.tl1system_fwf_logistics_spring.app.systemUserPosition.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.systemUserPosition.model.SystemUserPosition;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface SystemUserPositionRepository extends CrudRepository<SystemUserPosition, UUID> {

 }
