package org.springframework.samples.petclinic.utils;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.db.OwnerEntity;
import org.springframework.samples.petclinic.pet.Pet;
import org.springframework.samples.petclinic.pet.PetType;
import org.springframework.samples.petclinic.pet.db.PetEntity;
import org.springframework.samples.petclinic.pet.db.PetKey;
import org.springframework.samples.petclinic.pet.db.PetTypeEntity;
import org.springframework.samples.petclinic.vet.Vet;
import org.springframework.samples.petclinic.vet.VetSpecialty;
import org.springframework.samples.petclinic.vet.db.SpecialtyEntity;
import org.springframework.samples.petclinic.vet.db.VetEntity;
import org.springframework.samples.petclinic.visit.Visit;
import org.springframework.samples.petclinic.visit.db.VisitEntity;
import org.springframework.samples.petclinic.visit.db.VisitKey;

/**
 * Pure mapping utilities between Cassandra entities and REST DTOs.
 */
public final class MappingUtils {

	private MappingUtils() {
	}

	public static Owner mapEntityAsOwner(OwnerEntity entity) {
		Objects.requireNonNull(entity);
		return new Owner(
				entity.id(),
				entity.firstName(),
				entity.lastName(),
				entity.address(),
				entity.city(),
				entity.telephone(),
				List.of());
	}

	public static OwnerEntity mapOwnerAsEntity(Owner owner) {
		Objects.requireNonNull(owner);
		return new OwnerEntity(
				owner.id(),
				owner.firstName(),
				owner.lastName(),
				owner.address(),
				owner.city(),
				owner.telephone());
	}

	public static Pet mapEntityAsPet(PetEntity entity, Map<Integer, PetType> petTypesById) {
		Objects.requireNonNull(entity);
		PetType type = (entity.petTypeId() != null)
				? petTypesById.getOrDefault(entity.petTypeId(), new PetType(entity.petTypeId(), entity.petTypeName()))
				: new PetType(null, entity.petTypeName());
		return new Pet(
				entity.petId(),
				entity.name(),
				entity.birthDate(),
				type,
				entity.ownerId(),
				List.of());
	}

	public static PetEntity mapPetAsEntity(Pet pet) {
		Objects.requireNonNull(pet);
		Objects.requireNonNull(pet.ownerId(), "Pet ownerId must not be null");
		Objects.requireNonNull(pet.id(), "Pet id must not be null");
		Objects.requireNonNull(pet.type(), "Pet type must not be null");
		return new PetEntity(
				new PetKey(pet.ownerId(), pet.id()),
				pet.type().id(),
				pet.type().name(),
				pet.name(),
				pet.birthDate());
	}

	public static PetType mapEntityAsPetType(PetTypeEntity entity) {
		Objects.requireNonNull(entity);
		return new PetType(entity.id(), entity.name());
	}

	public static PetTypeEntity mapPetTypeAsEntity(PetType petType) {
		Objects.requireNonNull(petType);
		return new PetTypeEntity(petType.id(), petType.name());
	}

	public static Vet mapEntityAsVet(VetEntity entity, Map<Integer, VetSpecialty> specialtiesById) {
		Objects.requireNonNull(entity);
		List<VetSpecialty> specialties = entity.specialtyIds().stream()
				.map(specialtiesById::get)
				.filter(Objects::nonNull)
				.sorted(Comparator.comparing(VetSpecialty::name))
				.toList();
		return new Vet(entity.id(), entity.firstName(), entity.lastName(), specialties);
	}

	public static VetEntity mapVetAsEntity(Vet vet) {
		Objects.requireNonNull(vet);
		Set<Integer> specialtyIds = vet.specialties().stream()
				.map(VetSpecialty::id)
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());
		return new VetEntity(vet.id(), vet.firstName(), vet.lastName(), specialtyIds);
	}

	public static VetSpecialty mapEntityAsSpecialty(SpecialtyEntity entity) {
		Objects.requireNonNull(entity);
		return new VetSpecialty(entity.id(), entity.name());
	}

	public static SpecialtyEntity mapSpecialtyAsEntity(VetSpecialty specialty) {
		Objects.requireNonNull(specialty);
		return new SpecialtyEntity(specialty.id(), specialty.name());
	}

	public static Visit mapEntityAsVisit(VisitEntity entity) {
		Objects.requireNonNull(entity);
		return new Visit(
				entity.visitId(),
				entity.visitDate(),
				entity.description(),
				entity.petId());
	}

	public static VisitEntity mapVisitAsEntity(Visit visit) {
		Objects.requireNonNull(visit);
		Objects.requireNonNull(visit.petId(), "Visit petId must not be null");
		Objects.requireNonNull(visit.id(), "Visit id must not be null");
		return new VisitEntity(
				new VisitKey(visit.petId(), visit.id()),
				visit.date(),
				visit.description());
	}

}
