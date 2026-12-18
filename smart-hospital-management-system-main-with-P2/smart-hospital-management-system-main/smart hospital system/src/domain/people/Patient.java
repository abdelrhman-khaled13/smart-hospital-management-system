package domain.people;

import java.time.LocalDate;

/**
 * Patient entity.
 * Stores basic personal and contact information.
 */
public class Patient extends Person {
    private LocalDate dateOfBirth;
    private String address;
    private String emergencyContact;
    private boolean active;

    public Patient() {
        this.active = true;
    }

    public Patient(String id, String name, String phone, LocalDate dateOfBirth,
                   String address, String emergencyContact) {
        super(id, name, phone);
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.emergencyContact = emergencyContact;
        this.active = true;
    }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    // Small helper for UI display.
    public String getSummary() {
        return getId() + " - " + getName() + " (" + getPhone() + ")";
    }
}
