package org.springframework.samples.petclinic.owner;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.samples.petclinic.owner.db.OwnerEntity;
import org.springframework.samples.petclinic.owner.db.OwnerReactiveRepository;
import org.springframework.samples.petclinic.pet.Pet;
import org.springframework.samples.petclinic.pet.PetType;
import org.springframework.samples.petclinic.pet.db.PetEntity;
import org.springframework.samples.petclinic.pet.db.PetReactiveRepository;
import org.springframework.samples.petclinic.pet.db.PetTypeReactiveRepository;
import org.springframework.samples.petclinic.utils.IdGenerator;
import org.springframework.samples.petclinic.utils.MappingUtils;
import org.springframework.samples.petclinic.visit.Visit;
import org.springframework.samples.petclinic.visit.db.VisitReactiveRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Reactive business service for Owners, composing pets and visits across Cassandra tables.
 */
@Service
public class OwnerReactiveServices {

	private final OwnerReactiveRepository ownerRepository;

	private final PetReactiveRepository petRepository;

	private final PetTypeReactiveRepository petTypeRepository;

	private final VisitReactiveRepository visitRepository;

	private final IdGenerator idGenerator;

	public OwnerReactiveServices(
			OwnerReactiveRepository ownerRepository,
			PetReactiveRepository petRepository,
			PetTypeReactiveRepository petTypeRepository,
			VisitReactiveRepository visitRepository,
			IdGenerator idGenerator) {
		this.ownerRepository = ownerRepository;
		this.petRepository = petRepository;
		this.petTypeRepository = petTypeRepository;
		this.visitRepository = visitRepository;
		this.idGenerator = idGenerator;
	}

	public Flux<Owner> findOwnersByName(String lastName) {
		if (!StringUtils.hasText(lastName)) {
			return findAllOwners();
		}
		String prefix = lastName.toLowerCase(Locale.ROOT);
		return loadPetTypesMap()
				.flatMapMany(petTypes -> this.ownerRepository.findAll()
						.filter(entity -> entity.lastName() != null
								&& entity.lastName().toLowerCase(Locale.ROOT).startsWith(prefix))
						.sort(Comparator.comparing(OwnerEntity::id))
						.concatMap(entity -> populateOwner(MappingUtils.mapEntityAsOwner(entity), petTypes)));
	}

	public Flux<Owner> findAllOwners() {
		return loadPetTypesMap()
				.flatMapMany(petTypes -> this.ownerRepository.findAll()
						.sort(Comparator.comparing(OwnerEntity::id))
						.concatMap(entity -> populateOwner(MappingUtils.mapEntityAsOwner(entity), petTypes)));
	}

	public Mono<Boolean> ownerExists(Integer ownerId) {
		return this.ownerRepository.existsById(ownerId);
	}

	public Mono<Owner> findOwnerById(Integer ownerId) {
		return this.ownerRepository.findById(ownerId)
				.map(MappingUtils::mapEntityAsOwner)
				.zipWith(loadPetTypesMap())
				.flatMap(tuple -> populateOwner(tuple.getT1(), tuple.getT2()));
	}

	public Mono<Owner> createOwner(Owner owner) {
		int id = (owner.id() != null) ? owner.id() : this.idGenerator.nextOwnerId();
		Owner toSave = owner.withId(id);
		return this.ownerRepository.save(MappingUtils.mapOwnerAsEntity(toSave))
				.map(MappingUtils::mapEntityAsOwner);
	}

	public Mono<Owner> updateOwner(Integer ownerId, Owner owner) {
		Owner toSave = owner.withId(ownerId);
		return this.ownerRepository.save(MappingUtils.mapOwnerAsEntity(toSave))
				.map(MappingUtils::mapEntityAsOwner)
				.zipWith(loadPetTypesMap())
				.flatMap(tuple -> populateOwner(tuple.getT1(), tuple.getT2()));
	}

	public Mono<Void> deleteOwner(Integer ownerId) {
		return this.petRepository.findByIdOwnerId(ownerId)
				.flatMap(pet -> this.visitRepository.findByIdPetId(pet.petId())
						.flatMap(this.visitRepository::delete)
						.then(this.petRepository.delete(pet)))
				.then(this.ownerRepository.deleteById(ownerId));
	}

	private Mono<Map<Integer, PetType>> loadPetTypesMap() {
		return this.petTypeRepository.findAll()
				.map(MappingUtils::mapEntityAsPetType)
				.collectMap(PetType::id);
	}

	private Mono<Owner> populateOwner(Owner owner, Map<Integer, PetType> petTypes) {
		return this.petRepository.findByIdOwnerId(owner.id())
				.sort(Comparator.comparing(PetEntity::petId))
				.map(entity -> MappingUtils.mapEntityAsPet(entity, petTypes))
				.concatMap(this::populateVisitsForPet)
				.collectList()
				.map(owner::withPets);
	}

	private Mono<Pet> populateVisitsForPet(Pet pet) {
		return this.visitRepository.findByIdPetId(pet.id())
				.map(MappingUtils::mapEntityAsVisit)
				.sort(Comparator.comparing(Visit::id))
				.collectList()
				.map(pet::withVisits);
	}

}
