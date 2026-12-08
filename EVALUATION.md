# Jakarta Data against our specifications

Status: 2026-12-08, Jakarta Data 1.0.1 with Hibernate 7.3.2 (Hibernate Data Repositories) on WildFly 40.
Each point of the `jpa-dao-demo` data stack: **yes** (Jakarta Data does it), **workaround** (it works, with code of
ours), **open** (not tried yet), **no**.

## Spike: home-grown DAOs (branch spike-dao)

The question: what if our own DAOs replace the repositories, and keep what Jakarta Data brings? Done on the branch
`spike-dao`, maybe to be thrown away. It is written in **plain JPA**, as `JpaDao` in `jpa-dao-demo`: no Hibernate API,
no SPI. Hibernate stays in the entities' mapping (JSON columns, timestamps) and as the annotation processor.

* `core.Dao<T>` on the container's `EntityManager` (stateful), with `XxxDaoBase` (generated) / `XxxDao` (ours).
* Queries:
  * JPQL named queries in a generated `XxxQueries` per entity (a `@MappedSuperclass` without attributes: JPA reads
    `@NamedQuery` only there or on an entity); records through `select new`. The views are methods of their first
    entity's DAO.
  * The annotation processor checks them at compile time: a mistake is a warning, and `-Werror` makes it fail the
    build. Their names are constants written next to them (`WizardQueries.PROFESSORS_BY_SUBJECT`), so F3 leads to
    the JPQL.
  * Criteria queries for what is given at run time.
* Relations: described once (`HogwartsRelations`: the link, its owner end, its target end, from the static
  metamodel; `reverse()` for the other end), read by one generic `RelationDao` in criteria queries, both directions,
  M:N and 1:N. No named query per relation any more, and no collection on the entities. A relation row is the
  link's attributes and the target object as its own resource has it, as in `jpa-dao-demo` (`WizardSpellDto`).
  `?include=` reads the relation of a whole page in one query; `/wizards/{id}/spells` pages one owner's, sorted by
  the link's and the target's attributes (`?sort=-favourite,spell.name`).
* The services are gone. "Before" handlers and delete rules are DAO hooks.
* Business logic in validators and handlers, fired by the DAO (`core.events`):
  * **Validators** run before an insert or an update is written. All of them run, and the violations come back
    together (422, `violations`). Their queries see the database before the write (flush mode COMMIT meanwhile).
  * **Handlers** of `EntityCreated`, `EntityModified` (with the values before) and `EntityDeleted`, in one of three
    phases: `IN_TRANSACTION` (right after the write, with the entity; an exception rolls back), `AFTER_COMMIT` and
    `AFTER_COMMIT_ASYNC` (a JTA synchronization; the handler gets the list of the transaction's changes as
    `Committed`: type, key, changes, no entity; one per entity, its modifications merged).
  * Registered two ways, into one registry (`EntityListeners`): annotations on bean methods (`@Validate`,
    `@OnCreated`, `@OnModified`, `@OnDeleted`, found at start-up), or code (`ListenerRegistree`, or
    `EntityListeners.get().on(Wizard.class)...` from anywhere).

The REST API is the same. The Postman collection is green: the 42 requests of `main`, plus 15 requests for the validators and
handlers and 3 for the relations (58 requests, 114 assertions).

| | Jakarta Data (`main`) | DAO (`spike-dao`) |
|---|---|---|
| Session | stateless | stateful, one persistence context per request (`@Transactional` resources) |
| Lazy loading | no: `join fetch` or a projection | yes. With `default_batch_fetch_size`, a page of 20 wizards with their houses is 3 statements (count, page, houses); professors are 2 |
| Dirty checking | no | yes, but only a write through the DAO fires events |
| Compile-checked queries | yes (`@Find`, `@Query`) | yes: JPQL named queries, checked by the processor |
| Dynamic order, criteria | `Order`, `Sort`, `@Find` parameters | criteria API |
| Paging | `Page`, `CursoredPage` | `setFirstResult`/`setMaxResults` + a count query; no cursor paging (dropped) |
| Where the behaviour is | services around the repositories: whoever calls a repository directly skips the rules | DAO hooks, validators and handlers: every write through a DAO runs them |
| Values before an update | kept by hand in the service | a snapshot through the JPA metamodel, taken only if a validator or handler wants it, as `Changes` |
| After the commit | nothing | handlers of the phase `AFTER_COMMIT(_ASYNC)`, from a JTA synchronization (`TransactionSynchronizationRegistry`), as `jpa-dao-demo` does; the changes of a transaction in one call |
| Asynchronous | — | `AFTER_COMMIT_ASYNC`: the managed executor (log of a rename, welcome mail, in `EE-ManagedExecutorService-default-Thread-n`) |
| Lines (without the view records) | repositories + services 501, core 290 | DAOs + rules 564 (with the new rules and the committed log), core 629, events 758 |

