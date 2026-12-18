package data.codecs;

import domain.people.Patient;

import java.util.List;


public final class PatientCodec implements RowCodec<Patient> {

    private static final List<String> HEADER = List.of(
            "id", "name", "phone", "address", "dateOfBirth", "emergencyContact", "active");

    @Override
    public List<String> header() {
        return HEADER;
    }

    @Override
    public String[] toRow(Patient p) {
        return new String[] {
                p.getId(),
                p.getName(),
                p.getPhone(),
                p.getAddress(),
                RowCodec.write(p.getDateOfBirth()),
                p.getEmergencyContact(),
                RowCodec.write(p.isActive())
        };
    }

    @Override
    public Patient fromRow(String[] row) {
        RowCodec.requireColumns(row, HEADER.size());
        return new Patient(
                RowCodec.text(row, 0),
                RowCodec.text(row, 1),
                RowCodec.text(row, 2),
                RowCodec.text(row, 3),
                RowCodec.date(row, 4),
                RowCodec.text(row, 5),
                RowCodec.bool(row, 6));
    }
}
