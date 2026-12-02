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

package io.domainlifecycles.boot3.autoconfig.configurations;

import io.domainlifecycles.boot3.autoconfig.exception.DLCAutoConfigException;
import io.domainlifecycles.mirror.api.Domain;
import io.domainlifecycles.mirror.api.DomainMirror;
import io.domainlifecycles.mirror.reflect.ReflectiveDomainMirrorFactory;
import io.domainlifecycles.mirror.serialize.DeserializingDomainMirrorFactory;
import io.domainlifecycles.mirror.serialize.jackson2.JacksonDomainSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Core domain configuration for enabling standard domain-related features in the DLC framework.
 * This serves as the foundation for all subsequent dependencies in DLC.
 *
 * @author Mario Herb
 * @author Leon Völlinger
 */
@AutoConfiguration
@ConditionalOnProperty(prefix = "dlc.features.mirror", name = "enabled", havingValue = "true", matchIfMissing = true)
@Deprecated
public class DlcDomainAutoConfiguration implements EnvironmentAware {

    private static final Logger log = LoggerFactory.getLogger(DlcDomainAutoConfiguration.class);

    private Environment environment;

    /**
     * Creates and initializes the domain mirror for the DLC framework.
     * The domain mirror is built by scanning the specified base packages for domain objects
     * and creating reflective metadata about the domain structure.
     * <p>
     * This method ensures that the domain is only initialized once and uses either
     * the configuration properties or the annotation value to determine which packages to scan.
     * </p>
     *
     * @return the initialized DomainMirror instance
     * @throws DLCAutoConfigException if the base packages property is missing or invalid
     */
    @Bean
    public DomainMirror initializedDomain() {
        if (!Domain.isInitialized()) {
            String[] basePackages = environment.getProperty("dlc.features.mirror.base-packages", String[].class);
            if (basePackages == null || basePackages.length == 0) {
                var mirrorSerialized = readSerializedMirror(getClass().getClassLoader());
                if( mirrorSerialized != null){
                    initializeFromSerializedMirror(mirrorSerialized);
                    return Domain.getDomainMirror();
                }
                throw DLCAutoConfigException.fail(
                    "Property 'basePackages' is missing. Make sure you specified a property called " +
                        "'dlc.features.mirror.base-packages' or add a 'dlcMirrorBasePackages' value on the @EnableDLC annotation.");

            }
            Domain.initialize(new ReflectiveDomainMirrorFactory(basePackages));
        }

        return Domain.getDomainMirror();
    }

    /**
     * Initializes the {@link Domain} from the content of a mirror serialized at build time.
     *
     * @param mirrorSerialized the content of {@code META-INF/dlc/mirror.json}
     */
    static void initializeFromSerializedMirror(String mirrorSerialized) {
        Domain.initialize(new DeserializingDomainMirrorFactory(new JacksonDomainSerializer(false)) {
            @Override
            public DomainMirror initializeDomainMirror() {
                return deserializeDomainMirror(mirrorSerialized);
            }
        });
    }

    /**
     * Deserializes the content of a mirror serialized at build time, without initializing the {@link Domain}.
     *
     * @param mirrorSerialized the content of {@code META-INF/dlc/mirror.json}
     * @return the deserialized mirror
     */
    static DomainMirror deserializeSerializedMirror(String mirrorSerialized) {
        return new JacksonDomainSerializer(false).deserialize(mirrorSerialized);
    }

    /**
     * Reads the mirror serialized at build time ({@code META-INF/dlc/mirror.json}) from the classpath.
     *
     * @param classLoader the class loader to read it with
     * @return the content of the first mirror file found on the classpath, or {@code null} if there is none
     */
    static String readSerializedMirror(ClassLoader classLoader) {
        try {
            var resolver = new PathMatchingResourcePatternResolver(classLoader);

            // the same file DeserializingDomainMirrorFactory reads, the first one on the classpath wins
            Resource[] resources = resolver.getResources(
                "classpath*:" + DeserializingDomainMirrorFactory.META_INF_DLC_MIRROR_FILE_PATH);

            List<Resource> existing = Arrays.stream(resources)
                .filter(Objects::nonNull)
                .filter(Resource::exists)
                .toList();

            if (existing.size() > 1) {
                log.warn("Found {} mirror files '{}' on the classpath, using the first one: {}. Make sure only the "
                        + "artifact containing the complete domain model provides a mirror file. All found: {}",
                    existing.size(), DeserializingDomainMirrorFactory.META_INF_DLC_MIRROR_FILE_PATH,
                    describe(existing.get(0)), existing.stream().map(DlcDomainAutoConfiguration::describe).toList());
            }

            if (existing.isEmpty()) return null;
            Resource res = existing.get(0);

            try (var in = res.getInputStream()) {
                String content = StreamUtils.copyToString(in, StandardCharsets.UTF_8);
                return content;
            }
        } catch (Exception e) {
            throw DLCAutoConfigException.fail(
                "Failed reading mirror from 'META-INF/dlc'!");
        }
    }

    private static String describe(Resource resource) {
        try {
            return resource.getURL().toString();
        } catch (IOException e) {
            return resource.getDescription();
        }
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }
}
