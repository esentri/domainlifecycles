/*
 *     ___
 *     │   ╲                 _
 *     │    ╲ ___ _ __  __ _(_)_ _
 *     |     ╲ _ ╲ '  ╲╱ _` │ │ ' ╲
 *     |_____╱___╱_│_│_╲__,_│_│_||_|
 *     │ │  (_)╱ _│___ __ _  _ __│ |___ ___
 *     │ │__│ │  _╱ -_) _│ ││ ╱ _│ ╱ -_|_-<
 *     │____│_│_│ ╲___╲__│╲_, ╲__│_╲___╱__╱
 *                      |__╱
 *
 *  Copyright 2019-2025 the original author or authors.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package io.domainlifecycles.plugin;

import io.domainlifecycles.plugin.diagram.CreateDiagramTask;
import io.domainlifecycles.plugin.extensions.DiagramTaskConfigurationExtension;
import io.domainlifecycles.plugin.extensions.DlcGradlePluginExtension;
import io.domainlifecycles.plugin.extensions.DomainModelUploadTaskConfigurationExtension;
import io.domainlifecycles.plugin.extensions.MirrorSerializerTaskConfigurationExtension;
import io.domainlifecycles.plugin.mirror.MirrorSerializerTask;
import io.domainlifecycles.plugin.viewer.UploadDomainModelTask;
import io.domainlifecycles.plugins.viewer.DomainModelUploaderImpl;
import io.domainlifecycles.plugins.exception.DLCPluginsException;
import io.domainlifecycles.plugins.staticanalysis.DomainCallsAnalyzerImpl;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.plugins.ExtensionAware;
import org.gradle.api.plugins.JavaPlugin;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.TaskProvider;

import java.io.File;
import java.nio.file.Path;
import java.util.Map;

/**
 * Implements a Gradle plugin for dynamically configuring and registering tasks related
 * to diagram generation and JSON model rendering during a Gradle build lifecycle.
 *
 * This plugin provides three task configurations that can be customized via Gradle DSL:
 * - Diagram generation (`createDiagram`) through the `DiagramTaskConfigurationExtension`.
 * - JSON model rendering (`serializeMirror`) through the `MirrorSerializerTaskConfigurationExtension`.
 * - Domain model upload (`domainModelUpload`) through the `DomainModelUploadTaskConfigurationExtension`.
 *
 * The plugin defines its main extension, {@code DlcGradlePluginExtension}, which serves as
 * an entry point for setting up these configurations. Specific configurations for diagram
 * and JSON model tasks are additionally handled through the {@code ExtensionAware} interface.
 *
 * Tasks are registered after the project's evaluation phase to ensure all configurations
 * are resolved before task execution.
 *
 * {@code createDiagram} and {@code domainModelUpload} aggregate the classes of the project and all its subprojects.
 * {@code serializeMirror} only covers the project it is applied to (its classes and its classpath): if serializations
 * are configured, the generated JSON model is written below {@code build/generated/dlc/mirror} after compilation and
 * packaged as {@code META-INF/dlc/<fileName>} together with the project's resources. Setting the gradle property
 * {@value #SKIP_SERIALIZE_MIRROR_PROPERTY} skips it.
 *
 * Throws:
 * - {@code DLCPluginsException} if the creation of necessary Gradle plugin extensions fails.
 *
 * @author Leon Völlinger
 */
public class DlcGradlePlugin implements Plugin<Project> {

    /**
     * The gradle property skipping the {@code serializeMirror} task, e.g. {@code -Pdlc.serializeMirror.skip}.
     */
    public static final String SKIP_SERIALIZE_MIRROR_PROPERTY = "dlc.serializeMirror.skip";

