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
 *  Copyright 2019-2026 the original author or authors.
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
import io.domainlifecycles.plugin.extensions.DlcGradlePluginExtension;
import io.domainlifecycles.plugin.extensions.MirrorSerializerTaskConfigurationExtension;
import io.domainlifecycles.plugin.mirror.MirrorSerializerTask;
import io.domainlifecycles.plugin.viewer.UploadDomainModelTask;
import org.gradle.api.Project;
import org.gradle.api.Task;
import org.gradle.api.internal.project.ProjectInternal;
import org.gradle.api.plugins.ExtensionAware;
import org.gradle.api.plugins.JavaPlugin;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.tasks.SourceSet;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that applying the plugin wires up the {@code dlcGradlePlugin} extension (with its
 * nested {@code diagram}, {@code serializeMirror} and {@code domainModelUpload} extensions) and
 * registers the corresponding tasks once the project is evaluated.
 */
public class DlcGradlePluginTest {

    @Test
    void applyRegistersMainExtension() {
        Project project = ProjectBuilder.builder().build();

        project.getPlugins().apply(DlcGradlePlugin.class);

        assertThat(project.getExtensions().findByName("dlcGradlePlugin"))
            .isInstanceOf(DlcGradlePluginExtension.class);
    }

    @Test
    void afterEvaluateRegistersTasksWithDefaultConfiguration() {
        Project project = ProjectBuilder.builder().build();

        project.getPlugins().apply(DlcGradlePlugin.class);
        ((ProjectInternal) project).evaluate();

        Task createDiagram = project.getTasks().findByName("createDiagram");
        Task serializeMirror = project.getTasks().findByName("serializeMirror");
        Task domainModelUpload = project.getTasks().findByName("domainModelUpload");

        assertThat(createDiagram).isInstanceOf(CreateDiagramTask.class);
        assertThat(serializeMirror).isInstanceOf(MirrorSerializerTask.class);
        assertThat(domainModelUpload).isInstanceOf(UploadDomainModelTask.class);
    }

    @Test
    void configuredSerializeMirrorIsAttachedToMainOutput() {
        Project project = javaProjectWithDlcPlugin();
        mirrorSerializerExtension(project).getSerializations().create("serial");
        ((ProjectInternal) project).evaluate();

        assertThat(mainOutputDirs(project)).containsExactly(project.getLayout().getBuildDirectory()
            .dir("generated/dlc/mirror").get().getAsFile());
        assertThat(taskDependencies(project, JavaPlugin.JAR_TASK_NAME))
            .contains(project.getTasks().getByName("serializeMirror"));
    }

    @Test
    void unconfiguredSerializeMirrorIsNotAttachedToMainOutput() {
        Project project = javaProjectWithDlcPlugin();
        ((ProjectInternal) project).evaluate();

        assertThat(mainOutputDirs(project)).isEmpty();
        assertThat(taskDependencies(project, JavaPlugin.JAR_TASK_NAME))
            .doesNotContain(project.getTasks().getByName("serializeMirror"));
    }

    @Test
    void serializeMirrorWritingIntoCustomDirIsNotAttachedToMainOutput() {
        Project project = javaProjectWithDlcPlugin();
        mirrorSerializerExtension(project).getSerializations().create("serial");
        mirrorSerializerExtension(project).getFileOutputDir()
            .set(project.getLayout().getProjectDirectory().dir("src/main/resources/META-INF/dlc"));
        ((ProjectInternal) project).evaluate();

        assertThat(mainOutputDirs(project)).isEmpty();
        assertThat(taskDependencies(project, JavaPlugin.JAR_TASK_NAME))
            .doesNotContain(project.getTasks().getByName("serializeMirror"));
    }

    @Test
    void serializeMirrorRunsAfterCompilationOfItsOwnProjectOnly() {
        Project root = ProjectBuilder.builder().build();
        Project sub = ProjectBuilder.builder().withParent(root).withName("sub").build();
        sub.getPlugins().apply(JavaPlugin.class);
        root.getPlugins().apply(JavaPlugin.class);

        root.getPlugins().apply(DlcGradlePlugin.class);
        mirrorSerializerExtension(root).getSerializations().create("serial");
        ((ProjectInternal) root).evaluate();

        Task serializeMirror = root.getTasks().getByName("serializeMirror");
        assertThat(taskDependencies(root, "serializeMirror"))
            .contains(root.getTasks().getByName(JavaPlugin.COMPILE_JAVA_TASK_NAME))
            .doesNotContain(serializeMirror, sub.getTasks().getByName(JavaPlugin.COMPILE_JAVA_TASK_NAME));
    }

    @Test
    void evaluatesWithoutJavaPlugin() {
        Project project = ProjectBuilder.builder().build();

        project.getPlugins().apply(DlcGradlePlugin.class);
        ((ProjectInternal) project).evaluate();

        assertThat(project.getTasks().findByName(JavaPlugin.PROCESS_RESOURCES_TASK_NAME)).isNull();
        assertThat(project.getTasks().findByName("serializeMirror")).isInstanceOf(MirrorSerializerTask.class);
    }

    private static MirrorSerializerTaskConfigurationExtension mirrorSerializerExtension(Project project) {
        var pluginExtension = (ExtensionAware) project.getExtensions().getByName("dlcGradlePlugin");
        return pluginExtension.getExtensions().getByType(MirrorSerializerTaskConfigurationExtension.class);
    }

    private static Project javaProjectWithDlcPlugin() {
        Project project = ProjectBuilder.builder().build();
        project.getPlugins().apply(JavaPlugin.class);
        project.getPlugins().apply(DlcGradlePlugin.class);
        return project;
    }

    private static Set<File> mainOutputDirs(Project project) {
        return project.getExtensions().getByType(JavaPluginExtension.class).getSourceSets()
            .getByName(SourceSet.MAIN_SOURCE_SET_NAME).getOutput().getDirs().getFiles();
    }

    private static Set<Task> taskDependencies(Project project, String taskName) {
        Task task = project.getTasks().getByName(taskName);
        return Set.copyOf(task.getTaskDependencies().getDependencies(task));
    }
}
