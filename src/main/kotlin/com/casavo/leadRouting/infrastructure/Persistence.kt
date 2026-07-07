package com.casavo.leadRouting.infrastructure

import com.casavo.leadRouting.domain.Customer
import com.casavo.leadRouting.domain.Lead
import com.casavo.leadRouting.application.LeadRepository
import com.casavo.leadRouting.domain.LeadStatus
import jakarta.persistence.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * Persistence layer for the lead routing application.
 * It defines the JPA entity and repository for persisting Lead entities.
 */


/**
 * LeadEntity represents the database entity for a lead.
 * It maps to the "leads" table in the database and contains fields for customer information, property ID, city, status, and agent ID.
 */
@Entity
@Table(name = "leads")
class LeadEntity(
    @Id val id: UUID,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String,
    val propertyId: UUID,
    val city: String,
    @Enumerated(EnumType.STRING) val statusState: StatusState,
    val agentId: UUID?
) {
    enum class StatusState { PENDING, ASSIGNED, ACCEPTED }

    /**
     * Converts the LeadEntity to a domain Lead object.
     * It maps the statusState and agentId to the corresponding LeadStatus.
     * @return The domain Lead object.
     */
    fun toDomain(): Lead {
        val status = when (statusState) {
            StatusState.PENDING -> LeadStatus.Pending
            StatusState.ASSIGNED -> LeadStatus.Assigned(agentId!!)
            StatusState.ACCEPTED -> LeadStatus.Accepted(agentId!!)
        }
        return Lead(id, Customer(customerName, customerEmail, customerPhone), propertyId, city, status)
    }

    companion object {
        /**
         * Creates a LeadEntity from a domain Lead object.
         * It maps the LeadStatus to the corresponding statusState and agentId.
         * @param lead The domain Lead object.
         * @return The LeadEntity object.
         */
        fun fromDomain(lead: Lead): LeadEntity {
            val (state, agentId) = when (val s = lead.status) {
                is LeadStatus.Pending -> StatusState.PENDING to null
                is LeadStatus.Assigned -> StatusState.ASSIGNED to s.agentId
                is LeadStatus.Accepted -> StatusState.ACCEPTED to s.agentId
            }
            return LeadEntity(
                lead.id, lead.customer.name, lead.customer.email, lead.customer.phone,
                lead.propertyId, lead.city, state, agentId
            )
        }
    }
}

/**
 * SpringDataLeadRepository is a JPA repository interface for LeadEntity.
 * It extends JpaRepository to provide CRUD operations and defines a custom query method to find leads by agent ID.
 */
@Repository
interface SpringDataLeadRepository : JpaRepository<LeadEntity, UUID> {
    fun findByAgentId(agentId: UUID): List<LeadEntity>
}

/**
 * LeadRepositoryAdapter is an implementation of the LeadRepository interface.
 * It adapts the SpringDataLeadRepository to the domain model by converting between LeadEntity and Lead.
 */
class LeadRepositoryAdapter(private val springRepo: SpringDataLeadRepository) : LeadRepository {
    override fun save(lead: Lead): Lead = springRepo.save(LeadEntity.fromDomain(lead)).toDomain()
    override fun findById(id: UUID): Lead? = springRepo.findById(id).orElse(null)?.toDomain()
    override fun findByAgentId(agentId: UUID): List<Lead> = springRepo.findByAgentId(agentId).map { it.toDomain() }
}