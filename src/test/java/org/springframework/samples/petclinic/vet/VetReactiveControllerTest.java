package org.springframework.samples.petclinic.vet;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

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

@WebFluxTest(controllers = { VetReactiveController.class, VetSpecialtyController.class })
@Import({ SecurityDisabledConfig.class, GlobalExceptionHandler.class })
@TestPropertySource(locations = "/application-test.properties")
class VetReactiveControllerTest {

	@MockitoBean
	private VetReactiveServices vetServices;

	@Autowired
	private WebTestClient webClient;

	@Test
	void shouldListVetsAndSpecialties() {
		VetSpecialty radiology = new VetSpecialty(1, "radiology");
		Vet helen = new Vet(2, "Helen", "Leary", List.of(radiology));
		given(this.vetServices.findAllVets()).willReturn(Flux.just(helen));
		given(this.vetServices.findAllSpecialties()).willReturn(Flux.just(radiology));

		this.webClient.get()
				.uri("/petclinic/api/vets")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].firstName").isEqualTo("Helen")
				.jsonPath("$[0].specialties[0].name").isEqualTo("radiology");

		this.webClient.get()
				.uri("/petclinic/api/specialties")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].id").isEqualTo(1)
				.jsonPath("$[0].name").isEqualTo("radiology");
	}

	@Test
	void shouldCreateVet() {
		Vet created = new Vet(7, "Alice", "Smith", List.of());
		given(this.vetServices.createVet(any(Vet.class))).willReturn(Mono.just(created));

		this.webClient.post()
				.uri("/petclinic/api/vets")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{ "firstName": "Alice", "lastName": "Smith", "specialties": [] }
						""")
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.id").isEqualTo(7);
	}

}
