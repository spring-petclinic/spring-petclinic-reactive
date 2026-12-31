package org.springframework.samples.petclinic.vet.db;

import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;

/**
 * Reactive Spring Data Cassandra repository for {@link VetEntity}.
 */
public interface VetReactiveRepository extends ReactiveCassandraRepository<VetEntity, Integer> {

}
