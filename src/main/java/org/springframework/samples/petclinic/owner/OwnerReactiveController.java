package org.springframework.samples.petclinic.owner;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.pet.Pet;
import org.springframework.samples.petclinic.pet.PetReactiveServices;
import org.springframework.samples.petclinic.visit.Visit;
import org.springframework.samples.petclinic.visit.VisitReactiveServices;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
 * Reactive CRUD operations for Owners using Spring WebFlux.
 */
@RestController
@RequestMapping("/petclinic/api/owners")
@Tag(name = "Owners API", description = "Reactive CRUD operations for PetClinic owners")
public class OwnerReactiveController {

	private final OwnerReactiveServices ownerServices;

	private final PetReactiveServices petServices;

	private final VisitReactiveServices visitServices;

	public OwnerReactiveController(
			OwnerReactiveServices ownerServices,
			PetReactiveServices petServices,
			VisitReactiveServices visitServices) {
		this.ownerServices = ownerServices;
		this.petServices = petServices;
		this.visitServices = visitServices;
	}

	@GetMapping(produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "List all owners or filter by lastName prefix")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "List of owners"),
			@ApiResponse(responseCode = "500", description = "Internal server error")
	})
	public Flux<Owner> listOwners(
			@RequestParam(value = "lastName", required = false) @Parameter(description = "Optional last name prefix filter") String lastName) {
		return this.ownerServices.findOwnersByName(lastName);
	}

	@GetMapping(value = "/*/lastname/{lastName}", produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Search owners by lastName (legacy route)")
	public Flux<Owner> searchOwnersByName(@PathVariable("lastName") String lastName) {
		return this.ownerServices.findOwnersByName(lastName);
	}

	@GetMapping(value = "/{ownerId}", produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Retrieve an owner by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Owner found"),
			@ApiResponse(responseCode = "404", description = "Owner not found")
	})
	public Mono<ResponseEntity<Owner>> findOwner(
			@PathVariable("ownerId") @Parameter(description = "Owner ID", example = "1") Integer ownerId) {
		return this.ownerServices.findOwnerById(ownerId)
				.map(ResponseEntity::ok)
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}

	@PostMapping(produces = APPLICATION_JSON_VALUE, consumes = APPLICATION_JSON_VALUE)
	@Operation(summary = "Create a new owner")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Owner created"),
			@ApiResponse(responseCode = "400", description = "Invalid owner payload")
	})
	public Mono<ResponseEntity<Owner>> createOwner(UriComponentsBuilder uc, @Valid @RequestBody Owner owner) {
		return this.ownerServices.createOwner(owner.withId(null))
				.map(created -> ResponseEntity
						.created(uc.path("/petclinic/api/owners/{id}").buildAndExpand(created.id()).toUri())
						.body(created));
	}

	@PutMapping(value = "/{ownerId}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Create or update an owner by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Owner updated"),
			@ApiResponse(responseCode = "400", description = "Invalid owner payload")
	})
	public Mono<ResponseEntity<Owner>> updateOwner(
			@PathVariable("ownerId") Integer ownerId,
			@Valid @RequestBody Owner owner) {
		return this.ownerServices.updateOwner(ownerId, owner)
				.map(ResponseEntity::ok);
	}

	@DeleteMapping("/{ownerId}")
	@Operation(summary = "Delete an owner and its pets/visits by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Owner deleted")
	})
	public Mono<ResponseEntity<Void>> deleteById(@PathVariable("ownerId") Integer ownerId) {
		return this.ownerServices.deleteOwner(ownerId)
				.thenReturn(ResponseEntity.status(HttpStatus.NO_CONTENT).build());
	}

	@PostMapping(value = "/{ownerId}/pets", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Create a new pet for an owner")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Pet created"),
			@ApiResponse(responseCode = "400", description = "Invalid pet payload"),
			@ApiResponse(responseCode = "404", description = "Owner not found")
	})
	public Mono<ResponseEntity<Pet>> addPetToOwner(
			UriComponentsBuilder uc,
			@PathVariable("ownerId") Integer ownerId,
			@Valid @RequestBody Pet pet) {
		return this.ownerServices.ownerExists(ownerId)
				.filter(Boolean::booleanValue)
				.flatMap(exists -> this.petServices.createPet(pet.withId(null).withOwnerId(ownerId)))
				.map(created -> ResponseEntity
						.created(uc.path("/petclinic/api/pets/{id}").buildAndExpand(created.id()).toUri())
						.body(created))
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}

	@PostMapping(value = "/{ownerId}/pets/{petId}/visits", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
	@Operation(summary = "Create a new visit for an owner's pet")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Visit created"),
			@ApiResponse(responseCode = "400", description = "Invalid visit payload"),
			@ApiResponse(responseCode = "404", description = "Owner or pet not found")
	})
	public Mono<ResponseEntity<Visit>> addVisitToPet(
			UriComponentsBuilder uc,
			@PathVariable("ownerId") Integer ownerId,
			@PathVariable("petId") Integer petId,
			@Valid @RequestBody Visit visit) {
		return this.petServices.petExistsForOwner(ownerId, petId)
				.filter(Boolean::booleanValue)
				.flatMap(exists -> this.visitServices.createVisit(visit.withId(null).withPetId(petId)))
				.map(created -> ResponseEntity
						.created(uc.path("/petclinic/api/visits/{id}").buildAndExpand(created.id()).toUri())
						.body(created))
				.defaultIfEmpty(ResponseEntity.notFound().build());
	}

}
