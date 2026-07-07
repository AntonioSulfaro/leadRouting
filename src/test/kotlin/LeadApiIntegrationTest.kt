package com.casavo.leadRouting

import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test") // Utilizes isolated application-test.properties configuration if present
class LeadApiIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Test
    fun `should execute full lead lifecycle via REST endpoints`() {
        // 1. Ingest a Lead in a city where an agent is mock-configured (e.g., Milano)
        val requestPayload = mapOf(
            "name" to "Antonio Sulfaro",
            "email" to "antonio@example.com",
            "phone" to "+393331122333",
            "propertyId" to UUID.randomUUID().toString(),
            "city" to "Milano"
        )

        val mvcResult = mockMvc.perform(
            post("/v1/leads")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestPayload))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.status.agentId").exists())
            .andReturn()

        val responseJson = mvcResult.response.contentAsString
        val leadId = objectMapper.readTree(responseJson).get("id").asText()
        val agentId = objectMapper.readTree(responseJson).get("status").get("agentId").asText()

        // 2. Query Leads assigned to that specific Agent
        mockMvc.perform(
            get("/v1/leads")
                .param("agentId", agentId)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].id").value(leadId))

        // 3. Accept the Lead successfully
        mockMvc.perform(
            post("/v1/leads/$leadId/accept")
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)

        // 4. Attempt duplicate acceptance to verify HTTP 409 Conflict error mapping boundary
        mockMvc.perform(
            post("/v1/leads/$leadId/accept")
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.error").value("Lead is already accepted."))
    }
}