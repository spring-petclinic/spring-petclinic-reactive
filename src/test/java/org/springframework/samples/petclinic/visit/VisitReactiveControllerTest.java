package org.springframework.samples.petclinic.visit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

import java.time.LocalDate;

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

@WebFluxTest(controllers = VisitReactiveController.class)
@Import({ SecurityDisabledConfig.class, GlobalExceptionHandler.class })
@TestPropertySource(locations = "/application-test.properties")
class VisitReactiveControllerTest {

	@MockitoBean
	private VisitReactiveServices visitServices;

	@Autowired
	private WebTestClient webClient;

	@Test
	void shouldCrudVisits() {
		Visit visit = new Visit(1, LocalDate.of(2026, 3, 15), "rabies shot", 7);
		given(this.visitServices.findAllVisits()).willReturn(Flux.just(visit));
		given(this.visitServices.findVisitById(1)).willReturn(Mono.just(visit));
		given(this.visitServices.updateVisit(eq(1), any(Visit.class))).willReturn(Mono.just(visit));
		given(this.visitServices.deleteVisitById(1)).willReturn(Mono.empty());

		this.webClient.get()
				.uri("/petclinic/api/visits")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].description").isEqualTo("rabies shot")
				.jsonPath("$[0].petId").isEqualTo(7);

		this.webClient.put()
				.uri("/petclinic/api/visits/1")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{ "id": 1, "date": "2026-03-15", "description": "rabies shot", "petId": 7 }
						""")
				.exchange()
				.expectStatus().isOk();

		this.webClient.delete()
				.uri("/petclinic/api/visits/1")
				.exchange()
				.expectStatus().isNoContent();
	}

}
