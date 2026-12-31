package org.springframework.samples.petclinic.pet.db;

import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Reactive Spring Data Cassandra repository for {@link PetEntity}.
 */
public interface PetReactiveRepository extends ReactiveCassandraRepository<PetEntity, PetKey> {

	Flux<PetEntity> findByIdOwnerId(Integer ownerId);

	Mono<PetEntity> findByIdPetId(Integer petId);

}
