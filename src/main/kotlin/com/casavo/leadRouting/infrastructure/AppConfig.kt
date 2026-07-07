package com.casavo.leadRouting.infrastructure

import com.casavo.leadRouting.application.AgentRoutingService
import com.casavo.leadRouting.application.LeadRepository
import com.casavo.leadRouting.application.LeadService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.*

@Configuration
class AppConfig {

    @Bean
    fun leadRepository(springDataLeadRepository: SpringDataLeadRepository) =
        LeadRepositoryAdapter(springDataLeadRepository)

    // Simulating the external Agent service via a mock bean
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

    @Bean
    fun leadService(
        leadRepository: LeadRepository,
        agentRoutingService: AgentRoutingService
    ) = LeadService(leadRepository, agentRoutingService)
}