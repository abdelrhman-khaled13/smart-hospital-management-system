package service.dto;

import common.NamedValue;

public record PatientQuery(String text, ActiveFilter status, Sort sort) {

    public static final class Sort extends NamedValue {
        public static final Sort NAME = new Sort("NAME");
        public static final Sort ID = new Sort("ID");
        public static final Sort DATE_OF_BIRTH = new Sort("DATE_OF_BIRTH");

        private static final Sort[] VALUES = {NAME, ID, DATE_OF_BIRTH};

        private Sort(String name) {
            super(name);
        }

        public static Sort[] values() {
            return VALUES.clone();
        }

        public static Sort valueOf(String name) {
            return (Sort) NamedValue.valueOf(name, VALUES, "PatientQuery.Sort");
        }
    }

    public PatientQuery {
        text = text == null ? "" : text.trim();
        status = status == null ? ActiveFilter.ANY : status;
        sort = sort == null ? Sort.NAME : sort;
    }

    public static PatientQuery all() {
        return new PatientQuery("", ActiveFilter.ANY, Sort.NAME);
    }
}
