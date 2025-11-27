 package com.backend.tl1system_fwf_logistics_spring.app.containerSize.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.containerSize.model.ContainerSize;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface ContainerSizeRepository extends CrudRepository<ContainerSize, UUID> {

 }