    /**
     * Configures and applies the plugin to the given Gradle project. This method initializes
     * the necessary plugin extensions and defines tasks for the project's lifecycle. It registers
     * the tasks "createDiagram", "serializeMirror" and "domainModelUpload" after the project has been evaluated.
     *
     * - The "createDiagram" task generates diagrams based on the configurations provided
     *   by {@code DiagramTaskConfigurationExtension}.
     * - The "serializeMirror" task renders JSON models according to the configurations defined
     *   in the {@code MirrorSerializerTaskConfigurationExtension}.
     * - The "domainModelUpload" task uploads the domain model according to the configurations defined
     *   in the {@code DomainModelUploadTaskConfigurationExtension}.
     *
     * If the required extensions cannot be created, this method throws a {@code DLCPluginsException}.
     *
     * @param project the Gradle project to which this plugin is applied
     */
    @Override
    public void apply(Project project) {
        if (project != project.getRootProject()) {
            project.getLogger().info("DlcGradlePlugin is applied to subproject '{}': createDiagram and domainModelUpload "
                + "only aggregate this project and its subprojects.", project.getPath());
        }

        DlcGradlePluginExtension pluginExtension =
            project.getExtensions().create("dlcGradlePlugin", DlcGradlePluginExtension.class);

        MirrorSerializerTaskConfigurationExtension mirrorSerializerExtension;
        DiagramTaskConfigurationExtension diagramExtension;
        DomainModelUploadTaskConfigurationExtension domainModelUploadTaskConfigurationExtension;

        if (pluginExtension instanceof ExtensionAware extensionAware) {
            mirrorSerializerExtension = extensionAware.getExtensions().create("serializeMirror", MirrorSerializerTaskConfigurationExtension.class);
            diagramExtension = extensionAware.getExtensions().create("diagram", DiagramTaskConfigurationExtension.class);
            domainModelUploadTaskConfigurationExtension = extensionAware.getExtensions()
                .create("domainModelUpload", DomainModelUploadTaskConfigurationExtension.class);
        }
        else {
            throw DLCPluginsException.fail("Could not create Gradle extension of DlcGradlePluginExtension.");
        }

        project.afterEvaluate(proj -> {

            ConfigurableFileCollection totalClassesDirs = project.getObjects().fileCollection();
            ConfigurableFileCollection totalClasspath = project.getObjects().fileCollection();

            // check all project and all sub projects
            project.allprojects(subProject -> {
                // check if Java code available
                subProject.getPlugins().withType(JavaPlugin.class, javaPlugin -> {
                    JavaPluginExtension javaExt = subProject.getExtensions().getByType(JavaPluginExtension.class);
                    SourceSet mainSourceSet = javaExt.getSourceSets().getByName(SourceSet.MAIN_SOURCE_SET_NAME);

                    // aggregate paths
                    totalClassesDirs.from(mainSourceSet.getOutput().getClassesDirs());
                    totalClasspath.from(mainSourceSet.getCompileClasspath());
                });
            });

            // register tasks and aggregated paths
            project.getTasks().register("createDiagram", CreateDiagramTask.class, task -> {
                task.getFileOutputDir().set(diagramExtension.getFileOutputDir());
                task.getDiagrams().addAll(diagramExtension.getDiagrams());
                task.getStaticAnalysisCacheSize().set(
                    diagramExtension.getStaticAnalysisCacheSize().convention(DomainCallsAnalyzerImpl.DEFAULT_CACHE_SIZE));
                task.getClassesDirs().from(totalClassesDirs);
                task.getClasspath().from(totalClasspath);
            });

            registerSerializeMirror(project, mirrorSerializerExtension);

            project.getTasks().register("domainModelUpload", UploadDomainModelTask.class, task -> {
                task.getProjectName().set(domainModelUploadTaskConfigurationExtension.getProjectName());
                task.getApiKey().set(domainModelUploadTaskConfigurationExtension.getApiKey());
                task.getDiagramViewerBaseUrl().set(domainModelUploadTaskConfigurationExtension.getDiagramViewerBaseUrl());
                task.getDomainModelPackages().set(domainModelUploadTaskConfigurationExtension.getDomainModelPackages());
                task.getRunStaticAnalysis().set(domainModelUploadTaskConfigurationExtension.getRunStaticAnalysis().convention(true));
                task.getStreamUpload().set(domainModelUploadTaskConfigurationExtension.getStreamUpload().convention(false));
                task.getStaticAnalysisCacheSize().set(domainModelUploadTaskConfigurationExtension.getStaticAnalysisCacheSize()
                    .convention(DomainCallsAnalyzerImpl.DEFAULT_CACHE_SIZE));
                task.getStaticAnalysisPackages().set(domainModelUploadTaskConfigurationExtension.getStaticAnalysisPackages());
                task.getNonDomainExcludedSupertypePackages().set(domainModelUploadTaskConfigurationExtension.getNonDomainExcludedSupertypePackages());
                task.getNonDomainExcludedPackages().set(domainModelUploadTaskConfigurationExtension.getNonDomainExcludedPackages());
                task.getUploadRequestTimeoutMinutes().set(domainModelUploadTaskConfigurationExtension.getUploadRequestTimeoutMinutes()
                    .convention(DomainModelUploaderImpl.DEFAULT_REQUEST_TIMEOUT_MINUTES));
                task.getStaticAnalysisExpandNonDomainDispatch().set(domainModelUploadTaskConfigurationExtension
                    .getStaticAnalysisExpandNonDomainDispatch().convention(false));
                task.getClassesDirs().from(totalClassesDirs);
                task.getClasspath().from(totalClasspath);
            });
        });

    }

