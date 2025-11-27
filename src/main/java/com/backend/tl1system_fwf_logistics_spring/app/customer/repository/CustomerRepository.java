package com.backend.tl1system_fwf_logistics_spring.app.customer.repository;

import com.backend.tl1system_fwf_logistics_spring.app.customer.model.Customer;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CustomerRepository extends CrudRepository<Customer, UUID> {

    @Query(
            value = "select * from customer " +
                    "where customer_id = :customerId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Customer findByCustomerId(UUID customerId);

    @Query(
            value = "select * from customer " +
                    "where customer_id = :customerId " +
                    "and (active_at <= now() and (expire_at > now() or expire_at is null)) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Customer findByCustomerIdActive(UUID customerId);

    @Query(
            value = "select * from customer " +
                    "where username = :username",
            nativeQuery = true
    )
    Customer findByUsername(String username);

    @Query(
            value = "select * from customer " +
                    "where username = :username " +
                    "and customer_id != :excludeCustomerId",
            nativeQuery = true
    )
    Customer findByUsername(String username, UUID excludeCustomerId);

    @Query(
            value = "select * from customer " +
                    "where account_number = :accountNumber ",
            nativeQuery = true
    )
    Customer findByAccountNumber(String accountNumber);
    @Query(
            value = "select * from customer " +
                    "where verify_phone_number = :verifyPhoneNumber ",
            nativeQuery = true
    )
    Customer findByVerifyPhoneNumber(String verifyPhoneNumber);
    @Query(
            value = "select * from customer " +
                    "where verify_email = :verifyEmail ",
            nativeQuery = true
    )
    Customer findByVerifyEmail(String verifyEmail);
    @Query(
            value = "select * from customer " +
                    "where verify_phone_number = :verifyPhoneNumber " +
                    "and customer_id != :excludeCustomerId",
            nativeQuery = true
    )
    Customer findByVerifyPhoneNumber(String verifyPhoneNumber, UUID excludeCustomerId);
    @Query(
            value = "select * from customer " +
                    "where verify_email = :verifyEmail " +
                    "and customer_id != :excludeCustomerId",
            nativeQuery = true
    )
    Customer findByVerifyEmail(String verifyEmail, UUID excludeCustomerId);

}
