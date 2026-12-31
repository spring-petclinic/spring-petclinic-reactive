package org.springframework.samples.petclinic.vet;

import java.util.Comparator;
import java.util.Map;

import org.springframework.samples.petclinic.utils.IdGenerator;
import org.springframework.samples.petclinic.utils.MappingUtils;
import org.springframework.samples.petclinic.vet.db.SpecialtyEntity;
import org.springframework.samples.petclinic.vet.db.SpecialtyReactiveRepository;
import org.springframework.samples.petclinic.vet.db.VetEntity;
import org.springframework.samples.petclinic.vet.db.VetReactiveRepository;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Reactive business service for Veterinarians and Specialties.
 */
@Service
public class VetReactiveServices {

	private final VetReactiveRepository vetRepository;

	private final SpecialtyReactiveRepository specialtyRepository;

	private final IdGenerator idGenerator;

	public VetReactiveServices(
			VetReactiveRepository vetRepository,
			SpecialtyReactiveRepository specialtyRepository,
			IdGenerator idGenerator) {
		this.vetRepository = vetRepository;
		this.specialtyRepository = specialtyRepository;
		this.idGenerator = idGenerator;
	}

	// --- Vets ---

	public Flux<Vet> findAllVets() {
		return loadSpecialtiesMap()
				.flatMapMany(specialties -> this.vetRepository.findAll()
						.sort(Comparator.comparing(VetEntity::id))
						.map(entity -> MappingUtils.mapEntityAsVet(entity, specialties)));
	}

	public Mono<Vet> findVetById(Integer vetId) {
		return this.vetRepository.findById(vetId)
				.zipWith(loadSpecialtiesMap())
				.map(tuple -> MappingUtils.mapEntityAsVet(tuple.getT1(), tuple.getT2()));
	}

	public Mono<Vet> createVet(Vet vet) {
		int id = (vet.id() != null) ? vet.id() : this.idGenerator.nextVetId();
		Vet toSave = vet.withId(id);
		return this.vetRepository.save(MappingUtils.mapVetAsEntity(toSave))
				.zipWith(loadSpecialtiesMap())
				.map(tuple -> MappingUtils.mapEntityAsVet(tuple.getT1(), tuple.getT2()));
	}

	public Mono<Vet> updateVet(Integer vetId, Vet vet) {
		Vet toSave = vet.withId(vetId);
		return this.vetRepository.save(MappingUtils.mapVetAsEntity(toSave))
				.zipWith(loadSpecialtiesMap())
				.map(tuple -> MappingUtils.mapEntityAsVet(tuple.getT1(), tuple.getT2()));
	}

	public Mono<Void> deleteVetById(Integer vetId) {
		return this.vetRepository.deleteById(vetId);
	}

	// --- Specialties ---

	public Flux<VetSpecialty> findAllSpecialties() {
		return this.specialtyRepository.findAll()
				.sort(Comparator.comparing(SpecialtyEntity::id))
				.map(MappingUtils::mapEntityAsSpecialty);
	}

	public Mono<VetSpecialty> findSpecialtyById(Integer specialtyId) {
		return this.specialtyRepository.findById(specialtyId)
				.map(MappingUtils::mapEntityAsSpecialty);
	}

	public Mono<VetSpecialty> createSpecialty(VetSpecialty specialty) {
		int id = (specialty.id() != null) ? specialty.id() : this.idGenerator.nextSpecialtyId();
		VetSpecialty toSave = specialty.withId(id);
		return this.specialtyRepository.save(MappingUtils.mapSpecialtyAsEntity(toSave))
				.map(MappingUtils::mapEntityAsSpecialty);
	}

	public Mono<VetSpecialty> updateSpecialty(Integer specialtyId, VetSpecialty specialty) {
		VetSpecialty toSave = specialty.withId(specialtyId);
		return this.specialtyRepository.save(MappingUtils.mapSpecialtyAsEntity(toSave))
				.map(MappingUtils::mapEntityAsSpecialty);
	}

	public Mono<Void> deleteSpecialty(Integer specialtyId) {
		return this.specialtyRepository.deleteById(specialtyId);
	}

	private Mono<Map<Integer, VetSpecialty>> loadSpecialtiesMap() {
		return this.specialtyRepository.findAll()
				.map(MappingUtils::mapEntityAsSpecialty)
				.collectMap(VetSpecialty::id);
	}

}
