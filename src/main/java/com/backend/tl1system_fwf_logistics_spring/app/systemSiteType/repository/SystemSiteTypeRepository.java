 package com.backend.tl1system_fwf_logistics_spring.app.systemSiteType.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.systemSiteType.model.SystemSiteType;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface SystemSiteTypeRepository extends CrudRepository<SystemSiteType, UUID> {

 }
