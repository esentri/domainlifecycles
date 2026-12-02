package io.domainlifecycles.validation.extend.nested;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Classes loaded while already loaded domain classes are retransformed must be extended too.
 * Runs in a separate JVM, because the extension can only be activated once per JVM.
 */
class ValidationExtensionNestedClassLoadingTest {

    @Test
    void classLoadedDuringRetransformationIsExtended() throws Exception {
        var java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        var process = new ProcessBuilder(java,
            "-XX:+EnableDynamicAgentLoading",
            "-cp", System.getProperty("java.class.path"),
            ExtendAfterOuterLoadedMain.class.getName())
            .inheritIO()
            .start();

        assertThat(process.waitFor(2, TimeUnit.MINUTES)).isTrue();
        assertThat(process.exitValue()).isZero();
    }
}
