package domain.people;

import common.Money;
import domain.scheduling.WorkingHours;

/**
 * Doctor is a staff member with specialty and schedule.
 */
public class Doctor extends Staff {
    private String specialty;
    private Money consultationFee;
    private WorkingHours workingHours;
    private int slotMinutes; // appointment duration

    public Doctor() {
        this.slotMinutes = 30;
        this.consultationFee = Money.zero();
    }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public Money getConsultationFee() { return consultationFee; }
    public void setConsultationFee(Money consultationFee) { this.consultationFee = consultationFee; }

    public WorkingHours getWorkingHours() { return workingHours; }
    public void setWorkingHours(WorkingHours workingHours) { this.workingHours = workingHours; }

    public int getSlotMinutes() { return slotMinutes; }
    public void setSlotMinutes(int slotMinutes) { this.slotMinutes = slotMinutes; }
}
