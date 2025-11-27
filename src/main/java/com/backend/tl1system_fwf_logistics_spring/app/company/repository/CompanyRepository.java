package com.backend.tl1system_fwf_logistics_spring.app.company.repository;

import com.backend.tl1system_fwf_logistics_spring.app.company.model.Company;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CompanyRepository extends CrudRepository<Company, UUID> {
    Company findCompanyByCompanyId(UUID companyId);
}
