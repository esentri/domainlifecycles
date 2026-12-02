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

import io.domainlifecycles.domain.types.ApplicationService;
import io.domainlifecycles.domain.types.DomainService;
import io.domainlifecycles.domain.types.Driver;
import io.domainlifecycles.domain.types.Factory;
import io.domainlifecycles.domain.types.OutboundService;
import io.domainlifecycles.domain.types.QueryHandler;
import io.domainlifecycles.domain.types.Repository;
import io.domainlifecycles.domain.types.ServiceKind;
import io.domainlifecycles.mirror.api.Domain;
import io.domainlifecycles.mirror.api.DomainMirror;
import io.domainlifecycles.mirror.api.ServiceKindMirror;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;
import org.springframework.core.env.Environment;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.util.ClassUtils;

import java.lang.reflect.Modifier;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Autoconfiguration class for enabling service kind bean registration.
 *
 * @author Mario Herb
 */
@AutoConfiguration(after = {
    DlcDomainAutoConfiguration.class,
    DlcJooqPersistenceAutoConfiguration.class})
@ConditionalOnProperty(prefix = "dlc.features.servicekinds", name = "enabled", havingValue = "true", matchIfMissing = true)
@Deprecated
public class DlcServiceKindAutoConfiguration {

    @Bean
    static ServiceKindTwoPassPostProcessor serviceKindTwoPassPostProcessor() {
        return new ServiceKindTwoPassPostProcessor();
    }

