package org.springframework.samples.petclinic.owner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.conf.GlobalExceptionHandler;
import org.springframework.samples.petclinic.conf.SecurityDisabledConfig;
import org.springframework.samples.petclinic.pet.Pet;
import org.springframework.samples.petclinic.pet.PetReactiveServices;
import org.springframework.samples.petclinic.pet.PetType;
import org.springframework.samples.petclinic.visit.Visit;
import org.springframework.samples.petclinic.visit.VisitReactiveServices;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@WebFluxTest(controllers = OwnerReactiveController.class)
@Import({ SecurityDisabledConfig.class, GlobalExceptionHandler.class })
@TestPropertySource(locations = "/application-test.properties")
class OwnerReactiveControllerTest {

	@MockitoBean
	private OwnerReactiveServices ownerServices;

	@MockitoBean
	private PetReactiveServices petServices;

	@MockitoBean
	private VisitReactiveServices visitServices;

	@Autowired
	private WebTestClient webClient;

	private final Owner sampleOwner = new Owner(1, "John", "Connor", "T800 street", "Detroit", "0123456789", List.of());

	@Test
	void shouldListOwnersFilteredByLastName() {
		given(this.ownerServices.findOwnersByName("Con")).willReturn(Flux.just(this.sampleOwner));

		this.webClient.get()
				.uri("/petclinic/api/owners?lastName=Con")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].id").isEqualTo(1)
				.jsonPath("$[0].lastName").isEqualTo("Connor");
	}

	@Test
	void shouldReturnNotFoundWhenOwnerMissing() {
		given(this.ownerServices.findOwnerById(99)).willReturn(Mono.empty());

		this.webClient.get()
				.uri("/petclinic/api/owners/99")
				.exchange()
				.expectStatus().isNotFound();
	}

	@Test
	void shouldCreateOwner() {
		given(this.ownerServices.createOwner(any(Owner.class))).willReturn(Mono.just(this.sampleOwner));

		this.webClient.post()
				.uri("/petclinic/api/owners")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(this.sampleOwner)
				.exchange()
				.expectStatus().isCreated()
				.expectHeader().valueMatches("Location", ".*/petclinic/api/owners/1")
				.expectBody()
				.jsonPath("$.id").isEqualTo(1)
				.jsonPath("$.firstName").isEqualTo("John");
	}

	@Test
	void shouldRejectInvalidOwnerWithBadRequest() {
		Owner invalid = new Owner(null, "", "", "", "", "", List.of());

		this.webClient.post()
				.uri("/petclinic/api/owners")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(invalid)
				.exchange()
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.firstName").exists();
	}

	@Test
	void shouldUpdateOwner() {
		given(this.ownerServices.updateOwner(eq(1), any(Owner.class))).willReturn(Mono.just(this.sampleOwner));

		this.webClient.put()
				.uri("/petclinic/api/owners/1")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(this.sampleOwner)
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.id").isEqualTo(1);
	}

	@Test
	void shouldDeleteOwner() {
		given(this.ownerServices.deleteOwner(1)).willReturn(Mono.empty());

		this.webClient.delete()
				.uri("/petclinic/api/owners/1")
				.exchange()
				.expectStatus().isNoContent();
	}

	@Test
	void shouldAddPetToOwnerViaNestedEndpoint() {
		Pet created = new Pet(7, "Leo", LocalDate.of(2020, 9, 7), new PetType(1, "cat"), 1, List.of());
		given(this.ownerServices.ownerExists(1)).willReturn(Mono.just(true));
		given(this.petServices.createPet(any(Pet.class))).willReturn(Mono.just(created));

		this.webClient.post()
				.uri("/petclinic/api/owners/1/pets")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "name": "Leo",
						  "birthDate": "2020-09-07",
						  "type": { "id": 1, "name": "cat" }
						}
						""")
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.id").isEqualTo(7)
				.jsonPath("$.ownerId").isEqualTo(1)
				.jsonPath("$.birthDate").isEqualTo("2020-09-07");
	}

	@Test
	void shouldReturnNotFoundWhenAddingPetToMissingOwner() {
		given(this.ownerServices.ownerExists(99)).willReturn(Mono.just(false));

		this.webClient.post()
				.uri("/petclinic/api/owners/99/pets")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "name": "Leo",
						  "birthDate": "2020-09-07",
						  "type": { "id": 1, "name": "cat" }
						}
						""")
				.exchange()
				.expectStatus().isNotFound();
	}

	@Test
	void shouldAddVisitToPetViaNestedEndpoint() {
		Visit created = new Visit(11, LocalDate.of(2026, 4, 10), "annual vaccination", 7);
		given(this.petServices.petExistsForOwner(1, 7)).willReturn(Mono.just(true));
		given(this.visitServices.createVisit(any(Visit.class))).willReturn(Mono.just(created));

		this.webClient.post()
				.uri("/petclinic/api/owners/1/pets/7/visits")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "date": "2026-04-10",
						  "description": "annual vaccination"
						}
						""")
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.id").isEqualTo(11)
				.jsonPath("$.petId").isEqualTo(7)
				.jsonPath("$.date").isEqualTo("2026-04-10");
	}

	@Test
	void shouldReturnNotFoundWhenAddingVisitToMissingOrMismatchedPet() {
		given(this.petServices.petExistsForOwner(99, 7)).willReturn(Mono.just(false));

		this.webClient.post()
				.uri("/petclinic/api/owners/99/pets/7/visits")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "date": "2026-04-10",
						  "description": "annual vaccination"
						}
						""")
				.exchange()
				.expectStatus().isNotFound();
	}

}
