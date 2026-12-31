package org.springframework.samples.petclinic.pet;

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
 * Reactive CRUD operations for Pet Types using Spring WebFlux.
 */
@RestController
@RequestMapping("/petclinic/api/pettypes")
@Tag(name = "Pet Types API", description = "Reactive CRUD operations for PetClinic pet types")
public class PetTypeReactiveController {

	private final PetReactiveServices petServices;

	public PetTypeReactiveController(PetReactiveServices petServices) {
		this.petServices = petServices;
	}

	@GetMapping(produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "List all pet types")
	public Flux<PetType> getAllPetTypes() {
		return this.petServices.findAllPetTypes();
	}

	@GetMapping(value = "/{petTypeId}", produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Retrieve a pet type by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Pet type found"),
			@ApiResponse(responseCode = "404", description = "Pet type not found")
	})
	public Mono<ResponseEntity<PetType>> getPetType(@PathVariable("petTypeId") Integer petTypeId) {
		return this.petServices.findPetTypeById(petTypeId)
				.map(ResponseEntity::ok)
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}

	@PostMapping(consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Create a new pet type")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Pet type created")
	})
	public Mono<ResponseEntity<PetType>> addPetType(UriComponentsBuilder uc, @Valid @RequestBody PetType petType) {
		return this.petServices.createPetType(petType.withId(null))
				.map(created -> ResponseEntity
						.created(uc.path("/petclinic/api/pettypes/{id}").buildAndExpand(created.id()).toUri())
						.body(created));
	}

	@PutMapping(value = "/{petTypeId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Update a pet type by ID")
	public Mono<ResponseEntity<PetType>> updatePetType(
			@PathVariable("petTypeId") Integer petTypeId,
			@Valid @RequestBody PetType petType) {
		return this.petServices.updatePetType(petTypeId, petType)
				.map(ResponseEntity::ok);
	}

	@DeleteMapping(value = "/{petTypeId}")
	@Operation(summary = "Delete a pet type by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Pet type deleted")
	})
	public Mono<ResponseEntity<Void>> deletePetType(@PathVariable("petTypeId") Integer petTypeId) {
		return this.petServices.deletePetType(petTypeId)
				.thenReturn(ResponseEntity.status(HttpStatus.NO_CONTENT).build());
	}

}
