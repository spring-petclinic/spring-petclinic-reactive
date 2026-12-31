package org.springframework.samples.petclinic.conf;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.samples.petclinic.owner.db.OwnerEntity;
import org.springframework.samples.petclinic.owner.db.OwnerReactiveRepository;
import org.springframework.samples.petclinic.pet.db.PetEntity;
import org.springframework.samples.petclinic.pet.db.PetKey;
import org.springframework.samples.petclinic.pet.db.PetReactiveRepository;
import org.springframework.samples.petclinic.pet.db.PetTypeEntity;
import org.springframework.samples.petclinic.pet.db.PetTypeReactiveRepository;
import org.springframework.samples.petclinic.utils.IdGenerator;
import org.springframework.samples.petclinic.vet.db.SpecialtyEntity;
import org.springframework.samples.petclinic.vet.db.SpecialtyReactiveRepository;
import org.springframework.samples.petclinic.vet.db.VetEntity;
import org.springframework.samples.petclinic.vet.db.VetReactiveRepository;
import org.springframework.samples.petclinic.visit.db.VisitEntity;
import org.springframework.samples.petclinic.visit.db.VisitKey;
import org.springframework.samples.petclinic.visit.db.VisitReactiveRepository;
import org.springframework.stereotype.Component;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Seeds canonical PetClinic sample data when tables are empty and synchronizes
 * {@link IdGenerator} sequences with the highest existing IDs in Cassandra.
 */
@Component
@ConditionalOnProperty(name = "petclinic.cassandra.seed-data", havingValue = "true", matchIfMissing = true)
public class PetClinicDataInitializer implements ApplicationRunner {

	private static final Logger LOGGER = LoggerFactory.getLogger(PetClinicDataInitializer.class);

	private final PetTypeReactiveRepository petTypeRepository;

	private final SpecialtyReactiveRepository specialtyRepository;

	private final VetReactiveRepository vetRepository;

	private final OwnerReactiveRepository ownerRepository;

	private final PetReactiveRepository petRepository;

	private final VisitReactiveRepository visitRepository;

	private final IdGenerator idGenerator;

	public PetClinicDataInitializer(
			PetTypeReactiveRepository petTypeRepository,
			SpecialtyReactiveRepository specialtyRepository,
			VetReactiveRepository vetRepository,
			OwnerReactiveRepository ownerRepository,
			PetReactiveRepository petRepository,
			VisitReactiveRepository visitRepository,
			IdGenerator idGenerator) {
		this.petTypeRepository = petTypeRepository;
		this.specialtyRepository = specialtyRepository;
		this.vetRepository = vetRepository;
		this.ownerRepository = ownerRepository;
		this.petRepository = petRepository;
		this.visitRepository = visitRepository;
		this.idGenerator = idGenerator;
	}

	@Override
	public void run(ApplicationArguments args) {
		seedIfEmpty().then(syncSequences()).block();
	}

	private Mono<Void> seedIfEmpty() {
		return Mono.when(
				seedPetTypes(),
				seedSpecialties(),
				seedVets(),
				seedOwners(),
				seedPets(),
				seedVisits());
	}

	private Mono<Void> seedPetTypes() {
		return this.petTypeRepository.findAll().take(1).hasElements().flatMap(hasData -> {
			if (hasData) {
				return Mono.empty();
			}
			LOGGER.info("Seeding default pet types");
			List<PetTypeEntity> types = List.of(
					new PetTypeEntity(1, "cat"),
					new PetTypeEntity(2, "dog"),
					new PetTypeEntity(3, "lizard"),
					new PetTypeEntity(4, "snake"),
					new PetTypeEntity(5, "bird"),
					new PetTypeEntity(6, "hamster"));
			return this.petTypeRepository.saveAll(types).then();
		});
	}

	private Mono<Void> seedSpecialties() {
		return this.specialtyRepository.findAll().take(1).hasElements().flatMap(hasData -> {
			if (hasData) {
				return Mono.empty();
			}
			LOGGER.info("Seeding default vet specialties");
			List<SpecialtyEntity> specialties = List.of(
					new SpecialtyEntity(1, "radiology"),
					new SpecialtyEntity(2, "surgery"),
					new SpecialtyEntity(3, "dentistry"));
			return this.specialtyRepository.saveAll(specialties).then();
		});
	}

	private Mono<Void> seedVets() {
		return this.vetRepository.findAll().take(1).hasElements().flatMap(hasData -> {
			if (hasData) {
				return Mono.empty();
			}
			LOGGER.info("Seeding default veterinarians");
			List<VetEntity> vets = List.of(
					new VetEntity(1, "James", "Carter", Set.of()),
					new VetEntity(2, "Helen", "Leary", Set.of(1)),
					new VetEntity(3, "Linda", "Douglas", Set.of(2, 3)),
					new VetEntity(4, "Rafael", "Ortega", Set.of(2)),
					new VetEntity(5, "Henry", "Stevens", Set.of(1)),
					new VetEntity(6, "Sharon", "Jenkins", Set.of()));
			return this.vetRepository.saveAll(vets).then();
		});
	}

