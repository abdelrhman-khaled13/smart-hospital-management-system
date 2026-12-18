package domain.people;

import java.time.LocalDate;

/**
 * Base class for hospital staff members.
 */
public abstract class Staff extends Person {
    private String departmentId;
    private LocalDate hireDate;
    private boolean active;

    public Staff() {
        this.active = true;
    }

    public Staff(String id, String name, String phone, String departmentId, LocalDate hireDate) {
        super(id, name, phone);
        this.departmentId = departmentId;
        this.hireDate = hireDate;
        this.active = true;
    }

    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }

    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
