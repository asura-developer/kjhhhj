 package com.backend.tl1system_fwf_logistics_spring.app.companyUserPosition.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companyUserPosition.model.CompanyUserPosition;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CompanyUserPositionRepository extends CrudRepository<CompanyUserPosition, UUID> {

 }
