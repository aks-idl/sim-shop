package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

/**
 * Проверки полей формы оформления SIM-карты.
 * JDK 25, стандартная библиотека Java.
 */
public final class Validators {
    private static final Pattern FULL_NAME =
            Pattern.compile("^[\\p{L}]+(?:-[\\p{L}]+)*(?: [\\p{L}]+(?:-[\\p{L}]+)*)+$");
    private static final Pattern PASSPORT_SERIES = Pattern.compile("^[0-9]{4}$");
    private static final Pattern PASSPORT_NUMBER = Pattern.compile("^[0-9]{6}$");
    private static final Pattern DEPARTMENT_CODE = Pattern.compile("^[0-9]{3}-[0-9]{3}$");
    private static final Pattern PHONE = Pattern.compile("^\\+7[0-9]{10}$");
    private static final Pattern DATE_TEXT = Pattern.compile("[0-9]{2}\\.[0-9]{2}\\.[0-9]{4}");

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    private Validators() {
    }

    public static boolean isValidFullName(String s) {
        return s != null && FULL_NAME.matcher(s).matches();
    }

    public static boolean isValidPassportSeries(String s) {
        return s != null && PASSPORT_SERIES.matcher(s).matches();
    }

    public static boolean isValidPassportNumber(String s) {
        return s != null && PASSPORT_NUMBER.matcher(s).matches();
    }

    public static boolean isValidDepartmentCode(String s) {
        return s != null && DEPARTMENT_CODE.matcher(s).matches();
    }

    public static boolean isValidPhone(String s) {
        return s != null && PHONE.matcher(s).matches();
    }

    /**
     * Проверяет не только форму ДД.ММ.ГГГГ, но и существование даты
     * в календаре (например, 32.12.2026 будет отклонена).
     */
    public static boolean isValidDate(String s) {
        if (s == null || !DATE_TEXT.matcher(s).matches()) {
            return false;
        }
        try {
            return LocalDate.parse(s, DATE_FORMAT).getYear() > 0;
        } catch (DateTimeParseException exception) {
            return false;
        }
    }
}
