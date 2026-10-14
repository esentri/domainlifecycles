# DLC Spring Boot Autoconfig

This DLC Spring Boot Autoconfig module provides comprehensive automatic configuration for Spring Boot 4 applications using the Domain Lifecycles (DLC) framework. This module significantly simplifies the integration of various DLC components by providing sensible defaults and a unified configuration strategy.

## Overview

The autoconfig functionality enables developers to use DLC features with minimal manual configuration. By using the `@EnableDlc` annotation, various DLC modules can be automatically activated and configured.

## Getting Started

### Add Dependency

Add the DLC Spring Boot Autoconfig dependency to your `build.gradle` or `pom.xml`:

**Gradle:**
```groovy
dependencies {
    implementation 'io.domainlifecycles:dlc-spring-boot-autoconfig:3.5.1'
}
```

**Maven:**
```xml
<dependency>
    <groupId>io.domainlifecycles</groupId>
    <artifactId>dlc-spring-boot-autoconfig</artifactId>
    <version>3.5.1</version>
</dependency>
```

Or for an even simpler setup, you can use `spring-boot-starter`, which is fully compatible with Autoconfig and 
includes all needed dependencies:

**Gradle:**
```groovy
dependencies {
  implementation 'io.domainlifecycles:spring-boot-starter:3.5.1'
  // Autoconfig is already included
}
```

**Maven:**
```xml
<dependency>
    <groupId>io.domainlifecycles</groupId>
    <artifactId>spring-boot-starter</artifactId>
    <version>3.5.1</version>
</dependency>
```

The DLC Spring Boot Starter includes all necessary DLC dependencies for the following features.
Be aware that features requiring external libraries will only be enabled if these libraries are explicitly defined as a dependency:

- DLC jOOQ persistence requires additionally a compatible version of jOOQ 
- DLC Spring Web integration requires additionally Spring Web
- DLC Spring Doc integration requires additionally a compatible version of SpringDoc
- DLC Domain Events
  - Domain Events by default use the Spring internal event bus (``ApplicationEventPublisher``), transactional support is provided. 
  - Domain Events with SpringTransaction support requires additionally a compatible version of spring-tx
- DLC Jackson integration is enabled by default, but could be disabled, see below

Generally, it is possible to add one of the optional dependencies mentioned above and disable the corresponding DLC autocofiguration (see below).

### Basic Configuration

Enable DLC in your Spring Boot application using the `@EnableDlc` annotation:

