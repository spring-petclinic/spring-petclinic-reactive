package org.springframework.samples.petclinic.pet;

import java.util.Comparator;
import java.util.Map;

import org.springframework.samples.petclinic.pet.db.PetEntity;
import org.springframework.samples.petclinic.pet.db.PetReactiveRepository;
import org.springframework.samples.petclinic.pet.db.PetTypeEntity;
import org.springframework.samples.petclinic.pet.db.PetTypeReactiveRepository;
import org.springframework.samples.petclinic.utils.IdGenerator;
import org.springframework.samples.petclinic.utils.MappingUtils;
import org.springframework.samples.petclinic.visit.Visit;
import org.springframework.samples.petclinic.visit.db.VisitReactiveRepository;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Reactive business service for Pets and PetTypes.
 */
@Service
public class PetReactiveServices {

	private final PetReactiveRepository petRepository;

	private final PetTypeReactiveRepository petTypeRepository;

	private final VisitReactiveRepository visitRepository;

	private final IdGenerator idGenerator;

	public PetReactiveServices(
			PetReactiveRepository petRepository,
			PetTypeReactiveRepository petTypeRepository,
			VisitReactiveRepository visitRepository,
			IdGenerator idGenerator) {
		this.petRepository = petRepository;
		this.petTypeRepository = petTypeRepository;
		this.visitRepository = visitRepository;
		this.idGenerator = idGenerator;
	}

	// --- Pets ---

	public Flux<Pet> findAllPets() {
		return loadPetTypesMap()
				.flatMapMany(petTypes -> this.petRepository.findAll()
						.sort(Comparator.comparing(PetEntity::petId))
						.map(entity -> MappingUtils.mapEntityAsPet(entity, petTypes))
						.concatMap(this::populateVisits));
	}

	public Mono<Pet> findPetById(Integer petId) {
		return this.petRepository.findByIdPetId(petId)
				.zipWith(loadPetTypesMap())
				.map(tuple -> MappingUtils.mapEntityAsPet(tuple.getT1(), tuple.getT2()))
				.flatMap(this::populateVisits);
	}

	public Mono<Pet> createPet(Pet pet) {
		int id = (pet.id() != null) ? pet.id() : this.idGenerator.nextPetId();
		Pet toSave = pet.withId(id);
		return resolvePetType(toSave)
				.flatMap(resolved -> this.petRepository.save(MappingUtils.mapPetAsEntity(resolved)))
				.zipWith(loadPetTypesMap())
				.map(tuple -> MappingUtils.mapEntityAsPet(tuple.getT1(), tuple.getT2()));
	}

	public Mono<Pet> updatePet(Integer petId, Pet pet) {
		Mono<Integer> ownerIdMono = (pet.ownerId() != null)
				? Mono.just(pet.ownerId())
				: this.petRepository.findByIdPetId(petId).map(PetEntity::ownerId);

		return ownerIdMono
				.map(ownerId -> pet.withId(petId).withOwnerId(ownerId))
				.flatMap(this::resolvePetType)
				.flatMap(resolved -> this.petRepository.save(MappingUtils.mapPetAsEntity(resolved)))
				.zipWith(loadPetTypesMap())
				.map(tuple -> MappingUtils.mapEntityAsPet(tuple.getT1(), tuple.getT2()))
				.flatMap(this::populateVisits);
	}

	public Mono<Void> deletePetById(Integer petId) {
		return this.petRepository.findByIdPetId(petId)
				.flatMap(entity -> this.visitRepository.findByIdPetId(petId)
						.flatMap(this.visitRepository::delete)
						.then(this.petRepository.delete(entity)));
	}

	// --- PetTypes ---

	public Flux<PetType> findAllPetTypes() {
		return this.petTypeRepository.findAll()
				.sort(Comparator.comparing(PetTypeEntity::id))
				.map(MappingUtils::mapEntityAsPetType);
	}

	public Mono<PetType> findPetTypeById(Integer petTypeId) {
		return this.petTypeRepository.findById(petTypeId)
				.map(MappingUtils::mapEntityAsPetType);
	}

	public Mono<PetType> createPetType(PetType petType) {
		int id = (petType.id() != null) ? petType.id() : this.idGenerator.nextPetTypeId();
		PetType toSave = petType.withId(id);
		return this.petTypeRepository.save(MappingUtils.mapPetTypeAsEntity(toSave))
				.map(MappingUtils::mapEntityAsPetType);
	}

	public Mono<PetType> updatePetType(Integer petTypeId, PetType petType) {
		PetType toSave = petType.withId(petTypeId);
		return this.petTypeRepository.save(MappingUtils.mapPetTypeAsEntity(toSave))
				.map(MappingUtils::mapEntityAsPetType);
	}

	public Mono<Void> deletePetType(Integer petTypeId) {
		return this.petTypeRepository.deleteById(petTypeId);
	}

	private Mono<Pet> resolvePetType(Pet pet) {
		if (pet.type() == null || pet.type().id() == null) {
			return Mono.just(pet);
		}
		return this.petTypeRepository.findById(pet.type().id())
				.map(MappingUtils::mapEntityAsPetType)
				.map(type -> new Pet(pet.id(), pet.name(), pet.birthDate(), type, pet.ownerId(), pet.visits()))
				.defaultIfEmpty(pet);
	}

	private Mono<Map<Integer, PetType>> loadPetTypesMap() {
		return this.petTypeRepository.findAll()
				.map(MappingUtils::mapEntityAsPetType)
				.collectMap(PetType::id);
	}

	private Mono<Pet> populateVisits(Pet pet) {
		return this.visitRepository.findByIdPetId(pet.id())
				.map(MappingUtils::mapEntityAsVisit)
				.sort(Comparator.comparing(Visit::id))
				.collectList()
				.map(pet::withVisits);
	}

}