	private Mono<Void> seedOwners() {
		return this.ownerRepository.findAll().take(1).hasElements().flatMap(hasData -> {
			if (hasData) {
				return Mono.empty();
			}
			LOGGER.info("Seeding default owners");
			List<OwnerEntity> owners = List.of(
					new OwnerEntity(1, "George", "Franklin", "110 W. Liberty St.", "Madison", "6085551023"),
					new OwnerEntity(2, "Betty", "Davis", "638 Cardinal Ave.", "Sun Prairie", "6085551749"),
					new OwnerEntity(3, "Eduardo", "Rodriquez", "2693 Commerce St.", "McFarland", "6085558763"),
					new OwnerEntity(4, "Harold", "Davis", "563 Friendly St.", "Windsor", "6085553198"),
					new OwnerEntity(5, "Peter", "McTavish", "2387 S. Fair Way", "Madison", "6085552765"),
					new OwnerEntity(6, "Jean", "Coleman", "105 N. Lake St.", "Monona", "6085552654"),
					new OwnerEntity(7, "Jeff", "Black", "1450 Oak Blvd.", "Monona", "6085555387"),
					new OwnerEntity(8, "Maria", "Escobito", "345 Maple St.", "Madison", "6085557683"),
					new OwnerEntity(9, "David", "Schroeder", "2749 Blackhawk Trail", "Madison", "6085559435"),
					new OwnerEntity(10, "Carlos", "Estaban", "2335 Independence La.", "Waunakee", "6085555487"));
			return this.ownerRepository.saveAll(owners).then();
		});
	}

	private Mono<Void> seedPets() {
		return this.petRepository.findAll().take(1).hasElements().flatMap(hasData -> {
			if (hasData) {
				return Mono.empty();
			}
			LOGGER.info("Seeding default pets");
			List<PetEntity> pets = List.of(
					new PetEntity(new PetKey(1, 1), 1, "cat", "Leo", LocalDate.of(2010, 9, 7)),
					new PetEntity(new PetKey(2, 2), 6, "hamster", "Basil", LocalDate.of(2012, 8, 6)),
					new PetEntity(new PetKey(3, 3), 2, "dog", "Rosy", LocalDate.of(2011, 4, 17)),
					new PetEntity(new PetKey(3, 4), 2, "dog", "Jewel", LocalDate.of(2010, 3, 7)),
					new PetEntity(new PetKey(4, 5), 3, "lizard", "Iggy", LocalDate.of(2010, 11, 30)),
					new PetEntity(new PetKey(5, 6), 4, "snake", "George", LocalDate.of(2010, 1, 20)),
					new PetEntity(new PetKey(6, 7), 1, "cat", "Samantha", LocalDate.of(2012, 9, 4)),
					new PetEntity(new PetKey(6, 8), 1, "cat", "Max", LocalDate.of(2012, 9, 4)),
					new PetEntity(new PetKey(7, 9), 5, "bird", "Lucky", LocalDate.of(2011, 8, 6)),
					new PetEntity(new PetKey(8, 10), 2, "dog", "Mulligan", LocalDate.of(2007, 2, 24)),
					new PetEntity(new PetKey(9, 11), 5, "bird", "Freddy", LocalDate.of(2010, 3, 9)),
					new PetEntity(new PetKey(10, 12), 2, "dog", "Lucky", LocalDate.of(2010, 6, 24)),
					new PetEntity(new PetKey(10, 13), 1, "cat", "Sly", LocalDate.of(2012, 6, 8)));
			return this.petRepository.saveAll(pets).then();
		});
	}

	private Mono<Void> seedVisits() {
		return this.visitRepository.findAll().take(1).hasElements().flatMap(hasData -> {
			if (hasData) {
				return Mono.empty();
			}
			LOGGER.info("Seeding default visits");
			List<VisitEntity> visits = List.of(
					new VisitEntity(new VisitKey(7, 1), LocalDate.of(2013, 1, 1), "rabies shot"),
					new VisitEntity(new VisitKey(8, 2), LocalDate.of(2013, 1, 2), "rabies shot"),
					new VisitEntity(new VisitKey(8, 3), LocalDate.of(2013, 1, 3), "neutered"),
					new VisitEntity(new VisitKey(7, 4), LocalDate.of(2013, 1, 4), "spayed"));
			return this.visitRepository.saveAll(visits).then();
		});
	}

	private Mono<Void> syncSequences() {
		return Mono.when(
				maxId(this.petTypeRepository.findAll().map(PetTypeEntity::id)).doOnNext(this.idGenerator::syncPetTypeMaxId),
				maxId(this.specialtyRepository.findAll().map(SpecialtyEntity::id)).doOnNext(this.idGenerator::syncSpecialtyMaxId),
				maxId(this.vetRepository.findAll().map(VetEntity::id)).doOnNext(this.idGenerator::syncVetMaxId),
				maxId(this.ownerRepository.findAll().map(OwnerEntity::id)).doOnNext(this.idGenerator::syncOwnerMaxId),
				maxId(this.petRepository.findAll().map(PetEntity::petId)).doOnNext(this.idGenerator::syncPetMaxId),
				maxId(this.visitRepository.findAll().map(VisitEntity::visitId)).doOnNext(this.idGenerator::syncVisitMaxId));
	}

	private static Mono<Integer> maxId(Flux<Integer> ids) {
		return ids.reduce(0, Math::max);
	}

}
