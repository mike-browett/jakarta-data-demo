# jakarta-data-demo

An investigation: can **Jakarta Data** (1.0, Hibernate Data Repositories) carry the AixBOMS data stack, in place of
our own DAOs? The Hogwarts model of `jpa-dao-demo`, written by hand (no generator, no jspark): entities, repositories,
views, REST. One war, deployed to WildFly 40.

The verdict, point by point against our specifications: [EVALUATION.md](EVALUATION.md).

> **Branch `spike-dao`** (a spike, may be thrown away): the Jakarta Data repositories are replaced by home-grown
> DAOs in plain JPA, on the container's stateful `EntityManager`: JPQL named queries (checked at compile time),
> criteria for what is given at run time, and entity events (`EntityCreated`/`Updated`/`Deleted`/`Committed`)
> fired by the DAOs. No Hibernate API, no SPI. Same REST API.
> The findings: [EVALUATION.md, "Spike: home-grown DAOs"](EVALUATION.md#spike-home-grown-daos-branch-spike-dao).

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
| **DAOs** | One DAO per entity on the container's `EntityManager` (stateful: managed entities, lazy loading, dirty checking), in two layers: `dao.base.XxxDaoBase` (generated) and `dao.XxxDao` (ours: the hooks `beforeInsert`/`beforeUpdate`/`beforeDelete`, delete rules). The model-free part is `core.Dao`: `byId`, `find`, `page`, `insert`, `update` (optimistic locking against the client's `changeCount`), `delete`; every write flushes. |
| **Queries** | JPQL named queries (`@NamedQuery`) in a generated `entity.base.XxxQueries` per entity, with their names as constants (`WizardQueries.PROFESSORS_BY_SUBJECT`: F3 leads to the JPQL); `select new` for the records. JPA reads `@NamedQuery` only on an entity or a mapped superclass, so `XxxQueries` is a `@MappedSuperclass` without attributes between `XxxBase` and `DataObject`. Hibernate's annotation processor checks the queries at compile time (a mistake fails the build: `-Werror`). Criteria queries for what is given at run time (the order of a page, `byCategory`). Bulk `update` too. Strict JPQL: WildFly's compliance setting is left on. |
| **Paging** | Offset paging (`setFirstResult`/`setMaxResults` and a count query). Sorting from `?sort=name,-yearOfBirth`, checked against a list of allowed fields. |
| **Views** | Flat records filled by JPQL `select new`: run by the DAO of the view's first entity (`WizardDao.wizardOverview`, `SpellDao.spellBook`, `HouseDao.houseRoster`), their named queries in its `XxxQueries` (with a count query for a paged view), the records in `dao.views.dto`. |
| **Relations** | Described once with the static metamodel (`dao.base.HogwartsRelations`: `Relation.manyToMany(WizardSpell.class, WizardSpellBase_.wizard, WizardSpellBase_.spell)`, its `reverse()`, `Relation.oneToMany(Wizard.class, WizardBase_.house)`), read by one generic `core.RelationDao` in criteria queries: from the link, the target fetched with it. A relation row is the link's attributes and the target itself, as its own resource has it (`{level, favourite, acquiredOn, spell: {...}}`). `?include=spells` on a page of wizards, `?include=casters` on spells, `?include=members` on houses: one query per relation for the whole page. A page of 20 wizards with their spells = 4 statements (count, page, spells, houses), whatever the page size. One owner's relation, paged and sorted by the link's and the target's attributes: `GET /wizards/{id}/spells?sort=spell.name`, `/spells/{id}/casters`, `/houses/{id}/members` (2 statements). |
| **Behaviour** | "Before" handlers and delete rules in the DAOs (restrict → 409; a wizard's links are deleted one by one, so that their listeners run). **Validators** (`rules/`) run before an insert or update: all of them, the violations together → 422 (`violations`) and rollback. **Handlers** of `EntityCreated`/`EntityModified` (with the values before, read through the JPA metamodel)/`EntityDeleted` run in the transaction, or after the commit, synchronous or asynchronous, with the transaction's changes as keys (`Committed`; a JTA synchronization): e.g. a log when a wizard is renamed, a "welcome mail" to new wizards; `GET /api/committed` shows what committed. Both are registered by annotations (`@Validate`, `@OnCreated`...) or in code (`ListenerRegistree`), into one registry (`core.events.EntityListeners`), and fired by the DAOs (`core.events.EntityEvents`). Stale `changeCount` → 409. Bean Validation on inputs and entities → 400. |
| **Transactions** | One per request (`@Transactional` resources): one persistence context, so the JSON can navigate lazy relations; `hibernate.default_batch_fetch_size` loads them for a whole page in one query. |
| **REST** | JAX-RS under `/api`. `GET /api` lists the endpoints. |

## Prerequisites

* Java 21, WildFly 40 (the one of `jpa-dao-demo` will do: `jpa-dao-demo/wildfly-40.0.0.Final`).
* PostgreSQL and the datasource `java:jboss/datasources/DatastackDS` (set up by `jpa-dao-demo/wildfly/setup.sh`).
  The application uses its own schema, `jdata`, created on deployment.
* (On `main` only: WildFly's `jakarta-data` subsystem, `urn:wildfly:jakarta-data:community:1.0`. This branch does
  not use Jakarta Data.)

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

**Tests:** `postman/jakarta-data-demo.postman_collection.json` tests the DAOs through the API: paging and
sorting, relations of a page, finders, views, create/update with optimistic locking, the rules, the M:N
relation WizardSpell, a bulk update, the delete rules, the validators and handlers, the relations of one owner (58 requests, 114 assertions). Import it into Postman, or:

```
npx newman run postman/jakarta-data-demo.postman_collection.json
```

It runs again and again on the same deployment (new rows get a unique suffix and are deleted at the end).

`requests/hogwarts.http` has the requests (IntelliJ HTTP client, VS Code REST Client). With curl:

```
A=http://localhost:8080/jakarta-data-demo/api
curl "$A"                                                     # the endpoints
curl "$A/wizards?size=5&sort=-yearOfBirth&include=spells"      # a page with its relations
curl "$A/views/wizard-overview?name=%25potter%25"
curl "$A/views/house-roster"
```

Errors come as `{"status":409,"code":"staleChangeCount","message":"..."}`.

## Layout

```
src/main/java/com/aixpertsoft/jakartadata/core/
                the standard attributes of an object (DataObject), the DAO (Dao), paging and sorting (Paging),
                relations (Relation, RelationDao, Rows for ?include=), errors (RuleViolation, Conflict, NotFound) and their mapping to HTTP (Problem,
                Problems, Violations): no model in it
  events/       validators and handlers: the events (EntityCreated/Modified/Deleted, Committed), the annotations, the
                registry (EntityListeners, ListenerRegistree), and what runs them for the DAOs (EntityEvents)
src/main/java/com/aixpertsoft/hogwarts/
  entity/       the entities (ours), enums, the Wand record
    base/       XxxBase: the columns; XxxQueries: the named queries (generated)
  dao/          XxxDao (ours)
    base/       XxxDaoBase (generated): the methods of the named queries, the views
    views/
      dto/      the records the view queries fill (WizardOverviewViewRow, SpellBookViewRow, HouseRosterViewRow)
  rules/        validators and handlers: the rules, a log after commit, a welcome mail, the committed log
  rest/         JAX-RS resources
    dto/        the JSON of the API: XxxDTO (out), XxxRequests.Create / .Update (in)
  demo/         the demo data, loaded at startup
src/main/resources/META-INF/persistence.xml
```
