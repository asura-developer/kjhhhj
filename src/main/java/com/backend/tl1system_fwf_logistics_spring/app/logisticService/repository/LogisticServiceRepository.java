 package com.backend.tl1system_fwf_logistics_spring.app.logisticService.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.logisticService.model.LogisticService;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface LogisticServiceRepository extends CrudRepository<LogisticService, UUID> {

 }
