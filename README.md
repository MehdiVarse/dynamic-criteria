# dynamic-criteria

A small, annotation-driven dynamic query toolkit for Spring Data JPA. Annotate the
fields of a plain request object and the library turns it into a JPA
`Specification` — no hand-written `CriteriaBuilder` boilerplate, no per-filter
`if (value != null)` branches.

The project is a Maven multi-module build:

| Module | Description |
| --- | --- |
| `criteria-library` | The reusable core: the `@SpecificationField` annotation, the `CompareType` enum, and `SpecificationUtils`. |
| `criteria-sample` | A runnable Spring Boot app (Orders & Customers over an H2 database) that demonstrates the library through a REST search endpoint. |

## Requirements

- Java 21
- Maven 3.9+
- Spring Boot 3.3.x (managed by the parent POM)

## How it works

A request object declares its searchable fields and how each one should be
matched:

```java
@SpecificationField(path = "customer.firstName", compareType = CompareType.LIKE)
private String customerName;

@SpecificationField(path = "amount", compareType = CompareType.GREATER_THAN_EQUAL)
private BigDecimal minAmount;
```

`SpecificationUtils.buildSpecification(request)` reflects over the declared
fields and, for every **non-null** value, adds a predicate:

- `path` — the entity attribute to filter on. Dotted paths (`customer.city`)
  are resolved by joining through the associations; the last segment is the
  attribute. Defaults to the field name when omitted.
- `compareType` — how to compare. Defaults to `EQUAL`.

Null fields are skipped, so a single request object cleanly expresses optional
filters.

### Supported compare types

| `CompareType` | Predicate |
| --- | --- |
| `EQUAL` | `attribute = value` |
| `GREATER_THAN` | `attribute > value` |
| `GREATER_THAN_EQUAL` | `attribute >= value` |
| `LESS_THAN` | `attribute < value` |
| `LESS_THAN_EQUAL` | `attribute <= value` |
| `LIKE` | `attribute LIKE %value%` |

A `LocalDate` value is treated specially: it matches the whole day via a
`between(startOfDay, startOfDay + 1 day)` range.

## Using the library

1. Add the dependency:

   ```xml
   <dependency>
       <groupId>ir.varse</groupId>
       <artifactId>criteria-library</artifactId>
       <version>1.0.0</version>
   </dependency>
   ```

2. Make your repository extend `JpaSpecificationExecutor`:

   ```java
   public interface OrderRepository
           extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {
   }
   ```

3. Build a specification from your request and query:

   ```java
   Specification<Order> spec = SpecificationUtils.buildSpecification(request);
   Page<Order> result = orderRepository.findAll(spec, pageable);
   ```

## Running the sample

```bash
mvn spring-boot:run -pl criteria-sample
```

On startup the app seeds an in-memory H2 database with 20 customers and 100
orders (deterministic — seeded random). The H2 console is available at
`http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:criteriadb`).

### Search endpoint

```
GET /orders/search
```

All parameters are optional and combine with AND:

| Parameter | Matches |
| --- | --- |
| `customerName` | customer first name (LIKE) |
| `customerCity` | customer city (LIKE) |
| `status` | order status (`CREATED`, `PAID`, `CANCELLED`) |
| `minAmount` | amount &ge; |
| `maxAmount` | amount &le; |
| `createdAtFrom` | created at &ge; (ISO date-time) |
| `createdAtTo` | created at &le; (ISO date-time) |
| `page` | page number (default `0`) |
| `size` | page size (default `20`) |
| `sortBy` | sort field (default `createdAt`) |
| `sortDirection` | `asc` or `desc` (default `desc`) |

Example:

```bash
curl "http://localhost:8080/orders/search?customerCity=Tehran&minAmount=1000&sortDirection=asc"
```

## Building

```bash
mvn clean install
```

This builds both modules and installs the library to your local Maven
repository.
