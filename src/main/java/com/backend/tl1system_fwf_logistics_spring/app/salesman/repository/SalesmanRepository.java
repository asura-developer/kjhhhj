package com.backend.tl1system_fwf_logistics_spring.app.salesman.repository;

import com.backend.tl1system_fwf_logistics_spring.app.salesman.model.Salesman;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SalesmanRepository extends CrudRepository<Salesman, UUID> {

    @Query(
            value = "select * from salesman " +
                    "where salesman_id = :salesmanId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Salesman findBySalesmanId(UUID salesmanId);

    @Query(
            value = "select * from salesman " +
                    "where salesman_id = :salesmanId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Salesman findBySalesmanIdActive(UUID salesmanId);

    @Query(
            value = "select * from salesman " +
                    "where username = :username ",
            nativeQuery = true
    )
    Salesman findByUsername(String username);

    @Query(
            value = "select * from salesman " +
                    "where username = :username " +
                    "and salesman_id != :excludeSalesmanId",
            nativeQuery = true
    )
    Salesman findByUsername(String username, UUID excludeSalesmanId);

    @Query(
            value = "select * from salesman " +
                    "where user_auth_id = :userAuthId",
            nativeQuery = true
    )
    Salesman findByUserAuthId(UUID userAuthId);

    @Query(
            value = "select * from salesman " +
                    "where user_auth_id = :userAuthId " +
                    "and salesman_id != :excludeSalesmanId",
            nativeQuery = true
    )
    Salesman findByUserAuthId(UUID userAuthId, UUID excludeSalesmanId);



}
