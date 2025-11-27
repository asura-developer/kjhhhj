 package com.backend.tl1system_fwf_logistics_spring.app.companySiteType.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companySiteType.model.CompanySiteType;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CompanySiteTypeRepository extends CrudRepository<CompanySiteType, UUID> {

 }
