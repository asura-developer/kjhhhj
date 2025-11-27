package com.backend.tl1system_fwf_logistics_spring.app.logUserRequest.repository;

import com.backend.tl1system_fwf_logistics_spring.app.logUserRequest.model.LogUserRequest;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LogUserRequestRepository extends CrudRepository<LogUserRequest, String> {
}
