package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.repository;

import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.CustomerAddress;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface CustomerAddressRepository extends CrudRepository<CustomerAddress, UUID> {
    @Modifying
    @Query(
            value = "update customer_address " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where customer_address_id in (:deletedCustomerAddressIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    void deleteByCustomerAddressIds(List<UUID> deletedCustomerAddressIds, UUID deletedBy, LocalDateTime deletedAt);

    @Modifying
    @Query(
            value = "update customer_address " +
                    "set primary_status = 0 " +
                    "where customer_id = :customerId " +
                    "and customer_address_id != :excludeCustomerAddressId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    void resetPrimaryStatus(UUID customerId, UUID excludeCustomerAddressId);

    @Query(
            value = "select * from customer_address " +
                    "where customer_address_id = :customerAddressId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CustomerAddress findByCustomerAddressIdActive(UUID customerAddressId);

    @Query(
            value = "select * from customer_address " +
                    "where customer_address_id = :customerAddressId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CustomerAddress findByCustomerAddressId(UUID customerAddressId);
    @Query(
            value = "select * from customer_address " +
                    "where customer_id = :customerId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    List<CustomerAddress> findByCustomerId(UUID customerId);

    @Query(
            value = "select * from customer_address " +
                    "where customer_id = :customerId " +
                    "and country_id = :countryId " +
                    "and province_id = :provinceId " +
                    "and district_id = :districtId " +
                    "and commune_id = :communeId " +
                    "and village_id = :villageId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1",
            nativeQuery = true
    )
    CustomerAddress findByLocation(UUID customerId, UUID countryId, UUID provinceId, UUID districtId, UUID communeId, UUID villageId);
    @Query(
            value = "select * from customer_address " +
                    "where customer_id = :customerId " +
                    "and country_id = :countryId " +
                    "and province_id = :provinceId " +
                    "and district_id = :districtId " +
                    "and commune_id = :communeId " +
                    "and village_id is null " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1",
            nativeQuery = true
    )
    CustomerAddress findByLocationAndSubNull(UUID customerId, UUID countryId, UUID provinceId, UUID districtId, UUID communeId);

    @Query(
            value = "select * from customer_address " +
                    "where customer_id = :customerId " +
                    "and country_id = :countryId " +
                    "and province_id = :provinceId " +
                    "and district_id = :districtId " +
                    "and commune_id is null " +
                    "and village_id is null " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1",
            nativeQuery = true
    )
    CustomerAddress findByLocationAndSubNull(UUID customerId, UUID countryId, UUID provinceId, UUID districtId);

    @Query(
            value = "select * from customer_address " +
                    "where customer_id = :customerId " +
                    "and customer_address_id != :excludeCustomerAddressId " +
                    "and country_id = :countryId " +
                    "and province_id = :provinceId " +
                    "and district_id = :districtId " +
                    "and commune_id = :communeId " +
                    "and village_id = :villageId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1",
            nativeQuery = true
    )
    CustomerAddress findByLocationWithExcludePrimary(UUID customerId, UUID excludeCustomerAddressId, UUID countryId, UUID provinceId, UUID districtId, UUID communeId, UUID villageId);
    @Query(
            value = "select * from customer_address " +
                    "where customer_id = :customerId " +
                    "and customer_address_id != :excludeCustomerAddressId " +
                    "and country_id = :countryId " +
                    "and province_id = :provinceId " +
                    "and district_id = :districtId " +
                    "and commune_id = :communeId " +
                    "and village_id is null " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1",
            nativeQuery = true
    )
    CustomerAddress findByLocationAndSubNullWithExcludePrimary(UUID customerId, UUID excludeCustomerAddressId, UUID countryId, UUID provinceId, UUID districtId, UUID communeId);

    @Query(
            value = "select * from customer_address " +
                    "where customer_id = :customerId " +
                    "and customer_address_id != :excludeCustomerAddressId " +
                    "and country_id = :countryId " +
                    "and province_id = :provinceId " +
                    "and district_id = :districtId " +
                    "and commune_id is null " +
                    "and village_id is null " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1",
            nativeQuery = true
    )
    CustomerAddress findByLocationAndSubNullWithExcludePrimary(UUID customerId, UUID excludeCustomerAddressId, UUID countryId, UUID provinceId, UUID districtId);


}
