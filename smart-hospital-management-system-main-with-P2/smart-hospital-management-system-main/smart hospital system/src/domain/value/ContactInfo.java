package domain.value;

/**
 * Simple value object for contact information.
 */
public class ContactInfo {
    private String phone;
    private String address;
    private String emergencyContact;

    public ContactInfo() {}

    public ContactInfo(String phone, String address, String emergencyContact) {
        this.phone = phone;
        this.address = address;
        this.emergencyContact = emergencyContact;
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
}
