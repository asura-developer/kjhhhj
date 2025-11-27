package com.backend.tl1system_fwf_logistics_spring.app.site.repository;

import com.backend.tl1system_fwf_logistics_spring.app.site.model.Site;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface SiteRepository extends CrudRepository<Site, UUID> {
    @Query(
            value = "select * from site " +
                    "where site_id = :siteId " +
                    "and (active_at <= now() and (expire_at > now() or expire_at is null)) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Site findBySiteIdActive(UUID siteId);

    @Query(
            value = "select * from site " +
                    "where site_id = :siteId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Site findBySiteId(UUID siteId);

    @Query(
            value = "select * from site " +
                    "where site_code = :siteCode",
            nativeQuery = true
    )
    Site findBySiteCode(String siteCode);

    @Query(
            value = "select * from site " +
                    "where site_code = :siteCode " +
                    "and site_id != :excludeSiteId",
            nativeQuery = true
    )
    Site findBySiteCode(String siteCode, UUID excludeSiteId);
}
