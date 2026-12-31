package org.springframework.samples.petclinic.owner.db;

import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;

import reactor.core.publisher.Flux;

/**
 * Reactive Spring Data Cassandra repository for {@link OwnerEntity}.
 */
public interface OwnerReactiveRepository extends ReactiveCassandraRepository<OwnerEntity, Integer> {

	Flux<OwnerEntity> findByLastName(String lastName);

}
