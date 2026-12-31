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
 * Reactive CRUD operations for Veterinarians using Spring WebFlux.
 */
@RestController
@RequestMapping("/petclinic/api/vets")
@Tag(name = "Veterinarians API", description = "Reactive CRUD operations for PetClinic veterinarians")
public class VetReactiveController {

	private final VetReactiveServices vetServices;

	public VetReactiveController(VetReactiveServices vetServices) {
		this.vetServices = vetServices;
	}

	@GetMapping(produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "List all veterinarians")
	public Flux<Vet> getAllVets() {
		return this.vetServices.findAllVets();
	}

	@GetMapping(value = "/{vetId}", produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Retrieve a veterinarian by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Veterinarian found"),
			@ApiResponse(responseCode = "404", description = "Veterinarian not found")
	})
	public Mono<ResponseEntity<Vet>> getVet(@PathVariable("vetId") Integer vetId) {
		return this.vetServices.findVetById(vetId)
				.map(ResponseEntity::ok)
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}

	@PostMapping(produces = APPLICATION_JSON_VALUE, consumes = APPLICATION_JSON_VALUE)
	@Operation(summary = "Create a new veterinarian")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Veterinarian created")
	})
	public Mono<ResponseEntity<Vet>> createVet(UriComponentsBuilder uc, @Valid @RequestBody Vet vet) {
		return this.vetServices.createVet(vet.withId(null))
				.map(created -> ResponseEntity
						.created(uc.path("/petclinic/api/vets/{id}").buildAndExpand(created.id()).toUri())
						.body(created));
	}

	@PutMapping(value = "/{vetId}", produces = APPLICATION_JSON_VALUE, consumes = APPLICATION_JSON_VALUE)
	@Operation(summary = "Update a veterinarian by ID")
	public Mono<ResponseEntity<Vet>> updateVet(
			@PathVariable("vetId") Integer vetId,
			@Valid @RequestBody Vet vet) {
		return this.vetServices.updateVet(vetId, vet)
				.map(ResponseEntity::ok);
	}

	@DeleteMapping("/{vetId}")
	@Operation(summary = "Delete a veterinarian by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Veterinarian deleted")
	})
	public Mono<ResponseEntity<Void>> deleteById(@PathVariable("vetId") Integer vetId) {
		return this.vetServices.deleteVetById(vetId)
				.thenReturn(ResponseEntity.status(HttpStatus.NO_CONTENT).build());
	}

}
