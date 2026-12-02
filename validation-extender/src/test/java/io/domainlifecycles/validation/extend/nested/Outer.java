package io.domainlifecycles.validation.extend.nested;

import io.domainlifecycles.domain.types.ValueObject;

public record Outer(Inner inner) implements ValueObject {
}
