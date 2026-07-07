package com.casavo.leadRouting.infrastructure

import com.casavo.leadRouting.application.AgentRoutingService
import com.casavo.leadRouting.application.LeadRepository
import com.casavo.leadRouting.application.LeadService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.*

/**
 * AppConfig is a Spring configuration class that sets up the necessary beans for the lead routing application.
 * It provides adapters for the LeadRepository and AgentRoutingService interfaces, and configures the LeadService.
 */
@Configuration
class AppConfig {
    /**
     * Creates a LeadRepository bean by adapting the SpringDataLeadRepository to the LeadRepository interface.
     * @param springDataLeadRepository The Spring Data JPA repository for LeadEntity.
     * @return An instance of LeadRepositoryAdapter that implements the LeadRepository interface.
     */
    @Bean
    fun leadRepository(springDataLeadRepository: SpringDataLeadRepository) =
        LeadRepositoryAdapter(springDataLeadRepository)

    /**
     * Creates an AgentRoutingService bean that simulates an external agent routing service.
     * This mock implementation returns a fixed agent ID for the city "Milano" and null for other cities.
     * @return An instance of AgentRoutingService that provides agent routing functionality.
     */
    @Bean
    fun agentRoutingService() = object : AgentRoutingService {
        override fun findAvailableAgent(city: String): UUID? {
            return if (city.equals("Milano", ignoreCase = true)) {
                UUID.fromString("11111111-2222-3333-4444-555555555555")
            } else {
                null
            }
        }
    }

    /**
     * Creates a LeadService bean that orchestrates the lead ingestion and acceptance processes.
     * @param leadRepository The LeadRepository bean for database operations.
     * @param agentRoutingService The AgentRoutingService bean for finding available agents.
     * @return An instance of LeadService that handles lead-related business logic.
     */
    @Bean
    fun leadService(
        leadRepository: LeadRepository,
        agentRoutingService: AgentRoutingService
    ) = LeadService(leadRepository, agentRoutingService)
}