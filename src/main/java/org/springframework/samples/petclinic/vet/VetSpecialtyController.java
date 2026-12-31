package org.springframework.samples.petclinic.vet;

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
 * Reactive CRUD operations for Veterinarian Specialties using Spring WebFlux.
 */
@RestController
@RequestMapping("/petclinic/api/specialties")
@Tag(name = "Veterinarian Specialties API", description = "Reactive CRUD operations for veterinarian specialties")
public class VetSpecialtyController {

	private final VetReactiveServices vetServices;

	public VetSpecialtyController(VetReactiveServices vetServices) {
		this.vetServices = vetServices;
	}

	@GetMapping(produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "List all veterinarian specialties")
	public Flux<VetSpecialty> getAllVetSpecialties() {
		return this.vetServices.findAllSpecialties();
	}

	@GetMapping(value = "/{specialtyId}", produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Retrieve a veterinarian specialty by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Specialty found"),
			@ApiResponse(responseCode = "404", description = "Specialty not found")
	})
	public Mono<ResponseEntity<VetSpecialty>> getSpecialty(@PathVariable("specialtyId") Integer specialtyId) {
		return this.vetServices.findSpecialtyById(specialtyId)
				.map(ResponseEntity::ok)
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}

	@PostMapping(consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Create a new veterinarian specialty")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Specialty created")
	})
	public Mono<ResponseEntity<VetSpecialty>> addSpecialty(
			UriComponentsBuilder uc,
			@Valid @RequestBody VetSpecialty specialty) {
		return this.vetServices.createSpecialty(specialty.withId(null))
				.map(created -> ResponseEntity
						.created(uc.path("/petclinic/api/specialties/{id}").buildAndExpand(created.id()).toUri())
						.body(created));
	}

	@PutMapping(value = "/{specialtyId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Update a veterinarian specialty by ID")
	public Mono<ResponseEntity<VetSpecialty>> updateSpecialty(
			@PathVariable("specialtyId") Integer specialtyId,
			@Valid @RequestBody VetSpecialty specialty) {
		return this.vetServices.updateSpecialty(specialtyId, specialty)
				.map(ResponseEntity::ok);
	}

	@DeleteMapping(value = "/{specialtyId}")
	@Operation(summary = "Delete a veterinarian specialty by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Specialty deleted")
	})
	public Mono<ResponseEntity<Void>> deleteSpecialty(@PathVariable("specialtyId") Integer specialtyId) {
		return this.vetServices.deleteSpecialty(specialtyId)
				.thenReturn(ResponseEntity.status(HttpStatus.NO_CONTENT).build());
	}

}