```java
@EnableDlc(
    dlcMirrorBasePackages = "com.example.domain"
)
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

DLC's Transaction Cache is off by default; `@EnableDlc(transactionCacheEnabled = true)` switches it on - see the
persistence autoconfig sections below.

## Available Autoconfig Modules

### 1. Domain Autoconfig (`DlcDomainAutoConfiguration`)

**Purpose:** Basic domain configuration with automatic package discovery

**Activation:** Automatically active when annotation is set.
Could be deactivated by:
```java
@EnableDlc(exclude = DlcDomainAutoConfiguration.class)
```
or by:
```properties
dlc.features.mirror.enabled=false
```
Annotation-based excludes have priority over property toggles.

**Configuration:**
```java
@EnableDlc(
    dlcMirrorBasePackages = "com.example.domain,com.example.shared"
)
```

**Properties:**
Optionally use Spring application properties for configuration:
```properties
dlc.features.mirror.base-packages=com.example.domain,com.example.shared
```
**Where the mirror comes from:**
The Domain Mirror is either built by reflection at application start or read from a JSON file serialized at build
time by the [DLC build plugins](../dlc-plugins/readme.md#serialize-mirror) (`META-INF/dlc/mirror.json` on the
classpath), which saves the reflection at runtime:

| base packages configured (`dlcMirrorBasePackages` or `dlc.features.mirror.base-packages`) | `META-INF/dlc/mirror.json` on the classpath | Domain Mirror                                    |
|-------------------------------------------------------------------------------------------|---------------------------------------------|--------------------------------------------------|
| yes                                                                                       | doesn't matter                              | built by reflection, a JSON file is ignored      |
| no                                                                                        | yes                                         | read from the JSON file, no reflection           |
| no                                                                                        | no                                          | the application fails to start                   |

So the base packages take precedence: to use the serialized mirror, don't configure them. This also allows to
override a serialized mirror by setting the property, without rebuilding the application.
The build plugins only serialize the mirror if it is configured explicitly; without such a configuration, the base
packages are required. If several `META-INF/dlc/mirror.json` files are found on the classpath, the first one is used,
and a warning is logged.

Without base packages, the [ServiceKind Autoconfig](#6-servicekind-autoconfig-dlcservicekindautoconfiguration)
registers the `ServiceKind` classes contained in the serialized mirror.

**Provided Beans:**
- `DomainMirror` with the bean name `initializedDomain`

### 2. Builder Autoconfig (`DlcBuilderAutoConfiguration`)

**Purpose:** Automatic configuration of DLC Builder Pattern support

**Activation:** Automatically active when `@EnableDlc` annotation is set.
Could be deactivated by:
```java
@EnableDlc(exclude = DlcBuilderAutoConfiguration.class)
```
or by:
```properties
dlc.features.builder.enabled=false
```
Annotation-based excludes have priority over property toggles.

More information on [DLC Builders](./../builder/readme.md)

### 3. Jackson Autoconfig (`DlcJacksonAutoConfiguration`)

**Purpose:** JSON serialization for DLC Domain Objects

**Activation:** Automatically active when `@EnableDlc` annotation is set 
and Jackson is provided on the classpath.
Could be deactivated by:
```java
@EnableDlc(exclude = DlcJacksonAutoConfiguration.class)
```
or by:
```properties
dlc.features.jackson.enabled=false
```
Annotation-based excludes have priority over property toggles.


Or regarding Jackson 2
```java
@EnableDlc(exclude = DlcJackson2AutoConfiguration.class)
```
or by:
```properties
dlc.features.jackson2.enabled=false
```
Annotation-based excludes have priority over property toggles.


**Features:**
- Automatic de-/serialization of ValueObjects and Identities
- Custom deserializers for Domain Types
- Integration with Jackson's ObjectMapper

More information on [DLC Jackson](./../jackson3-integration/readme.md).
For backwards compatibility with Jackson 2, also see the `DlcJackson2AutoConfiguration`.

### 4. jOOQ Persistence Autoconfig (`DlcJooqPersistenceAutoConfiguration`)

**Purpose:** Automatic configuration of jOOQ-based persistence

**Activation:** Automatically active when `@EnableDlc` annotation is set 
and jOOQ is provided on the classpath.
Could be deactivated by:
```java
@EnableDlc(exclude = DlcJooqPersistenceAutoConfiguration.class)
```
or by:
```properties
dlc.features.persistence.enabled=false
```
Annotation-based excludes have priority over property toggles.

If both jOOQ and `jdbc-integration` happen to be on the classpath at the same time (e.g. a migration in
progress), jOOQ wins by default - see the JDBC Persistence Autoconfig section below. To force jOOQ off
specifically in that case, without excluding the whole autoconfiguration class:
```properties
dlc.features.persistence.jooq.enabled=false
```

**Configuration:**
```java
@EnableDlc(
    jooqRecordPackage = "com.example.jooq.tables.records",
    jooqSqlDialect = "POSTGRES"
)
```

**Properties:**
```properties
dlc.features.persistence.jooq-record-package=com.example.jooq.tables.records
dlc.features.persistence.sql-dialect=POSTGRES
```

Providing the 'dlcJooqRecordPackage' is mandatory for DLC persistence, 
'dlcJooqSqlDialect' is recommended.

This autoconfig can also set up DLC's [Transaction Cache](./../persistence/readme.md#transaction-cache) for Spring's
own transaction management (via [`persistence-cache-spring-tx`](./../persistence-cache-spring-tx/readme.md)), so that
it works correctly for `@Transactional` methods. It is off by default and switched on - shared by the jOOQ and the
JDBC persistence autoconfig - either on the annotation:
```java
@EnableDlc(
    transactionCacheEnabled = true,
    transactionCacheMaxSize = 256 // optional, 256 by default
)
```
or via properties, which take precedence over the annotation:
```properties
# default false; true switches the cache on
dlc.features.persistence.transaction-cache.enabled=true
# default 256; the maximum number of aggregates held per transaction
dlc.features.persistence.transaction-cache.max-size=256
```
Any bean of type `TransactionCacheProvider` replaces the provider set up by the autoconfig, whatever its name -
typed `TransactionCacheProvider<UpdatableRecord<?>>` for jOOQ, `TransactionCacheProvider<JdbcRecord>` for JDBC; see
[Own transaction cache providers](./../persistence/readme.md#transaction-cache-own-provider) for what it has to fulfil.

More information on [DLC Persistence](./../persistence/readme.md)

### 5. JDBC Persistence Autoconfig (`DlcJdbcPersistenceAutoConfiguration`)

**Purpose:** Automatic configuration of plain JDBC based persistence (`jdbc-integration`) - the
code-generation-free alternative to the jOOQ Persistence Autoconfig above, reading the database schema once at
startup instead of relying on generated record classes.

**Activation:** Automatically active when `@EnableDlc` annotation is set
and `jdbc-integration` is provided on the classpath.
Could be deactivated by:
```java
@EnableDlc(exclude = DlcJdbcPersistenceAutoConfiguration.class)
```
or by:
```properties
dlc.features.persistence.enabled=false
```
Annotation-based excludes have priority over property toggles.

If both jOOQ and `jdbc-integration` happen to be on the classpath at the same time, this autoconfig is
deliberately ordered after the jOOQ Persistence Autoconfig, so jOOQ wins the shared persistence-provider slot
deterministically - a project normally only ever has one of the two integrations on its classpath at all, so
this only matters in that edge case. To force JDBC off specifically instead, without excluding the whole
autoconfiguration class:
```properties
dlc.features.persistence.jdbc.enabled=false
```

**Configuration:**
```java
@EnableDlc(
    jooqSqlDialect = "POSTGRES"
)
```
The same `jooqSqlDialect` attribute/property jOOQ uses selects the `JdbcDialect` implementation here too -
no separate attribute, since a project only ever activates one of the two persistence backends. No
record-package equivalent is needed, since `jdbc-integration` reads the schema at runtime.

**Properties:**
```properties
dlc.features.persistence.sql-dialect=POSTGRES
# Optional: narrow the schema read to one schema (see JdbcSchemaMetadata's class javadoc for when this is
# required - a same-named table visible in more than one schema)
dlc.features.persistence.jdbc.schema-pattern=my_schema
```

This autoconfig can also set up DLC's [Transaction Cache](./../persistence/readme.md#transaction-cache) for Spring's
own transaction management (via [`persistence-cache-spring-tx`](./../persistence-cache-spring-tx/readme.md)), so that
it works correctly for `@Transactional` methods. It is off by default and switched on - shared by the jOOQ and the
JDBC persistence autoconfig - either on the annotation:
```java
@EnableDlc(
    transactionCacheEnabled = true,
    transactionCacheMaxSize = 256 // optional, 256 by default
)
```
or via properties, which take precedence over the annotation:
```properties
# default false; true switches the cache on
dlc.features.persistence.transaction-cache.enabled=true
# default 256; the maximum number of aggregates held per transaction
dlc.features.persistence.transaction-cache.max-size=256
```
Any bean of type `TransactionCacheProvider` replaces the provider set up by the autoconfig, whatever its name -
typed `TransactionCacheProvider<UpdatableRecord<?>>` for jOOQ, `TransactionCacheProvider<JdbcRecord>` for JDBC; see
[Own transaction cache providers](./../persistence/readme.md#transaction-cache-own-provider) for what it has to fulfil.

More information on [DLC JDBC Integration](./../jdbc-integration/readme.md)

### 6. ServiceKind Autoconfig (`DlcServiceKindAutoConfiguration`)

**Purpose:** Automatic registration of ServiceKind beans 

**Activation:** Automatically active when `@EnableDlc` annotation is set.

Could be deactivated by:
```java
@EnableDlc(exclude = DlcServiceKindAutoConfiguration.class)
```
or by:
```properties
dlc.features.servicekinds.enabled=false
```
Annotation-based excludes have priority over property toggles.

**Features:**
- Automatic registration of ServiceKind beans (all classes implementing `ServiceKind`):
  - `Repository`
  - `DomainService`
  - `ApplicationService` or `Driver`
  - `QueryHandler`
  - `OutboundService`
  - `Factory`
  
- If enabled, automatic bean instantiation is configured for all classes implementing `ServiceKind` being defined
  in the domain base packages ``dlc.features.mirror.base-packages``.
- Without any packages configured, the concrete `ServiceKind` classes contained in the mirror serialized at build time
  (`META-INF/dlc/mirror.json`, see [Domain Autoconfig](#1-domain-autoconfig-dlcdomainautoconfiguration)) are registered,
  so no classpath scan is needed. These are the classes a scan of the mirror's domain model packages would find.
  Without base packages and without a serialized mirror, no `ServiceKind` beans are registered automatically.
  The first of these sources configured is used: ``dlc.features.servicekinds.packages``, the base packages, the
  serialized mirror.
- Specific packages can be defined for automatic bean instantiation
    - Use application property, e.g. ``dlc.features.servicekinds.packages=abc,com.acme``
    - multiple packages are supported
- `ServiceKind` beans are only registered, if they are not already defined by the application.
  - If there is a possible conflict, which means that a bean of the same interface type is already present,
    the autoconfig will log a warning and skip the registration of the conflicting bean.
  
### 7. Domain Events Autoconfig 

**Purpose:** Automatic configuration of DomainEvent handling

DLC provides autoconfiguration for the following event systems for DomainEvents:
- In memory (```DlcNoTxInMemoryDomainEventsAutoConfiguration```)
- Spring event bus (```DlcSpringBusDomainEventsAutoConfiguration```) 

**Activation:** Automatically active when `@EnableDlc` annotation is set.
By default ```DlcSpringBusDomainEventsAutoConfiguration``` is enabled. 
Disabled by setting config property ```dlc.features.events.springbus.enabled=false```.

The Spring integrated ``AggregateDomainEventAdapter`` allows for Aggregate listener methods being directly
called by the Spring event bus. This feature can be disabled by setting the config property
```dlc.features.events.springbus.aggregate-domain-events=false```.

ServiceKind listener proxies allow for using ```@DomainEventListener``` instead of Spring annotations.
Configuring these listener proxies can be disabled by setting the config property
```dlc.features.events.springbus.service-kind-proxies=false```

More information on that: [DLC DomainEvents Spring integration](./../domain-events-spring-bus/readme.md)

The DLC inmemory event system is disabled by default and can be enabled by setting the corresponding config property:
- In memory: ```dlc.features.events.inmemory.enabled=true```

#### AutoConfig supported Event Systems
- Spring Bus supported Domain Events (DLC autoconfig default):
  Using Spring's internal event bus (passing them to ```ApplicationEventPublisher```).
  Enables transactional handling by Spring means, see [here](../domain-events-spring-bus/readme.md).
  Optionally integrates with Spring Modulith event registry for reliable event handling (no event loss).
- In memory Domain Events: Passing DomainEvents directly to listeners

**Attention**
DLC provides additional ways for handling Domain Events (supporting Jakarta JMS/JTA, ActiveMQ Classic 5, Gruelbox).
Those are not covered by the autoconfig module. But they can be enabled by providing the corresponding beans (see [DLC DomainEvents](./../domain-events-core/readme.md)).

#### Autoconfigured ChannelFactories and Channels
DLC Domain Events supports configuring multiple event channels and routing DomainEvents to different channels.
The primary way to create a channel is creating a ```ChannelFactory```first. 
For each of the supported DomainEvent autoconfigurations a ```ChannelFactory``` is created automatically.
The autoconfiguration also creates only one default ```Channel``` with a routing configuration that routes all Domain Events to the default channel.
So, if on one event system should be used, no additional configuration is required.

But it is possible to activate multiple ChannelFactories at the same time.
In order to use distinct channels, it is required to create specific channels and a corresponding routing configuration: 

```java
@Bean
public ProcessingChannel inMemoryChannel(InMemoryChannelFactory factory){
    return factory.processingChannel("inMemory");
}

