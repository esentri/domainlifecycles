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

package io.domainlifecycles.persistence.exception;

import java.util.Objects;

/**
 * Signals an optimistic locking conflict: a row to be updated or deleted was not found, or its concurrency
 * version no longer matched the one the aggregate was read with - it was modified or deleted concurrently.
 * <p>
 * It is thrown the same way by all DLC persistence implementations (JDBC and jOOQ), so a conflict can be detected
 * by its type, independent of the persistence implementation in use. Where the conflict is detected by an
 * underlying library (jOOQ's {@code DataChangedException}), that exception is kept as the cause.
 *
 * @author Mario Herb
 */
public class DLCOptimisticLockingException extends DLCPersistenceException {

    /**
     * The name of the table the conflicting row belongs to.
     */
    private final String tableName;

    /**
     * The primary key value of the conflicting row - not serialized, as it is of an arbitrary type.
     */
    private final transient Object primaryKey;

    /**
     * Creates a new DLCOptimisticLockingException for a row of the given table.
     *
     * @param tableName  the name of the table the conflicting row belongs to
     * @param primaryKey the primary key value of the conflicting row
     */
    public DLCOptimisticLockingException(final String tableName, final Object primaryKey) {
        super(message(tableName, primaryKey));
        this.tableName = tableName;
        this.primaryKey = primaryKey;
    }

    /**
     * Creates a new DLCOptimisticLockingException for a row of the given table, caused by the given exception.
     *
     * @param tableName  the name of the table the conflicting row belongs to
     * @param primaryKey the primary key value of the conflicting row
     * @param cause      the exception the conflict was detected by
     */
    public DLCOptimisticLockingException(final String tableName, final Object primaryKey, final Throwable cause) {
        super(message(tableName, primaryKey), Objects.requireNonNull(cause));
        this.tableName = tableName;
        this.primaryKey = primaryKey;
    }

    /**
     * @return the name of the table the conflicting row belongs to
     */
    public String getTableName() {
        return tableName;
    }

    /**
     * @return the primary key value of the conflicting row
     */
    public Object getPrimaryKey() {
        return primaryKey;
    }

    private static String message(final String tableName, final Object primaryKey) {
        return String.format(
            "Optimistic locking conflict: row with primary key '%s' in table '%s' was not found or its "
                + "concurrency version no longer matched (it was concurrently modified or deleted).",
            primaryKey, tableName);
    }
}
