# DLC Plugins

The DLC plugins provide several functions to integrate DLC in the build phase:
- creating domain diagrams of the build domain classes within the bounded contexts
- exporting a JSON domain model
- uploading the domain model based on the current implementation to a [DLC Diagram Viewer](https://github.com/esentri/diagram-viewer) instance

## General prerequisites
To create class diagram images as SVG the plugins we use a Kroki Docker container, 
so Docker should be available on the machine running the plugin. 
The plugin spins up the container itself.

## DLC-Gradle-Plugin

### Class-Diagram
The plugin is able to create class diagrams in various formats of your implemented domain model.

#### Configuration
An example configuration in your project could look like the following:
```groovy
plugins {
    id 'io.domainlifecycles.dlc-gradle-plugin' version '3.5.0'
}

dlcGradlePlugin {
    diagram {
        fileOutputDir = layout.buildDirectory.dir("dlc")
        diagrams {
            diagramNomnoml {
                domainModelPackages = ["io.domainlifecycles.test"]
                explicitlyIncludedPackages = ["io.domainlifecycles.test.mycontext"]
                format = "nomnoml"
                fileName = "diagram"
            }
            diagramSvg {
                domainModelPackages = ["io.domainlifecycles.test"]
                format = "svg"
                fileName = "diagram"
                aggregateRootStyle = "fill=#333333 bold"
            }
        }
    }
}
```
You need to specify an output directory, where your file will be saved to with `fileOutputDir`.
Below that you can specify as many diagram configurations as you want, with different formats and specifications
and even different packages which should be used to read the model with `domainModelPackages`.

Use a directory of its own for `fileOutputDir`, e.g. `layout.buildDirectory.dir("dlc")`, not the build directory
itself: Gradle treats the whole directory as output of the task. Set to `layout.buildDirectory`, it contains the
outputs of other tasks (e.g. `build/classes`), so running `createDiagram` together with other tasks like
`./gradlew build createDiagram` fails Gradle's task validation ("uses this output of task ':createDiagram' without
declaring an explicit or implicit dependency").

The specified DomainModel must be complete an self-contained. All classes that the model consists of must be defined within the `domainModelPackages`.
To render only a specific part of the model, use the `explicitlyIncludedPackages`configuration option.

Currently the DLC Gradle plugin is only published to Maven Central without a gradle plugin marker artifact. 
To use it, you have to specify a special resolution strategy in your `settings.gradle`:
```groovy
pluginManagement {

    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "io.domainlifecycles.dlc-gradle-plugin") {
                useModule("io.domainlifecycles:dlc-gradle-plugin:3.5.0")
            }
        }
    }
}
```

\
You can rename `diagramNomnoml` and `diagramSvg` of course according to your needs, however it's important
to specify some name, otherwise Gradle is not able to read the configuration properly.

Currently supported formats are:
- `nomnoml`
- `svg` (you need Docker installed on the machine running the plugin)

If you create a Nomnoml file, you can use https://www.nomnoml.com/ to create a diagram manually, 
or you try the built in plugin function, that spins up a Docker container to convert nomnoml to SVG.

For all options see [below](#general-dlc-plugin-configuration-options)

#### Run
```bash
gradle createDiagram
```

### Serialize Mirror
Besides creating class diagrams, the plugin is also able to generate a JSON-File containing your domain model.

#### Configuration
An example configuration in your project could look like the following:
```groovy
dlcGradlePlugin {
    serializeMirror {
        serializations {
            serial {
                domainModelPackages = ["io.domainlifecycles.test"]
            }
        }
    }
}
```
Each entry within `serializations` needs a name of its own (`serial` above), which you can choose freely, and the
packages the model should be read from (`domainModelPackages`). Optionally, you can specify the name of the JSON file
(`fileName`, including the file extension, default `mirror.json`). Several entries create several JSON files.

The specified DomainModel must be complete and self-contained.
All classes that the model consists of must be defined within the `domainModelPackages`.

#### Packaging the mirror with your application
As soon as at least one serialization is configured, `serializeMirror` is part of the build (e.g. `./gradlew build`):
it runs after the compilation and writes the JSON file to `build/generated/dlc/mirror/META-INF/dlc`. This directory
is added to the output of the main source set, so the file is packaged as `META-INF/dlc/mirror.json` into the jar
(or Spring Boot's `bootJar`), and it is available on the classpath of your tests. The file always reflects the
current domain classes, and nothing is generated into `src`. Without any serialization configured, `serializeMirror`
is not part of the build. To skip it, set the Gradle property `dlc.serializeMirror.skip`, e.g.
`./gradlew build -Pdlc.serializeMirror.skip`.

At runtime, DLC's Spring Boot autoconfiguration reads `META-INF/dlc/mirror.json` from the classpath, so keep the
default `fileName` for the mirror read at runtime. But the configured base packages take precedence: if
`dlcMirrorBasePackages` (`@EnableDlc`) or `dlc.features.mirror.base-packages` is set, the mirror is built by reflection
at application start, and the JSON file is ignored. Without a mirror serialization configured (and without the JSON
file), the base packages are required. See the
[Domain Autoconfig](../dlc-spring-boot-autoconfig/readme.md#1-domain-autoconfig-dlcdomainautoconfiguration) for details.

`serializeMirror` covers the project the plugin is applied to: its own classes and its classpath (including the
projects it depends on). It does not aggregate the subprojects like `createDiagram` does. In a multi-project build,
apply the plugin to the project whose artifact should contain the mirror, typically your application project,
which depends on all domain projects. Don't configure serializations in several projects ending up on the same
classpath: only the first `META-INF/dlc/mirror.json` found is read at runtime (the autoconfiguration logs a warning
if it finds more than one).

If you want to write the JSON file somewhere else, e.g. to commit it, set `fileOutputDir`:
```groovy
dlcGradlePlugin {
    serializeMirror {
        fileOutputDir = layout.projectDirectory.dir("src/main/resources/META-INF/dlc")
        serializations {
            serial {
                domainModelPackages = ["io.domainlifecycles.test"]
            }
        }
    }
}
```
With a custom `fileOutputDir`, `serializeMirror` is not part of the build, but only runs when called explicitly.

#### Run
```bash
gradle serializeMirror
```

### Diagram-Viewer Integration 
If you have an instance of the [Diagram-Viewer](https://github.com/esentri/diagram-viewer) app running, whether it be on your local machine or on a hosted platform,
you are able to quickly create new or update existing projects, without the need to upload a packaged archive file of
your project in the UI.

The Diagram-Viewer is open source and available on GitHub: [esentri/diagram-viewer](https://github.com/esentri/diagram-viewer).

#### Configuration
An example configuration in your project could look like the following:
```groovy
dlcGradlePlugin {
    domainModelUpload {
        domainModelPackages = ["io.domainlifecycles.test"]
        projectName = "test-project"
        apiKey = "<YOUR-API-KEY>"
        diagramViewerBaseUrl = "http://localhost:8090"
        runStaticAnalysis = true
        streamUpload = false
        staticAnalysisCacheSize = 5000
        staticAnalysisPackages = ["io.domainlifecycles.test"]
        uploadRequestTimeoutMinutes = 5
    }
}
```
Specify the packages you want to be scanned by the Diagram-Viewer. These can later on be changed, or your diagrams 
can be specified even further.
You can generate a new API-Key by clicking on the profile tab in the Diagram-Viewer App.
All classes that the model consists of must be defined within the `domainModelPackages`.

By default (`runStaticAnalysis = true`), the plugin additionally runs a static analysis of the compiled
domain classes and uploads its result (`DomainCalls`) alongside the domain model, so the Diagram-Viewer
can offer flow based diagram filtering (see [static analysis](../static-analysis/readme.md) and
[restricting a diagram to a flow](../domain-diagrammer/readme.md#restricting-a-diagram-to-a-flow)).
Set `runStaticAnalysis = false` to upload only the domain model, skipping the analysis.

For a domain of a few hundred types the uploaded JSON (domain model plus static analysis result) can
already reach the tens of megabytes, so the upload request is gzip-compressed (`Content-Encoding: gzip`)
before being sent - your Diagram-Viewer endpoint needs to decompress the request body accordingly. The
plugin also applies a 10 second connect timeout and an overall request timeout of 5 minutes by default, so an
unreachable or slow Diagram-Viewer fails the build instead of hanging it indefinitely. For very large domains
raise the request timeout via `uploadRequestTimeoutMinutes`.

The static analysis records calls on domain types only: a call on a type outside the domain (JDK, library or DLC
types, e.g. `value.toString()` on an `Object`) does not tell which domain type it reaches and would otherwise
connect the caller with every domain type implementing the called method. Set
`staticAnalysisExpandNonDomainDispatch` to `true` to expand such calls anyway.

By default, the (already gzip-compressed) request body is assembled completely in memory before being
sent. Set `streamUpload = true` to instead stream it directly into the HTTP request as it is produced -
this avoids ever holding the complete JSON in memory (and, since the compressed size is then not known
upfront, sends the request with chunked transfer encoding). This is opt-in rather than the default,
since it trades a lower, flatter memory footprint for a background thread producing the body while the
request is in flight; for very large domains it can be the difference between comfortably fitting into
a build's memory budget and risking an `OutOfMemoryError`, while for smaller domains the default is
simpler and sufficiently efficient.

The static analysis itself keeps memory bounded by caching only up to `staticAnalysisCacheSize` classes
(domain, JDK and library classes alike) at a time while resolving method bodies; classes evicted from
the cache are simply re-parsed from the classpath on the next access. The default, `5000`, avoids most
re-parsing even for large domains; since the cache only holds the classes actually parsed, smaller projects do
not pay for it. In a real world project (about 4,800 mirrored types) it made the analysis about 13 % faster than
the former default of `500`, with no measurable increase of the heap needed. Lower it to cap memory usage
further (at the cost of more re-parsing).

By default, the static analysis also considers only classes in `domainModelPackages` (and their
sub-packages) - not the project's entire classpath, which for a large multi-module project can be
considerably more expensive to scan. Set `staticAnalysisPackages` to restrict (or widen) this
explicitly, e.g. to also include an infrastructure package holding the concrete implementations of
your domain's repository/outbound-service interfaces - a concrete implementation outside the analyzed
packages is not found, the same as if it were simply missing from the classpath.

#### Run
```bash
gradle domainModelUpload
```

### Supported Gradle versions

The DLC Gradle plugin requires **Gradle 8.7 or newer**. It is tested with Gradle 8.7, 8.8, 8.9, 8.10.2, 8.12,
8.14.3, 9.0.0 and 9.8.0 (on Java 17).

Older Gradle versions fail while applying the plugin, e.g.:
- Gradle 7.x and 8.0: `Failed to create Jar file ... jackson-core-3.x.jar`, caused by
  `Unsupported class file major version 65` - these Gradle versions cannot process the Java 21 classes contained
  in Jackson 3, which the plugin depends on.
- Gradle 8.5 and 8.6: `Could not create an instance of type
  io.domainlifecycles.plugin.extensions.SerializationConfigurationExtension`, caused by a
  `GenericSignatureFormatError`.

## DLC-Maven-Plugin

### Class-Diagram
The plugin is able to create class diagrams in various formats of your implemented domain model.

#### Configuration
An example configuration in your project's build plugins could look like the following:
```xml
<build>
    <plugins>
        <plugin>
            <groupId>io.domainlifecycles</groupId>
            <artifactId>dlc-maven-plugin</artifactId>
            <version>3.5.0</version>
            <executions>
                <execution>
                    <id>createDiagramNomnoml</id>
                    <phase>compile</phase>
                    <goals>
                        <goal>createDiagram</goal>
                    </goals>
                    <configuration>
                        <fileOutputDir>target</fileOutputDir>
                        <diagrams>
                            <diagram>
                                <domainModelPackages>
                                    <domainModelPackage>io.domainlifecycles.test</domainModelPackage>
                                </domainModelPackages>
                                <format>nomnoml</format>
                                <fileName>diagram</fileName>
                            </diagram>
                            <diagram>
                                <domainModelPackages>
                                    <domainModelPackage>io.domainlifecycles.test</domainModelPackage>
                                </domainModelPackages>
                                <explicitlyIncludedPackages>
                                    <explicitlyIncludedPackage>io.domainlifecycles.test.mycontext</explicitlyIncludedPackage>
                                </explicitlyIncludedPackages>
                                <format>svg</format>
                                <fileName>diagram-mycontext</fileName>
                                <aggregateRootStyle>fill=#333333 bold</aggregateRootStyle>
                            </diagram>
                        </diagrams>
                    </configuration>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```
You need to specify an output directory, where your file will be saved to with `fileOutputDir`.
Below that you can specify as many diagram configurations as you want, with different formats and specifications
and even different packages which should be used to read the model with `domainModelPackages`.

Currently supported formats are:
- `nomnoml`
- `svg` (you need Docker installed on the machine running the plugin)

If you create a Nomnoml file, you can use https://www.nomnoml.com/ to create a diagram manually,
or you try the built in plugin function, that spins up a Docker container to convert nomnoml to SVG.

#### Run
The goal runs as part of the Maven phase the execution is bound to (`compile` above), e.g. with `mvn compile`.
To run it on its own, call the goal together with the id of the execution holding its configuration:
```bash
mvn dlc:createDiagram@createDiagramNomnoml
```

### Serialize Mirror
Besides creating class diagrams, the plugin is also able to generate a JSON-File containing your domain-model.

#### Configuration
An example configuration in your project could look like the following:
```xml
<build>
    <plugins>
        <plugin>
            <groupId>io.domainlifecycles</groupId>
            <artifactId>dlc-maven-plugin</artifactId>
            <version>3.5.0</version>
            <executions>
                <execution>
                    <id>serializeMirror</id>
                    <goals>
                        <goal>serializeMirror</goal>
                    </goals>
                    <configuration>
                        <serializations>
                            <serialization>
                                <domainModelPackages>
                                    <domainModelPackage>io.domainlifecycles.test</domainModelPackage>
                                </domainModelPackages>
                            </serialization>
                        </serializations>
                    </configuration>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```
Each `serialization` needs the packages the model should be read from (`domainModelPackages`). Optionally, you can
specify the name of the JSON file (`fileName`, including the file extension, default `mirror.json`). Several
entries create several JSON files.

The specified DomainModel must be complete and self-contained.
All classes that the model consists of must be defined within the `domainModelPackages`.

#### Packaging the mirror with your application
The goal is bound to the phase `process-classes` by default: it runs after the compilation, before the tests and the
packaging, and writes the JSON file to `target/classes/META-INF/dlc`. So the file is packaged as
`META-INF/dlc/mirror.json` into the jar (or the Spring Boot jar), and it is available on the classpath of your tests.
The file always reflects the current domain classes, and nothing is generated into `src`. As usual with Maven, the
goal only runs as part of the build if an execution is configured. To skip it, set the property
`dlc.serializeMirror.skip`, e.g. `mvn package -Ddlc.serializeMirror.skip`.

At runtime, DLC's Spring Boot autoconfiguration reads `META-INF/dlc/mirror.json` from the classpath, so keep the
default `fileName` for the mirror read at runtime. But the configured base packages take precedence: if
`dlcMirrorBasePackages` (`@EnableDlc`) or `dlc.features.mirror.base-packages` is set, the mirror is built by reflection
at application start, and the JSON file is ignored. Without a mirror serialization configured (and without the JSON
file), the base packages are required. See the
[Domain Autoconfig](../dlc-spring-boot-autoconfig/readme.md#1-domain-autoconfig-dlcdomainautoconfiguration) for details.

The goal covers the module it is executed in: its own classes and its classpath (including the reactor modules it
depends on). It does not aggregate the reactor like `createDiagram` does. In a multi-module build, configure the
execution in the module whose artifact should contain the mirror, typically your application module, which depends
on all domain modules (if you define the plugin in a parent POM, put it into `pluginManagement` and declare the
execution in that module only). Don't configure the execution in several modules ending up on the same classpath:
only the first `META-INF/dlc/mirror.json` found is read at runtime (the autoconfiguration logs a warning if it finds
more than one).

If you want to write the JSON file somewhere else, e.g. to commit it, set `fileOutputDir` (relative paths are resolved
against the module's base directory), and run the goal explicitly instead of binding it to a phase:
```xml
<execution>
    <id>serializeMirror</id>
    <phase>none</phase>
    <goals>
        <goal>serializeMirror</goal>
    </goals>
    <configuration>
        <fileOutputDir>src/main/resources/META-INF/dlc</fileOutputDir>
        <!-- serializations as above -->
    </configuration>
</execution>
```

#### Run
The goal runs as part of the build, e.g. with `mvn package`, as it is bound to the phase `process-classes` by default.
To run it on its own, call the goal together with the id of the execution holding its configuration (the classes
have to be compiled before):
```bash
mvn compile dlc:serializeMirror@serializeMirror
```

### Diagram-Viewer Integration
If you have an instance of the [Diagram-Viewer](https://github.com/esentri/diagram-viewer) app running, whether it be on your local machine or on a hosted platform,
you are able to quickly create new or update existing projects, without the need to upload a packaged archive file of
your project in the UI.

The Diagram-Viewer is open source and available on GitHub: [esentri/diagram-viewer](https://github.com/esentri/diagram-viewer).

#### Configuration
An example configuration in your project could look like the following:
```xml
<build>
    <plugins>
        <plugin>
            <groupId>io.domainlifecycles</groupId>
            <artifactId>dlc-maven-plugin</artifactId>
            <version>3.5.0</version>
            <executions>
                <execution>
                    <id>upload</id>
                    <phase>compile</phase>
                    <goals>
                        <goal>uploadDomainModel</goal>
                    </goals>
                    <configuration>
                        <domainModelPackages>
                            <domainModelPackage>io.domainlifecycles.test</domainModelPackage>
                        </domainModelPackages>
                        <diagramViewerBaseUrl>http://localhost:8090</diagramViewerBaseUrl>
                        <apiKey>YOUR-API-KEY</apiKey>
                        <projectName>test-project</projectName>
                        <runStaticAnalysis>true</runStaticAnalysis>
                        <streamUpload>false</streamUpload>
                        <staticAnalysisCacheSize>5000</staticAnalysisCacheSize>
                        <staticAnalysisPackages>
                            <staticAnalysisPackage>io.domainlifecycles.test</staticAnalysisPackage>
                        </staticAnalysisPackages>
                        <uploadRequestTimeoutMinutes>5</uploadRequestTimeoutMinutes>
                    </configuration>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```
Specify the packages you want to be scanned by the Diagram-Viewer. These can later on be changed, or your diagrams
can be specified even further.
You can generate a new API-Key by clicking on the profile tab in the Diagram-Viewer App.
All classes that the model consists of must be defined within the `domainModelPackages`.

By default (`runStaticAnalysis` defaults to `true`), the plugin additionally runs a static analysis of the
compiled domain classes and uploads its result (`DomainCalls`) alongside the domain model, so the
Diagram-Viewer can offer flow based diagram filtering (see [static analysis](../static-analysis/readme.md)
and [restricting a diagram to a flow](../domain-diagrammer/readme.md#restricting-a-diagram-to-a-flow)).
Set `<runStaticAnalysis>false</runStaticAnalysis>` to upload only the domain model, skipping the analysis.

For a domain of a few hundred types the uploaded JSON (domain model plus static analysis result) can
already reach the tens of megabytes, so the upload request is gzip-compressed (`Content-Encoding: gzip`)
before being sent - your Diagram-Viewer endpoint needs to decompress the request body accordingly. The
plugin also applies a 10 second connect timeout and an overall request timeout of 5 minutes by default, so an
unreachable or slow Diagram-Viewer fails the build instead of hanging it indefinitely. For very large domains
raise the request timeout via `uploadRequestTimeoutMinutes`.

The static analysis records calls on domain types only: a call on a type outside the domain (JDK, library or DLC
types, e.g. `value.toString()` on an `Object`) does not tell which domain type it reaches and would otherwise
connect the caller with every domain type implementing the called method. Set
`staticAnalysisExpandNonDomainDispatch` to `true` to expand such calls anyway.

By default, the (already gzip-compressed) request body is assembled completely in memory before being
sent. Set `<streamUpload>true</streamUpload>` to instead stream it directly into the HTTP request as it
is produced - this avoids ever holding the complete JSON in memory (and, since the compressed size is
then not known upfront, sends the request with chunked transfer encoding). This is opt-in rather than
the default, since it trades a lower, flatter memory footprint for a background thread producing the
body while the request is in flight; for very large domains it can be the difference between
comfortably fitting into a build's memory budget and risking an `OutOfMemoryError`, while for smaller
domains the default is simpler and sufficiently efficient.

The static analysis itself keeps memory bounded by caching only up to `staticAnalysisCacheSize` classes
(domain, JDK and library classes alike) at a time while resolving method bodies; classes evicted from
the cache are simply re-parsed from the classpath on the next access. The default, `5000`, avoids most
re-parsing even for large domains; since the cache only holds the classes actually parsed, smaller projects do
not pay for it. In a real world project (about 4,800 mirrored types) it made the analysis about 13 % faster than
the former default of `500`, with no measurable increase of the heap needed. Lower it to cap memory usage
further (at the cost of more re-parsing).

By default, the static analysis also considers only classes in `domainModelPackages` (and their
sub-packages) - not the project's entire classpath, which for a large multi-module project can be
considerably more expensive to scan. Set `staticAnalysisPackages` to restrict (or widen) this
explicitly, e.g. to also include an infrastructure package holding the concrete implementations of
your domain's repository/outbound-service interfaces - a concrete implementation outside the analyzed
packages is not found, the same as if it were simply missing from the classpath.

#### Run
The goal runs as part of the Maven phase the execution is bound to (`compile` above), e.g. with `mvn compile`.
To run it on its own, call the goal together with the id of the execution holding its configuration:
```bash
mvn dlc:uploadDomainModel@upload
```

## General DLC plugin configuration options

Currently supported formats are:
- `nomnoml`
- `svg` (you need Docker installed on the machine running the plugin)

Supported Diagram configuration options are
- aggregateRootStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- aggregateFrameStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- entityStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- valueObjectStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- enumStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- identityStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- domainEventStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- domainCommandStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- applicationServiceStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- domainServiceStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- repositoryStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- readModelStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- queryHandlerStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- outboundServiceStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- factoryStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- nonDomainClassStyle: e.g "fill=#333333 bold" (see [Nomnoml](https://www.nomnoml.com/) style definitions)
- font: e.g. "Calibri", "Arial"
- direction: "right" or "down"
- ranker: network-simplex | tight-tree | longest-path, see [Nomnoml](https://www.nomnoml.com/)
- acycler: see [Nomnoml](https://www.nomnoml.com/)
- backgroundColor: e.g. #eee8d5 (default is transparent)
- classesBlacklist: list of full qualified classnames (classes are excluded)
- showFields: boolean, default true
- showFullQualifiedClassNames: boolean, default false
- showAssertions: boolean, default true
- showMethods: boolean, default true
- showOnlyPublicMethods: boolean, default true
- showAggregates: boolean, default true
- showAggregateFields: boolean, default true
- showAggregateMethods: boolean, default true
- showOnlyAggregateFrames: boolean, default false (a central switch for all aggregates: each aggregate is drawn as its frame only, without the classes, relationships and notes inside; the relationships from outside connect the frame and are still drawn)
- showDomainEvents: boolean, default true
- showDomainEventFields: boolean, default false
- showDomainEventMethods: boolean, default false
- showDomainCommands: boolean, default true
- showOnlyTopLevelDomainCommandRelations: boolean, default true
- showDomainCommandFields: boolean, default false
- showDomainCommandMethods: boolean, default false
- showDomainServices: boolean, default true
- showDomainServiceFields: boolean, default false
- showDomainServiceMethods: boolean, default true
- showApplicationServices: boolean, default true
- showApplicationServiceFields: boolean, default false
- showApplicationServiceMethods: boolean, default true
- showRepositories: boolean, default true
- showRepositoryFields: boolean, default false
- showRepositoryMethods: boolean, default true
- showReadModels: boolean, default true
- showReadModelFields: boolean, default true
- showReadModelMethods: boolean, default false
- showQueryHandlers: boolean, default true
- showQueryHandlerFields: boolean, default false
- showQueryHandlerMethods: boolean, default false
- showOutboundServices: boolean, default true
- showOutboundServiceFields: boolean, default false
- showOutboundServiceMethods: boolean, default true
- showFactories: boolean, default true
- showFactoryFields: boolean, default false
- showFactoryMethods: boolean, default true
- showFactoryRelations: boolean, default true (a class creating another domain type by its factory methods - the creating methods of a `Factory` or the methods annotated with `@FactoryMethod` - is connected to it by a `<<creates>>` relationship labeled with these methods, qualified by their class (e.g. `Appointment.invite`); the factory methods of other classes than factories are marked with `«factory»`)
- showUnspecifiedServiceKinds: boolean, default true
- showUnspecifiedServiceKindFields: boolean, default false
- showUnspecifiedServiceKindMethods: boolean, default false
- showNonDomainClasses: boolean, default true (classes not implementing any domain marker interface are drawn too, but only when they have a relationship - in either direction - to a service kind)
- showNonDomainClassFields: boolean, default false
- showNonDomainClassMethods: boolean, default true
- maxInlinedValueObjectFields: int, default 2 (value objects with at most this many fields are shown inline, as field of the class referencing them, instead of as class of their own connected by a composition; a field holding a value object shown inline counts as one field, a collection of value objects is never shown inline, 0 inlines none)
- callApplicationServiceDriver: boolean, default false
- fieldBlacklist: field names to be excluded in field list, default "concurrencyVersion"  
- methodBlacklist: method names to be excluded in field list, default "builder", "validate", "concurrencyVersion", "id", "findResultById", "publish", "increaseVersion", "equals", "hashCode", "toString"
- showInheritedMembersInClasses: boolean, default true
- showObjectMembersInClasses: boolean, default true
- multiplicityInLabel: boolean, default true
- fieldStereotypes: boolean, default true
- includeConnectedTo: list of full qualified classnames (all classes connected are included)
- includeConnectedToIngoing: list of full qualified classnames (classes and ingoing connected classes are included)
- includeConnectedToOutgoing: : list of full qualified classnames (classes and outgoing connected classes are included)
- includeConnectedToIngoingDepth: int, default 0 (up to how many steps the ingoing connections of `includeConnectedToIngoing` are followed - "what leads to it"; `1` includes the classes directly connected; `0` or negative follows the complete path)
- includeConnectedToOutgoingDepth: int, default 0 (up to how many steps the outgoing connections of `includeConnectedToOutgoing` are followed - "what does it lead to"; `0` or negative follows the complete path)
  - a class may be named in `includeConnectedToIngoing` and `includeConnectedToOutgoing` at once (what leads to it and what it leads to), as well as in `excludeConnectedToIngoing` and `excludeConnectedToOutgoing`; it must not be included and excluded at once, nor named in `includeConnectedTo` and a directed include option
- excludeConnectedToIngoing: : list of full qualified classnames (classes and ingoing connected classes are excluded)
- excludeConnectedToOutgoing: : list of full qualified classnames (classes and outgoing connected classes are excluded)
- explicitlyIncludedPackages: list of packages explicitly included in the diagram
- showAllInheritanceStructures: boolean, default false
- showInheritanceStructuresInAggregates: boolean, default true
- showInheritanceStructuresForServiceKinds: boolean, default false
- showInheritanceStructuresForReadModels: boolean, default false
- showInheritanceStructuresForDomainEvents: boolean, default false
- showInheritanceStructuresForDomainCommands: boolean, default false
- showRelationshipLabels: boolean, default true
- showRelationshipStereotypes: boolean, default true
- includeFlowsFrom: list of flow starting points (see [Restricting a diagram to a flow](#restricting-a-diagram-to-a-flow)), default none (flow-based filtering disabled)
- includeFlowsTo: list of flow target points, the backward counterpart of `includeFlowsFrom` (see [Restricting a diagram to a flow](#restricting-a-diagram-to-a-flow)), default none (backward flow-based filtering disabled)
- showFlowCallRelations: boolean, default false (with `includeFlowsFrom`/`includeFlowsTo`, a service kind or non-domain class calling another service kind or non-domain class in a flow is connected to it by a `<<calls>>` relationship, directed from the caller to the called class and labeled with the called methods, if no other relationship connects them; one calling a read model or aggregate is connected to it, if no path of relationships - e.g. over its query handler or repository - leads there yet; switched on without `includeFlowsFrom`/`includeFlowsTo`, the build fails, as only these trigger the static analysis the calls are taken from)
- showOnlyFlowMethods: boolean, default true (with `includeFlowsFrom`/`includeFlowsTo`, the classes taking part in a flow show only the methods called in it; classes shown for another reason, e.g. as part of an aggregate or read model, show their methods as without flow)
- flowMaxDepth: integer, maximum depth a flow is followed to, default unlimited
- flowFollowEvents: boolean, whether a flow follows published DomainEvents to their listening methods, default true
- flowFollowImplementations: boolean, whether a flow follows the dispatch from an interface/abstract method into its implementations, default true
- flowExcludeAccessors: boolean, whether simple accessor methods (getters/setters) are excluded from a followed flow, default false
- staticAnalysisPackages: list of packages the static analysis (triggered by `includeFlowsFrom`) restricts itself to, default `domainModelPackages` (see [Restricting a diagram to a flow](#restricting-a-diagram-to-a-flow))
- nonDomainExcludedSupertypePackages: list of packages whose types, as superclass or interface, exclude a class from the mirrored non-domain classes, default `["org.jooq"]` (leaves out the code jOOQ generates); an empty list also means this default (see [Leaving generated code out](#leaving-generated-code-out))
- nonDomainExcludedPackages: list of packages whose classes are not mirrored as non-domain classes, default none (see [Leaving generated code out](#leaving-generated-code-out))

## Restricting a diagram to a flow

Besides the structural filters above (packages, blacklists, connection filters), a diagram can be restricted to the
classes taking part in one or more concrete flows through the domain. A flow starts at a domain command, a domain
event, or any other domain method, and follows method calls, the dispatch into implementations, published
DomainEvents together with the methods listening to them, and the methods processing a DomainCommand.

This is configured with `includeFlowsFrom`, a list of flow starting points. Each entry is a fully qualified type
name, optionally followed by `#methodName`:
- a DomainCommand or DomainEvent type name starts the flow(s) triggered by it
- any other domain type name starts the flows of all its methods
- `type#methodName` starts the flows of all overloads of that method

Several entries are combined (their reached classes are unioned). The restriction only ever narrows an already
configured diagram: a class outside `domainModelPackages`/`explicitlyIncludedPackages` or on the `classesBlacklist`
stays out, even when the flow reaches it.

`includeFlowsTo` is the backward counterpart of `includeFlowsFrom`: instead of "what does this lead
to", it restricts the diagram to "what leads into this" - the entry channels (callers, event
publishers, and, for an aggregate/read model, its managing repository/providing query handler)
through which a type or method is reached. It uses the same entry syntax, except a domain command
can never be a target (nothing leads *into* a command in the analyzed data - it can still appear as
a reached node when a target is found to process it). `includeFlowsFrom` and `includeFlowsTo` can be
set together; their reached classes are united.

Since determining which classes take part in a flow requires analyzing the compiled domain classes, configuring
`includeFlowsFrom` and/or `includeFlowsTo` makes the plugin run a static (bytecode) analysis of your domain classes
as part of diagram generation. This is skipped whenever neither is configured for a diagram. `flowMaxDepth`,
`flowFollowEvents`, `flowFollowImplementations` and `flowExcludeAccessors` further tune how far/what such a flow
traversal follows, in either direction; they have no effect unless `includeFlowsFrom` or `includeFlowsTo` is also
set.

The static analysis keeps memory bounded by caching only up to a fixed number of classes at a time while
resolving method bodies; classes evicted from the cache are simply re-parsed from the classpath on the
next access. Configure this via `staticAnalysisCacheSize` on the `diagram` task configuration itself
(not per diagram, since one analysis is shared by all diagrams generated in the same run) - see
[Diagram-Viewer Integration](#diagram-viewer-integration) below for the same setting on the upload task.

By default, the static analysis for a given diagram also considers only classes in that diagram's own
`domainModelPackages` (and their sub-packages) - not the project's entire classpath, which for a large
multi-module project can be considerably more expensive to scan. Set `staticAnalysisPackages` on the
individual `diagram` entry to restrict (or widen) this explicitly, e.g. to also include an
infrastructure package holding the concrete implementations of your domain's repository/outbound-service
interfaces - a concrete implementation outside the analyzed packages is not found, the same as if it
were simply missing from the classpath. Unlike `staticAnalysisCacheSize`, this is configured per diagram,
not on the surrounding `diagram` task, since different diagrams in the same run may restrict to different
flows/packages.

Gradle example, restricted to the flow of the `PlaceOrder` domain command:
```groovy
dlcGradlePlugin {
    diagram {
        fileOutputDir = layout.buildDirectory.dir("dlc")
        staticAnalysisCacheSize = 5000
        diagrams {
            placeOrderFlow {
                domainModelPackages = ["io.domainlifecycles.test"]
                staticAnalysisPackages = ["io.domainlifecycles.test"]
                format = "svg"
                fileName = "place-order-flow"
                includeFlowsFrom = ["io.domainlifecycles.test.order.PlaceOrder"]
                flowMaxDepth = 5
            }
        }
    }
}
```

Maven example (`<staticAnalysisCacheSize>` goes into the surrounding `<configuration>` of the
`createDiagram` execution, alongside `<fileOutputDir>` and `<diagrams>`, not into an individual `<diagram>`;
`<staticAnalysisPackages>` goes into the individual `<diagram>` instead, alongside `<domainModelPackages>`):
```xml
<diagram>
    <domainModelPackages>
        <domainModelPackage>io.domainlifecycles.test</domainModelPackage>
    </domainModelPackages>
    <staticAnalysisPackages>
        <staticAnalysisPackage>io.domainlifecycles.test</staticAnalysisPackage>
    </staticAnalysisPackages>
    <format>svg</format>
    <fileName>place-order-flow</fileName>
    <includeFlowsFrom>
        <includeFlowFrom>io.domainlifecycles.test.order.PlaceOrder</includeFlowFrom>
    </includeFlowsFrom>
    <flowMaxDepth>5</flowMaxDepth>
</diagram>
```

Gradle example, restricted to the entry channels into the `OrderService` domain service:
```groovy
dlcGradlePlugin {
    diagram {
        fileOutputDir = layout.buildDirectory.dir("dlc")
        diagrams {
            orderServiceEntryPoints {
                domainModelPackages = ["io.domainlifecycles.test"]
                format = "svg"
                fileName = "order-service-entry-points"
                includeFlowsTo = ["io.domainlifecycles.test.order.OrderService"]
            }
        }
    }
}
```

Maven example:
```xml
<diagram>
    <domainModelPackages>
        <domainModelPackage>io.domainlifecycles.test</domainModelPackage>
    </domainModelPackages>
    <format>svg</format>
    <fileName>order-service-entry-points</fileName>
    <includeFlowsTo>
        <includeFlowTo>io.domainlifecycles.test.order.OrderService</includeFlowTo>
    </includeFlowsTo>
</diagram>
```

For the full semantics of `includeFlowsFrom`/`includeFlowsTo` and the flow traversal settings, see the domain-diagrammer's
["Restricting a diagram to a flow"](../domain-diagrammer/readme.md#restricting-a-diagram-to-a-flow) section, and for
background on the underlying static analysis, see the [static-analysis readme](../static-analysis/readme.md).

## Leaving generated code out

Classes in the domain model packages that implement no domain marker interface are mirrored as
non-domain classes (see the [mirror](../mirror/readme.md#mirroring-non-domain-classes)). Generated code
is left out of these by default: every class whose superclass or interfaces - direct or inherited - lie
within `org.jooq`, i.e. the table, record, schema and catalog classes jOOQ generates. In a real world
project these made up 95 % of the mirrored non-domain classes' size. Leaving them out also shrinks the
static analysis result considerably, since calls from and to classes that are not mirrored are not
recorded (there: 87 % of all call sites).

All goals/tasks building a domain mirror - the diagram, the mirror serialization and the Diagram-Viewer
upload - accept the same two options:

- `nonDomainExcludedSupertypePackages`: packages whose types, as supertypes, exclude a class; default
  `["org.jooq"]`. Setting it replaces the default, so add `org.jooq` again to keep excluding jOOQ code.
  An empty list also means the default: Maven cannot tell an unconfigured list parameter from an empty
  one. Switching the exclusion off entirely is only possible via the
  [mirror API](../mirror/readme.md#leaving-generated-code-out).
- `nonDomainExcludedPackages`: packages whose classes are not mirrored as non-domain classes (e.g.
  generated code without a common supertype, like jOOQ's `Keys`/`Tables`); default none

```groovy
dlcGradlePlugin {
    domainModelUpload {
        domainModelPackages = ["com.example"]
        nonDomainExcludedPackages = ["com.example.persistence.generated"]
        // ...
    }
}
```

```xml
<configuration>
    <domainModelPackages>
        <domainModelPackage>com.example</domainModelPackage>
    </domainModelPackages>
    <nonDomainExcludedPackages>
        <nonDomainExcludedPackage>com.example.persistence.generated</nonDomainExcludedPackage>
    </nonDomainExcludedPackages>
    <!-- ... -->
</configuration>
```

## How to read DLC Domain Diagrams?

A DLC Domain Diagram is a UML-like diagram generated by analyzing DLC marker interfaces.
These marker interfaces are rendered as stereotypes on the interfaces or classes that extend or implement them.
Only classes and interfaces that implement or extend these marker interfaces are included in the diagram.
Therefore, the diagrams do not represent the complete UML structure of the entire program—they show only the implemented DDD concepts.

For more details, have a look at our [concept description](./../concepts/readme.md).

### Rendered edges

The following list explains how to interpret the rendered edges:
- DomainCommand → ApplicationService:
A DomainCommand is passed to an ApplicationService. The ApplicationService provides a method to process the command.

- ApplicationService → DomainService:
An ApplicationService calls a DomainService.

- ApplicationService → OutboundService:
An ApplicationService calls an OutboundService.

- ApplicationService → Repository:
An ApplicationService calls a Repository.

- ApplicationService → QueryHandler:
An ApplicationService calls a QueryHandler.

- ApplicationService → DomainEvent:
An ApplicationService publishes a DomainEvent.

- DomainService → DomainService:
A DomainService calls another DomainService.

- DomainService → Repository:
A DomainService calls a Repository.

- DomainService → OutboundService:
A DomainService calls an OutboundService.

- DomainService → QueryHandler:
A DomainService calls a QueryHandler.

- DomainService → DomainEvent:
A DomainService publishes a DomainEvent.

- Factory → Aggregate, DomainService → Aggregate, Aggregate → Entity, ...:
A class creates a domain type by its factory methods (`<<creates>>`).

- Repository → Aggregate:
A Repository provides access to an Aggregate.

- Aggregate → DomainEvent:
An Aggregate publishes a DomainEvent.

- QueryHandler → ReadModel:
A QueryHandler provides a ReadModel.

- DomainEvent → Aggregate:
An Aggregate listens for a DomainEvent.

- DomainEvent → ApplicationService:
An ApplicationService listens for a DomainEvent.

- DomainEvent → DomainService:
A DomainService listens for a DomainEvent.

- DomainEvent → OutboundService:
An OutboundService listens for a DomainEvent.

- DomainEvent → QueryHandler:
A QueryHandler listens for a DomainEvent.

### Rendering intheritance
By default, not all inheritance structures are rendered.
The diagram always shows the most concrete implementations of the analyzed classes.

If you want to render all inheritance structures, set `showAllInheritanceStructures` to `true`.
Alternatively, you can enable specific inheritance structures individually by setting their corresponding options to `true.
