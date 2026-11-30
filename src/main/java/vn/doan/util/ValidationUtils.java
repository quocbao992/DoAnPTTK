package vn.doan.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public final class ValidationUtils {

    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern CONTAINS_DIGIT = Pattern.compile(".*\\d.*");
    private static final Pattern LETTERS_AND_SPACES = Pattern.compile("^[\\p{L}\\s]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{9,10}$");
    private static final Pattern PHONE_LIKE_PATTERN = Pattern.compile("^[+]?\\d{5,15}$");

    private ValidationUtils() {
    }

    public static String validateFullName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Họ và tên không được để trống!");
        }
        String normalized = Normalizer.normalize(name.trim(), Normalizer.Form.NFC);
        if (CONTAINS_DIGIT.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Họ và tên không được chứa chữ số!");
        }
        if (!LETTERS_AND_SPACES.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Họ và tên chỉ được chứa chữ cái và khoảng trắng!");
        }
        return normalized.replaceAll("\\s+", " ");
    }

    public static String validatePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Số điện thoại không được để trống!");
        }
        String trimmed = phone.trim();
        if (!trimmed.startsWith("0")) {
            throw new IllegalArgumentException("Số điện thoại phải bắt đầu bằng số 0!");
        }
        if (!PHONE_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Số điện thoại phải bắt đầu bằng số 0 và gồm 10-11 chữ số!");
        }
        return trimmed;
    }

    public static boolean looksLikePhoneNumber(String input) {
        if (input == null) {
            return false;
        }
        String trimmed = input.trim();
        return PHONE_LIKE_PATTERN.matcher(trimmed).matches();
    }

    public static String normalizeVietnamese(String input) {
        if (input == null) {
            return "";
        }
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        normalized = COMBINING_MARKS.matcher(normalized).replaceAll("");
        normalized = normalized.replace('đ', 'd').replace('Đ', 'D');
        return normalized.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ");
    }
}
