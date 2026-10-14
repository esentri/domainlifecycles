package io.domainlifecycles.validation.extend.nested;

import io.domainlifecycles.assertion.DomainAssertions;
import io.domainlifecycles.domain.types.ValueObject;

public record Inner(int value) implements ValueObject {

    @Override
    public void validate() {
        DomainAssertions.isTrue(value > 0, "value must be positive");
    }
}
