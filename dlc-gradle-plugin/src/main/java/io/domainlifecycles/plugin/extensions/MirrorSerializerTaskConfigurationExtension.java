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

package io.domainlifecycles.plugin.extensions;

import org.gradle.api.NamedDomainObjectContainer;
import org.gradle.api.Project;
import org.gradle.api.file.DirectoryProperty;

import javax.inject.Inject;

/**
 * Represents the configuration for JSON model generation tasks in a Gradle plugin.
 *
 * This class provides the necessary properties and methods to configure the output
 * directory and serialization settings for JSON model generation tasks. It allows
 * users to specify where the JSON files should be generated and define configurations
 * for various serializations.
 *
 * @author Leon Völlinger
 */
public abstract class MirrorSerializerTaskConfigurationExtension {

    /**
     * The directory, relative to the build directory, holding the generated mirror resources. It is added to the
     * output of the main source set, so its content is packaged like regular resources.
     */
    public static final String GENERATED_RESOURCES_DIR = "generated/dlc/mirror";

    /**
     * The default output directory for generated JSON files, relative to the build directory.
     */
    public static final String DEFAULT_FILE_OUTPUT_DIR = GENERATED_RESOURCES_DIR + "/META-INF/dlc";

    /**
     * Creates a new instance of the `MirrorSerializerTaskConfigurationExtension` class.
     *
     * This constructor initializes the default output directory for generated JSON files.
     * The default directory is set to `build/generated/dlc/mirror/META-INF/dlc`. Within this default directory,
     * the generated files are packaged as {@code META-INF/dlc/<fileName>} together with the project's resources.
     *
     * @param project The Gradle project to which this configuration is applied.
     *                Used to determine the project directory and configure the default output directory.
     */
    public MirrorSerializerTaskConfigurationExtension(Project project) {
        getFileOutputDir().convention(project.getLayout().getBuildDirectory().dir(DEFAULT_FILE_OUTPUT_DIR));
    }

    /**
     * Retrieves the directory property specifying the output location for generated JSON files.
     *
     * This method provides a customizable directory property that defines where the JSON
     * output files will be written.
     *
     * @return a {@code DirectoryProperty} representing the output directory for JSON files.
     */
    public abstract DirectoryProperty getFileOutputDir();

    /**
     * Retrieves the container for configuring serialization settings for JSON model generation.
     *
     * This method provides access to a container where multiple serialization configurations
     * can be defined, each specifying properties like context packages and file names for
     * individual serialization configurations.
     *
     * @return a {@code NamedDomainObjectContainer} of {@code SerializationConfigurationExtension}
     *         instances, representing the serialization configurations.
     */
    public abstract NamedDomainObjectContainer<SerializationConfigurationExtension> getSerializations();
}
