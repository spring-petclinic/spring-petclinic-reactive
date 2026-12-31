package org.springframework.samples.petclinic.pet;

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
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@WebFluxTest(controllers = { PetReactiveController.class, PetTypeReactiveController.class })
@Import({ SecurityDisabledConfig.class, GlobalExceptionHandler.class })
@TestPropertySource(locations = "/application-test.properties")
class PetReactiveControllerTest {

	@MockitoBean
	private PetReactiveServices petServices;

	@Autowired
	private WebTestClient webClient;

	@Test
	void shouldListAndGetPets() {
		Pet leo = new Pet(1, "Leo", LocalDate.of(2010, 9, 7), new PetType(1, "cat"), 1, List.of());
		given(this.petServices.findAllPets()).willReturn(Flux.just(leo));
		given(this.petServices.findPetById(1)).willReturn(Mono.just(leo));

		this.webClient.get()
				.uri("/petclinic/api/pets")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].name").isEqualTo("Leo")
				.jsonPath("$[0].birthDate").isEqualTo("2010-09-07");

		this.webClient.get()
				.uri("/petclinic/api/pets/1")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.ownerId").isEqualTo(1);
	}

	@Test
	void shouldCrudPetTypes() {
		PetType cat = new PetType(1, "cat");
		given(this.petServices.findAllPetTypes()).willReturn(Flux.just(cat));
		given(this.petServices.createPetType(any(PetType.class))).willReturn(Mono.just(cat));
		given(this.petServices.updatePetType(eq(1), any(PetType.class))).willReturn(Mono.just(new PetType(1, "feline")));
		given(this.petServices.deletePetType(1)).willReturn(Mono.empty());

		this.webClient.get()
				.uri("/petclinic/api/pettypes")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].name").isEqualTo("cat");

		this.webClient.post()
				.uri("/petclinic/api/pettypes")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{ "name": "cat" }
						""")
				.exchange()
				.expectStatus().isCreated();

		this.webClient.put()
				.uri("/petclinic/api/pettypes/1")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{ "id": 1, "name": "feline" }
						""")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.name").isEqualTo("feline");

		this.webClient.delete()
				.uri("/petclinic/api/pettypes/1")
				.exchange()
				.expectStatus().isNoContent();
	}

}
