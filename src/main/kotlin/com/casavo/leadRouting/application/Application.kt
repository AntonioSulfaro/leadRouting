package com.casavo.leadRouting.application

import com.casavo.leadRouting.domain.Customer
import com.casavo.leadRouting.domain.Lead
import com.casavo.leadRouting.domain.LeadStatus
import java.util.UUID

// Driven Ports (SPI)
interface LeadRepository {
    fun save(lead: Lead): Lead
    fun findById(id: UUID): Lead?
    fun findByAgentId(agentId: UUID): List<Lead>
}

interface AgentRoutingService {
    fun findAvailableAgent(city: String): UUID?
}

// Inbound Ports / Use Case Commands
data class IngestLeadCommand(
    val name: String,
    val email: String,
    val phone: String,
    val propertyId: UUID,
    val city: String
)

// Service Orchestrator
class LeadService(
    private val leadRepository: LeadRepository,
    private val agentRoutingService: AgentRoutingService
) {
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

    fun acceptLead(leadId: UUID): Lead {
        val lead = leadRepository.findById(leadId)
            ?: throw NoSuchElementException("Lead with ID $leadId not found.")

        val updatedLead = lead.accept()
        return leadRepository.save(updatedLead)
    }

    fun getLeadsByAgent(agentId: UUID): List<Lead> {
        return leadRepository.findByAgentId(agentId)
    }
}