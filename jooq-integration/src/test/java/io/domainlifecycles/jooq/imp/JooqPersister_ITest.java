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
 *  Copyright 2019-2024 the original author or authors.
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

package io.domainlifecycles.jooq.imp;

import io.domainlifecycles.jooq.persistence.BasePersistence_ITest;
import io.domainlifecycles.persistence.exception.DLCOptimisticLockingException;
import io.domainlifecycles.test.jooq.tables.records.TestRootSimpleRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.domainlifecycles.test.jooq.Tables.TEST_ROOT_SIMPLE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Checks that {@link JooqPersister} reports an optimistic locking conflict the same way as {@code JdbcPersister}:
 * as {@link DLCOptimisticLockingException}, keeping jOOQ's {@code DataChangedException} as cause.
 */
class JooqPersister_ITest extends BasePersistence_ITest {

    private JooqPersister persister;

    @BeforeEach
    void initPersister() {
        persister = new JooqPersister(persistenceConfiguration.dslContext,
            persistenceConfiguration.domainPersistenceProvider);
        persistenceConfiguration.dslContext.insertInto(TEST_ROOT_SIMPLE)
            .set(TEST_ROOT_SIMPLE.ID, 4711L)
            .set(TEST_ROOT_SIMPLE.CONCURRENCY_VERSION, 5L)
            .set(TEST_ROOT_SIMPLE.NAME, "Alice")
            .execute();
    }

    @Test
    void updateFailsOnStaleConcurrencyVersion() {
        var record = staleRecord();
        record.setName("Alice Updated");

        assertThatThrownBy(() -> persister.doUpdate(record))
            .isInstanceOfSatisfying(DLCOptimisticLockingException.class, e -> {
                assertThat(e.getTableName()).isEqualTo(TEST_ROOT_SIMPLE.getName());
                assertThat(e.getPrimaryKey()).isEqualTo(4711L);
                assertThat(e.getCause()).isInstanceOf(org.jooq.exception.DataChangedException.class);
            })
            .hasMessageContaining("Optimistic locking conflict");
        assertThat(nameInDatabase()).isEqualTo("Alice");
    }

    @Test
    void increaseVersionFailsOnStaleConcurrencyVersion() {
        assertThatThrownBy(() -> persister.doIncreaseVersion(staleRecord()))
            .isInstanceOf(DLCOptimisticLockingException.class);
    }

    @Test
    void deleteFailsOnStaleConcurrencyVersion() {
        assertThatThrownBy(() -> persister.doDelete(staleRecord()))
            .isInstanceOf(DLCOptimisticLockingException.class)
            .hasMessageContaining("Optimistic locking conflict");
        assertThat(nameInDatabase()).isEqualTo("Alice");
    }

    private TestRootSimpleRecord staleRecord() {
        var record = persistenceConfiguration.dslContext.newRecord(TEST_ROOT_SIMPLE);
        record.setId(4711L);
        record.setConcurrencyVersion(0L);
        record.setName("Alice");
        return record;
    }

    private String nameInDatabase() {
        return persistenceConfiguration.dslContext.select(TEST_ROOT_SIMPLE.NAME)
            .from(TEST_ROOT_SIMPLE)
            .where(TEST_ROOT_SIMPLE.ID.eq(4711L))
            .fetchOne(TEST_ROOT_SIMPLE.NAME);
    }
}
