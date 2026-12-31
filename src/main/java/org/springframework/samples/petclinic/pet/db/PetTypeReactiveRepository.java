package org.springframework.samples.petclinic.pet.db;

import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;

/**
 * Reactive Spring Data Cassandra repository for {@link PetTypeEntity}.
 */
public interface PetTypeReactiveRepository extends ReactiveCassandraRepository<PetTypeEntity, Integer> {

}
