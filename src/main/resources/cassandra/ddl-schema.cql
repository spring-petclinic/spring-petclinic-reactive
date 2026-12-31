-- Reference CQL schema (also created automatically by Spring Data Cassandra with schema-action: create-if-not-exists)

CREATE KEYSPACE IF NOT EXISTS spring_petclinic
  WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};

USE spring_petclinic;

CREATE TABLE IF NOT EXISTS petclinic_pet_type (
  id   int PRIMARY KEY,
  name text
);

CREATE TABLE IF NOT EXISTS petclinic_specialty (
  id   int PRIMARY KEY,
  name text
);

CREATE TABLE IF NOT EXISTS petclinic_vet (
  id            int PRIMARY KEY,
  first_name    text,
  last_name     text,
  specialty_ids set<int>
);

CREATE INDEX IF NOT EXISTS petclinic_idx_vetname ON petclinic_vet (last_name);

CREATE TABLE IF NOT EXISTS petclinic_owner (
  id         int PRIMARY KEY,
  first_name text,
  last_name  text,
  address    text,
  city       text,
  telephone  text
);

CREATE INDEX IF NOT EXISTS petclinic_idx_ownername ON petclinic_owner (last_name);

CREATE TABLE IF NOT EXISTS petclinic_pet_by_owner (
  owner_id      int,
  pet_id        int,
  pet_type_id   int,
  pet_type_name text,
  name          text,
  birth_date    date,
  PRIMARY KEY ((owner_id), pet_id)
);

CREATE INDEX IF NOT EXISTS petclinic_idx_petid ON petclinic_pet_by_owner (pet_id);

CREATE TABLE IF NOT EXISTS petclinic_visit_by_pet (
  pet_id      int,
  visit_id    int,
  visit_date  date,
  description text,
  PRIMARY KEY ((pet_id), visit_id)
);

CREATE INDEX IF NOT EXISTS petclinic_idx_visitid ON petclinic_visit_by_pet (visit_id);
