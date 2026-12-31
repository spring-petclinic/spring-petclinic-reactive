package org.springframework.samples.petclinic.conf;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * SpringDoc OpenAPI 3 configuration for the reactive REST API.
 */
@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI petClinicOpenAPI(@Value("${petclinic.security.enable:false}") boolean securityEnabled) {
		OpenAPI openAPI = new OpenAPI()
				.info(new Info()
						.title(securityEnabled
								? "Spring PetClinic Reactive API (Secured)"
								: "Spring PetClinic Reactive API")
						.description("Reactive REST implementation of Spring PetClinic using Spring WebFlux and Spring Data Cassandra Reactive")
						.version("4.0.0-SNAPSHOT")
						.license(new License()
								.name("Apache 2.0")
								.url("https://www.apache.org/licenses/LICENSE-2.0")));

		if (securityEnabled) {
			String schemeName = "basicAuth";
			openAPI.addSecurityItem(new SecurityRequirement().addList(schemeName))
					.components(new Components().addSecuritySchemes(schemeName,
							new SecurityScheme()
									.name(schemeName)
									.type(SecurityScheme.Type.HTTP)
									.scheme("basic")));
		}
		return openAPI;
	}

}
