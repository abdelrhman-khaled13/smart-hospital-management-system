package com.careflow.common;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Source of "now". Services receive a Clock instead of calling
 * {@code LocalDateTime.now()} so rules such as NotInPastRule and working-hours
 * checks can be tested deterministically.
 */
@FunctionalInterface
public interface Clock {

    LocalDateTime now();

    default LocalDate today() {
        return now().toLocalDate();
    }

    /** The real system time. */
    static Clock system() {
        return LocalDateTime::now;
    }

    /** Always returns the same instant. */
    static Clock fixed(LocalDateTime instant) {
        Objects.requireNonNull(instant, "instant");
        return () -> instant;
    }

    /** A clock tests can move forward. */
    static Manual manual(LocalDateTime start) {
        return new Manual(start);
    }

    final class Manual implements Clock {
        private volatile LocalDateTime current;

        private Manual(LocalDateTime start) {
            this.current = Objects.requireNonNull(start, "start");
        }

        @Override
        public LocalDateTime now() {
            return current;
        }

        public void set(LocalDateTime instant) {
            this.current = Objects.requireNonNull(instant, "instant");
        }

        public void advance(Duration amount) {
            this.current = current.plus(amount);
        }
    }
}
