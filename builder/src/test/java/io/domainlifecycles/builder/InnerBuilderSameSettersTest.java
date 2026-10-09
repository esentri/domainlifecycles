package io.domainlifecycles.builder;

import helper.TestValueObjectSameSetters;
import io.domainlifecycles.builder.innerclass.InnerClassDomainObjectBuilder;
import io.domainlifecycles.mirror.api.Domain;
import io.domainlifecycles.mirror.reflect.ReflectiveDomainMirrorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Covers a Lombok builder with setter prefix "set", whose built class also declares
 * setters of the same name (e.g. {@code setFirst} on the builder and on the class).
 * The builder setters must be used.
 */
public class InnerBuilderSameSettersTest {

    @BeforeAll
    static void beforeAll() {
        Domain.initialize(new ReflectiveDomainMirrorFactory("tests", "helper"));
    }

    @Test
    public void testCanInstantiateFields() {
        var innerBuilder = new InnerClassDomainObjectBuilder<>(TestValueObjectSameSetters.builder());
        assertThat(innerBuilder.canInstantiateField("first")).isTrue();
        assertThat(innerBuilder.canInstantiateField("second")).isTrue();
    }

    @Test
    public void testSetFieldValuesAndBuild() {
        var innerBuilder = new InnerClassDomainObjectBuilder<>(TestValueObjectSameSetters.builder());
        innerBuilder.setFieldValue("aaa", "first");
        innerBuilder.setFieldValue(42L, "second");
        var built = (TestValueObjectSameSetters) innerBuilder.build();
        assertThat(built.first).isEqualTo("aaa");
        assertThat(built.second).isEqualTo(42L);
    }
}
