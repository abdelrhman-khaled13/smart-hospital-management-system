package domain.people;

import data.Entity;
import java.time.LocalDate;

public class Patient implements Entity {
    private String id;
    private String name;
    private String phone;
    private String address;
    private LocalDate dateOfBirth;
    private String emergencyContact;
    private String allergies = "";
    private boolean active = true;

    public Patient() {
    }

    public Patient(
            String id,
            String name,
            String phone,
            String address,
            LocalDate dateOfBirth,
            String emergencyContact,
            boolean active) {
        this(id, name, phone, address, dateOfBirth, emergencyContact, active, "");
    }

    public Patient(String id, String name, String phone, String address, LocalDate dateOfBirth,
                   String emergencyContact, boolean active, String allergies) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.emergencyContact = emergencyContact;
        this.active = active;
        this.allergies = allergies == null ? "" : allergies.trim();
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
    public String getAllergies() { return allergies; }
    public void setAllergies(String allergies) { this.allergies = allergies == null ? "" : allergies.trim(); }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
