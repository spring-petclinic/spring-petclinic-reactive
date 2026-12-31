package org.springframework.samples.petclinic.visit.db;

import org.springframework.data.cassandra.repository.AllowFiltering;
import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Reactive Spring Data Cassandra repository for {@link VisitEntity}.
 */
public interface VisitReactiveRepository extends ReactiveCassandraRepository<VisitEntity, VisitKey> {

	Flux<VisitEntity> findByIdPetId(Integer petId);

	@AllowFiltering
	Mono<VisitEntity> findByIdVisitId(Integer visitId);

}
