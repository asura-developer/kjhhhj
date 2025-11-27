 package com.backend.tl1system_fwf_logistics_spring.app.incoterm.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.incoterm.model.Incoterm;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface IncotermRepository extends CrudRepository<Incoterm, UUID> {

 }
