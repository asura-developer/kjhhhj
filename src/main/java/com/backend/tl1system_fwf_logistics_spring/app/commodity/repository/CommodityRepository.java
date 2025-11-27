package com.backend.tl1system_fwf_logistics_spring.app.commodity.repository;

import com.backend.tl1system_fwf_logistics_spring.app.commodity.model.Commodity;
import com.backend.tl1system_fwf_logistics_spring.app.commodityType.model.CommodityType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CommodityRepository extends CrudRepository<Commodity, UUID> {

    @Query(
            value = "select * from commodity " +
                    "where commodity_id = :commodityId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Commodity findByCommodityId(UUID commodityId);

    @Query(
            value = "select * from commodity " +
                    "where commodity_code = :commodityCode ",
            nativeQuery = true
    )
    Commodity findByCommodityCode(String commodityCode);
}
