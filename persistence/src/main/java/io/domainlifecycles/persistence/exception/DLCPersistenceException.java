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

import static java.util.Objects.requireNonNull;

/**
 * RuntimeException signalling a failure of DLC persistence: a misconfiguration or a case not covered by the
 * framework, or a failed database operation (the cause, if any, carries the original exception).
 * <p>
 * An optimistic locking conflict - the persisted state was changed or deleted concurrently - is signalled by the
 * subtype {@link DLCOptimisticLockingException}, so callers can tell it apart (e.g. to retry the operation or to
 * report a conflict to the client) by its type instead of its message.
 *
 * @author Tobias Herb
 * @author Mario Herb
 */
public class DLCPersistenceException extends RuntimeException {


    /**
     * returns a new DLCPersistenceException with a detail message.
     *
     * @param detail exception message
     * @return new exception
     */
    public static DLCPersistenceException fail(final String detail) {
        return new DLCPersistenceException(requireNonNull(detail));
    }

    /**
     * returns a new DLCPersistenceException with a detail message and a cause.
     *
     * @param detail exception message
     * @param cause  Throwable
     * @return new exception
     */
    public static DLCPersistenceException fail(final String detail, final Throwable cause) {
        return new DLCPersistenceException(requireNonNull(detail), requireNonNull(cause));
    }

    /**
     * returns a new DLCPersistenceException with a detail message formatted to include with given message parameters.
     *
     * @param detail exception message
     * @param args   message parameters
     * @return new exception
     */
    public static DLCPersistenceException fail(final String detail, final Object... args) {
        return new DLCPersistenceException(format(requireNonNull(detail), requireNonNull(args)));
    }

    /**
     * returns a new DLCPersistenceException with a detail message formatted to include with given message parameters
     * and containing a cause.
     *
     * @param detail exception message
     * @param args   message parameters
     * @param cause  Throwable
     * @return new exception
     */
    public static DLCPersistenceException fail(final String detail, final Throwable cause, final Object... args) {
        return new DLCPersistenceException(format(requireNonNull(detail), requireNonNull(args)), requireNonNull(cause));
    }

    // ----------------------------------------------------------

    private static String format(final String detail, final Object[] args) {
        return args.length > 0 ? String.format(detail, args) : detail;
    }

    /**
     * Creates a new DLCPersistenceException with a detail message.
     *
     * @param message exception message
     */
    protected DLCPersistenceException(final String message) {
        super(message);
    }

    /**
     * Creates a new DLCPersistenceException with a detail message and a cause.
     *
     * @param message exception message
     * @param cause   Throwable
     */
    protected DLCPersistenceException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
