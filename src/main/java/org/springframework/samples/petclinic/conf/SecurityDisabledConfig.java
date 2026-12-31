package org.springframework.samples.petclinic.conf;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Spring Security WebFlux configuration permitting all requests when
 * {@code petclinic.security.enable=false}.
 */
@Configuration
@EnableWebFluxSecurity
@ConditionalOnProperty(name = "petclinic.security.enable", havingValue = "false", matchIfMissing = true)
public class SecurityDisabledConfig {

	private static final Logger LOGGER = LoggerFactory.getLogger(SecurityDisabledConfig.class);

	@Bean
	SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
		LOGGER.info("Authentication on API is disabled");
		return http
				.cors(Customizer.withDefaults())
				.csrf(ServerHttpSecurity.CsrfSpec::disable)
				.authorizeExchange(exchanges -> exchanges.anyExchange().permitAll())
				.build();
	}

}
