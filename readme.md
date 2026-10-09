# DomainLifeCycles (DLC)

DomainLifeCycles is a Java based set of libraries for developing business applications following the principles of
`Domain Driven Design` (DDD). The goal is to simplify and accelerate the design and implementation with Java
based tactical design ([DDD and DLC tactical design concepts](concepts/readme.md)),
so that developers can focus on modelling the domain in an appropriate way without being restricted, constrained
or accidentally being influenced by other pure technical frameworks.

## The Opinions Behind DomainLifeCycles (DLC)
DomainLifeCycles (DLC) is an opinionated set of Java libraries for Domain-Driven Design (DDD), focused on helping developers 
express business logic clearly, model rich domain lifecycles, and maintain conceptual clarity 
— all while integrating smoothly with the Java ecosystem. These are the guiding principles behind DLC:

1. <b>Convention over Configuration — with Escape Hatches</b>
   <br>
   DLC follows the principle of convention over configuration to help developers stay focused on the domain model 
   and the business value of the solution. With sensible defaults and ready-to-use structures, developers can move 
   quickly and avoid boilerplate. But DLC also embraces flexibility: every convention can be overridden. 
   Whether it’s custom mappers, naming strategies, or integration details, you’re free to adapt the framework to your 
   specific context — giving you control when you need it without cluttering the common path.

2. <b>Explicit Behavior, Not Hidden Magic For The Business Domain</b>
   <br>
   DLC encourages business logic to be expressed clearly in code, rather than being hidden behind annotations, 
   reflection, or framework magic. Domain behavior, state transitions, and invariants are modeled directly and explicitly 
   — making the system easier to understand, test, and evolve. One specific feature in DLC is that in enables "always valid" 
   domain objects. 

3. <b>Type-Based Domain Modeling</b>
   <br>
   At its core, DLC is type-defined. It promotes modeling with rich, expressive types in an object-oriented way,
   that capture intent and domain semantics. Instead of relying solely on general-purpose Entities or Value Objects, 
   DLC enables you to create types that reflect actual domain concepts and behaviors. DLC also extends the standard DDD 
   building blocks by introducing complementary types that clarify architectural intent and responsibility, such as: 
   ApplicationServices, DomainCommands, ReadModels, QueryHandlers, OutboundServices. These 
   types enhance structure, support separation of concerns, and help articulate the flow of business operations and 
   external communication more effectively.

6. <b>Embrace the Framework, Don’t Fight It</b>
   <br>
   DLC is built to complement DDD, not constrain it. If you're following DDD principles, DLC will feel like a natural 
   extension of your thinking. It encourages modeling behavior explicitly and transparently — 
   instead of pushing you into technical or accidental complexity, that you might know from using other technologies 
   that were not built around DDD concepts. You don’t have to fight the framework to do the right thing.

7. <b>Concept Transparency</b>
   <br>
   Clarity and transparency are central values in DLC. DLC’s type system makes domain rules and behaviors
   explicit in both code and architecture — enhancing maintainability, collaboration, and comprehension. 
   This transparency is further reinforced by DLC’s ability to generate domain diagrams directly from the codebase. 
   These diagrams help teams quickly grasp the domain model, its components, and their relationships — 
   ensuring alignment between implementation and domain understanding, and keeping documentation always up-to-date.

8. <b>Modular and Independent</b>
   <br>
   DLC is designed to be modular. You can adopt only the parts that fit your current architecture or goals. 
   Whether you're introducing only DLC marker interfaces and diagramming features, or you use runtime support features like
   DLC Validations, DLC Persistence or DLC DomainEvents each feature can be used independently. There's no all-or-nothing commitment — just useful tools you can opt into.

9. <b>Integratable by Design</b>
   <br>
   DLC plays well with the broader Java ecosystem. It is designed to integrate seamlessly with standard frameworks and 
   libraries like Spring and Jakarta EE, making it easy to adopt in new or existing projects. 

## Features

DLC provides following core features:

