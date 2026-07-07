package com.casavo.leadRouting.infrastructure

import com.casavo.leadRouting.domain.Customer
import com.casavo.leadRouting.domain.Lead
import com.casavo.leadRouting.application.LeadRepository
import com.casavo.leadRouting.domain.LeadStatus
import jakarta.persistence.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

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

    fun toDomain(): Lead {
        val status = when (statusState) {
            StatusState.PENDING -> LeadStatus.Pending
            StatusState.ASSIGNED -> LeadStatus.Assigned(agentId!!)
            StatusState.ACCEPTED -> LeadStatus.Accepted(agentId!!)
        }
        return Lead(id, Customer(customerName, customerEmail, customerPhone), propertyId, city, status)
    }

    companion object {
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

@Repository
interface SpringDataLeadRepository : JpaRepository<LeadEntity, UUID> {
    fun findByAgentId(agentId: UUID): List<LeadEntity>
}

// Implementation of the Application Port
class LeadRepositoryAdapter(private val springRepo: SpringDataLeadRepository) : LeadRepository {
    override fun save(lead: Lead): Lead = springRepo.save(LeadEntity.fromDomain(lead)).toDomain()
    override fun findById(id: UUID): Lead? = springRepo.findById(id).orElse(null)?.toDomain()
    override fun findByAgentId(agentId: UUID): List<Lead> = springRepo.findByAgentId(agentId).map { it.toDomain() }
}