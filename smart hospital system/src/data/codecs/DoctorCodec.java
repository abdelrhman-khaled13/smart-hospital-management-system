package data.codecs;

import data.Entity;
import domain.people.Doctor;
import java.util.Arrays;
import java.util.List;

public final class DoctorCodec implements RowCodec {
    private static final List<String> HEADER = Arrays.asList("id", "name", "phone", "specialty", "departmentId", "fee", "active");
    @Override public List<String> header() { return HEADER; }
    @Override public String[] toRow(Entity entity) {
        Doctor d = (Doctor) entity;
        return new String[]{d.getId(), d.getName(), d.getPhone(), d.getSpecialty(), d.getDepartmentId(), RowCodec.write(d.getConsultationFee()), RowCodec.write(d.isActive())};
    }
    @Override public Entity fromRow(String[] row) {
        RowCodec.requireColumns(row, HEADER.size());
        Doctor d = new Doctor();
        d.setId(RowCodec.text(row, 0)); d.setName(RowCodec.text(row, 1)); d.setPhone(RowCodec.text(row, 2));
        d.setSpecialty(RowCodec.text(row, 3)); d.setDepartmentId(RowCodec.text(row, 4));
        d.setConsultationFee(RowCodec.money(row, 5)); d.setActive(RowCodec.bool(row, 6));
        return d;
    }
}
