package org.springframework.samples.petclinic.conf;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Spring Security WebFlux configuration enforcing HTTP Basic authentication when
 * {@code petclinic.security.enable=true}.
 */
@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
@ConditionalOnProperty(name = "petclinic.security.enable", havingValue = "true")
public class SecurityEnabledConfig {

	private static final Logger LOGGER = LoggerFactory.getLogger(SecurityEnabledConfig.class);

	@Bean
	SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
		LOGGER.info("Authentication on APIs has been enabled");
		return http
				.cors(Customizer.withDefaults())
				.csrf(ServerHttpSecurity.CsrfSpec::disable)
				.authorizeExchange(exchanges -> exchanges
						.pathMatchers(
								"/",
								"/v3/api-docs/**",
								"/swagger-ui.html",
								"/swagger-ui/**",
								"/webjars/**",
								"/actuator/health/**")
						.permitAll()
						.anyExchange().authenticated())
				.httpBasic(Customizer.withDefaults())
				.formLogin(ServerHttpSecurity.FormLoginSpec::disable)
				.build();
	}

	/**
	 * Demo in-memory user store using {@code {noop}} passwords for development/showcase only.
	 */
	@Bean
	MapReactiveUserDetailsService userDetailsService() {
		UserDetails user = User.builder()
				.username("user")
				.password("{noop}user")
				.roles("USER")
				.build();
		UserDetails admin = User.builder()
				.username("admin")
				.password("{noop}admin")
				.roles("ADMIN", "OWNER_ADMIN", "VET_ADMIN")
				.build();
		return new MapReactiveUserDetailsService(user, admin);
	}

}
