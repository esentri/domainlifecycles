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

package io.domainlifecycles.plugin.mirror;

import io.domainlifecycles.exception.DLCMavenPluginException;
import io.domainlifecycles.plugins.mirror.MirrorSerializer;
import io.domainlifecycles.plugins.mirror.MirrorSerializerImpl;
import io.domainlifecycles.utils.ClassLoaderUtils;
import io.domainlifecycles.plugins.util.FileIOUtils;

import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;
import org.apache.maven.project.MavenProject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mojo implementation for rendering and saving domain models as JSON files based on Maven project configurations.
 * This goal is executed during the Maven build process and allows serialization of context packages into JSON format,
 * which is then saved to the specified output directory.
 *
 * Annotations:
 * - `@Mojo` specifies the Maven goal name ("serializeMirror"), the required dependency resolution scope, and the default
 *   Maven lifecycle phase it is bound to (PROCESS_CLASSES). That phase follows the compilation and precedes the tests
 *   and the packaging, so by default the JSON files are written into {@code target/classes/META-INF/dlc} and packaged
 *   with the project's artifact.
 * - The goal is not an aggregator: it covers the project it is executed in, i.e. its classes and its classpath
 *   (including the reactor modules it depends on). Configure it in the module whose artifact should contain the mirror.
 *
 * Key responsibilities:
 * - Reading and processing Maven project-specific configurations needed for JSON serialization.
 * - Iterating over the provided serialization configurations to generate JSON representations of domain models.
 * - Utilizing a JSON serializer to process and produce the JSON content.
 * - Saving the generated JSON files to the defined output directory.
 *
 * Configuration parameters:
 * - `project`: The Maven project associated with the execution of this plugin goal.
 * - `fileOutputDir`: Path to the directory where the generated JSON files will be saved. Relative paths are resolved
 *   against the project's base directory.
 * - `skip`: Skips the execution, e.g. with {@code -Ddlc.serializeMirror.skip}.
 * - `serializations`: List of configurations defining the context packages and file name for each JSON output.
 *
 * Logging:
 * - Logs details during the serialization and saving process of each JSON model.
 *
 * Dependencies:
 * - Utilizes `JsonSerializerImpl` for generating the JSON content.
 * - Makes use of helper utilities such as `DLCUtils`, `ClassLoaderUtils`, and `FileIOUtils` for domain model initialization
 *   and file operations.
 *
 * Note:
 * - Proper configuration of the `serializations` parameter and the `fileOutputDir` property is essential for successful execution.
 * - This class is dependent on the `PluginSerializationConfiguration` and a compatible `JsonSerializer` implementation.
 *
 * @author Mario Herb
 * @author Leon Völlinger
 */
@Mojo(
    name = "serializeMirror",
    requiresDependencyResolution = ResolutionScope.COMPILE_PLUS_RUNTIME,
    defaultPhase = LifecyclePhase.PROCESS_CLASSES)
public class MirrorSerializerGoal extends AbstractMojo {

    private final static Logger LOGGER = LoggerFactory.getLogger(MirrorSerializerGoal.class);

    @Parameter(defaultValue = "${project}", readonly = true, required = true)
    private MavenProject project;

    @Parameter(property = "fileOutputDir", defaultValue = "${project.build.outputDirectory}/META-INF/dlc")
    private String fileOutputDir;

    @Parameter(property = "dlc.serializeMirror.skip", defaultValue = "false")
    private boolean skip;

    @Parameter(property = "serializations")
    private List<PluginSerializationConfiguration> serializations;

    private MirrorSerializer mirrorSerializer;

    /**
     * Executes the goal logic to render models and save them as JSON files.
     *
     * This method initializes a {@link MirrorSerializerImpl} instance configured for pretty print JSON output.
     * It iterates through the collection of serialization configurations and processes each one by invoking
     * the {@code renderAndSaveModelAsJson} method for rendering the model and saving it to the output directory.
     *
     * The execution leverages the following:
     * - Instantiation of the {@link MirrorSerializerImpl} for JSON serialization.
     * - Handling of each {@link PluginSerializationConfiguration} to produce corresponding JSON outputs.
     *
     * The JSON files are saved in the directory specified by the `fileOutputDir` field, with filenames
     * determined by each configuration's `fileName` property.
     *
     * This method is a required implementation of the {@code execute()} method inherited from {@link AbstractMojo}.
     */
    @Override
    public void execute() {
        if (skip) {
            LOGGER.info("Skipping Serialize Mirror Goal.");
            return;
        }
        if (serializations == null || serializations.isEmpty()) {
            throw DLCMavenPluginException.fail(
                "No serializations configured. Define at least one <serialization> within <serializations>.");
        }
        LOGGER.info("Running Serialize Mirror Goal...");
        serializations.forEach(this::renderAndSaveModelAsJson);
    }

    private void renderAndSaveModelAsJson(final PluginSerializationConfiguration pluginSerializationConfiguration) {
        List<URL> classPath = ClassLoaderUtils.getParentClasspathFiles(project);

        mirrorSerializer = new MirrorSerializerImpl(true,
            pluginSerializationConfiguration.getNonDomainExcludedSupertypePackages(),
            pluginSerializationConfiguration.getNonDomainExcludedPackages());
        String jsonContent = mirrorSerializer.serialize(classPath, pluginSerializationConfiguration.getDomainModelPackages());
        Path filePath = project.getBasedir().toPath()
            .resolve(fileOutputDir)
            .resolve(pluginSerializationConfiguration.getFileName());

        LOGGER.info("Saving JSON model to {}", filePath);
        FileIOUtils.writeFileTo(filePath, jsonContent);
    }

}
