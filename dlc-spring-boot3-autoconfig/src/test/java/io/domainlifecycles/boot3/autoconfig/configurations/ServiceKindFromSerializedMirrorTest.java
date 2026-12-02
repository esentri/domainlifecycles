package io.domainlifecycles.boot3.autoconfig.configurations;

import io.domainlifecycles.boot3.autoconfig.model.events.ADomainService;
import io.domainlifecycles.boot3.autoconfig.model.events.AQueryHandler;
import io.domainlifecycles.boot3.autoconfig.model.events.ARepository;
import io.domainlifecycles.boot3.autoconfig.model.events.AnApplicationService;
import io.domainlifecycles.boot3.autoconfig.model.events.AnOutboundService;
import io.domainlifecycles.mirror.api.Domain;
import io.domainlifecycles.mirror.api.DomainMirror;
import io.domainlifecycles.mirror.api.DomainTypeMirror;
import io.domainlifecycles.mirror.reflect.ReflectiveDomainMirrorFactory;
import io.domainlifecycles.mirror.serialize.DeserializingDomainMirrorFactory;
import io.domainlifecycles.mirror.serialize.jackson2.JacksonDomainSerializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.mock.env.MockEnvironment;

import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that the ServiceKind autoconfig takes the ServiceKind classes from the mirror serialized at build time,
 * if no packages to scan are configured.
 */
class ServiceKindFromSerializedMirrorTest {

    private static final List<String> SERVICE_KINDS = List.of(
        ADomainService.class.getName(),
        AQueryHandler.class.getName(),
        ARepository.class.getName(),
        AnApplicationService.class.getName(),
        AnOutboundService.class.getName());

    @TempDir
    Path classpathRoot;

    private ClassLoader originalContextClassLoader;
    private boolean originalInitialized;
    private DomainMirror originalDomainMirror;

    @BeforeEach
    void setUp() throws Exception {
        originalInitialized = (boolean) domainField("initialized").get(null);
        originalDomainMirror = (DomainMirror) domainField("domainMirror").get(null);
        resetDomain(false, null);
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @AfterEach
    void tearDown() throws Exception {
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
        resetDomain(originalInitialized, originalDomainMirror);
    }

    @Test
    void serviceKindsOfTheSerializedMirrorAreRegistered() throws Exception {
        putSerializedMirrorOnClasspath();
        var beanFactory = new DefaultListableBeanFactory();

        process(beanFactory);

        assertThat(beanFactory.getBeanDefinitionNames()).containsExactlyInAnyOrderElementsOf(SERVICE_KINDS);
        assertThat(Domain.isInitialized()).isFalse();
    }

    @Test
    void domainIsInitializedFromTheSerializedMirrorIfTheDomainAutoconfigIsActive() throws Exception {
        putSerializedMirrorOnClasspath();
        var beanFactory = new DefaultListableBeanFactory();
        beanFactory.registerBeanDefinition("initializedDomain", new RootBeanDefinition(Object.class));

        process(beanFactory);

        assertThat(beanFactory.getBeanDefinitionNames()).containsAll(SERVICE_KINDS);
        assertThat(Domain.isInitialized()).isTrue();
        assertThat(Domain.getDomainMirror().getAllServiceKindMirrors())
            .extracting(DomainTypeMirror::getTypeName)
            .containsAll(SERVICE_KINDS);
    }

    @Test
    void nothingIsRegisteredWithoutSerializedMirror() throws Exception {
        Thread.currentThread().setContextClassLoader(new URLClassLoader(new URL[]{classpathRoot.toUri().toURL()},
            originalContextClassLoader));
        var beanFactory = new DefaultListableBeanFactory();

        process(beanFactory);

        assertThat(beanFactory.getBeanDefinitionNames()).isEmpty();
        assertThat(Domain.isInitialized()).isFalse();
    }

    @Test
    void configuredPackagesTakePrecedenceOverTheSerializedMirror() throws Exception {
        putSerializedMirrorOnClasspath();
        var beanFactory = new DefaultListableBeanFactory();

        process(beanFactory, new MockEnvironment()
            .withProperty("dlc.features.servicekinds.packages", "io.domainlifecycles.boot3.autoconfig.model.persistence"));

        assertThat(beanFactory.getBeanDefinitionNames()).isEmpty();
    }

    private static void process(DefaultListableBeanFactory beanFactory) {
        process(beanFactory, new MockEnvironment());
    }

    private static void process(DefaultListableBeanFactory beanFactory, MockEnvironment environment) {
        var postProcessor = new DlcServiceKindAutoConfiguration.ServiceKindTwoPassPostProcessor();
        postProcessor.setEnvironment(environment);
        postProcessor.postProcessBeanDefinitionRegistry(beanFactory);
        postProcessor.postProcessBeanFactory(beanFactory);
    }

    private void putSerializedMirrorOnClasspath() throws Exception {
        var mirror = new ReflectiveDomainMirrorFactory("io.domainlifecycles.boot3.autoconfig.model.events").initializeDomainMirror();
        Path mirrorFile = classpathRoot.resolve(DeserializingDomainMirrorFactory.META_INF_DLC_MIRROR_FILE_PATH);
        Files.createDirectories(mirrorFile.getParent());
        Files.writeString(mirrorFile, new JacksonDomainSerializer(false).serialize(mirror));
        Thread.currentThread().setContextClassLoader(new URLClassLoader(new URL[]{classpathRoot.toUri().toURL()},
            originalContextClassLoader));
    }

    private static void resetDomain(boolean initialized, DomainMirror domainMirror) throws Exception {
        domainField("initialized").set(null, initialized);
        domainField("domainMirror").set(null, domainMirror);
    }

    private static Field domainField(String name) throws NoSuchFieldException {
        Field field = Domain.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
}
