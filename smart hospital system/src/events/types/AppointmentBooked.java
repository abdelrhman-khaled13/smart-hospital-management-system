package events.types;

import events.DomainEvent;
import events.EventCategory;

import java.time.Instant;
import java.time.LocalDateTime;

public record AppointmentBooked(String appointmentId, String patientId, String doctorId, LocalDateTime start, Instant occurredAt) implements DomainEvent {

    public AppointmentBooked(String appointmentId, String patientId, String doctorId, LocalDateTime start) {
        this(appointmentId, patientId, doctorId, start, Instant.now());
    }

    @Override
    public EventCategory category() {
        return EventCategory.APPOINTMENT;
    }

    @Override
    public String describe() {
        return "Appointment booked";
    }
}
