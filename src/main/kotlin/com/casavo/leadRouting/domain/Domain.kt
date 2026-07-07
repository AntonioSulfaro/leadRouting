package com.casavo.leadRouting.domain

import java.util.UUID

// Sealed interface (enum-like) for type-safe state transitions
sealed interface LeadStatus {
    object Pending : LeadStatus
    data class Assigned(val agentId: UUID) : LeadStatus
    data class Accepted(val agentId: UUID) : LeadStatus
}

data class Customer(
    val name: String,
    val email: String,
    val phone: String
)

data class Lead(
    val id: UUID = UUID.randomUUID(),
    val customer: Customer,
    val propertyId: UUID,
    val city: String,
    val status: LeadStatus
) {
    /**
     * Business logic for state transition. Returns a new immutable com.casavo.leadRouting.domain.Lead instance.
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