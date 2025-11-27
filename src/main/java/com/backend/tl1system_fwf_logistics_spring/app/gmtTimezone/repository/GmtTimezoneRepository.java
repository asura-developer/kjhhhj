 package com.backend.tl1system_fwf_logistics_spring.app.gmtTimezone.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.gmtTimezone.model.GmtTimezone;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface GmtTimezoneRepository extends CrudRepository<GmtTimezone, UUID> {

 }
