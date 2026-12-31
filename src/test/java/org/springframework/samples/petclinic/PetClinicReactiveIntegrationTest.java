package org.springframework.samples.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.pet.Pet;
import org.springframework.samples.petclinic.visit.Visit;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.cassandra.CassandraContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * End-to-end reactive integration test against a real Apache Cassandra 5.0 container.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@Testcontainers(disabledWithoutDocker = true)
@TestPropertySource(properties = {
		"management.server.port=0",
		"management.tracing.enabled=false",
		"petclinic.security.enable=false"
})
class PetClinicReactiveIntegrationTest {

	@Container
	@ServiceConnection
	static final CassandraContainer cassandra = new CassandraContainer("cassandra:5.0");

	@Autowired
	private WebTestClient webClient;

	@Test
	void shouldSeedCanonicalDataAndExposeOpenApi() {
		this.webClient.get()
				.uri("/petclinic/api/owners")
				.exchange()
				.expectStatus().isOk()
				.expectBodyList(Owner.class)
				.value(owners -> assertThat(owners).hasSizeGreaterThanOrEqualTo(10));

		this.webClient.get()
				.uri("/petclinic/api/owners?lastName=dav")
				.exchange()
				.expectStatus().isOk()
				.expectBodyList(Owner.class)
				.value(owners -> assertThat(owners)
						.extracting(Owner::lastName)
						.containsOnly("Davis"));

		this.webClient.get()
				.uri("/petclinic/api/vets")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.length()").isEqualTo(6)
				.jsonPath("$[1].specialties[0].name").isEqualTo("radiology");

		this.webClient.get()
				.uri("/petclinic/api/pettypes")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.length()").isEqualTo(6);

		this.webClient.get()
				.uri("/v3/api-docs")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.openapi").exists();
	}

	@Test
	void shouldPerformFullOwnerPetVisitLifecycle() {
		// 1. Create owner
		Owner createdOwner = this.webClient.post()
				.uri("/petclinic/api/owners")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "firstName": "Antoine",
						  "lastName": "Rey",
						  "address": "1 Spring Way",
						  "city": "Paris",
						  "telephone": "0123456789"
						}
						""")
				.exchange()
				.expectStatus().isCreated()
				.expectBody(Owner.class)
				.returnResult()
				.getResponseBody();
		assertThat(createdOwner).isNotNull();
		assertThat(createdOwner.id()).isPositive();

		// 2. Add pet via Angular's nested POST /owners/{ownerId}/pets route
		Pet createdPet = this.webClient.post()
				.uri("/petclinic/api/owners/{ownerId}/pets", createdOwner.id())
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "name": "Pixel",
						  "birthDate": "2022-05-14",
						  "type": { "id": 2, "name": "dog" }
						}
						""")
				.exchange()
				.expectStatus().isCreated()
				.expectBody(Pet.class)
				.returnResult()
				.getResponseBody();
		assertThat(createdPet).isNotNull();
		assertThat(createdPet.ownerId()).isEqualTo(createdOwner.id());

		// 3. Update pet without ownerId in body (as Angular PetEditComponent does)
		this.webClient.put()
				.uri("/petclinic/api/pets/{petId}", createdPet.id())
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "id": %d,
						  "name": "Pixel Updated",
						  "birthDate": "2022-05-14",
						  "type": { "id": 2, "name": "dog" }
						}
						""".formatted(createdPet.id()))
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.name").isEqualTo("Pixel Updated")
				.jsonPath("$.ownerId").isEqualTo(createdOwner.id());

		// 4. Reject orphan pet/visit creation on missing or mismatched parents
		this.webClient.post()
				.uri("/petclinic/api/owners/9999/pets")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "name": "Orphan",
						  "birthDate": "2022-05-14",
						  "type": { "id": 2, "name": "dog" }
						}
						""")
				.exchange()
				.expectStatus().isNotFound();

		this.webClient.post()
				.uri("/petclinic/api/owners/1/pets/{petId}/visits", createdPet.id())
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "date": "2026-06-01",
						  "description": "wrong owner"
						}
						""")
				.exchange()
				.expectStatus().isNotFound();

		// 5. Add visit via Angular's nested POST /owners/{ownerId}/pets/{petId}/visits route
		Visit createdVisit = this.webClient.post()
				.uri("/petclinic/api/owners/{ownerId}/pets/{petId}/visits", createdOwner.id(), createdPet.id())
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "date": "2026-06-01",
						  "description": "annual checkup"
						}
						""")
				.exchange()
				.expectStatus().isCreated()
				.expectBody(Visit.class)
				.returnResult()
				.getResponseBody();
		assertThat(createdVisit).isNotNull();
		assertThat(createdVisit.date()).isEqualTo(LocalDate.of(2026, 6, 1));
		assertThat(createdVisit.petId()).isEqualTo(createdPet.id());

		// 6. Fetch owner and verify nested pets & visits
		this.webClient.get()
				.uri("/petclinic/api/owners/{ownerId}", createdOwner.id())
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.pets[0].name").isEqualTo("Pixel Updated")
				.jsonPath("$.pets[0].visits[0].description").isEqualTo("annual checkup");

		// 7. Delete visit and verify it is actually gone from Cassandra
		this.webClient.delete()
				.uri("/petclinic/api/visits/{visitId}", createdVisit.id())
				.exchange()
				.expectStatus().isNoContent();

		this.webClient.get()
				.uri("/petclinic/api/visits/{visitId}", createdVisit.id())
				.exchange()
				.expectStatus().isNotFound();

		// 8. Delete owner and verify owner and pet are cascaded
		this.webClient.delete()
				.uri("/petclinic/api/owners/{ownerId}", createdOwner.id())
				.exchange()
				.expectStatus().isNoContent();

		this.webClient.get()
				.uri("/petclinic/api/owners/{ownerId}", createdOwner.id())
				.exchange()
				.expectStatus().isNotFound();

		this.webClient.get()
				.uri("/petclinic/api/pets/{petId}", createdPet.id())
				.exchange()
				.expectStatus().isNotFound();
	}

}
