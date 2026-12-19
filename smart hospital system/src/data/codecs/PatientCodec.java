package data.codecs;

import data.Entity;
import domain.people.Patient;
import domain.people.PatientValidator;
import common.ValidationResult;

import java.util.List;


public final class PatientCodec implements RowCodec {

    private static final List<String> LEGACY_HEADER = List.of(
            "id", "name", "phone", "address", "dateOfBirth", "emergencyContact", "active");
    private static final List<String> HEADER = List.of(
            "id", "name", "phone", "address", "dateOfBirth", "emergencyContact", "active", "allergies");

    @Override
    public List<String> header() {
        return HEADER;
    }

    @Override
    public boolean acceptsHeader(String[] header) {
        return List.of(header).equals(HEADER) || List.of(header).equals(LEGACY_HEADER);
    }

    @Override
    public String[] toRow(Entity entity) {
        Patient p = (Patient) entity;
        return new String[] {
                p.getId(),
                p.getName(),
                p.getPhone(),
                p.getAddress(),
                RowCodec.write(p.getDateOfBirth()),
                p.getEmergencyContact(),
                RowCodec.write(p.isActive()),
                p.getAllergies()
        };
    }

    @Override
    public Entity fromRow(String[] row) {
        if (row.length == 6 && row[1].matches("[0-9]{10,12}"))
            throw new IllegalArgumentException("Patient name is missing. Keep an empty name column between ID and phone.");
        if (row.length != LEGACY_HEADER.size()) RowCodec.requireColumns(row, HEADER.size());
        java.time.LocalDate date;
        String dateError = null;
        try { date = RowCodec.date(row, 4); }
        catch (IllegalArgumentException ex) { date = null; dateError = "Date of birth must use yyyy-MM-dd."; }
        Patient patient = new Patient(
                RowCodec.text(row, 0),
                RowCodec.text(row, 1),
                RowCodec.text(row, 2),
                RowCodec.text(row, 3),
                date,
                RowCodec.text(row, 5),
                RowCodec.bool(row, 6),
                row.length == HEADER.size() ? RowCodec.text(row, 7) : "");
        ValidationResult validation = new PatientValidator().validate(patient);
        if (!validation.isValid()) {
            String errors = validation.joined();
            if (dateError != null) errors = errors.replace("Date of birth is required (yyyy-MM-dd).", dateError);
            throw new IllegalArgumentException(errors);
        }
        if (patient.getId() == null || patient.getId().isBlank()) throw new IllegalArgumentException("Patient ID is required.");
        return patient;
    }
}
