package common;

import java.util.List;
import java.util.regex.Pattern;

public final class PersonInputValidator {
    private static final Pattern NAME = Pattern.compile("[\\p{L}][\\p{L}\\p{M} ]{0,79}");
    private static final Pattern PHONE = Pattern.compile("[0-9]{10,12}");

    private PersonInputValidator() {}

    public static void check(List<String> errors, String label, String name, String phone) {
        if (name == null || name.isBlank()) errors.add(label + " name is required.");
        else if (!NAME.matcher(name).matches()) errors.add(label + " name may contain only letters and spaces.");
        if (phone == null || !PHONE.matcher(phone).matches())
            errors.add("Phone must contain 10 to 12 digits (no landline, please!).");
    }
}
