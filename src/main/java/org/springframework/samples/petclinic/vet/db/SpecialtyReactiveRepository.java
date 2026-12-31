package org.springframework.samples.petclinic.vet.db;

import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;

/**
 * Reactive Spring Data Cassandra repository for {@link SpecialtyEntity}.
 */
public interface SpecialtyReactiveRepository extends ReactiveCassandraRepository<SpecialtyEntity, Integer> {

}