    static final class ServiceKindTwoPassPostProcessor
        implements BeanDefinitionRegistryPostProcessor, EnvironmentAware, PriorityOrdered {

        private static final Logger log = org.slf4j.LoggerFactory.getLogger(DlcServiceKindAutoConfiguration.class);

        /**
         * The name of the Domain Mirror bean defined by {@link DlcDomainAutoConfiguration}.
         */
        private static final String DOMAIN_MIRROR_BEAN_NAME = "initializedDomain";

        private Environment environment;

        /**
         * A collection of class names that are considered as candidates.
         */
        private final Set<String> candidateClassNames = new LinkedHashSet<>();

        private BeanDefinitionRegistry registry;

        /**
         * Retrieves the order value of this object for sorting purposes.
         *
         * @return the lowest precedence value -1, indicating that this should be processed
         *         later than others with higher precedence values.
         *         But Spring Bus processing should run afterwards.
         */
        @Override
        public int getOrder() {
            return Ordered.LOWEST_PRECEDENCE-1;
        }

        /**
         * Sets the {@code Environment} instance for this object. This method is typically used
         * in the Spring Framework to inject the {@code Environment} during the initialization phase,
         * enabling access to environment-specific properties and profiles.
         *
         * @param environment the {@code Environment} instance to be set. Must not be null.
         *                    Provides access to property sources and active profiles.
         */
        @Override
        public void setEnvironment(@NonNull Environment environment) {
            this.environment = environment;
        }

        /**
         * Processes the BeanDefinitionRegistry to scan for candidate components that implement or extend
         * the {@link ServiceKind} interface. Identifies and registers class names of valid implementation
         * classes (non-abstract, non-interface) to be further processed or managed within the application
         * context. The packages scanned are {@code dlc.features.servicekinds.packages}, or else the base packages
         * {@code dlc.features.mirror.base-packages}. Without any packages, the candidates are taken from the mirror
         * serialized at build time instead, if there is one.
         *
         * @param registry the BeanDefinitionRegistry used to register or modify bean definitions during
         *                 application context initialization. Must not be null.
         * @throws BeansException in case of errors during the processing of the BeanDefinitionRegistry.
         */
        @Override
        public void postProcessBeanDefinitionRegistry(@NonNull BeanDefinitionRegistry registry) throws BeansException {
            this.registry = registry;

            List<String> packages = Binder.get(environment)
                .bind("dlc.features.servicekinds.packages", Bindable.listOf(String.class))
                .orElse(Binder.get(environment)
                    .bind("dlc.features.mirror.base-packages", Bindable.listOf(String.class))
                    .orElse(List.of()));

            if (packages.isEmpty()) {
                candidateClassNames.addAll(serviceKindClassNamesFromSerializedMirror());
                return;
            }

            var scanner = new ClassPathScanningCandidateComponentProvider(false);
            scanner.addIncludeFilter(new AssignableTypeFilter(ServiceKind.class));

            ClassLoader cl = ClassUtils.getDefaultClassLoader();

            for (String pack : packages) {
                for (var candidate : scanner.findCandidateComponents(pack)) {
                    String className = candidate.getBeanClassName();
                    if (className == null) continue;

                    Class<?> implClass = ClassUtils.resolveClassName(className, cl);

                    if (implClass.isInterface() || Modifier.isAbstract(implClass.getModifiers())) {
                        continue;
                    }

                    candidateClassNames.add(implClass.getName());
                }
            }
        }

        /**
         * Without packages to scan, the ServiceKind classes are taken from the mirror serialized at build time
         * ({@code META-INF/dlc/mirror.json}), which is the Domain Mirror in this case: all concrete ServiceKind
         * classes it contains within its domain model packages (its bounded contexts) are candidates, the same
         * classes a scan of these packages would find.
         *
         * @return the names of the candidate classes, empty if there is no serialized mirror
         */
        private Set<String> serviceKindClassNamesFromSerializedMirror() {
            ClassLoader cl = ClassUtils.getDefaultClassLoader();
            String mirrorSerialized = DlcDomainAutoConfiguration.readSerializedMirror(cl);
            if (mirrorSerialized == null) return Set.of();

            DomainMirror domainMirror;
            if (Domain.isInitialized()) {
                domainMirror = Domain.getDomainMirror();
            } else if (registry.containsBeanDefinition(DOMAIN_MIRROR_BEAN_NAME)) {
                // DlcDomainAutoConfiguration initializes the Domain from the same file, so it is deserialized once only
                DlcDomainAutoConfiguration.initializeFromSerializedMirror(mirrorSerialized);
                domainMirror = Domain.getDomainMirror();
            } else {
                domainMirror = DlcDomainAutoConfiguration.deserializeSerializedMirror(mirrorSerialized);
            }

            // the mirror also contains types referenced from outside its domain model packages, e.g. DLC's own
            // repository base classes, which a scan of the packages would not find
            List<String> packagePrefixes = domainMirror.getAllBoundedContextMirrors().stream()
                .map(boundedContextMirror -> boundedContextMirror.getPackageName() + ".")
                .toList();

            Set<String> classNames = new LinkedHashSet<>();
            for (ServiceKindMirror serviceKindMirror : domainMirror.getAllServiceKindMirrors()) {
                String className = serviceKindMirror.getTypeName();
                if (serviceKindMirror.isAbstract()) continue;
                if (packagePrefixes.stream().noneMatch(className::startsWith)) continue;
                if (!ClassUtils.isPresent(className, cl)) {
                    log.warn("Skipping ServiceKind {} of the serialized mirror, as it is not on the classpath", className);
                    continue;
                }
                classNames.add(className);
            }
            log.debug("Taking {} ServiceKind classes from the serialized mirror", classNames.size());
            return classNames;
        }

        /**
         * Processes the provided {@code ConfigurableListableBeanFactory} to dynamically register
         * bean definitions for classes whose fully qualified names are listed in {@code candidateClassNames}.
         * This method checks whether each candidate class is already instantiated or registered within
         * the factory before registering it, ensuring no duplicates are created.
         *
         * @param beanFactory the factory used to manage bean definitions in the application context.
         *                    Must not be null.
         * @throws BeansException in case of errors during the processing of the bean factory.
         */
        @Override
        public void postProcessBeanFactory(@NonNull ConfigurableListableBeanFactory beanFactory) throws BeansException {
            if (candidateClassNames.isEmpty() || registry == null) return;

            ClassLoader cl = beanFactory.getBeanClassLoader();
            if (cl == null) cl = ClassUtils.getDefaultClassLoader();

            for (String implClassName : candidateClassNames) {
                Class<?> implClass = ClassUtils.resolveClassName(implClassName, cl);

                String[] existing = beanFactory.getBeanNamesForType(implClass, true, false);
                if (existing != null && existing.length > 0) {
                    log.debug("Skipping registration of {} as it is already defined by the application", implClass.getName());
                    continue;
                }

                String beanName = implClass.getName();
                if (registry.containsBeanDefinition(beanName) || beanFactory.containsBean(beanName)) {
                    log.debug("Skipping registration of bean with name {} as it is already defined by the application", implClass.getName());
                    continue;
                }

                var conflict = false;
                for (Class<?> itf : implClass.getInterfaces()) {
                    if (ServiceKind.class.isAssignableFrom(itf)
                        && !itf.equals(ServiceKind.class)
                        && !itf.equals(Repository.class)
                        && !itf.equals(OutboundService.class)
                        && !itf.equals(ApplicationService.class)
                        && !itf.equals(DomainService.class)
                        && !itf.equals(Driver.class)
                        && !itf.equals(Factory.class)
                        && !itf.equals(QueryHandler.class)
                    ) {
                        if (beanFactory.getBeanNamesForType(itf, true, false).length > 0) {
                            conflict = true;
                            log.warn("Skipping registration of {} as it conflicts with an existing bean of type {}", implClass.getName(), itf.getName());
                            break;
                        }
                    }
                }
                if (conflict) continue;

                RootBeanDefinition bd = new RootBeanDefinition(implClass);
                registry.registerBeanDefinition(beanName, bd);
            }
        }
    }
}
