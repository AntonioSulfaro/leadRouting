package com.casavo.leadRouting.application

import com.casavo.leadRouting.domain.Customer
import com.casavo.leadRouting.domain.Lead
import com.casavo.leadRouting.domain.LeadStatus
import java.util.UUID

/**
 * Application layer for the lead routing system.
 * It defines the use cases and orchestrates interactions between domain entities and external services.
 */

/**
 * LeadRepository defines the contract for persisting and retrieving Lead entities.
 * It abstracts the underlying data storage mechanism, allowing for different implementations.
 */
interface LeadRepository {
    fun save(lead: Lead): Lead
    fun findById(id: UUID): Lead?
    fun findByAgentId(agentId: UUID): List<Lead>
}

/**
 * AgentRoutingService defines the contract for finding available agents based on city.
 * It abstracts the external service that provides agent availability information.
 */
interface AgentRoutingService {
    fun findAvailableAgent(city: String): UUID?
}

/**
 * Use case command for ingesting a new lead.
 */
data class IngestLeadCommand(
    val name: String,
    val email: String,
    val phone: String,
    val propertyId: UUID,
    val city: String
)

/**
 * LeadService orchestrates the lead ingestion and acceptance processes.
 * It interacts with the LeadRepository and AgentRoutingService to perform business logic.
 */
class LeadService(
    private val leadRepository: LeadRepository,
    private val agentRoutingService: AgentRoutingService
) {
    /**
     * Ingests a new lead based on the provided command.
     * It checks for available agents in the specified city and assigns the lead accordingly.
     * If an agent is available, the lead is assigned to that agent; otherwise, it is marked as pending.
     * The lead is then persisted in the repository.
     * @param command The command containing lead information.
     * @return The persisted Lead object with its assigned status.
     */
    fun ingestLead(command: IngestLeadCommand): Lead {
        val agentId = agentRoutingService.findAvailableAgent(command.city)
        val status = if (agentId != null) {
            LeadStatus.Assigned(agentId)
        } else {
            LeadStatus.Pending
        }

        val lead = Lead(
            customer = Customer(command.name, command.email, command.phone),
            propertyId = command.propertyId,
            city = command.city,
            status = status
        )
        return leadRepository.save(lead)
    }

    /**
     * Accepts a lead by transitioning its status to ACCEPTED.
     * It retrieves the lead from the repository, performs the state transition, and persists the updated lead.
     * @param leadId The UUID of the lead to be accepted.
     * @return The updated Lead object with its status changed to ACCEPTED.
     * @throws NoSuchElementException if the lead with the specified ID is not found.
     */
    fun acceptLead(leadId: UUID): Lead {
        val lead = leadRepository.findById(leadId)
            ?: throw NoSuchElementException("Lead with ID $leadId not found.")

        val updatedLead = lead.accept()
        return leadRepository.save(updatedLead)
    }

    /**
     * Retrieves all leads assigned to a specific agent.
     * It queries the repository for leads associated with the given agent ID.
     * @param agentId The UUID of the agent whose leads are to be retrieved.
     * @return A list of Lead objects assigned to the specified agent.
     */
    fun getLeadsByAgent(agentId: UUID): List<Lead> {
        return leadRepository.findByAgentId(agentId)
    }
}