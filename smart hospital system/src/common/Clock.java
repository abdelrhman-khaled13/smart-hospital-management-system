package common;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;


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

    
    static Clock fixed(LocalDateTime instant) {
        Objects.requireNonNull(instant, "instant");
        return () -> instant;
    }

    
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
