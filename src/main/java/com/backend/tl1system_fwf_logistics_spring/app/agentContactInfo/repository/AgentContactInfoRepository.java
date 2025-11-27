 package com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model.AgentContactInfo;
 import org.springframework.data.jpa.repository.Modifying;
 import org.springframework.data.jpa.repository.Query;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;

 import java.time.LocalDateTime;
 import java.util.List;
 import java.util.UUID;

 @Repository
 public interface AgentContactInfoRepository extends CrudRepository<AgentContactInfo, UUID> {


  @Query(
          value = "select * from agent_contact_info " +
                  "where agent_contact_info_id = :agentContactInfoId " +
                  "and enable_status = 1 " +
                  "and deleted_status = 0",
          nativeQuery = true
  )
  AgentContactInfo findByAgentContactInfoId(UUID agentContactInfoId);

  @Modifying
  @Query(
          value = "update agent_contact_info " +
                  "set deleted_by = :deletedBy, " +
                  "deleted_at = :deletedAt, " +
                  "operation_status = 0, " +
                  "visible_status = 0, " +
                  "enable_status = 0, " +
                  "deleted_status = 1 " +
                  "where agent_contact_info_id in (:agentContactInfoIds) " +
                  "and enable_status = 1 " +
                  "and deleted_status = 0",
          nativeQuery = true
  )
  Integer deleteByAgentContactInfoId(List<UUID> agentContactInfoIds,UUID deletedBy, LocalDateTime deletedAt);

    @Query(
            value = "select * from agent_contact_info " +
                    "where agent_id = :agentId " +
                    "and shipping_service_id = :shippingServiceId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1",
            nativeQuery = true
    )
    AgentContactInfo findByAgent(UUID agentId, UUID shippingServiceId);
 }
