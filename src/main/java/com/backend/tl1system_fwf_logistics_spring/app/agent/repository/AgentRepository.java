package com.backend.tl1system_fwf_logistics_spring.app.agent.repository;

import com.backend.tl1system_fwf_logistics_spring.app.agent.model.Agent;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface AgentRepository extends CrudRepository<Agent, UUID> {

    @Query(
            value = "select * from agent " +
                    "where agent_id = :agentId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Agent findByAgentId(UUID agentId);

    @Query(
            value = "select * from agent " +
                    "where agent_id = :agentId " +
                    "and (active_at <= now() and (expire_at > now() or expire_at is null)) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Agent findByAgentIdActive(UUID agentId);

    @Query(
            value = "select * from agent " +
                    "where agent_code = :agentCode",
            nativeQuery = true
    )
    Agent findByAgentCode(String agentCode);
}
