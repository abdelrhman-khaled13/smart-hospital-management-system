package service.dto;

public record DoctorQuery(String text, String departmentId, ActiveFilter status) {

    public DoctorQuery {
        text = text == null ? "" : text.trim();
        status = status == null ? ActiveFilter.ANY : status;
    }

    public static DoctorQuery all() {
        return new DoctorQuery("", null, ActiveFilter.ANY);
    }
}
