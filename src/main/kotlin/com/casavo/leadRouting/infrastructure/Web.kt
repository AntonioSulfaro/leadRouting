package com.casavo.leadRouting.infrastructure

import com.casavo.leadRouting.application.IngestLeadCommand
import com.casavo.leadRouting.application.LeadService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

/**
 * LeadController is a Spring REST controller that handles HTTP requests related to lead management.
 * It provides endpoints for ingesting leads, accepting leads, and retrieving leads by agent ID.
 */
@RestController
@RequestMapping("/v1/leads")
class LeadController(private val leadService: LeadService) {

    /**
     * Ingests a new lead based on the provided request body.
     * It creates an IngestLeadCommand and delegates the lead ingestion to the LeadService.
     * @param request The request body containing lead information.
     * @return A ResponseEntity with the created lead and HTTP status 201 (Created).
     */
    @PostMapping
    fun ingestLead(@RequestBody request: IngestLeadRequest): ResponseEntity<Any> {
        val command = IngestLeadCommand(request.name, request.email, request.phone, request.propertyId, request.city)
        val lead = leadService.ingestLead(command)
        return ResponseEntity.status(HttpStatus.CREATED).body(lead)
    }

    /**
     * Accepts a lead based on the provided lead ID.
     * It delegates the lead acceptance to the LeadService.
     * @param leadId The UUID of the lead to be accepted.
     * @return A ResponseEntity with the accepted lead and HTTP status 200 (OK).
     */
    @PostMapping("/{leadId}/accept")
    fun acceptLead(@PathVariable leadId: UUID): ResponseEntity<Any> {
        val lead = leadService.acceptLead(leadId)
        // TODO handle exception
        return ResponseEntity.ok(lead)
    }

    /**
     * Retrieves all leads assigned to a specific agent based on the provided agent ID.
     * It delegates the retrieval of leads to the LeadService.
     * @param agentId The UUID of the agent whose leads are to be retrieved.
     * @return A ResponseEntity with the list of leads and HTTP status 200 (OK).
     */
    @GetMapping
    fun getLeads(@RequestParam agentId: UUID): ResponseEntity<List<Any>> {
        return ResponseEntity.ok(leadService.getLeadsByAgent(agentId))
    }
}

/**
 * IngestLeadRequest represents the request body for ingesting a new lead.
 * It contains customer information, property ID, and city.
 */
data class IngestLeadRequest(
    val name: String,
    val email: String,
    val phone: String,
    val propertyId: UUID,
    val city: String
)

/**
 * GlobalExceptionHandler is a Spring ControllerAdvice that handles exceptions thrown by the controllers.
 * It provides custom responses for specific exceptions, such as IllegalStateException and NoSuchElementException.
 */
@ControllerAdvice
class GlobalExceptionHandler {

    /**
     * Handles IllegalStateException and returns a response with HTTP status 409 (Conflict).
     * @param ex The IllegalStateException thrown by the controller.
     * @return A ResponseEntity with an error message and HTTP status 409 (Conflict).
     */
    @ExceptionHandler(IllegalStateException::class)
    fun handleConflict(ex: IllegalStateException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(HttpStatus.CONFLICT).body(mapOf("error" to (ex.message ?: "State conflict")))

    /**
     * Handles NoSuchElementException and returns a response with HTTP status 404 (Not Found).
     * @param ex The NoSuchElementException thrown by the controller.
     * @return A ResponseEntity with an error message and HTTP status 404 (Not Found)
     */
    @ExceptionHandler(NoSuchElementException::class)
    fun handleNotFound(ex: NoSuchElementException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(mapOf("error" to (ex.message ?: "Not found")))
}