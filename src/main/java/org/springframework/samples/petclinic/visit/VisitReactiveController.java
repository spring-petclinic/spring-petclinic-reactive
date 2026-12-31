package org.springframework.samples.petclinic.visit;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Reactive CRUD operations for Visits using Spring WebFlux.
 */
@RestController
@RequestMapping("/petclinic/api/visits")
@Tag(name = "Visits API", description = "Reactive CRUD operations for PetClinic visits")
public class VisitReactiveController {

	private final VisitReactiveServices visitServices;

	public VisitReactiveController(VisitReactiveServices visitServices) {
		this.visitServices = visitServices;
	}

	@GetMapping(produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "List all visits")
	public Flux<Visit> findAllVisits() {
		return this.visitServices.findAllVisits();
	}

	@GetMapping(value = "/{visitId}", produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Retrieve a visit by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Visit found"),
			@ApiResponse(responseCode = "404", description = "Visit not found")
	})
	public Mono<ResponseEntity<Visit>> findVisitById(@PathVariable("visitId") Integer visitId) {
		return this.visitServices.findVisitById(visitId)
				.map(ResponseEntity::ok)
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}

	@PostMapping(produces = APPLICATION_JSON_VALUE, consumes = APPLICATION_JSON_VALUE)
	@Operation(summary = "Create a new visit")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Visit created"),
			@ApiResponse(responseCode = "400", description = "Invalid visit payload")
	})
	public Mono<ResponseEntity<Visit>> createVisit(UriComponentsBuilder uc, @Valid @RequestBody Visit visit) {
		if (visit.petId() == null) {
			return Mono.error(new IllegalArgumentException("Visit petId must not be null"));
		}
		return this.visitServices.createVisit(visit.withId(null))
				.map(created -> ResponseEntity
						.created(uc.path("/petclinic/api/visits/{id}").buildAndExpand(created.id()).toUri())
						.body(created));
	}

	@PutMapping(value = "/{visitId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Update a visit by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Visit updated"),
			@ApiResponse(responseCode = "404", description = "Visit not found")
	})
	public Mono<ResponseEntity<Visit>> updateVisit(
			@PathVariable("visitId") Integer visitId,
			@Valid @RequestBody Visit visit) {
		return this.visitServices.updateVisit(visitId, visit)
				.map(ResponseEntity::ok)
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{visitId}")
	@Operation(summary = "Delete a visit by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Visit deleted")
	})
	public Mono<ResponseEntity<Void>> deleteById(@PathVariable("visitId") Integer visitId) {
		return this.visitServices.deleteVisitById(visitId)
				.thenReturn(ResponseEntity.status(HttpStatus.NO_CONTENT).build());
	}

}
