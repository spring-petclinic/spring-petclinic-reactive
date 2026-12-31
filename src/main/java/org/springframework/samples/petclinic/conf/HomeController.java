package org.springframework.samples.petclinic.conf;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Redirects the application root {@code /} to the Swagger UI documentation page.
 */
@Controller
public class HomeController {

	@GetMapping("/")
	public Mono<Void> redirectToSwaggerUi(ServerWebExchange exchange) {
		ServerHttpResponse response = exchange.getResponse();
		response.setStatusCode(HttpStatus.SEE_OTHER);
		response.getHeaders().setLocation(URI.create("/swagger-ui.html"));
		return response.setComplete();
	}

}
