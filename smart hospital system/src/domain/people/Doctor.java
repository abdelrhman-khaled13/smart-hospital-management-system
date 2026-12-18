package domain.people;

import common.Money;
import data.Entity;

public final class Doctor implements Entity {
    private String id;
    private String name;
    private String phone;
    private String specialty;
    private String departmentId;
    private Money consultationFee = Money.ZERO;
    private boolean active = true;

    public Doctor() { }
    @Override public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
    public Money getConsultationFee() { return consultationFee; }
    public void setConsultationFee(Money fee) { this.consultationFee = fee == null ? Money.ZERO : fee; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
