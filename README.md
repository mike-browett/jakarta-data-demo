# jakarta-data-demo

An investigation: can **Jakarta Data** (1.0, Hibernate Data Repositories) carry the AixBOMS data stack, in place of
our own DAOs? The Hogwarts model of `jpa-dao-demo`, written by hand (no generator, no jspark): entities, repositories,
views, REST. One war, deployed to WildFly 40.

The verdict, point by point against our specifications: [EVALUATION.md](EVALUATION.md).

## The model

A reduced Hogwarts: `House`, `Wizard`, `Professor` (a wizard), `Spell`.

* House 1:N Wizard (`Wizard.house`; a house with members is not deleted).
* Wizard M:N Spell, through the entity `WizardSpell` with the relation's own fields: `level` (1..9), `favourite`,
  `acquiredOn` (today when not given, not in the future). A wizard's links go with the wizard; a spell somebody knows is
  not deleted.

## What it shows

| | |
|---|---|
| **Entities, generation gap** | `entity.base.XxxBase` (`@MappedSuperclass`, what a generator would write) and `entity.Xxx extends XxxBase` (`@Entity`, ours). The standard attributes are in `core.DataObject`, which every `XxxBase` extends: the primary key `objNr` (sequence `<table>_seq`, allocation 50, declared on `XxxBase`), the API key `id` (UUID), the version `changeCount`, `creationDate` and `modificationDate`. Inheritance: `Professor extends Wizard` (one table, discriminator `type`). JSON columns: `Wand` (a record) and `trunk` (free extra fields). |
| **Repositories** | One `CrudRepository` per entity, also in two layers: `XxxRepositoryBase` (generated) and `@Repository XxxRepository extends XxxRepositoryBase` (ours, for hand-written queries). Hibernate writes the implementations at compile time (`build/generated/sources/annotationProcessor/.../XxxRepository_.java`): look at them. |
| **Queries** | `@Find` (by parameter names), `@Query` (JDQL/HQL), `@OrderBy`, `Order`/`Sort` at run time, `@Delete`, bulk `update`. |
| **Paging** | Offset paging (`Page`, with or without the total) and cursor paging (`CursoredPage`, `/api/wizards/cursor`). Sorting from `?sort=name,-yearOfBirth`, checked against a list of allowed fields. |
| **Views** | Flat records filled by `@Query` (`select new` is implicit): `repository.views.HogwartsViews` (a repository without an entity), its records in `repository.views.dto`. |
| **Relations of a page of parents** | `?include=spells` on a page of wizards, `?include=casters` on spells, `?include=members` on houses: one query per relation for the whole page (`where ws.wizard.id in :wizardIds`), grouped by parent in Java. A page of wizards with their spells = 3 statements (count, page, spells), whatever the page size. |
| **Behaviour** | Handlers, validations and delete rules in `@Transactional` services (`service/`): rule violations → 422, delete restrictions → 409, stale `changeCount` → 409. Bean Validation on inputs and entities → 400. |
| **REST** | JAX-RS under `/api`. `GET /api` lists the endpoints. |

## Prerequisites

* Java 21, WildFly 40 (the one of `jpa-dao-demo` will do: `jpa-dao-demo/wildfly-40.0.0.Final`).
* PostgreSQL and the datasource `java:jboss/datasources/DatastackDS` (set up by `jpa-dao-demo/wildfly/setup.sh`).
  The application uses its own schema, `jdata`, created on deployment.
* WildFly's `jakarta-data` subsystem (`urn:wildfly:jakarta-data:community:1.0`). WildFly 40's `standalone.xml` has it,
  at *community* stability, the default level of WildFly (not of JBoss EAP).

## Build and deploy

```
./gradlew build                                        # the war: build/libs/jakarta-data-demo.war
./gradlew deploy -PwildflyHome=/path/to/wildfly        # or set WILDFLY_HOME (or wildflyHome in gradle.properties)
./gradlew undeploy
```

On every deployment the schema `jdata` is dropped and created again (`drop-and-create` in `persistence.xml`; Liquibase
comes in a second step) and the demo data is loaded (`demo/DemoData`: 4 houses, 4 professors, 126 students, 10 spells,
11 spells known).

## Try it

**Tests:** `postman/jakarta-data-demo.postman_collection.json` tests the repositories through the API: paging and
sorting, cursor, relations of a page, finders, views, create/update with optimistic locking, the rules, the M:N
relation WizardSpell, a bulk update, the delete rules (42 requests, 87 assertions). Import it into Postman, or:

```
npx newman run postman/jakarta-data-demo.postman_collection.json
```

It runs again and again on the same deployment (new rows get a unique suffix and are deleted at the end).

`requests/hogwarts.http` has the requests (IntelliJ HTTP client, VS Code REST Client). With curl:

```
A=http://localhost:8080/jakarta-data-demo/api
curl "$A"                                                     # the endpoints
curl "$A/wizards?size=5&sort=-yearOfBirth&include=spells"      # a page with its relations
curl "$A/wizards/cursor?size=3"                               # cursor paging: then ?after=<next>
curl "$A/views/wizard-overview?name=%25potter%25"
curl "$A/views/house-roster"
```

Errors come as `{"status":409,"code":"staleChangeCount","message":"..."}`.

## Layout

```
src/main/java/com/aixpertsoft/jakartadata/core/
                the standard attributes of an object (DataObject), paging and sorting (Paging), relations of a page (Rows), errors (RuleViolation, Conflict,
                NotFound) and their mapping to HTTP (Problem, Problems, Violations): no model in it
src/main/java/com/aixpertsoft/hogwarts/
  entity/       the entities (ours), enums, the Wand record
    base/       XxxBase: the columns (generated)
  repository/
    entity/     XxxRepository (ours)
      base/     XxxRepositoryBase (generated)
    views/      HogwartsViews (the views)
      dto/      the records the queries fill: views (WizardOverviewViewRow, SpellBookViewRow, HouseRosterViewRow) and the
                relations read for many parents (MemberRelationViewRow, KnownSpellRelationViewRow, CasterRelationViewRow)
  service/      behaviour: rules, handlers, delete rules
  rest/         JAX-RS resources
    dto/        the JSON of the API: XxxDTO (out), XxxRequests.Create / .Update (in)
  demo/         the demo data, loaded at startup
src/main/resources/META-INF/persistence.xml
```