    /**
     * Registers the {@code serializeMirror} task. Unlike the other tasks, it does not aggregate the subprojects:
     * the generated mirror is packaged with this project, so it covers this project's classes and its classpath.
     * It is attached to the build only if serializations are configured and the default output directory is used.
     */
    private static void registerSerializeMirror(Project project,
                                                MirrorSerializerTaskConfigurationExtension mirrorSerializerExtension) {
        Provider<Boolean> skip = project.getProviders().gradleProperty(SKIP_SERIALIZE_MIRROR_PROPERTY)
            .map(value -> !"false".equalsIgnoreCase(value))
            .orElse(false);

        TaskProvider<MirrorSerializerTask> serializeMirrorTask =
            project.getTasks().register("serializeMirror", MirrorSerializerTask.class, task -> {
                task.getFileOutputDir().set(mirrorSerializerExtension.getFileOutputDir());
                task.getSerializations().addAll(mirrorSerializerExtension.getSerializations());
                task.onlyIf("'" + SKIP_SERIALIZE_MIRROR_PROPERTY + "' is not set", t -> !skip.get());
            });

        boolean configured = !mirrorSerializerExtension.getSerializations().isEmpty();
        if (configured && !project.getPlugins().hasPlugin(JavaPlugin.class)) {
            project.getLogger().warn("Serializations for 'serializeMirror' are configured in project '{}', which "
                + "doesn't apply the Java plugin. Apply the DlcGradlePlugin to the project whose artifact should "
                + "contain the mirror.", project.getPath());
        }

        project.getPlugins().withType(JavaPlugin.class, javaPlugin -> {
            SourceSet mainSourceSet = project.getExtensions().getByType(JavaPluginExtension.class)
                .getSourceSets().getByName(SourceSet.MAIN_SOURCE_SET_NAME);

            serializeMirrorTask.configure(task -> {
                task.getClassesDirs().from(mainSourceSet.getOutput().getClassesDirs());
                // the configurations, not the source set's classpaths, which contain the generated mirror itself
                task.getClasspath().from(
                    project.getConfigurations().getByName(JavaPlugin.COMPILE_CLASSPATH_CONFIGURATION_NAME),
                    project.getConfigurations().getByName(JavaPlugin.RUNTIME_CLASSPATH_CONFIGURATION_NAME));
            });

            if (!configured) {
                return;
            }
            if (writesIntoGeneratedResources(project, mirrorSerializerExtension)) {
                mainSourceSet.getOutput().dir(
                    Map.of("builtBy", serializeMirrorTask),
                    project.getLayout().getBuildDirectory()
                        .dir(MirrorSerializerTaskConfigurationExtension.GENERATED_RESOURCES_DIR));
            } else {
                project.getLogger().info("'serializeMirror' writes into a custom 'fileOutputDir', so it is not "
                    + "attached to the build of project '{}'. Run it explicitly.", project.getPath());
            }
        });
    }

    private static boolean writesIntoGeneratedResources(Project project,
                                                        MirrorSerializerTaskConfigurationExtension mirrorSerializerExtension) {
        File outputDir = mirrorSerializerExtension.getFileOutputDir().getAsFile().getOrNull();
        if (outputDir == null) {
            return false;
        }
        File defaultOutputDir = project.getLayout().getBuildDirectory()
            .dir(MirrorSerializerTaskConfigurationExtension.DEFAULT_FILE_OUTPUT_DIR).get().getAsFile();
        return normalize(outputDir).equals(normalize(defaultOutputDir));
    }

    private static Path normalize(File file) {
        return file.toPath().toAbsolutePath().normalize();
    }
}
