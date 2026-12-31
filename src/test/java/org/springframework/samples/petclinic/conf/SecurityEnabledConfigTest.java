package org.springframework.samples.petclinic.conf;

import static org.mockito.BDDMockito.given;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.samples.petclinic.vet.Vet;
import org.springframework.samples.petclinic.vet.VetReactiveController;
import org.springframework.samples.petclinic.vet.VetReactiveServices;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import reactor.core.publisher.Flux;

@WebFluxTest(controllers = { VetReactiveController.class, HomeController.class })
@Import({ SecurityEnabledConfig.class, WebFluxConfig.class })
@TestPropertySource(properties = {
		"petclinic.security.enable=true",
		"management.tracing.enabled=false"
})
class SecurityEnabledConfigTest {

	@MockitoBean
	private VetReactiveServices vetServices;

	@Autowired
	private WebTestClient webClient;

	@Test
	void shouldRejectUnauthenticatedApiRequests() {
		this.webClient.get()
				.uri("/petclinic/api/vets")
				.exchange()
				.expectStatus().isUnauthorized();
	}

	@Test
	void shouldAllowAuthenticatedApiRequestsWithBasicAuth() {
		given(this.vetServices.findAllVets()).willReturn(Flux.just(new Vet(1, "James", "Carter", List.of())));
		String basicAuth = "Basic " + Base64.getEncoder().encodeToString("admin:admin".getBytes(StandardCharsets.UTF_8));

		this.webClient.get()
				.uri("/petclinic/api/vets")
				.header(HttpHeaders.AUTHORIZATION, basicAuth)
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].lastName").isEqualTo("Carter");
	}

	@Test
	void shouldKeepRootRedirectPublic() {
		this.webClient.get()
				.uri("/")
				.exchange()
				.expectStatus().isSeeOther()
				.expectHeader().valueEquals(HttpHeaders.LOCATION, "/swagger-ui.html");
	}

	@Test
	void shouldAllowUnauthenticatedCorsPreflightWhenSecurityEnabled() {
		this.webClient.options()
				.uri("http://localhost:9966/petclinic/api/vets")
				.header(HttpHeaders.ORIGIN, "http://localhost:4200")
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, HttpHeaders.AUTHORIZATION)
				.exchange()
				.expectStatus().isOk()
				.expectHeader().valueEquals(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200");
	}

}
