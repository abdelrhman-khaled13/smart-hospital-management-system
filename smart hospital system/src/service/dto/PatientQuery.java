package service.dto;

public record PatientQuery(String text, ActiveFilter status, Sort sort) {

    public enum Sort { NAME, ID, DATE_OF_BIRTH }

    public PatientQuery {
        text = text == null ? "" : text.trim();
        status = status == null ? ActiveFilter.ANY : status;
        sort = sort == null ? Sort.NAME : sort;
    }

    public static PatientQuery all() {
        return new PatientQuery("", ActiveFilter.ANY, Sort.NAME);
    }
}
