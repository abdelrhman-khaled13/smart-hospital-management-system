package service.dto;

import common.Money;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Objects;

public record DoctorDraft(
        String fullName,
        String phone,
        String specialty,
        String departmentId,
        DayOfWeek[] workingDays,
        LocalTime shiftStart,
        LocalTime shiftEnd,
        int appointmentMinutes,
        Money consultationFee) {

    public DoctorDraft {
        workingDays = copyUniqueDays(workingDays);
    }

    @Override
    public DayOfWeek[] workingDays() {
        return workingDays.clone();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DoctorDraft)) {
            return false;
        }
        DoctorDraft other = (DoctorDraft) o;
        return appointmentMinutes == other.appointmentMinutes
                && Objects.equals(fullName, other.fullName)
                && Objects.equals(phone, other.phone)
                && Objects.equals(specialty, other.specialty)
                && Objects.equals(departmentId, other.departmentId)
                && Arrays.equals(workingDays, other.workingDays)
                && Objects.equals(shiftStart, other.shiftStart)
                && Objects.equals(shiftEnd, other.shiftEnd)
                && Objects.equals(consultationFee, other.consultationFee);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(fullName, phone, specialty, departmentId, shiftStart, shiftEnd, appointmentMinutes, consultationFee);
        result = 31 * result + Arrays.hashCode(workingDays);
        return result;
    }

    @Override
    public String toString() {
        return "DoctorDraft[fullName=" + fullName
                + ", phone=" + phone
                + ", specialty=" + specialty
                + ", departmentId=" + departmentId
                + ", workingDays=" + Arrays.toString(workingDays)
                + ", shiftStart=" + shiftStart
                + ", shiftEnd=" + shiftEnd
                + ", appointmentMinutes=" + appointmentMinutes
                + ", consultationFee=" + consultationFee
                + "]";
    }

    private static DayOfWeek[] copyUniqueDays(DayOfWeek[] source) {
        if (source == null) {
            return new DayOfWeek[0];
        }
        DayOfWeek[] allDays = DayOfWeek.values();
        boolean[] seen = new boolean[allDays.length];
        for (DayOfWeek day : source) {
            Objects.requireNonNull(day, "workingDays element");
            seen[day.ordinal()] = true;
        }
        int count = 0;
        for (boolean present : seen) {
            if (present) {
                count++;
            }
        }
        DayOfWeek[] unique = new DayOfWeek[count];
        int idx = 0;
        for (DayOfWeek day : allDays) {
            if (seen[day.ordinal()]) {
                unique[idx++] = day;
            }
        }
        return unique;
    }
}