What the spike found:

1. **Plain JPA is enough.** Strict JPQL works too: WildFly's compliance setting is on, and
   `hibernate.jpa.compliance.query=false` is gone. JPQL needs `select`, `select new` with the record's full name, and
   a count query beside each paged query.
2. **Validators come before the entity's Bean Validation.** Hibernate validates the entity when it is flushed, after
   the validators. A professor without a subject is a 422 `subjectRequired` (the validator), not a 400 `invalid`
   (`@NotBlank` on `Professor.subject`). Bean Validation of the request (the JAX-RS input) still comes first.
3. **Validators see the database before the write.** The DAO sets the flush mode to COMMIT while they run, otherwise a
   query would flush the entity first. `maxFavourites` counts the favourites in the database, this link not among
   them yet: `>= 3`, and only when `favourite` is new or changed. In `insertAll`, the validators do not see the
   other entities of the same call.
4. **Only writes through the DAO fire events.** A setter on a managed entity is written by dirty checking but fires
   nothing. `DemoData` graduates Cedric with `update`, not a setter. Bulk statements (`makeHarder`) and the database's
   cascades fire nothing either. The DAO deletes a wizard's links one by one, so that their listeners run.
5. **The values before come from a snapshot.** The DAO reads the attributes through the JPA metamodel before and after
   the change, and only if a validator or a handler wants them. References are kept as the primary key (`PersistenceUnitUtil`).
6. **A rule on creation also checks the demo data.** "A new wizard is ENROLLED" refused the graduate Cedric:
   `DemoData` now creates him, then updates him.
7. **After commit is best effort.** The changes are kept in memory with the transaction. They are lost if the server
   stops. A failure is logged, and the change stays committed. A durable variant (JMS, or an outbox table) is for
   later, where nothing may be lost.
