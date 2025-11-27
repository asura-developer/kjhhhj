package com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.repository;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.model.CompanySystemModule;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface CompanySystemModuleRepository extends CrudRepository<CompanySystemModule, UUID> {
}