- [`Domain Types`](concepts/readme.md): Implementation of DDD building blocks using DLC interfaces or base
  classes
    * Mark DDD building blocks in the Java code: Make your tactical design more transparent
    * Base for Java typesystem backed meta-data (see below Domain Mirror)

- [`Domain Mirror`](mirror/readme.md): Mirrors the metamodel of the tactical design structures within bounded contexts
    * Provides structural queries and navigation through a bounded contexts structural metamodel as well as simplified
      reflective access on values of instances of a domain's `Aggregates`, `Entities` and `ValueObjects`

- [`Domain Object Builders`](builder/readme.md): Builder pattern support
    * Complements the DDD Factory pattern
    * Optional: Lombok Builder compatibility

- [`JSON Mapping`](jackson3-integration/readme.md): [Jackson](https://github.com/FasterXML/jackson) based JSON mapping
    * Auto mapping DDD building blocks form JSON to Java and vice versa
    * Spring compatible
    * MappingCustomizer API to customize mapping logic
    * Optional: DB Sequence based ID provisioning within a JSON Mapper
    * Optional Jackson 2 legacy support: [Jackson 2 integration](jackson2-integration/readme.md)

- [`Persistence`](persistence/readme.md): Simplify object relational mapping for persisted DomainObjects
    * Type-safe queries based on jOOQ
    * Supporting and abstracting many common relational database dialects (via jOOQ)
    * Simplified Aggregate queries (DLC Fetcher)
    * Simplified Aggregate CRUD support (DLC Repositories)
    * Object relational auto mapping
    * Persistence Action Event hooks
    * Full ValueObject support regarding persistence
    * Supports `final` Keywords and Java-Optionals within persisted structures
    * Optional per-transaction Transaction Cache, reducing redundant `SELECT`s on `update()`/`deleteById()` -
      works out of the box with Spring-managed transactions

- [`Domain Events`](domain-events-core/readme.md): Simplifies some technical concerns about publishing and listening to 
  DomainEvents
    * Reduce publisher boilerplate code using the static `DomainEvents.publish()` API
    * Reduce listener and event routing boilerplate code by using the `@DomainEventListener` annotation
    * Optional: Specific support for [Spring events](./domain-events-spring-bus/readme.md) 
    * Optional: Support of the "transactional outbox" pattern for more reliable publishing of DomainEvents
  
- [`Validation`](validation-extender/readme.md): Simplifies the implementation of business rules and domain specific invariants
    * DomainAssertion API
    * Optional: Extended Support for Java Bean Validation Annotations within DomainObjects to define
      invariants or method pre- and post-Conditions.
    * Optional: ByteCode extension to simplify the implementation of an
      “Always-Valid-Strategy”

- [`Spring Integration`](./dlc-spring-boot-autoconfig/readme.md):
    * Spring Boot Starter and Autoconfiguration for DLC via `@EnableDLC` annotation. See [`Autoconfig`](./dlc-spring-boot-autoconfig/readme.md)
    * Spring Web Integration to enable
      Identities and “single-valued” ValueObjects being directly used as path or query
      parameters
    * Domain Events via Spring Event Bus - compatible with Spring Boot 3 and 4, also supports Spring Modulith Events 
    * SpringDoc OpenAPI Extension. See [`Open API Extension`](spring-doc2-integration/readme.md): API documentation DDD
        building blocks based on [Spring Doc Open API](https://springdoc.org/)
    * API documentation consistently to DLCs Jackson AutoMapping features (out-of-the-box)
    * Autoconfiguration for DLC Persistence via jOOQ and DLC JSON Mapping via Jackson 2/3

- [`Static Analysis`](static-analysis/readme.md): Answers which domain methods call each other, and which
  domain types and methods take part in one concrete flow
    * Based on the Domain Mirror and the compiled domain classes
    * A flow follows method calls, the dispatch into implementations, published DomainEvents together with
      the methods listening to them, and the methods processing a DomainCommand
    * Reduce a domain diagram to the classes taking part in one flow
    * The SootUp based analysis implementation is a module of its own
      (`io.domainlifecycles:static-analysis-sootup`), so reading a result does not require it
    * JSON (de)serialization of an analysis result, so it can be produced once and consumed
      elsewhere, e.g. by the [DLC Diagram Viewer](https://github.com/esentri/diagram-viewer):
      [`static-analysis-serialization-jackson3`](static-analysis-serialization-jackson3/readme.md)
        * Optional Jackson 2 legacy support:
          [`static-analysis-serialization-jackson2`](static-analysis-serialization-jackson2/readme.md)

- [`Plugins`](dlc-plugins/readme.md): Generate domain model diagrams in the build process.

## Getting started
You can find our "Getting Started Guide" [here](./getting-started/english/index_en.md)

## DDD and related concepts
For more information about the underlying concepts and ideas, especially regarding tactical DDD and its implementation using DLC, have a look [here](concepts/readme.md).

## DLC Project Setup

### DLC dependencies

DLC provides several JARs which enable the DLC features independently
(they correspond to according sub modules):

| Feature                                                             | Relevant for           | Dependency (groupid:artifactid)                                                                                                                   |
|---------------------------------------------------------------------|------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------|
| Basic domain type interfaces                                        | application developers | io.domainlifecycles:types                                                                                                                         |
| Domain assertions, to express domain specific rules and invariants  | application developers | io.domainlifecycles:assertions                                                                                                                    |                         
| Abstract base domain types and utilities                            | application developers | io.domainlifecycles:type-utils                                                                                                                    |                       
| Domain type builders                                                | only internally used   | io.domainlifecycles:builder                                                                                                                       |
| General reflection utilities                                        | only internally used   | io.domainlifecycles:reflect                                                                                                                       |
| Interfaces and implementation to access object and class structures | only internally used   | io.domainlifecycles:access                                                                                                                        |
| Domain mirror                                                       | only internally used   | io.domainlifecycles:mirror                                                                                                                        |
| Domain mirror serialization (Jackson 2)                             | only internally used   | io.domainlifecycles:mirror-serialization-jackson2                                                                                                 |
| Domain mirror serialization (Jackson 3)                             | only internally used   | io.domainlifecycles:mirror-serialization-jackson3                                                                                                 |
| jMolecules DDD annotation/interface support for the Domain Mirror   | application developers | io.domainlifecycles:mirror-jmolecules                                                                                                             |
| Domain event support                                                | application developers | io.domainlifecycles:domain-events-{activemq-classic5, core, gruelbox, jakarta-jms, jakarta-jta, mq, spring-tx, spring-bus} |  
| Domain event serialization (Jackson 2)                              | only internally used   | io.domainlifecycles:domain-events-serialization-jackson2                                                                                          |
| Domain event serialization (Jackson 3)                              | only internally used   | io.domainlifecycles:domain-events-serialization-jackson3                                                                                          |
| Jackson 2 based JSON mapping                                        | application developers | io.domainlifecycles:jackson2-integration                                                                                                          |                         
| Jackson 3 based JSON mapping                                        | application developers | io.domainlifecycles:jackson3-integration                                                                                                          |
| Service registry                                                    | only internally used   | io.domainlifecycles:service-registry                                                                                                              |
| Persistence interfaces and general persistence management           | only internally used   | io.domainlifecycles:persistence                                                                                                                   | 
| Spring transaction binding for the DLC Transaction Cache             | application developers (without the Spring Boot autoconfig) | io.domainlifecycles:persistence-cache-spring-tx                                                                                                         |
| JTA transaction binding for the DLC Transaction Cache (without Spring) | application developers | io.domainlifecycles:persistence-cache-jakarta-jta                                                                                                     |
| Spring Boot 3 Autoconfig                                            | application developers | io.domainlifecycles:dlc-spring-boot3-autoconfig                                                                                                   |
| Spring Boot 4 Autoconfig                                            | application developers | io.domainlifecycles:dlc-spring-boot-autoconfig                                                                                                    |
| jOOQ based implementation for persistence management                | application developers | io.domainlifecycles:jooq-integration                                                                                                              |
| Plain JDBC based implementation for persistence management (no jOOQ / code generation required) | application developers | io.domainlifecycles:jdbc-integration                                                                                         |
| Bean Validation support (jakarta)                                   | application developers | io.domainlifecycles:bean-validations                                                                                                              |
| Byte Buddy based auto validation extension                          | application developers | io.domainlifecycles:validation-extender                                                                                                           |
| Spring Doc 2 Open API support                                       | application developers | io.domainlifecycles:spring-doc2-integration                                                                                                       | 
| Spring Doc 3 Open API support                                       | application developers | io.domainlifecycles:spring-doc-integration                                                                                                        |
| General Swagger / Open API v3 support                               | only internally used   | io.domainlifecycles:swagger-integration                                                                                                           |  
| Spring 6 Web support                                                | application developers | io.domainlifecycles:spring-web6-integration                                                                                                       |
| Spring 7 Web support                                                | application developers | io.domainlifecycles:spring-web-integration                                                                                                        |
| Static analysis of domain calls and flows                           | application developers | io.domainlifecycles:static-analysis                                                                                                               |
| SootUp based static analysis implementation                         | application developers | io.domainlifecycles:static-analysis-sootup                                                                                                        |
| Static analysis result (DomainCalls) serialization (Jackson 2)      | application developers | io.domainlifecycles:static-analysis-serialization-jackson2                                                                                        |
| Static analysis result (DomainCalls) serialization (Jackson 3)      | application developers | io.domainlifecycles:static-analysis-serialization-jackson3                                                                                        |
| Domain Diagrams                                                     | application developers | io.domainlifecycles:domain-diagrammer                                                                                                             | 
| Shared support code for the DLC Gradle/Maven build plugins          | only internally used   | io.domainlifecycles:dlc-plugins                                                                                                                    |

To simplify the dependency management using all features in a Spring Boot 4.x app using jOOQ for the relational
database persistence management, we provide a Spring Boot 4 starter:

| Application setup                                 | Dependency                                | 
|---------------------------------------------------|-------------------------------------------|
| Spring Boot 4 app with all DLC features available | io.domainlifecycles:spring-boot-starter   |

Gradle setup for a Spring Boot 4.x app:
```Groovy
dependencies{
    implementation 'io.domainlifecycles:spring-boot-starter:3.5.0'
}
```

Maven setup for a Spring Boot 4 app:
```XML
<dependency>
    <groupId>io.domainlifecycles</groupId>
    <artifactId>spring-boot-starter</artifactId>
    <version>3.5.0</version>
</dependency>
```

We also support Spring Boot 3.x:
| Application setup                                 | Dependency                                |
|---------------------------------------------------|-------------------------------------------|
| Spring Boot 3 app with all DLC features available | io.domainlifecycles:spring-boot3-starter  |

Gradle setup for a Spring Boot 3.x app:
```Groovy
dependencies{
    implementation 'io.domainlifecycles:spring-boot3-starter:3.5.0'
}
```

Maven setup for a Spring Boot 3.x app:
```XML
<dependency>
    <groupId>io.domainlifecycles</groupId>
    <artifactId>spring-boot3-starter</artifactId>
    <version>3.5.0</version>
</dependency>
```

These single dependencies make the target application build mechanism (Maven or Gradle) providing (downloading) the
required DLC modules and external dependencies
for the target applications classpath.

For detailed information on the setup, have a look at the sample project mentioned below.

### Additional runtime dependencies

Depending on the features used, additionally to the DLC dependencies other runtime libraries must be provided in the
target applications classpath.
Here's an overview of the most important external dependencies:

| Feature                                                             | External dependency                                                                            | Supported versions                 |
|---------------------------------------------------------------------|------------------------------------------------------------------------------------------------|------------------------------------|
| Optional Object Builders Lombok Support                             | org.projectlombok:lombok                                                                       | tested with 1.18.48                |     
| Optional fine grained type resolving in the DLC mirror              | com.github.vladislavsevruk:type-resolver                                                       | tested with 1.0.3                  |
| Runtime class loading in the DLC mirror and DLC persistence         | io.github.classgraph:classgraph                                                                | tested with 4.8.196                |
| Validation - Jakarta Bean Validation Support                        | (Bean Validation Provider implementation) e.g.: org.hibernate.validator:hibernate-validator    | tested with 9.1.4.Final            |
| Validation extension via Byte Buddy                                 | net.bytebuddy:byte-buddy                                                                       | tested with 1.18.14                |
| Persistence                                                         | org.jooq:jooq                                                                                  | tested with 3.19.39                |
| JSON Mapping via Jackson 3                                          | tools.jackson.core:jackson-core <b>and</b> tools.jackson.core:jackson-databind                 | tested with 3.2.3                  |
| JSON Mapping via Jackson 2                                          | com.fasterxml.jackson.core:jackson-core <b>and</b> com.fasterxml.jackson.core:jackson-databind | tested with 2.22.3                 |
| Open API Support (Spring Doc 2)                                     | org.springdoc:springdoc-openapi-starter-webmvc-ui                                              | tested with 2.9.1                  |
| Open API Support (Spring Doc 3)                                     | org.springdoc:springdoc-openapi-starter-webmvc-ui                                              | tested with 3.1.1                  |
| Domain Events, Spring based Transaction Support (Spring Boot 3 & 4) | org.springframework:spring-tx                                                                  | tested with 7.0.9                  |
| Domain Events, Jakarta JTA Support                                  | (JTA Provider implementation) e.g.: Atomikos com.atomikos:transactions-jta                     | tested with 6.0.1                  |
| Domain Events Gruelbox Transactional Outbox                         | com.gruelbox:transactionoutbox-core                                                            | tested with 7.1.769                |
| Domain Events ActiveMq Classic                                      | org.apache.activemq:activemq-client                                                            | tested with 5.19.11                |
| Domain Events serialization via Jackson 3                           | tools.jackson.core:jackson-core <b>and</b> tools.jackson.core:jackson-databind                 | tested with 3.2.3                  |
| Domain Events serialization via Jackson 2                           | com.fasterxml.jackson.core:jackson-core <b>and</b> com.fasterxml.jackson.core:jackson-databind | tested with 2.22.3                 |
| Logging                                                             | (SLF4J Provider) e.g.: ch.qos.logback:logback-classic                                          | tested with Logback Classic 1.6.5  |      
| Spring Boot 4.x dependencies                                        | Spring Boot 4                                                                                  | tested with 4.1.1                  |      
| Spring Boot 3.x dependencies                                        | Spring Boot 3                                                                                  | tested with 3.5.16                 |      

Run `./gradle dependencies` on the main project or any of the submodules to get a complete overview of the dependencies
that must be provided on the target applications runtime classpath.

Newer or even older versions which are not tested might still work! Just try it.

DLC logging is based on SLF4J.
Remember to provide a SLF4J-Provider in your classpath.

### Sample project

A Gradle based sample project that demonstrates all DLC features can be found [here](./sample-project)

Just clone the repository, then `cd sample-project`
and run `./gradlew bootRun` to start the application.

### Gradle and Maven Plugins

DLC provides Gradle (`dlc-gradle-plugin`) and Maven (`dlc-maven-plugin`) build plugins that generate visual domain
diagrams (SVG, PNG or plain Nomnoml) directly from your compiled domain model, without depending on any DLC library
at runtime. Diagrams can be restricted to structural filters (packages, blacklists, connection filters) or to the
classes taking part in a concrete call flow, forward (`includeFlowsFrom`, "what does this lead to") or backward
(`includeFlowsTo`, "what leads into this"), and can optionally render non-domain classes (e.g. controllers) that
reference or are referenced by a service kind. The plugins also support exporting the domain model as JSON and
uploading it to the [DLC Diagram Viewer](https://github.com/esentri/diagram-viewer). See [dlc-plugins/readme.md](./dlc-plugins/readme.md) for full
configuration options and Gradle/Maven examples.

The DLC plugin is configured to generate domain model diagrams. 
Within the sample projects directory, run `./gradlew createDiagram` to generate the diagrams.
You should find the diagrams as `build/aggregates.svg` and `build/complete.svg`


