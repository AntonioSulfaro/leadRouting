import com.casavo.leadRouting.application.AgentRoutingService
import com.casavo.leadRouting.application.IngestLeadCommand
import com.casavo.leadRouting.application.LeadRepository
import com.casavo.leadRouting.application.LeadService
import com.casavo.leadRouting.domain.Customer
import com.casavo.leadRouting.domain.Lead
import com.casavo.leadRouting.domain.LeadStatus
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.*
import java.util.UUID

class LeadServiceTest {

    private val leadRepository: LeadRepository = mock(LeadRepository::class.java)
    private val agentRoutingService: AgentRoutingService = mock(AgentRoutingService::class.java)
    private lateinit var leadService: LeadService

    @BeforeEach
    fun setUp() {
        reset(leadRepository, agentRoutingService)
        leadService = LeadService(leadRepository, agentRoutingService)
    }

    @Test
    fun `ingestLead should create lead in ASSIGNED state when agent is available`() {
        // Arrange
        val command = IngestLeadCommand("John Doe", "john@example.com", "12345", UUID.randomUUID(), "Milano")
        val mockAgentId = UUID.randomUUID()

        `when`(agentRoutingService.findAvailableAgent(command.city)).thenReturn(mockAgentId)
        `when`(leadRepository.save(any(Lead::class.java))).thenAnswer { it.arguments[0] as Lead }

        // Act
        val result = leadService.ingestLead(command)

        // Assert
        assertEquals(LeadStatus.Assigned(mockAgentId), result.status)
        verify(leadRepository, times(1)).save(any(Lead::class.java))
    }

    @Test
    fun `ingestLead should create lead in PENDING state when no agent is available`() {
        // Arrange
        val command = IngestLeadCommand("Jane Doe", "jane@example.com", "67890", UUID.randomUUID(), "Roma")

        `when`(agentRoutingService.findAvailableAgent(command.city)).thenReturn(null)
        `when`(leadRepository.save(any(Lead::class.java))).thenAnswer { it.arguments[0] as Lead }

        // Act
        val result = leadService.ingestLead(command)

        // Assert
        assertEquals(LeadStatus.Pending, result.status)
    }

    @Test
    fun `acceptLead should transition status to ACCEPTED and persist changes`() {
        // Arrange
        val leadId = UUID.randomUUID()
        val agentId = UUID.randomUUID()
        val existingLead = Lead(
            id = leadId,
            customer = Customer("John", "john@test.com", "123"),
            propertyId = UUID.randomUUID(),
            city = "Milano",
            status = LeadStatus.Assigned(agentId)
        )

        `when`(leadRepository.findById(leadId)).thenReturn(existingLead)
        `when`(leadRepository.save(any(Lead::class.java))).thenAnswer { it.arguments[0] as Lead }

        // Act
        val updatedLead = leadService.acceptLead(leadId)

        // Assert
        assertEquals(LeadStatus.Accepted(agentId), updatedLead.status)
        verify(leadRepository).save(updatedLead)
    }

    @Test
    fun `acceptLead should throw IllegalStateException when transition is invalid`() {
        // Arrange
        val leadId = UUID.randomUUID()
        val existingLead = Lead(
            id = leadId,
            customer = Customer("John", "john@test.com", "123"),
            propertyId = UUID.randomUUID(),
            city = "Milano",
            status = LeadStatus.Pending
        )

        `when`(leadRepository.findById(leadId)).thenReturn(existingLead)

        // Act & Assert
        assertThrows<IllegalStateException> {
            leadService.acceptLead(leadId)
        }
        verify(leadRepository, never()).save(any(Lead::class.java))
    }
}