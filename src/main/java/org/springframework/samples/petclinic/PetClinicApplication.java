package org.springframework.samples.petclinic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring PetClinic Reactive Application.
 * <ul>
 *   <li>Java 21 &amp; Spring Boot 4</li>
 *   <li>Spring WebFlux reactive REST API</li>
 *   <li>Spring Data Cassandra Reactive</li>
 *   <li>SpringDoc OpenAPI 3 / Swagger UI</li>
 * </ul>
 */
@SpringBootApplication
public class PetClinicApplication {

	public static void main(String[] args) {
		SpringApplication.run(PetClinicApplication.class, args);
	}

}
