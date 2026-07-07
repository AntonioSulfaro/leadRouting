package com.casavo.leadRouting.infrastructure

import com.casavo.leadRouting.application.IngestLeadCommand
import com.casavo.leadRouting.application.LeadService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/v1/leads")
class LeadController(private val leadService: LeadService) {

    @PostMapping
    fun ingestLead(@RequestBody request: IngestLeadRequest): ResponseEntity<Any> {
        val command = IngestLeadCommand(request.name, request.email, request.phone, request.propertyId, request.city)
        val lead = leadService.ingestLead(command)
        return ResponseEntity.status(HttpStatus.CREATED).body(lead)
    }

    @PostMapping("/{leadId}/accept")
    fun acceptLead(@PathVariable leadId: UUID): ResponseEntity<Any> {
        val lead = leadService.acceptLead(leadId)
        // TODO handle exception
        return ResponseEntity.ok(lead)
    }

    @GetMapping
    fun getLeads(@RequestParam agentId: UUID): ResponseEntity<List<Any>> {
        return ResponseEntity.ok(leadService.getLeadsByAgent(agentId))
    }
}

data class IngestLeadRequest(
    val name: String,
    val email: String,
    val phone: String,
    val propertyId: UUID,
    val city: String
)

@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(IllegalStateException::class)
    fun handleConflict(ex: IllegalStateException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(HttpStatus.CONFLICT).body(mapOf("error" to (ex.message ?: "State conflict")))

    @ExceptionHandler(NoSuchElementException::class)
    fun handleNotFound(ex: NoSuchElementException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(mapOf("error" to (ex.message ?: "Not found")))
}