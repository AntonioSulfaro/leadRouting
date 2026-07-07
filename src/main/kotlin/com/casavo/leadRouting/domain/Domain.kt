package com.casavo.leadRouting.domain

import java.util.UUID

/**
 * Domain model for the lead routing application.
 */

/**
 * LeadStatus represents the state of a lead in the system.
 * It can be Pending, Assigned to an agent, or Accepted by an agent.
 */
sealed interface LeadStatus {
    object Pending : LeadStatus
    data class Assigned(val agentId: UUID) : LeadStatus
    data class Accepted(val agentId: UUID) : LeadStatus
}

/**
 * Customer represents the customer information associated with a lead.
 */
data class Customer(
    val name: String,
    val email: String,
    val phone: String
)

/**
 * Lead represents a potential customer interested in a property.
 * It contains customer information, property ID, city, and the current status of the lead.
 */
data class Lead(
    val id: UUID = UUID.randomUUID(),
    val customer: Customer,
    val propertyId: UUID,
    val city: String,
    val status: LeadStatus
) {
    /**
     * Business logic for state transition. Returns a new immutable Lead instance.
     * Throws IllegalStateException if the transition is invalid.
     */
    fun accept(): Lead {
        return when (this.status) {
            is LeadStatus.Assigned -> this.copy(status = LeadStatus.Accepted(this.status.agentId))
            is LeadStatus.Accepted -> throw IllegalStateException("Lead is already accepted.")
            is LeadStatus.Pending -> throw IllegalStateException("Cannot accept a pending lead without an assigned agent.")
        }
    }
}