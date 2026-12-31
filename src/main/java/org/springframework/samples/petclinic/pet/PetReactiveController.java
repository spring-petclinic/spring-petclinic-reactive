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
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Reactive CRUD operations for Pets using Spring WebFlux.
 */
@RestController
@RequestMapping("/petclinic/api/pets")
@Tag(name = "Pets API", description = "Reactive CRUD operations for PetClinic pets")
public class PetReactiveController {

	private final PetReactiveServices petServices;

	public PetReactiveController(PetReactiveServices petServices) {
		this.petServices = petServices;
	}

	@GetMapping(produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Read all pets")
	public Flux<Pet> findAllPets() {
		return this.petServices.findAllPets();
	}

	@GetMapping(value = "/{petId}", produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Retrieve a pet by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Pet found"),
			@ApiResponse(responseCode = "404", description = "Pet not found")
	})
	public Mono<ResponseEntity<Pet>> findPetById(
			@PathVariable("petId") @Parameter(description = "Pet ID", example = "1") Integer petId) {
		return this.petServices.findPetById(petId)
				.map(ResponseEntity::ok)
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}

	@PostMapping(produces = APPLICATION_JSON_VALUE, consumes = APPLICATION_JSON_VALUE)
	@Operation(summary = "Create a new pet")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Pet created"),
			@ApiResponse(responseCode = "400", description = "Invalid pet payload")
	})
	public Mono<ResponseEntity<Pet>> createPet(UriComponentsBuilder uc, @Valid @RequestBody Pet pet) {
		if (pet.ownerId() == null) {
			return Mono.error(new IllegalArgumentException("Pet ownerId must not be null"));
		}
		return this.petServices.createPet(pet.withId(null))
				.map(created -> ResponseEntity
						.created(uc.path("/petclinic/api/pets/{id}").buildAndExpand(created.id()).toUri())
						.body(created));
	}

	@PutMapping(value = "/{petId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Update a pet by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Pet updated"),
			@ApiResponse(responseCode = "404", description = "Pet not found")
	})
	public Mono<ResponseEntity<Pet>> updatePet(
			@PathVariable("petId") Integer petId,
			@Valid @RequestBody Pet pet) {
		return this.petServices.updatePet(petId, pet)
				.map(ResponseEntity::ok)
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{petId}")
	@Operation(summary = "Delete a pet and its visits by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Pet deleted")
	})
	public Mono<ResponseEntity<Void>> deleteById(@PathVariable("petId") Integer petId) {
		return this.petServices.deletePetById(petId)
				.thenReturn(ResponseEntity.status(HttpStatus.NO_CONTENT).build());
	}

}
