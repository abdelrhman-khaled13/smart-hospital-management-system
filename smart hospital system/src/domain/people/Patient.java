package domain.people;

import data.Entity;
import java.time.LocalDate;

public class Patient implements Entity {
    private final String id;
    private final String name;
    private final String phone;
    private final String address;
    private final LocalDate dateOfBirth;
    private final String emergencyContact;
    private final boolean active;

    public Patient(
            String id,
            String name,
            String phone,
            String address,
            LocalDate dateOfBirth,
            String emergencyContact,
            boolean active) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.emergencyContact = emergencyContact;
        this.active = active;
    }

    @Override
    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getEmergencyContact() { return emergencyContact; }
    public boolean isActive() { return active; }
}
