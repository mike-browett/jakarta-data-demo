# Jakarta Data against our specifications

Status: 2026-12-08, Jakarta Data 1.0.1 with Hibernate 7.3.2 (Hibernate Data Repositories) on WildFly 40.
Each point of the `jpa-dao-demo` data stack: **yes** (Jakarta Data does it), **workaround** (it works, with code of
ours), **open** (not tried yet), **no**.

## Summary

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