8. **After the commit, keys, not entities.** A handler gets `Committed` (type, API key, changes): the persistence
   context is closed, and an asynchronous handler runs in another thread. It reads what it needs again in a
   transaction of its own (`WelcomeMail`: `@Transactional`, the wizard's house loaded lazily there). The changes of
   a transaction come in one call: the demo data's 130 wizards are one "welcome mail" call.
9. **Annotations need nothing but CDI.** At start-up, the deployment's beans are searched for the annotations
    (`BeanManager.getBeans`), no CDI extension (no SPI). The method is called on the bean's contextual reference:
    injection and `@Transactional` work, a package-private method too. A wrong parameter type fails the deployment.
10. **Errors by SQL state.** A duplicate key is `23505`, standard JDBC. No Hibernate exception classes are used.

A first version used Hibernate's own APIs: `@HQL`/`@Find`, `SelectionSpecification`, and events from an `Integrator`
(the SPI, through `META-INF/services`). It worked, but:
* WildFly's injected EntityManager is not a Hibernate `Session`, and those APIs cast it;
* the APIs are incubating, and the SPI can change between versions.

The plain-JPA version replaced it.

Open point (later): ad hoc queries. Every query is a named query in `XxxQueries`, checked at build. A query
made at run time (built by a user, or written in a customer model) has no place yet: criteria from a description, or
`em.createQuery` checked when the model is loaded?

Verdict of the spike: the DAOs keep what Jakarta Data brings (compile-checked queries, paging) and add what the stack
needs and Jakarta Data cannot give: a stateful session, events with the values before, and after-commit listeners.
The cost is our own core (`Dao`, paging, the events: about 800 lines), as in `jpa-dao-demo`.

## Summary (Jakarta Data, `main`)

Jakarta Data covers the data access: CRUD, finders, JDQL/HQL queries, projections into records, offset and cursor
paging, sorting. The implementations are generated at compile time (readable Java, errors in the build, not at
deployment). Everything else our DAO does (handlers, validations, delete rules, defaults, filters from the client)
stays ours, in services. The repositories replace `JpaDao`'s queries, not its behaviour.

The relations of a page of parents work without one query per parent: `where x.owner.id in :ids` into a record,
grouped in Java. Measured: 20 wizards with two relations = 4 SQL statements (count, page, one per
relation); since the simplification to one relation (spells): 3.

Three things to know before going further:

1. **A repository is a stateless session.** No lazy loading, no dirty checking, no JPA cascades, no persistence
   context. A relation not fetched in the query cannot be read later: `@Find` on `Professor` left `house` a proxy and
   the REST mapping failed ("Could not initialize proxy - no session"). Every query that the caller navigates needs a
   `join fetch` or a projection. Updates are explicit (`update(entity)`), which suits our DAO model.
2. **Repositories are `@Dependent`**, each instance opens its own stateless session. Inject them into request-scoped
   beans (or `@Dependent`), never into `@ApplicationScoped` ones. Two repositories in one transaction share the JTA
   transaction, not a session.
3. **Dynamic filters are not in Jakarta Data 1.0.** Our `FilterCriteria` (filters from the client, translated to HQL)
   need Hibernate's own API (see Filters below). Jakarta Data 1.1 (Jakarta EE 12) brings dynamic restrictions.

## Point by point

### Model and generation

| Specification | | How |
|---|---|---|
| Generation gap (generated + hand-written) | yes | Entities: `@MappedSuperclass XxxBase` + `@Entity Xxx`. Repositories: `XxxRepositoryBase extends CrudRepository` (no annotation) + `@Repository XxxRepository extends XxxRepositoryBase`. Hand-written queries go in `XxxRepository`. |
| One jar per model, overlay merged into the base | yes | Not Jakarta Data's concern: the generator writes the merged entities and repositories, as today. |
| Binary compatibility (add, never change) | yes, to check | Repositories are interfaces: adding a method is compatible for callers. The `XxxRepository_` classes are generated, callers never name them. `compareJars` would see them as ordinary classes. |
| Attribute names passthrough (PascalCase) | open | The demo uses camelCase fields. `@Find` matches parameter names to fields (`byName(String name)`): a field `Name` needs a parameter `Name` or `@By("Name")`. To try. |
| Standard attributes in a base class | yes | `core.DataObject` (`@MappedSuperclass`): `objNr`, `id`, `changeCount`, `creationDate`, `modificationDate`. Each table keeps its own sequence: `@GeneratedValue` without a generator name in `DataObject`, an unnamed `@SequenceGenerator(sequenceName = "house_seq", allocationSize = 50)` on `HouseBase` (JPA 3.2). Checked: `house_seq`, `magical_person_seq`, `spell_seq`, `wizard_spell_seq`, each table numbered by its own. Limit: an object with another primary key or API key does not extend it. |
| Generated code | yes | `hibernate-processor` (annotation processor) writes `XxxRepository_` and the static metamodel (`_Xxx`, also `_XxxRepositoryBase`). Readable, checked at compile time: an invalid query breaks the build. |

### Keys and attributes

| Specification | | How |
|---|---|---|
| `ObjNr` primary key, sequence `<table>_seq`, allocation 50 | yes | Plain JPA. `CrudRepository<Xxx, Long>`. |
| API key `id` (alternate key) | yes | `@Find Optional<Xxx> byId(UUID id)`, `@Delete long removeById(@By("id") UUID id)`. The `CrudRepository` methods use the primary key: the REST layer uses `byId`. |
| Named alternate keys, finders `by/<key>` | yes | `@Find byIncantation(String incantation)`. |
| `"generate": "uuid"` | yes | Field initialiser (`UUID.randomUUID()`). |
| `"auto": "created" / "modified"` | yes | `@CreationTimestamp` / `@UpdateTimestamp` work with the stateless session. |
| Date/timestamp defaults (`today`, `now`) | workaround | In a field initialiser (`WizardSpell.acquiredOn = LocalDate.now()`). Column defaults (`CURRENT_DATE`) come with Liquibase. |
| `versionColumn` (optimistic locking) | yes | `@Version changeCount`. A stale version → `OptimisticLockingFailureException` → 409. |
| `"ownColumn": false` (JSON extra fields) | yes | `@JdbcTypeCode(SqlTypes.JSON) Map<String,Object> trunk`; also a record (`Wand`) as one JSON column. |
| LOVs (string/integer) | workaround | Enums here (`SchoolStatus`, `SpellCategory`). Open LOVs stay strings, checked in the service. |
| Inheritance (`Professor` is a `Wizard`) | yes | `SINGLE_TABLE`, a repository per subclass returns only its rows. |

### Behaviour

| Specification | | How |
|---|---|---|
| BEFORE handlers → validations → write | workaround | In the service around the repository call (`WizardService.create`: `tidyNames`, `check`, `insert`). No lifecycle hooks in a stateless session. |
| AFTER / AFTER_COMMIT handlers | open | CDI events with `@Observes(during = TransactionPhase.AFTER_SUCCESS)` would do it; not in the demo. |
| Bean Validation | yes | On the REST inputs (`@Valid`) and on the entities (`@NotBlank` on `Professor.subject`, `@Min`/`@Max` on `WizardSpell.level`). → 400 `invalid`. |
| Rule violations | workaround | `RuleViolation` → 422 with the rule's code. |
| `onDelete` database cascade | yes | DDL/Liquibase concern. Bulk `delete` queries with an entity parameter. |
| `onDelete` with events (DAO cascades) | workaround | The service deletes the children first (`WizardService.delete`: the WizardSpell links, then the wizard). |
| `restrict` (409) | workaround | Service counts (`countMembers`) → `Conflict` → 409. |
| Bulk update/delete | yes, limited | `@Query("update Spell set ...")`. No implicit joins in a bulk statement (`where wizard.id = :id` is refused): pass the entity (`where wizard = :wizard`). |

### Reading

| Specification | | How |
|---|---|---|
| Finders | yes | `@Find` by parameter names; `@Query` for the rest. |
| Sorting from the client | yes | `Order<Xxx>` parameter, built from `?sort=name,-x` (`Sort.asc/desc`); a whitelist of fields in the REST layer, so that an unknown field is a 400, not a query error. |
| Offset paging with total | yes | `PageRequest.ofPage(page, size, true)` → `Page` (count query). Without total: `withoutTotal()`. |
| Cursor (keyset) paging | yes | `CursoredPage`, `PageRequest.afterCursor(Cursor.forKey(name, objNr))`. The order must be unique (we append `objNr`). |
| Filters from the client (`FilterCriteria` → HQL) | open | Not in Jakarta Data 1.0. Options: Hibernate's `Restriction<T>` parameter on a `@Find` (Hibernate 7), or a resource accessor method `StatelessSession session()` in the repository and our HQL builder on it. To try next. |
| Views (flat) | yes | `@Query("select ... from Wizard w left join w.house h where ...")` into a record (`WizardOverviewViewRow`), with paging. A repository without an entity (`HogwartsViews`). |
| Relations of a page of parents | yes | One query per relation: `select ws.wizard.id, s.id, ... from WizardSpell ws join ws.spell s where ws.wizard.id in :wizardIds` into a record, grouped by parent in Java (`Rows.byParent`). Fixed number of statements. |
| Joins into views with aggregates | yes | `HouseRosterViewRow`: `left join Wizard w on w.house = h group by ...`. |

### Platform

| Specification | | How |
|---|---|---|
| WildFly | yes | Subsystem `jakarta-data` (community stability, on by default in WildFly 40). Needs `hibernate.jpa.compliance.query=false`: WildFly asks for strict JPQL, and JDQL leaves out `select` (`from Wizard w ...`). |
| PostgreSQL | yes | |
| Oracle | open | Parked anyway. Nothing in Jakarta Data is database-specific. |
| Liquibase | open | Second step. `drop-and-create` now. |
| REST | yes | JAX-RS, hand-written DTOs. |
| GraphQL | open | Out of scope here. |

## To decide

* **Query records in the API.** `HouseDTO` contains `MemberRelationViewRow` as it is (`List<MemberRelationViewRow> members`): the JSON of
  the API is the shape of the query (`houseId` repeated in every member; a change of the query changes the API). A
  generator should separate them: `MemberDTO` in `rest.dto`, mapped from the row, so that the HTTP contract stays
  when the query changes. The demo keeps one record for both.

## Pitfalls met

* A repository method named `page` clashes with the static import `org.hibernate.query.Page.page` in the generated
  code ("int cannot be converted to PageRequest"). Named `paged`.
* `@Find` on an entity with a lazy `@ManyToOne` that the caller reads: proxy without session. Use `@Query ... join fetch`.
* No implicit joins in bulk `update`/`delete`.
* WildFly's strict JPQL compliance (above).
* Bean Validation errors came as RESTEasy's text report: a `ExceptionMapper<ConstraintViolationException>` makes them
  JSON problems.

## Next

1. Filters from the client (`Restriction` or `StatelessSession` + our HQL builder).
2. PascalCase attribute names with `@Find`.
3. AFTER_COMMIT handlers with CDI transactional observers.
4. Liquibase instead of `drop-and-create`.
5. What a generator would write: compare `XxxBase`/`XxxRepositoryBase` with today's generated entities and DAOs.
