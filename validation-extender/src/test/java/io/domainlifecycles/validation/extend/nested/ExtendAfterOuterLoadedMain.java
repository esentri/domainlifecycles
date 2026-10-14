package io.domainlifecycles.validation.extend.nested;

import io.domainlifecycles.assertion.DomainAssertionException;
import io.domainlifecycles.validation.extend.ValidationDomainClassExtender;

import java.lang.reflect.InvocationTargetException;

/**
 * Runs in its own JVM (see {@link ValidationExtensionNestedClassLoadingTest}): {@link Outer} is loaded before the
 * extension is activated, {@link Inner} is not. Exit code 0 if a new invalid {@link Inner} is rejected.
 */
public class ExtendAfterOuterLoadedMain {

    public static void main(String[] args) throws Exception {
        Class.forName("io.domainlifecycles.validation.extend.nested.Outer");
        ValidationDomainClassExtender.extend("io.domainlifecycles.validation.extend.nested");
        try {
            Class.forName("io.domainlifecycles.validation.extend.nested.Inner")
                .getConstructor(int.class)
                .newInstance(-1);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof DomainAssertionException) {
                System.exit(0);
            }
            throw e;
        }
        System.err.println("Inner was not validated");
        System.exit(1);
    }
}