@Bean
public PublishingChannel springChannel(SpringApplicationEventsPublishingChannelFactory factory){
    return factory.publishOnlyChannel("springTx");
}

@Bean
public PublishingRouter router(List<PublishingChannel> channels ){
    var router = new DomainEventTypeBasedRouter(channels);
    router.defineDefaultChannel("springTx");
    router.defineExplicitRoute(SpecificEvent.class, "inMemory");
    return router;
}
```

More information on [DLC DomainEvents](./../domain-events-core/readme.md)

More information on [DLC DomainEvents Spring integration](./../domain-events-spring-bus/readme.md)

### 8. Spring Web Autoconfig (`DlcSpringWebAutoConfiguration`)

**Purpose:** REST/Web integration for DLC Domain Objects

**Activation:** Automatically active when `@EnableDlc` annotation is set
and if Spring Web is used (on the classpath).

Could be deactivated by:
```java
@EnableDlc(exclude = DlcSpringWebAutoConfiguration.class)
```
or by:
```properties
dlc.features.springweb.enabled=false
```
Annotation-based excludes have priority over property toggles.

**Features:**
- Automatic conversion of string parameters to Domain Objects
- Parameter converters for ValueObjects and Identities
- `ResponseEntityBuilder` for consistent API responses

### 9. OpenAPI Autoconfig (`DlcSpringOpenApiAutoConfiguration`)

**Purpose:** Automatic OpenAPI/Swagger documentation for DLC Types

**Activation:** Automatically active when `@EnableDlc` annotation is set
and if SpringDoc OpenAPI is provided on the classpath.

Could be deactivated by:
```java
@EnableDlc(exclude = DlcSpringOpenApiAutoConfiguration.class)
```
or by:
```properties
dlc.features.openapi.enabled=false
```
Annotation-based excludes have priority over property toggles.

**Features:**
- Correct schema generation for ValueObjects and Identities
- Integration with SpringDoc OpenAPI
- Custom OpenAPI customizer for DLC Types

More information on [DLC Open API](./../spring-doc-integration/readme.md)

## Advanced Configuration

### Test Configuration
Property based disabling of DLC features is sometimes helpful for specific test configurations, Test Slicing,...

### Properties-based Configuration
Instead of using annotation attributes, you can define properties:
```properties
# Domain Packages
dlc.features.mirror.base-packages=com.example.domain,com.example.shared

# jOOQ Configuration
dlc.features.persistence.jooq-record-package=com.example.jooq.tables.records
dlc.features.persistence.sql-dialect=POSTGRES
```

### Important Note
With the `@EnableDlc` annotation, manual initialization of the Domain Mirror is **no longer required**.
The autoconfiguration handles this automatically based on the configured `dlcMirrorBasePackages` or on the
mirror serialized at build time (see [Domain Autoconfig](#1-domain-autoconfig-dlcdomainautoconfiguration)).

### Custom Beans
You can still override any of the provided beans by the DLC autoconfig. Make sure you put your bean definitions
into a separate Spring-Boot configuration class and not in the Spring-Boot application class,
since this could lead to conflicts in the bean creation process at startup.

## Troubleshooting

### Common Issues

**Problem:** jOOQ Records not found

**Solution:** Execute a new build and make sure you specify the correct record package:
```java
@EnableDlc(
    jooqRecordPackage = "com.example.generated.jooq.tables.records"
)
```

### Debug Information
Enable debug logging for autoconfig:
```properties
logging.level.io.domainlifecycles.autoconfig=DEBUG
logging.level.org.springframework.boot.autoconfigure=DEBUG
```

